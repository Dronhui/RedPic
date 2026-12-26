package org.example.redpic.service;

import org.example.redpic.dto.TraceEvidenceResponse;

public interface TraceService {
    /**
     * 按 answerId 读取本轮 RAG 证据（只读已绑定证据，禁止重新向量检索）。
     */
    TraceEvidenceResponse trace(String answerId);
}