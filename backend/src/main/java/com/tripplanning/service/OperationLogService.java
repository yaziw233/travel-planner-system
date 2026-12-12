package com.tripplanning.service;

import org.springframework.stereotype.Service;

@Service
public class OperationLogService {

    public void record(long operatorId, Long tripId, String action, String target, long targetId,
                       Object before, Object after) {
        // 暂不记录操作日志，不访问数据库。
    }
}