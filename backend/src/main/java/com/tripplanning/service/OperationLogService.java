package com.tripplanning.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tripplanning.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;
import com.tripplanning.dto.OperationLogPage;
import com.tripplanning.dto.OperationLogView;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OperationLogService {

    private final OperationLogMapper mapper;
    private final ObjectMapper json;

    public OperationLogService(OperationLogMapper mapper, ObjectMapper json) {
        this.mapper = mapper;
        this.json = json;
    }

    public void record(long operatorId, Long tripId, String action, String target, long targetId,
                       Object before, Object after) {
        mapper.insert(operatorId, tripId, action, target, targetId, encode(before), encode(after));
    }
        /**
     * 管理员分页查询操作日志。
     */
    public OperationLogPage search(
            int page,
            int pageSize,
            String keyword,
            String actionType,
            String targetType,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        if (page < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "页码必须大于 0"
            );
        }

        if (pageSize < 1 || pageSize > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "每页数量必须在 1 到 100 之间"
            );
        }

        if (startTime != null && endTime != null
                && startTime.isAfter(endTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "开始时间不能晚于结束时间"
            );
        }

        keyword = normalize(keyword);
        actionType = normalize(actionType);
        targetType = normalize(targetType);

        long total = mapper.countLogs(
                keyword, actionType, targetType, startTime, endTime
        );

        long offset = (long) (page - 1) * pageSize;

        List<OperationLogView> records = mapper.findLogs(
                keyword,
                actionType,
                targetType,
                startTime,
                endTime,
                pageSize,
                offset
        );

        return new OperationLogPage(records, total, page, pageSize);
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }

    private String encode(Object data) {
        try {
            return data == null ? null : json.writeValueAsString(data);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Cannot serialize operation log", ex);
        }
    }
}
