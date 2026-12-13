package com.tripplanning.service;

import com.tripplanning.dto.TripRequest;
import com.tripplanning.entity.Trip;
import com.tripplanning.mapper.GeneratedIdMapper;
import com.tripplanning.mapper.ItineraryMapper;
import com.tripplanning.mapper.TripMapper;
import com.tripplanning.mapper.TripMemberMapper;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TripService {

    private static final int MAX_TRIP_DAYS = 90;
    private static final LocalDate MIN_DB_DATE = LocalDate.of(1000, 1, 1);
    private static final LocalDate MAX_DB_DATE = LocalDate.of(9999, 12, 31);

    private final TripMapper trips;
    private final TripMemberMapper members;
    private final ItineraryMapper itinerary;
    private final GeneratedIdMapper ids;
    private final TripAccessService access;
    private final OperationLogService logs;

    public TripService(TripMapper trips, TripMemberMapper members, ItineraryMapper itinerary, GeneratedIdMapper ids,
                       TripAccessService access, OperationLogService logs) {
        this.trips = trips;
        this.members = members;
        this.itinerary = itinerary;
        this.ids = ids;
        this.access = access;
        this.logs = logs;
    }

    public List<Trip> list(long userId, String status, String keyword) {
        if (!"ACTIVE".equals(status) && !"ARCHIVED".equals(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "项目状态须为 ACTIVE 或 ARCHIVED");
        }
        return trips.listVisible(userId, status, keyword == null ? "" : keyword.strip());
    }

    public Trip get(long tripId, long userId) {
        return access.requireView(tripId, userId);
    }

    @Transactional
    public Trip create(long userId, TripRequest request) {
        verifyDates(request);
        trips.insert(userId, request);
        long tripId = ids.lastInsertId();
        members.insertOwner(tripId, userId);
        Trip created = trips.findById(tripId);
        logs.record(userId, tripId, "CREATE", "TRIP", tripId, null, created);
        return created;
    }

    @Transactional
    public Trip update(long tripId, long userId, TripRequest request) {
        Trip before = access.requireOwnerForUpdate(tripId, userId);
        verifyDates(request);
        if (itinerary.existsOutsideDates(tripId, request.startDate(), request.endDate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "已有活动超出新日期范围，请先调整这些活动");
        }
        trips.update(tripId, request);
        Trip after = trips.findById(tripId);
        logs.record(userId, tripId, "UPDATE", "TRIP", tripId, before, after);
        return after;
    }

    @Transactional
    public Trip archive(long tripId, long userId) {
        Trip before = access.requireOwnerForUpdate(tripId, userId);
        if ("ARCHIVED".equals(before.status())) {
            return before;
        }
        trips.updateStatus(tripId, "ARCHIVED");
        Trip after = trips.findById(tripId);
        logs.record(userId, tripId, "ARCHIVE", "TRIP", tripId, before, after);
        return after;
    }

    @Transactional
    public void delete(long tripId, long userId) {
        Trip before = access.requireOwnerForUpdate(tripId, userId);
        trips.updateStatus(tripId, "DELETED");
        logs.record(userId, tripId, "DELETE", "TRIP", tripId, before, trips.findById(tripId));
    }

    private void verifyDates(TripRequest request) {
        if (request.startDate().isBefore(MIN_DB_DATE) || request.endDate().isAfter(MAX_DB_DATE)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "旅行日期超出支持范围");
        }
        long days = ChronoUnit.DAYS.between(request.startDate(), request.endDate()) + 1;
        if (days < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "开始日期不能晚于结束日期");
        }
        if (days > MAX_TRIP_DAYS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "旅行项目最多 90 天");
        }
    }
}
