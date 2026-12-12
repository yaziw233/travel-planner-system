package com.tripplanning.mapper;

import com.tripplanning.entity.Poi;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PoiMapper {

    String COLUMNS = """
            p.poi_id, p.name, p.city, p.category, p.address, p.latitude, p.longitude,
            p.intro, p.suggested_duration, p.status
            """;

    @Select("SELECT " + COLUMNS + """
            FROM pois p
            WHERE p.status = 'ACTIVE'
              AND (#{keyword} = '' OR LOCATE(#{keyword}, p.name) > 0)
              AND (#{city} = '' OR p.city = #{city})
              AND (#{category} = '' OR p.category = #{category})
            ORDER BY p.name, p.poi_id
            """)
    List<Poi> search(@Param("keyword") String keyword, @Param("city") String city,
                     @Param("category") String category);

    @Select("SELECT " + COLUMNS + """
            FROM pois p
            WHERE p.poi_id = #{poiId} AND p.status = 'ACTIVE'
            """)
    Poi findActive(@Param("poiId") long poiId);

    @Select("SELECT " + COLUMNS + """
            FROM favorite_pois f JOIN pois p ON p.poi_id = f.poi_id
            WHERE f.user_id = #{userId}
            ORDER BY f.created_at DESC, p.poi_id DESC
            """)
    List<Poi> listFavorites(@Param("userId") long userId);
}
