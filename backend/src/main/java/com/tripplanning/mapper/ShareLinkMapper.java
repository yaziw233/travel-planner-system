package com.tripplanning.mapper;

import com.tripplanning.dto.SharedItineraryItem;
import com.tripplanning.entity.ShareLink;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ShareLinkMapper {

    String COLUMNS = """
            link_id, trip_id, creator_id, token, expires_at, revoked_at, status, created_at
            """;

    @Insert("""
            INSERT INTO share_links
                (trip_id, creator_id, token, expires_at, status, created_at)
            VALUES
                (#{tripId}, #{creatorId}, #{token}, #{expiresAt}, 'ACTIVE', CURRENT_TIMESTAMP)
            """)
    void insert(@Param("tripId") long tripId,
                @Param("creatorId") long creatorId,
                @Param("token") String token,
                @Param("expiresAt") LocalDateTime expiresAt);

    @Select("SELECT " + COLUMNS + " FROM share_links WHERE token = #{token}")
    ShareLink findByToken(@Param("token") String token);

    @Select("SELECT " + COLUMNS + """
            FROM share_links
            WHERE link_id = #{linkId} AND trip_id = #{tripId}
            """)
    ShareLink findByIdAndTrip(@Param("linkId") long linkId, @Param("tripId") long tripId);

    @Update("""
            UPDATE share_links
            SET status = 'REVOKED', revoked_at = CURRENT_TIMESTAMP
            WHERE link_id = #{linkId} AND trip_id = #{tripId}
              AND status = 'ACTIVE' AND revoked_at IS NULL
            """)
    int revoke(@Param("linkId") long linkId, @Param("tripId") long tripId);

    @Update("""
            UPDATE share_links
            SET status = 'EXPIRED'
            WHERE link_id = #{linkId} AND status = 'ACTIVE'
              AND expires_at <= CURRENT_TIMESTAMP
            """)
    int markExpired(@Param("linkId") long linkId);

    @Select("""
            SELECT i.item_id, i.activity_date, i.start_time, i.end_time, i.name,
                   COALESCE(NULLIF(i.location_name, ''), p.name) AS location_name,
                   COALESCE(NULLIF(i.location_address, ''), p.address) AS location_address
            FROM itinerary_items i
            LEFT JOIN pois p ON p.poi_id = i.poi_id
            WHERE i.trip_id = #{tripId}
            ORDER BY i.activity_date, i.start_time, i.item_id
            """)
    List<SharedItineraryItem> listPublicItinerary(@Param("tripId") long tripId);
}
