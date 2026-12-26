package org.example.redpic.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.redpic.dto.EvidenceInfo;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 本轮 RAG 证据绑定存储（Redis）。
 * Key 同时包含 userId 与 answerId，避免不同用户/会话之间串用证据。
 */
@Repository
public class TraceEvidenceRepository {
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String KEY_PREFIX = "redpic:trace:evidence:";
    private static final long TTL_DAYS = 1;

    public TraceEvidenceRepository(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String key(String userId, String answerId) {
        return KEY_PREFIX + userId + ":" + answerId;
    }

    public void save(String userId, String answerId, List<EvidenceInfo> evidences) {
        if (evidences == null || evidences.isEmpty()) {
            return;
        }
        try {
            String json = objectMapper.writeValueAsString(evidences);
            redisTemplate.opsForValue().set(key(userId, answerId), json, TTL_DAYS, TimeUnit.DAYS);
        } catch (JsonProcessingException e) {
            System.err.println("[TraceEvidence] 证据序列化失败：" + e.getMessage());
        }
    }

    public List<EvidenceInfo> findByAnswerId(String userId, String answerId) {
        if (userId == null || answerId == null || answerId.isBlank()) {
            return List.of();
        }
        String json = redisTemplate.opsForValue().get(key(userId, answerId));
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<EvidenceInfo>>() {});
        } catch (Exception e) {
            System.err.println("[TraceEvidence] 证据反序列化失败：" + e.getMessage());
            return List.of();
        }
    }
}