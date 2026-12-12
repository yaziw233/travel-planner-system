package com.tripplanning.mapper;

import com.tripplanning.dto.TripRequest;
import com.tripplanning.entity.Trip;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface TripMapper {

    String COLUMNS = """
            trip_id, creator_id, name, destination, start_date, end_date,
            planned_people, description, budget, status, created_at, updated_at
            """;

    @Select("SELECT " + COLUMNS + " FROM trips WHERE trip_id = #{tripId}")
    Trip findById(@Param("tripId") long tripId);

    @Select("SELECT " + COLUMNS + " FROM trips WHERE trip_id = #{tripId} FOR UPDATE")
    Trip findByIdForUpdate(@Param("tripId") long tripId);

    @Select("SELECT " + COLUMNS + """
            FROM trips t
            WHERE t.status = #{status}
              AND (#{keyword} = '' OR LOCATE(#{keyword}, t.name) > 0 OR LOCATE(#{keyword}, t.destination) > 0)
              AND EXISTS (
                  SELECT 1 FROM trip_members m
                  WHERE m.trip_id = t.trip_id AND m.user_id = #{userId} AND m.status = 'ACTIVE'
              )
            ORDER BY t.updated_at DESC, t.trip_id DESC
            """)
    List<Trip> listVisible(@Param("userId") long userId, @Param("status") String status,
                           @Param("keyword") String keyword);

    @Insert("""
            INSERT INTO trips (creator_id, name, destination, start_date, end_date, planned_people,
                               description, budget, status, created_at, updated_at)
            VALUES (#{creatorId}, #{trip.name}, #{trip.destination}, #{trip.startDate}, #{trip.endDate},
                    #{trip.plannedPeople}, #{trip.description,jdbcType=VARCHAR}, #{trip.budget,jdbcType=DECIMAL},
                    'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """)
    void insert(@Param("creatorId") long creatorId, @Param("trip") TripRequest trip);

    @Update("""
            UPDATE trips SET name = #{trip.name}, destination = #{trip.destination},
                             start_date = #{trip.startDate}, end_date = #{trip.endDate},
                             planned_people = #{trip.plannedPeople}, description = #{trip.description,jdbcType=VARCHAR},
                             budget = #{trip.budget,jdbcType=DECIMAL}, updated_at = CURRENT_TIMESTAMP
            WHERE trip_id = #{tripId}
            """)
    void update(@Param("tripId") long tripId, @Param("trip") TripRequest trip);

    @Update("UPDATE trips SET status = #{status}, updated_at = CURRENT_TIMESTAMP WHERE trip_id = #{tripId}")
    void updateStatus(@Param("tripId") long tripId, @Param("status") String status);
}
