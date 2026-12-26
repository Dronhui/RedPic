package org.example.redpic.dto;

import java.util.List;

/**
 * RAG 检索结果：既包含喂给大模型的文档文本，也包含对应的证据元数据。
 */
public record RagSearchResult(
        String docsText,                  // 去重后喂给大模型的文档文本
        List<EvidenceInfo> evidences      // 与 docsText 一致的证据元数据列表
) {
}