
package com.tripplanning.service;

import com.tripplanning.dto.PoiRequest;
import com.tripplanning.entity.Poi;
import com.tripplanning.entity.User;
import com.tripplanning.mapper.FavoritePoiMapper;
import com.tripplanning.mapper.GeneratedIdMapper;
import com.tripplanning.mapper.PoiMapper;
import com.tripplanning.mapper.UserMapper;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PoiService {

    private final PoiMapper pois;
    private final FavoritePoiMapper favorites;
    private final UserMapper users;
    private final GeneratedIdMapper ids;
    private final OperationLogService logs;

    public PoiService(
            PoiMapper pois,
            FavoritePoiMapper favorites,
            UserMapper users,
            GeneratedIdMapper ids,
            OperationLogService logs
    ) {
        this.pois = pois;
        this.favorites = favorites;
        this.users = users;
        this.ids = ids;
        this.logs = logs;
    }

    // 普通景点查询
    public List<Poi> search(
            String keyword,
            String city,
            String category
    ) {
        return pois.search(
                normalize(keyword),
                normalize(city),
                normalize(category)
        );
    }

    // 查询单个有效景点
    public Poi get(long poiId) {
        Poi poi = pois.findActive(poiId);

        if (poi == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "景点不存在或已停用"
            );
        }

        return poi;
    }

    // 查询收藏
    public List<Poi> listFavorites(long userId) {
        return pois.listFavorites(userId);
    }

    // 添加收藏
    @Transactional
    public void addFavorite(long userId, long poiId) {
        lockUser(userId);

        if (favorites.exists(userId, poiId)) {
            return;
        }

        get(poiId);
        favorites.insert(userId, poiId);

        logs.record(
                userId,
                null,
                "CREATE",
                "FAVORITE_POI",
                poiId,
                null,
                Map.of("poiId", poiId)
        );
    }

    // 删除收藏
    @Transactional
    public void removeFavorite(long userId, long poiId) {
        lockUser(userId);

        if (favorites.delete(userId, poiId) == 1) {
            logs.record(
                    userId,
                    null,
                    "DELETE",
                    "FAVORITE_POI",
                    poiId,
                    Map.of("poiId", poiId),
                    null
            );
        }
    }

    // 管理员查询全部景点
    public List<Poi> adminSearch(
            String keyword,
            String city,
            String category,
            String status
    ) {
        String normalizedStatus = normalize(status);

        if (!normalizedStatus.isEmpty()
                && !normalizedStatus.equals("ACTIVE")
                && !normalizedStatus.equals("INACTIVE")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "景点状态不正确"
            );
        }

        return pois.adminSearch(
                normalize(keyword),
                normalize(city),
                normalize(category),
                normalizedStatus
        );
    }

    // 管理员新增景点
    @Transactional
    public Poi adminCreate(long adminId, PoiRequest request) {
        verifyCoordinates(request);

        pois.insert(request);

        long poiId = ids.lastInsertId();

        Poi created = requirePoi(poiId);

        logs.record(
                adminId,
                null,
                "CREATE",
                "POI",
                poiId,
                null,
                created
        );

        return created;
    }

    // 管理员编辑景点
    @Transactional
    public Poi adminUpdate(
            long adminId,
            long poiId,
            PoiRequest request
    ) {
        verifyCoordinates(request);

        Poi before = requirePoi(poiId);

        pois.update(poiId, request);

        Poi after = requirePoi(poiId);

        logs.record(
                adminId,
                null,
                "UPDATE",
                "POI",
                poiId,
                before,
                after
        );

        return after;
    }

    // 管理员停用或恢复景点
    @Transactional
    public Poi adminChangeStatus(
            long adminId,
            long poiId,
            String status
    ) {
        if (!"ACTIVE".equals(status)
                && !"INACTIVE".equals(status)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "景点状态不正确"
            );
        }

        Poi before = requirePoi(poiId);

        if (before.status().equals(status)) {
            return before;
        }

        pois.updateStatus(poiId, status);

        Poi after = requirePoi(poiId);

        logs.record(
                adminId,
                null,
                "INACTIVE".equals(status) ? "DISABLE" : "ENABLE",
                "POI",
                poiId,
                before,
                after
        );

        return after;
    }

    private Poi requirePoi(long poiId) {
        Poi poi = pois.findById(poiId);

        if (poi == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "景点不存在"
            );
        }

        return poi;
    }

    private void verifyCoordinates(PoiRequest request) {
        if ((request.latitude() == null)
                != (request.longitude() == null)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "经纬度必须同时填写或同时留空"
            );
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.strip();
    }

    private void lockUser(long userId) {
        User user = users.findByIdForUpdate(userId);

        if (user == null || !user.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "请先登录"
            );
        }
    }
}
