package com.tripplanning.mapper;

import com.tripplanning.dto.TripMemberView;
import com.tripplanning.entity.TripMembership;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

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

    @Select("""
            SELECT m.member_id, m.user_id, u.username, u.nickname, m.role,
                   m.can_edit_itinerary, m.joined_at
            FROM trip_members m
            JOIN users u ON u.user_id = m.user_id
            WHERE m.trip_id = #{tripId} AND m.status = 'ACTIVE'
            ORDER BY CASE WHEN m.role = 'OWNER' THEN 0 ELSE 1 END, m.joined_at, m.member_id
            """)
    List<TripMemberView> listActiveMembers(@Param("tripId") long tripId);

    @Select("""
            SELECT member_id FROM trip_members
            WHERE trip_id = #{tripId} AND user_id = #{userId} AND status = 'ACTIVE'
            FOR UPDATE
            """)
    Long findActiveMemberIdForUpdate(@Param("tripId") long tripId, @Param("userId") long userId);

    @Insert("""
            INSERT INTO trip_members (
                trip_id, user_id, role, can_edit_itinerary, status, joined_at, created_at, updated_at
            ) VALUES (#{tripId}, #{userId}, 'MEMBER', FALSE, 'ACTIVE',
                      CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """)
    int insertMember(@Param("tripId") long tripId, @Param("userId") long userId);

    @Update("""
            UPDATE trip_members
            SET status = 'ACTIVE', role = 'MEMBER', can_edit_itinerary = FALSE,
                joined_at = CURRENT_TIMESTAMP, updated_at = CURRENT_TIMESTAMP
            WHERE trip_id = #{tripId} AND user_id = #{userId} AND status = 'REMOVED'
            """)
    int reactivateMember(@Param("tripId") long tripId, @Param("userId") long userId);

    @Update("""
            UPDATE trip_members SET can_edit_itinerary = #{canEdit}, updated_at = CURRENT_TIMESTAMP
            WHERE trip_id = #{tripId} AND user_id = #{targetUserId}
              AND role = 'MEMBER' AND status = 'ACTIVE'
            """)
    int updateItineraryPermission(@Param("tripId") long tripId,
                                  @Param("targetUserId") long targetUserId,
                                  @Param("canEdit") boolean canEdit);

    @Update("""
            UPDATE trip_members SET status = 'REMOVED', can_edit_itinerary = FALSE,
                                    updated_at = CURRENT_TIMESTAMP
            WHERE trip_id = #{tripId} AND user_id = #{targetUserId}
              AND role = 'MEMBER' AND status = 'ACTIVE'
            """)
    int removeMember(@Param("tripId") long tripId, @Param("targetUserId") long targetUserId);
}
