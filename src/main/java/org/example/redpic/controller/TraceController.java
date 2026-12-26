package org.example.redpic.controller;

import org.example.redpic.common.Result;
import org.example.redpic.dto.TraceInfo;
import org.example.redpic.service.TraceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class TraceController {

    private final TraceService traceService;

    public TraceController(TraceService traceService) {
        this.traceService = traceService;
    }

    @GetMapping("/trace")
    public Result<List<TraceInfo>> trace(@RequestParam("query") String query) {
        return Result.success(traceService.trace(query));
    }
}