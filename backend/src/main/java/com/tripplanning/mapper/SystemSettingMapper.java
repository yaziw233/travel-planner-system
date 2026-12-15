
package com.tripplanning.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SystemSettingMapper {

    @Select("""
            SELECT setting_value
            FROM system_settings
            WHERE setting_key = #{key}
            """)
    String findValue(
            @Param("key") String key
    );

    @Insert("""
            INSERT INTO system_settings (
                setting_key,
                setting_value,
                updated_by
            )
            VALUES (
                #{key},
                #{value},
                #{adminId}
            )
            ON DUPLICATE KEY UPDATE
                setting_value = #{value},
                updated_by = #{adminId},
                updated_at = CURRENT_TIMESTAMP
            """)
    int save(
            @Param("key") String key,
            @Param("value") String value,
            @Param("adminId") long adminId
    );
}
