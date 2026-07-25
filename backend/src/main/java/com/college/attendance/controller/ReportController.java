package com.college.attendance.controller;

import com.college.attendance.dto.response.ReportRowDto;
import com.college.attendance.entity.User;
import com.college.attendance.service.ReportService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public List<ReportRowDto> generate(@AuthenticationPrincipal User teacher,
                                        @RequestParam Long classId,
                                        @RequestParam Long subjectId,
                                        @RequestParam(required = false) Long batchId,
                                        @RequestParam LocalDate fromDate,
                                        @RequestParam LocalDate toDate,
                                        @RequestParam(required = false) Double minPercent,
                                        @RequestParam(required = false) Double maxPercent) {
        return reportService.generateReport(teacher, classId, subjectId, batchId, fromDate, toDate, minPercent, maxPercent);
    }
}
