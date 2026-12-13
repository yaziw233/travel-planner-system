package com.tripplanning.mapper;

import com.tripplanning.entity.TripMembership;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TripMemberMapper {

    @Insert("""
            INSERT INTO trip_members (
                trip_id, user_id, role, can_edit_itinerary, status, joined_at, created_at, updated_at
            )
            VALUES (#{tripId}, #{userId}, 'OWNER', TRUE, 'ACTIVE',
                    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """)
    void insertOwner(@Param("tripId") long tripId, @Param("userId") long userId);

    @Select("""
            SELECT role, can_edit_itinerary FROM trip_members
            WHERE trip_id = #{tripId} AND user_id = #{userId} AND status = 'ACTIVE'
            """)
    TripMembership findActive(@Param("tripId") long tripId, @Param("userId") long userId);

    @Select("""
            SELECT role, can_edit_itinerary FROM trip_members
            WHERE trip_id = #{tripId} AND user_id = #{userId} AND status = 'ACTIVE'
            FOR UPDATE
            """)
    TripMembership findActiveForUpdate(@Param("tripId") long tripId, @Param("userId") long userId);
}
