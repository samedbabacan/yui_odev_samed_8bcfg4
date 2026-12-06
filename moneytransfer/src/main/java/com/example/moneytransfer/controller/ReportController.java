package com.example.moneytransfer.controller;

import com.example.moneytransfer.dto.AccountReportResponse;
import com.example.moneytransfer.service.ReportService;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import com.example.moneytransfer.dto.PeriodReportRow;
import com.example.moneytransfer.dto.ReportPeriod;
import java.util.List;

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
    @GetMapping("/reports/transactions")
    public List<PeriodReportRow> periodReport(
            @RequestParam ReportPeriod period,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return reportService.periodReport(period, startDate, endDate);
    }
}
