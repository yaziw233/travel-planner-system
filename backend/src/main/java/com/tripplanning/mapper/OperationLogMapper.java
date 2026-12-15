package com.tripplanning.mapper;
import com.tripplanning.dto.OperationLogView;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OperationLogMapper {

    @Insert("""
            INSERT INTO operation_logs (
                operator_id, trip_id, action_type, target_type, target_id, before_data, after_data, created_at
            )
            VALUES (
                #{operatorId}, #{tripId,jdbcType=BIGINT}, #{actionType}, #{targetType}, #{targetId},
                #{beforeData,jdbcType=VARCHAR}, #{afterData,jdbcType=VARCHAR}, CURRENT_TIMESTAMP
            )
            """)
    void insert(
            @Param("operatorId") long operatorId,
            @Param("tripId") Long tripId,
            @Param("actionType") String actionType,
            @Param("targetType") String targetType,
            @Param("targetId") long targetId,
            @Param("beforeData") String beforeData,
            @Param("afterData") String afterData
    );
        /**
     * 查询操作日志总数。
     */
    @Select("""
            <script>
            SELECT COUNT(*)
            FROM operation_logs l
            JOIN users u ON u.user_id = l.operator_id
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (
                        u.username LIKE CONCAT('%', #{keyword}, '%')
                        OR CAST(l.target_id AS CHAR)
                           LIKE CONCAT('%', #{keyword}, '%')
                    )
                </if>

                <if test="actionType != null and actionType != ''">
                    AND l.action_type = #{actionType}
                </if>

                <if test="targetType != null and targetType != ''">
                    AND l.target_type = #{targetType}
                </if>

                <if test="startTime != null">
                    AND l.created_at &gt;= #{startTime}
                </if>

                <if test="endTime != null">
                    AND l.created_at &lt;= #{endTime}
                </if>
            </where>
            </script>
            """)
    long countLogs(
            @Param("keyword") String keyword,
            @Param("actionType") String actionType,
            @Param("targetType") String targetType,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 分页查询操作日志。
     */
    @Select("""
            <script>
            SELECT
                l.log_id,
                l.operator_id,
                u.username AS operator_username,
                l.trip_id,
                l.action_type,
                l.target_type,
                l.target_id,
                CAST(l.before_data AS CHAR) AS before_data,
                CAST(l.after_data AS CHAR) AS after_data,
                l.created_at
            FROM operation_logs l
            JOIN users u ON u.user_id = l.operator_id
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (
                        u.username LIKE CONCAT('%', #{keyword}, '%')
                        OR CAST(l.target_id AS CHAR)
                           LIKE CONCAT('%', #{keyword}, '%')
                    )
                </if>

                <if test="actionType != null and actionType != ''">
                    AND l.action_type = #{actionType}
                </if>

                <if test="targetType != null and targetType != ''">
                    AND l.target_type = #{targetType}
                </if>

                <if test="startTime != null">
                    AND l.created_at &gt;= #{startTime}
                </if>

                <if test="endTime != null">
                    AND l.created_at &lt;= #{endTime}
                </if>
            </where>
            ORDER BY l.created_at DESC, l.log_id DESC
            LIMIT #{limit} OFFSET #{offset}
            </script>
            """)
    List<OperationLogView> findLogs(
            @Param("keyword") String keyword,
            @Param("actionType") String actionType,
            @Param("targetType") String targetType,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("limit") int limit,
            @Param("offset") long offset
    );
}
