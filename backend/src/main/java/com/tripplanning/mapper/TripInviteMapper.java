package com.tripplanning.mapper;

import com.tripplanning.entity.TripInvite;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TripInviteMapper {

    @Insert("""
            INSERT INTO trip_invites (trip_id, creator_id, token, expires_at, status, created_at)
            VALUES (#{tripId}, #{creatorId}, #{token}, #{expiresAt}, 'ACTIVE', CURRENT_TIMESTAMP)
            """)
    int insert(@Param("tripId") long tripId, @Param("creatorId") long creatorId,
               @Param("token") String token, @Param("expiresAt") LocalDateTime expiresAt);

    @Select("""
            SELECT invite_id, trip_id, creator_id, token, expires_at, revoked_at, status, created_at
            FROM trip_invites WHERE token = #{token}
            """)
    TripInvite findByToken(@Param("token") String token);

    @Select("""
            SELECT invite_id, trip_id, creator_id, token, expires_at, revoked_at, status, created_at
            FROM trip_invites WHERE token = #{token} FOR UPDATE
            """)
    TripInvite findByTokenForUpdate(@Param("token") String token);
}
