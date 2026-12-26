package org.example.redpic.dto;

/**
 * RAG 证据元数据：与「本轮最终传给模型的检索结果」一一对应，
 * 溯源接口只读取这里已绑定的证据，禁止再触发向量检索。
 */
public record EvidenceInfo(
        String evidenceId,   // 证据唯一标识
        String category,     // 史料分类（heroes/sites/stories）
        String bookName,     // 书籍名称（将帅档案/旧址图鉴/历史纪要）
        String fileName,     // 文件名（用于前端书架定位）
        String chapter,      // 章节/条目信息（如「陈奇涵」「瑞金红井」）
        String page,         // 页码或原文位置（当前数据无页码，保留字段）
        String snippet,      // 原文片段（完整块文本）
        String preview,      // 原文片段预览（截断）
        Double score,        // 相似度分数
        String docId         // 对应文档块 ID（向量库）
) {
}