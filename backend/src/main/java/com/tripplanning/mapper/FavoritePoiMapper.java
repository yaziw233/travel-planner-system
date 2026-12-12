package com.tripplanning.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FavoritePoiMapper {

    @Select("""
            SELECT EXISTS(SELECT 1 FROM favorite_pois WHERE user_id = #{userId} AND poi_id = #{poiId})
            """)
    boolean exists(@Param("userId") long userId, @Param("poiId") long poiId);

    @Insert("""
            INSERT INTO favorite_pois (user_id, poi_id, created_at)
            VALUES (#{userId}, #{poiId}, CURRENT_TIMESTAMP)
            """)
    void insert(@Param("userId") long userId, @Param("poiId") long poiId);

    @Delete("DELETE FROM favorite_pois WHERE user_id = #{userId} AND poi_id = #{poiId}")
    int delete(@Param("userId") long userId, @Param("poiId") long poiId);
}
