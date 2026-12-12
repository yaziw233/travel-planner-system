package com.tripplanning.service;

import com.tripplanning.dto.ItineraryDay;
import com.tripplanning.dto.ItineraryRequest;
import com.tripplanning.entity.ItineraryItem;
import com.tripplanning.entity.Trip;
import com.tripplanning.mapper.GeneratedIdMapper;
import com.tripplanning.mapper.ItineraryMapper;
import com.tripplanning.mapper.PoiMapper;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ItineraryService {

    private static final int MAX_ACTIVITIES = 500;
    private static final DateTimeFormatter MINUTE = DateTimeFormatter.ofPattern("HH:mm");

    private final ItineraryMapper items;
    private final PoiMapper pois;
    private final GeneratedIdMapper ids;
    private final TripAccessService access;
    private final OperationLogService logs;

    public ItineraryService(ItineraryMapper items, PoiMapper pois, GeneratedIdMapper ids,
                            TripAccessService access, OperationLogService logs) {
        this.items = items;
        this.pois = pois;
        this.ids = ids;
        this.access = access;
        this.logs = logs;
    }

    public ItineraryDay getDay(long tripId, long userId, LocalDate date) {
        Trip trip = access.requireView(tripId, userId);
        LocalDate selected = date == null ? trip.startDate() : date;
        verifyDate(trip, selected);
        List<LocalDate> dates = trip.startDate().datesUntil(trip.endDate().plusDays(1)).toList();
        return new ItineraryDay(tripId, selected, dates, items.listDay(tripId, selected));
    }

    @Transactional
    public ItineraryItem create(long tripId, long userId, ItineraryRequest request) {
        // The trip row also serializes edits to its date range and changes to its activities.
        Trip trip = access.requireItineraryEditorForUpdate(tripId, userId);
        if (items.count(tripId) >= MAX_ACTIVITIES) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "一个项目最多安排 500 项活动");
        }
        verifyActivity(trip, request, null);
        items.insert(tripId, request);
        long itemId = ids.lastInsertId();
        ItineraryItem created = items.find(tripId, itemId);
        logs.record(userId, tripId, "CREATE", "ITINERARY_ITEM", itemId, null, created);
        return created;
    }

    @Transactional
    public ItineraryItem update(long tripId, long itemId, long userId, ItineraryRequest request) {
        Trip trip = access.requireItineraryEditorForUpdate(tripId, userId);
        ItineraryItem before = requireItem(tripId, itemId);
        if (request.version() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "修改活动需要传入 version");
        }
        verifyVersion(before, request.version());
        verifyActivity(trip, request, before);

        if (items.update(tripId, itemId, request) != 1) {
            throw staleActivity();
        }
        ItineraryItem after = items.find(tripId, itemId);
        logs.record(userId, tripId, "UPDATE", "ITINERARY_ITEM", itemId, before, after);
        return after;
    }

    @Transactional
    public void delete(long tripId, long itemId, long userId, int version) {
        access.requireItineraryEditorForUpdate(tripId, userId);
        ItineraryItem before = requireItem(tripId, itemId);
        verifyVersion(before, version);
        if (items.delete(tripId, itemId, version) != 1) {
            throw staleActivity();
        }
        logs.record(userId, tripId, "DELETE", "ITINERARY_ITEM", itemId, before, null);
    }

    private void verifyActivity(Trip trip, ItineraryRequest request, ItineraryItem before) {
        verifyDate(trip, request.activityDate());
        LocalTime start = request.startTime();
        LocalTime end = request.endTime();
        if (start.getSecond() != 0 || end.getSecond() != 0 || start.getNano() != 0 || end.getNano() != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "活动时间只精确到分钟");
        }
        if (!end.isAfter(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "结束时间必须晚于开始时间");
        }

        Long previousPoi = before == null ? null : before.poiId();
        if (request.poiId() != null && !Objects.equals(request.poiId(), previousPoi)
                && pois.findActive(request.poiId()) == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "所选景点不存在或已停用");
        }

        Long excludedItemId = before == null ? null : before.itemId();
        List<ItineraryItem> conflicts = items.findConflicts(trip.tripId(), request.activityDate(), start, end,
                excludedItemId);
        if (!conflicts.isEmpty()) {
            String details = conflicts.stream()
                    .map(item -> item.name() + "（" + MINUTE.format(item.startTime()) + "–"
                            + MINUTE.format(item.endTime()) + "）")
                    .collect(Collectors.joining("、"));
            throw new ResponseStatusException(HttpStatus.CONFLICT, "活动时间与以下安排冲突：" + details);
        }
    }

    private void verifyDate(Trip trip, LocalDate selected) {
        if (selected.isBefore(trip.startDate()) || selected.isAfter(trip.endDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "活动日期须在旅行项目日期范围内");
        }
    }

    private ItineraryItem requireItem(long tripId, long itemId) {
        ItineraryItem item = items.find(tripId, itemId);
        if (item == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "活动不存在");
        }
        return item;
    }

    private void verifyVersion(ItineraryItem item, int version) {
        if (item.version() != version) {
            throw staleActivity();
        }
    }

    private ResponseStatusException staleActivity() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "活动已被其他用户修改，请刷新后重试");
    }
}
