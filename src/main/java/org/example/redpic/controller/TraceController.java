package org.example.redpic.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import org.example.redpic.common.Result;
import org.example.redpic.dto.TraceEvidenceResponse;
import org.example.redpic.service.TraceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/knowledge")
@SaCheckLogin
public class TraceController {

    private final TraceService traceService;

    public TraceController(TraceService traceService) {
        this.traceService = traceService;
    }

    @GetMapping("/trace")
    public Result<TraceEvidenceResponse> trace(@RequestParam("answerId") String answerId) {
        return Result.success(traceService.trace(answerId));
    }
}