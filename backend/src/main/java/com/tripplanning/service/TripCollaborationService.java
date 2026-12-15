package com.tripplanning.service;

import com.tripplanning.dto.InviteCreated;
import com.tripplanning.dto.InviteInfo;
import com.tripplanning.dto.TripMemberView;
import com.tripplanning.entity.Trip;
import com.tripplanning.entity.TripInvite;
import com.tripplanning.mapper.TripInviteMapper;
import com.tripplanning.mapper.TripMapper;
import com.tripplanning.mapper.TripMemberMapper;
import com.tripplanning.mapper.UserMapper;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TripCollaborationService {

    private static final int INVITE_VALID_DAYS = 7;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final TripMapper trips;
    private final TripMemberMapper members;
    private final TripInviteMapper invites;
    private final UserMapper users;
    private final TripAccessService access;

    public TripCollaborationService(TripMapper trips, TripMemberMapper members,
                                    TripInviteMapper invites, UserMapper users,
                                    TripAccessService access) {
        this.trips = trips;
        this.members = members;
        this.invites = invites;
        this.users = users;
        this.access = access;
    }

    @Transactional
    public InviteCreated createInvite(long tripId, long currentUserId) {
        access.requireOwnerForUpdate(tripId, currentUserId);
        String token = newToken();
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(INVITE_VALID_DAYS);
        invites.insert(tripId, currentUserId, token, expiresAt);
        TripInvite saved = invites.findByToken(token);
        return new InviteCreated(saved.inviteId(), tripId, token,
                "/join?token=" + token, expiresAt);
    }

    public InviteInfo verifyInvite(String token) {
        TripInvite invite = requireInviteToken(token);
        Trip trip = trips.findById(invite.tripId());
        if (trip == null || "DELETED".equals(trip.status())) {
            return new InviteInfo(invite.tripId(), null, null, invite.expiresAt(), false, "旅行项目不存在或已删除");
        }
        if (!isInviteUsable(invite)) {
            String reason = "REVOKED".equals(invite.status()) || invite.revokedAt() != null
                    ? "邀请链接已撤销" : "邀请链接已过期";
            return new InviteInfo(invite.tripId(), trip.name(), trip.destination(), invite.expiresAt(), false, reason);
        }
        return new InviteInfo(invite.tripId(), trip.name(), trip.destination(), invite.expiresAt(), true, "邀请链接有效");
    }

    @Transactional
    public TripMemberView joinByInvite(String token, long currentUserId) {
        if (users.findById(currentUserId) == null || !users.findById(currentUserId).isActive()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "当前用户不可用，请重新登录");
        }
        TripInvite invite = invites.findByTokenForUpdate(token);
        if (invite == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "邀请链接不存在");
        }
        Trip trip = trips.findByIdForUpdate(invite.tripId());
        if (trip == null || "DELETED".equals(trip.status())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "旅行项目不存在或已删除");
        }
        if (!isInviteUsable(invite)) {
            throw new ResponseStatusException(HttpStatus.GONE, "邀请链接已撤销或过期");
        }

        Long existingMemberId = members.findActiveMemberIdForUpdate(invite.tripId(), currentUserId);
        if (existingMemberId != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "你已经是该项目成员，无需重复加入");
        }

        int reactivated = members.reactivateMember(invite.tripId(), currentUserId);
        if (reactivated == 0) {
            try {
                members.insertMember(invite.tripId(), currentUserId);
            } catch (org.springframework.dao.DuplicateKeyException ex) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "加入项目失败，请刷新后重试");
            }
        }
        return members.listActiveMembers(invite.tripId()).stream()
                .filter(member -> member.userId() == currentUserId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "加入成功但成员信息读取失败"));
    }

    public List<TripMemberView> listMembers(long tripId, long currentUserId) {
        access.requireView(tripId, currentUserId);
        return members.listActiveMembers(tripId);
    }

    @Transactional
    public TripMemberView setItineraryPermission(long tripId, long targetUserId,
                                                  long currentUserId, boolean canEdit) {
        access.requireOwnerForUpdate(tripId, currentUserId);
        if (targetUserId == currentUserId) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不能修改项目创建者自身的权限");
        }
        Long memberId = members.findActiveMemberIdForUpdate(tripId, targetUserId);
        if (memberId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "有效成员不存在");
        }
        if (members.updateItineraryPermission(tripId, targetUserId, canEdit) != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "只能修改普通成员的行程编辑权限");
        }
        return findMember(tripId, targetUserId);
    }

    @Transactional
    public void removeMember(long tripId, long targetUserId, long currentUserId) {
        access.requireOwnerForUpdate(tripId, currentUserId);
        if (targetUserId == currentUserId) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "项目创建者不能移除自己");
        }
        Long memberId = members.findActiveMemberIdForUpdate(tripId, targetUserId);
        if (memberId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "有效成员不存在");
        }
        if (members.removeMember(tripId, targetUserId) != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "只能移除普通成员");
        }
    }

    private TripMemberView findMember(long tripId, long userId) {
        return members.listActiveMembers(tripId).stream()
                .filter(member -> member.userId() == userId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "成员不存在"));
    }

    private TripInvite requireInviteToken(String token) {
        if (token == null || token.isBlank() || token.length() > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "邀请令牌格式不正确");
        }
        TripInvite invite = invites.findByToken(token);
        if (invite == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "邀请链接不存在");
        }
        return invite;
    }

    private boolean isInviteUsable(TripInvite invite) {
        return "ACTIVE".equals(invite.status()) && invite.revokedAt() == null
                && invite.expiresAt().isAfter(LocalDateTime.now());
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
