package com.tripplanning.service;

import com.tripplanning.entity.Poi;
import com.tripplanning.entity.User;
import com.tripplanning.mapper.FavoritePoiMapper;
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
    private final OperationLogService logs;

    public PoiService(PoiMapper pois, FavoritePoiMapper favorites, UserMapper users, OperationLogService logs) {
        this.pois = pois;
        this.favorites = favorites;
        this.users = users;
        this.logs = logs;
    }

    public List<Poi> search(String keyword, String city, String category) {
        return pois.search(keyword.strip(), city.strip(), category.strip());
    }

    public Poi get(long poiId) {
        Poi poi = pois.findActive(poiId);
        if (poi == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "景点不存在或已停用");
        }
        return poi;
    }

    public List<Poi> listFavorites(long userId) {
        return pois.listFavorites(userId);
    }

    @Transactional
    public void addFavorite(long userId, long poiId) {
        lockUser(userId);
        if (favorites.exists(userId, poiId)) {
            return;
        }
        get(poiId);
        favorites.insert(userId, poiId);
        logs.record(userId, null, "CREATE", "FAVORITE_POI", poiId, null, Map.of("poiId", poiId));
    }

    @Transactional
    public void removeFavorite(long userId, long poiId) {
        lockUser(userId);
        if (favorites.delete(userId, poiId) == 1) {
            logs.record(userId, null, "DELETE", "FAVORITE_POI", poiId, Map.of("poiId", poiId), null);
        }
    }

    private void lockUser(long userId) {
        User user = users.findByIdForUpdate(userId);
        if (user == null || !user.isActive()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录");
        }
    }
}
