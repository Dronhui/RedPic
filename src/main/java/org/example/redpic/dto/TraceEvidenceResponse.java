package org.example.redpic.dto;

import java.util.List;

/**
 * 溯源接口返回结构：按 answerId 读取本轮已绑定的 RAG 证据。
 */
public record TraceEvidenceResponse(
        String answerId,
        List<EvidenceInfo> evidenceList
) {
}