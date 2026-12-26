package org.example.redpic.service;

import org.example.redpic.dto.TraceInfo;

import java.util.List;

public interface TraceService {
    List<TraceInfo> trace(String query);
}