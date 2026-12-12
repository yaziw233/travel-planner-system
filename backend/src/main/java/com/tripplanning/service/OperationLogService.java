package com.tripplanning.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tripplanning.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;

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

    private String encode(Object data) {
        try {
            return data == null ? null : json.writeValueAsString(data);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Cannot serialize operation log", ex);
        }
    }
}
