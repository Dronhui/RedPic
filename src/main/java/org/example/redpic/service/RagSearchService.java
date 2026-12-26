package org.example.redpic.service;

import org.example.redpic.dto.RagSearchResult;

import java.util.List;

public interface RagSearchService {
 RagSearchResult searchDocuments(String query, List<String> intentList, boolean fallback);
}