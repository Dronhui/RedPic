package org.example.redpic.service.impl;

import org.example.redpic.dto.TraceInfo;
import org.example.redpic.service.TraceService;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TraceServiceImpl implements TraceService {

    private final VectorStore heroesVectorStore;
    private final VectorStore sitesVectorStore;
    private final VectorStore storiesVectorStore;

    private static final double SIMILARITY_THRESHOLD = 0.40;
    private static final double FALLBACK_THRESHOLD = 0.30;
    private static final int TOP_K = 4;
    private static final int MAX_RESULT = 5;
    private static final int MIN_RESULT = 3;
    private static final int PREVIEW_LEN = 60;

    public TraceServiceImpl(@Qualifier("heroesVectorStore") VectorStore heroesVectorStore,
                            @Qualifier("sitesVectorStore") VectorStore sitesVectorStore,
                            @Qualifier("storiesVectorStore") VectorStore storiesVectorStore) {
        this.heroesVectorStore = heroesVectorStore;
        this.sitesVectorStore = sitesVectorStore;
        this.storiesVectorStore = storiesVectorStore;
    }

    @Override
    public List<TraceInfo> trace(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        List<TraceInfo> all = new ArrayList<>(doSearch(query, SIMILARITY_THRESHOLD));
        // 主阈值结果不足时，用较低阈值补充召回，避免“RAG 能命中、溯源却只有弱结果”
        if (all.size() < MIN_RESULT) {
            Set<String> seen = new HashSet<>();
            for (TraceInfo t : all) {
                seen.add(t.category() + "|" + t.snippet());
            }
            for (TraceInfo extra : doSearch(query, FALLBACK_THRESHOLD)) {
                if (seen.add(extra.category() + "|" + extra.snippet())) {
                    all.add(extra);
                }
            }
        }
        return all.stream()
                .sorted(Comparator.comparing(TraceInfo::score, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(MAX_RESULT)
                .collect(Collectors.toList());
    }

    private List<TraceInfo> doSearch(String query, double threshold) {
        List<TraceInfo> all = new ArrayList<>();
        all.addAll(search(heroesVectorStore, query, "heroes", "gannan_generals.txt", "将帅档案", threshold));
        all.addAll(search(sitesVectorStore, query, "sites", "gannan_sites.txt", "旧址图鉴", threshold));
        all.addAll(search(storiesVectorStore, query, "stories", "gannan_stories.txt", "历史纪要", threshold));
        return all;
    }

    private List<TraceInfo> search(VectorStore vectorStore, String query,
                                   String category, String fileName, String bookTitle, double threshold) {
        try {
            List<Document> docs = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query(query)
                            .topK(TOP_K)
                            .similarityThreshold(threshold)
                            .build());
            List<TraceInfo> list = new ArrayList<>();
            for (Document d : docs) {
                String text = d.getText();
                if (text == null || text.isBlank()) {
                    continue;
                }
                String preview = text.length() > PREVIEW_LEN ? text.substring(0, PREVIEW_LEN) : text;
                list.add(new TraceInfo(category, fileName, bookTitle, text, preview, d.getScore()));
            }
            return list;
        } catch (Exception e) {
            System.err.println("[Trace] 检索分类[" + category + "]失败: " + e.getMessage());
            return List.of();
        }
    }
}