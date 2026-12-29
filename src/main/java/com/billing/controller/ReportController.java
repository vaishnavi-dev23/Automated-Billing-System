package com.billing.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.billing.service.ReportService;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public String salesReport(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            Model model) {

        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }

        if (endDate == null) {
            endDate = LocalDate.now();
        }

        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        if (startDate.isAfter(endDate)) {
            model.addAttribute("error",
                    "Start date cannot be after end date");
        } else {
            model.addAttribute("report",
                    reportService.generateSalesReport(startDate, endDate));
        }

        return "reports";
    }
}