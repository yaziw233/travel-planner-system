package com.tripplanning.mapper;

import com.tripplanning.dto.ItineraryRequest;
import com.tripplanning.entity.ItineraryItem;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ItineraryMapper {

    String ITEMS = """
            SELECT i.item_id, i.trip_id, i.activity_date, i.start_time, i.end_time,
                   i.name, i.activity_type, i.poi_id,
                   COALESCE(NULLIF(i.location_name, ''), p.name) AS location_name,
                   COALESCE(NULLIF(i.location_address, ''), p.address) AS location_address,
                   i.notes, i.version, p.latitude, p.longitude
            FROM itinerary_items i
            LEFT JOIN pois p ON p.poi_id = i.poi_id
            """;

    @Select(ITEMS + """
            WHERE i.trip_id = #{tripId} AND i.activity_date = #{date}
            ORDER BY i.start_time, i.item_id
            """)
    List<ItineraryItem> listDay(@Param("tripId") long tripId, @Param("date") LocalDate date);

    @Select(ITEMS + "WHERE i.trip_id = #{tripId} AND i.item_id = #{itemId}")
    ItineraryItem find(@Param("tripId") long tripId, @Param("itemId") long itemId);

    @Select(ITEMS + """
            WHERE i.trip_id = #{tripId} AND i.activity_date = #{date}
              AND i.start_time < #{endTime} AND i.end_time > #{startTime}
              AND (#{excludeId,jdbcType=BIGINT} IS NULL OR i.item_id <> #{excludeId,jdbcType=BIGINT})
            ORDER BY i.start_time, i.item_id
            """)
    List<ItineraryItem> findConflicts(@Param("tripId") long tripId, @Param("date") LocalDate date,
                                     @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime,
                                     @Param("excludeId") Long excludeId);

    @Select("SELECT COUNT(*) FROM itinerary_items WHERE trip_id = #{tripId}")
    int count(@Param("tripId") long tripId);

    @Select("""
            SELECT EXISTS(
                SELECT 1 FROM itinerary_items
                WHERE trip_id = #{tripId} AND (activity_date < #{startDate} OR activity_date > #{endDate})
            )
            """)
    boolean existsOutsideDates(@Param("tripId") long tripId, @Param("startDate") LocalDate startDate,
                               @Param("endDate") LocalDate endDate);

    @Insert("""
            INSERT INTO itinerary_items
                (trip_id, activity_date, start_time, end_time, name, activity_type, poi_id, location_name,
                 location_address, notes, version, created_at, updated_at)
            VALUES
                (#{tripId}, #{item.activityDate}, #{item.startTime}, #{item.endTime}, #{item.name},
                 #{item.activityType,jdbcType=VARCHAR}, #{item.poiId,jdbcType=BIGINT},
                 #{item.locationName,jdbcType=VARCHAR}, #{item.locationAddress,jdbcType=VARCHAR},
                 #{item.notes,jdbcType=VARCHAR}, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """)
    void insert(@Param("tripId") long tripId, @Param("item") ItineraryRequest item);

    @Update("""
            UPDATE itinerary_items
            SET activity_date = #{item.activityDate}, start_time = #{item.startTime}, end_time = #{item.endTime},
                name = #{item.name}, activity_type = #{item.activityType,jdbcType=VARCHAR},
                poi_id = #{item.poiId,jdbcType=BIGINT}, location_name = #{item.locationName,jdbcType=VARCHAR},
                location_address = #{item.locationAddress,jdbcType=VARCHAR}, notes = #{item.notes,jdbcType=VARCHAR},
                version = version + 1, updated_at = CURRENT_TIMESTAMP
            WHERE trip_id = #{tripId} AND item_id = #{itemId} AND version = #{item.version}
            """)
    int update(@Param("tripId") long tripId, @Param("itemId") long itemId, @Param("item") ItineraryRequest item);

    @Delete("""
            DELETE FROM itinerary_items
            WHERE trip_id = #{tripId} AND item_id = #{itemId} AND version = #{version}
            """)
    int delete(@Param("tripId") long tripId, @Param("itemId") long itemId, @Param("version") int version);
}
