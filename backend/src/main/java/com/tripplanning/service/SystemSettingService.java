
package com.tripplanning.service;

import com.tripplanning.mapper.SystemSettingMapper;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SystemSettingService {

    private static final String KEY =
            "USER_TRIP_CREATION_ENABLED";

    private final SystemSettingMapper mapper;
    private final OperationLogService logs;

    public SystemSettingService(
            SystemSettingMapper mapper,
            OperationLogService logs
    ) {
        this.mapper = mapper;
        this.logs = logs;
    }

    // 查询普通用户是否可以创建旅行
    public boolean isTripCreationEnabled() {
        String value = mapper.findValue(KEY);

        // 默认允许创建，避免影响原有系统
        return value == null || Boolean.parseBoolean(value);
    }

    // 修改普通用户创建旅行权限
    @Transactional
    public boolean updateTripCreation(
            long adminId,
            boolean enabled
    ) {
        boolean before = isTripCreationEnabled();

        mapper.save(
                KEY,
                String.valueOf(enabled),
                adminId
        );

        if (before != enabled) {
            logs.record(
                    adminId,
                    null,
                    "UPDATE",
                    "SYSTEM_SETTING",
                    1,
                    Map.of("enabled", before),
                    Map.of("enabled", enabled)
            );
        }

        return enabled;
    }
}
