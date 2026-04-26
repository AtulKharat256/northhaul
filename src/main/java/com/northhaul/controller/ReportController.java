package com.northhaul.controller;

import com.northhaul.dto.response.ReportResponse;
import com.northhaul.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    public ResponseEntity<ReportResponse> getSummaryReport() {
        return ResponseEntity.ok(reportService.getSummaryReport());
    }
}
