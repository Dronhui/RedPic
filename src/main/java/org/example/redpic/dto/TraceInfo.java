package org.example.redpic.dto;

public record TraceInfo(
        String category,
        String fileName,
        String bookTitle,
        String snippet,
        String preview,
        Double score
) {
}