package org.example.redpic.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import org.example.redpic.dto.EvidenceInfo;
import org.example.redpic.dto.TraceEvidenceResponse;
import org.example.redpic.repository.TraceEvidenceRepository;
import org.example.redpic.service.TraceService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TraceServiceImpl implements TraceService {

    private final TraceEvidenceRepository traceEvidenceRepository;

    public TraceServiceImpl(TraceEvidenceRepository traceEvidenceRepository) {
        this.traceEvidenceRepository = traceEvidenceRepository;
    }

    @Override
    public TraceEvidenceResponse trace(String answerId) {
        if (answerId == null || answerId.isBlank()) {
            return new TraceEvidenceResponse(answerId, List.of());
        }
        // 只读取本轮已绑定的证据，不触发任何向量检索
        List<EvidenceInfo> evidences = traceEvidenceRepository.findByAnswerId(currentUserId(), answerId);
        return new TraceEvidenceResponse(answerId, evidences == null ? List.of() : evidences);
    }

    private String currentUserId() {
        try {
            return StpUtil.getLoginIdAsString();
        } catch (Exception e) {
            return "anonymous";
        }
    }
}