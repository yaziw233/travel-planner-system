package com.tripplanning.mapper;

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
}
