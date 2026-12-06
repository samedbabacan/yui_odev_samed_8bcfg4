package com.example.moneytransfer.controller;

import com.example.moneytransfer.dto.AccountReportResponse;
import com.example.moneytransfer.service.ReportService;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
public class ReportController {
    private final ReportService reportService;
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/accounts/{id}/report")
    public AccountReportResponse accountReport(@PathVariable Long id, @RequestParam(required = false) LocalDate startDate, @RequestParam(required = false) LocalDate endDate) {
        return reportService.accountReport(id, startDate, endDate);
    }
}
