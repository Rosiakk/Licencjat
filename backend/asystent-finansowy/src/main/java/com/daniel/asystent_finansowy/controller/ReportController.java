package com.daniel.asystent_finansowy.controller;

import com.daniel.asystent_finansowy.dto.MonthlyReportDto;
import com.daniel.asystent_finansowy.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin("*")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monthly")
    public ResponseEntity<List<MonthlyReportDto>> getMonthlyReport(Authentication authentication) {
        return ResponseEntity.ok(reportService.getMonthlyExpensesReport(authentication.getName()));
    }
}

