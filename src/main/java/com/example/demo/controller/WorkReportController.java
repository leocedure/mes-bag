package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.ReportCreateDTO;
import com.example.demo.pojo.WorkReport;
import com.example.demo.service.WorkReportService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/report")
public class WorkReportController {

    @Autowired
    private WorkReportService workReportService;

    @PostMapping
    public Result<WorkReport> create(@Valid @RequestBody ReportCreateDTO dto) {
        return Result.ok(workReportService.createReport(dto));
    }

    @GetMapping("/list")
    public Result<List<WorkReport>> list(
            @RequestParam(required = false) String employeeNo,
            @RequestParam(required = false) String workOrderNo) {
        return Result.ok(workReportService.list(employeeNo, workOrderNo));
    }

    @GetMapping("/{id}")
    public Result<WorkReport> getById(@PathVariable Long id) {
        return Result.ok(workReportService.getById(id));
    }
}
