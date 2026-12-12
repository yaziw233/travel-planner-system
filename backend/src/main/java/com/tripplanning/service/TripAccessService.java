package com.tripplanning.service;

import com.tripplanning.entity.Trip;
import com.tripplanning.entity.TripMembership;
import com.tripplanning.mapper.TripMapper;
import com.tripplanning.mapper.TripMemberMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TripAccessService {

    private final TripMapper trips;
    private final TripMemberMapper members;

    public TripAccessService(TripMapper trips, TripMemberMapper members) {
        this.trips = trips;
        this.members = members;
    }

    public Trip requireView(long tripId, long userId) {
        Trip trip = requireExisting(trips.findById(tripId));
        if (members.findActive(tripId, userId) == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "无权查看此项目");
        }
        return trip;
    }

    public Trip requireOwnerForUpdate(long tripId, long userId) {
        Trip trip = requireExisting(trips.findByIdForUpdate(tripId));
        if (trip.creatorId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有项目创建者可以执行此操作");
        }
        TripMembership membership = members.findActiveForUpdate(tripId, userId);
        if (membership == null || !"OWNER".equals(membership.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有项目创建者可以执行此操作");
        }
        return trip;
    }

    public Trip requireItineraryEditorForUpdate(long tripId, long userId) {
        Trip trip = requireExisting(trips.findByIdForUpdate(tripId));
        TripMembership membership = members.findActiveForUpdate(tripId, userId);
        boolean mayEdit = membership != null
                && (("OWNER".equals(membership.role()) && trip.creatorId() == userId)
                    || ("MEMBER".equals(membership.role()) && membership.canEditItinerary()));
        if (!mayEdit) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "无权编辑此项目的行程");
        }
        return trip;
    }

    private Trip requireExisting(Trip trip) {
        if (trip == null || "DELETED".equals(trip.status())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "旅行项目不存在");
        }
        return trip;
    }
}
