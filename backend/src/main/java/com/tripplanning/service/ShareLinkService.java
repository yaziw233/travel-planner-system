package com.tripplanning.service;

import com.tripplanning.dto.ShareLinkCreated;
import com.tripplanning.dto.ShareLinkValidation;
import com.tripplanning.dto.SharedTripView;
import com.tripplanning.entity.ShareLink;
import com.tripplanning.entity.Trip;
import com.tripplanning.mapper.GeneratedIdMapper;
import com.tripplanning.mapper.ShareLinkMapper;
import com.tripplanning.mapper.TripMapper;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ShareLinkService {

    private static final int TOKEN_BYTES = 32;
    private static final int VALID_DAYS = 7;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final ShareLinkMapper links;
    private final GeneratedIdMapper ids;
    private final TripMapper trips;
    private final TripAccessService access;

    public ShareLinkService(ShareLinkMapper links, GeneratedIdMapper ids,
                            TripMapper trips, TripAccessService access) {
        this.links = links;
        this.ids = ids;
        this.trips = trips;
        this.access = access;
    }

    @Transactional
    public ShareLinkCreated create(long tripId, long userId) {
        // Only the project owner can create a public sharing link.
        access.requireOwnerForUpdate(tripId, userId);

        String token = generateToken();
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(VALID_DAYS);

        links.insert(tripId, userId, token, expiresAt);
        long linkId = ids.lastInsertId();

        return new ShareLinkCreated(
                linkId,
                tripId,
                token,
                "/api/shares/" + token,
                expiresAt
        );
    }

    @Transactional
    public void revoke(long tripId, long linkId, long userId) {
        // Only the project owner can revoke a sharing link.
        access.requireOwnerForUpdate(tripId, userId);

        ShareLink link = links.findByIdAndTrip(linkId, tripId);
        if (link == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "分享链接不存在");
        }

        if ("REVOKED".equals(link.status()) || link.revokedAt() != null) {
            return;
        }

        links.revoke(linkId, tripId);
    }

    public ShareLinkValidation validate(String token) {
        ShareLink link = requireValidLink(token);
        return new ShareLinkValidation(true, link.expiresAt(), "分享链接有效");
    }

    public SharedTripView getPublicTrip(String token) {
        ShareLink link = requireValidLink(token);

        Trip trip = trips.findById(link.tripId());
        if (trip == null || "DELETED".equals(trip.status())) {
            throw unavailableLink();
        }

        // Deliberately return only public itinerary fields.
        // Do not return trip description/budget, member profiles, expense data, or item notes.
        return new SharedTripView(
                trip.tripId(),
                trip.name(),
                trip.startDate(),
                trip.endDate(),
                links.listPublicItinerary(trip.tripId())
        );
    }

    private ShareLink requireValidLink(String token) {
        if (token == null || token.isBlank()) {
            throw unavailableLink();
        }

        ShareLink link = links.findByToken(token);
        if (link == null || !"ACTIVE".equals(link.status()) || link.revokedAt() != null) {
            throw unavailableLink();
        }

        if (!link.expiresAt().isAfter(LocalDateTime.now())) {
            links.markExpired(link.linkId());
            throw unavailableLink();
        }

        // Deleting the trip invalidates its share links immediately,
        // including the standalone validation endpoint.
        Trip trip = trips.findById(link.tripId());
        if (trip == null || "DELETED".equals(trip.status())) {
            throw unavailableLink();
        }

        return link;
    }

    private String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private ResponseStatusException unavailableLink() {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "分享链接不存在、已过期、已撤销或对应项目已删除"
        );
    }
}
