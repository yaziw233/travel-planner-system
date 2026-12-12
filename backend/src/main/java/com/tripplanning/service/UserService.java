package com.tripplanning.service;

import com.tripplanning.dto.ProfilePatch;
import com.tripplanning.dto.RegisterRequest;
import com.tripplanning.dto.UserProfile;
import com.tripplanning.entity.User;
import com.tripplanning.mapper.GeneratedIdMapper;
import com.tripplanning.mapper.UserMapper;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserMapper users;
    private final GeneratedIdMapper ids;
    private final PasswordEncoder passwords;
    private final OperationLogService logs;

    public UserService(UserMapper users, GeneratedIdMapper ids, PasswordEncoder passwords, OperationLogService logs) {
        this.users = users;
        this.ids = ids;
        this.passwords = passwords;
        this.logs = logs;
    }

    @Transactional
    public UserProfile register(RegisterRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "密码的 UTF-8 长度最多 72 字节");
        }
        try {
            users.insert(request.username(), passwords.encode(request.password()), patchValue(request.email(), null));
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "用户名或邮箱已使用");
        }

        long id = ids.lastInsertId();
        UserProfile profile = UserProfile.from(users.findById(id));
        logs.record(id, null, "CREATE", "USER", id, null, profile);
        return profile;
    }

    @Transactional
    public UserProfile updateProfile(long userId, ProfilePatch patch) {
        User current = users.findByIdForUpdate(userId);
        if (current == null || !current.isActive()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录");
        }

        String nickname = patchValue(patch.nickname(), current.nickname());
        String email = patchValue(patch.email(), current.email());
        String phone = patchValue(patch.phone(), current.phone());
        UserProfile before = UserProfile.from(current);
        if (Objects.equals(nickname, current.nickname()) && Objects.equals(email, current.email())
                && Objects.equals(phone, current.phone())) {
            return before;
        }
        try {
            users.updateProfile(userId, nickname, email, phone);
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "邮箱已使用");
        }

        UserProfile after = UserProfile.from(users.findById(userId));
        logs.record(userId, null, "UPDATE", "USER", userId, before, after);
        return after;
    }

    private String patchValue(String value, String previousValue) {
        if (value == null) {
            return previousValue;
        }
        return value.isBlank() ? null : value.strip();
    }
}
