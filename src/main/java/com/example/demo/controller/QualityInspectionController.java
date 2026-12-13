package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.QualityInspectionDTO;
import com.example.demo.pojo.QualityInspection;
import com.example.demo.quality.QualityInspectionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quality")
public class QualityInspectionController {

    @Autowired
    private QualityInspectionService qualityInspectionService;

    @PostMapping
    public Result<QualityInspection> create(@Valid @RequestBody QualityInspectionDTO dto) {
        return Result.ok(qualityInspectionService.createInspection(dto));
    }

    @GetMapping("/list")
    public Result<List<QualityInspection>> list(
            @RequestParam(required = false) String workOrderNo,
            @RequestParam(required = false) String inspectResult) {
        return Result.ok(qualityInspectionService.list(workOrderNo, inspectResult));
    }

    @GetMapping("/{id}")
    public Result<QualityInspection> getById(@PathVariable Long id) {
        return Result.ok(qualityInspectionService.getById(id));
    }
}
