
package com.tripplanning.mapper;

import com.tripplanning.dto.PoiRequest;
import com.tripplanning.entity.Poi;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface PoiMapper {

    String COLUMNS = """
            p.poi_id, p.name, p.city, p.category, p.address,
            p.latitude, p.longitude, p.intro,
            p.suggested_duration, p.status
            """;

    // 普通用户查询有效景点
    @Select("SELECT " + COLUMNS + """
            FROM pois p
            WHERE p.status = 'ACTIVE'
              AND (#{keyword} = '' OR LOCATE(#{keyword}, p.name) > 0)
              AND (#{city} = '' OR p.city = #{city})
              AND (#{category} = '' OR p.category = #{category})
            ORDER BY p.name, p.poi_id
            """)
    List<Poi> search(
            @Param("keyword") String keyword,
            @Param("city") String city,
            @Param("category") String category
    );

    // 根据 ID 查询有效景点
    @Select("SELECT " + COLUMNS + """
            FROM pois p
            WHERE p.poi_id = #{poiId}
              AND p.status = 'ACTIVE'
            """)
    Poi findActive(@Param("poiId") long poiId);

    // 查询收藏景点
    @Select("SELECT " + COLUMNS + """
            FROM favorite_pois f
            JOIN pois p ON p.poi_id = f.poi_id
            WHERE f.user_id = #{userId}
            ORDER BY f.created_at DESC, p.poi_id DESC
            """)
    List<Poi> listFavorites(@Param("userId") long userId);

    // 管理员查询景点，包括已停用景点
    @Select("SELECT " + COLUMNS + """
            FROM pois p
            WHERE (#{keyword} = '' OR LOCATE(#{keyword}, p.name) > 0)
              AND (#{city} = '' OR p.city = #{city})
              AND (#{category} = '' OR p.category = #{category})
              AND (#{status} = '' OR p.status = #{status})
            ORDER BY p.poi_id DESC
            """)
    List<Poi> adminSearch(
            @Param("keyword") String keyword,
            @Param("city") String city,
            @Param("category") String category,
            @Param("status") String status
    );

    // 根据 ID 查询景点，不限制状态
    @Select("SELECT " + COLUMNS + """
            FROM pois p
            WHERE p.poi_id = #{poiId}
            """)
    Poi findById(@Param("poiId") long poiId);

    // 新增景点
    @Insert("""
            INSERT INTO pois (
                name,
                city,
                category,
                address,
                latitude,
                longitude,
                intro,
                suggested_duration,
                status
            )
            VALUES (
                #{request.name},
                #{request.city},
                #{request.category},
                #{request.address},
                #{request.latitude},
                #{request.longitude},
                #{request.intro},
                #{request.suggestedDuration},
                'ACTIVE'
            )
            """)
    int insert(@Param("request") PoiRequest request);

    // 修改景点
    @Update("""
            UPDATE pois
            SET
                name = #{request.name},
                city = #{request.city},
                category = #{request.category},
                address = #{request.address},
                latitude = #{request.latitude},
                longitude = #{request.longitude},
                intro = #{request.intro},
                suggested_duration = #{request.suggestedDuration}
            WHERE poi_id = #{poiId}
            """)
    int update(
            @Param("poiId") long poiId,
            @Param("request") PoiRequest request
    );

    // 停用或恢复景点
    @Update("""
            UPDATE pois
            SET status = #{status}
            WHERE poi_id = #{poiId}
            """)
    int updateStatus(
            @Param("poiId") long poiId,
            @Param("status") String status
    );
}
