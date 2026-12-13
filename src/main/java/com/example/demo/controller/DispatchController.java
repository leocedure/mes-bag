package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.DispatchDTO;
import com.example.demo.pojo.DispatchTask;
import com.example.demo.pojo.ScheduleResultDetail;
import com.example.demo.service.DispatchService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dispatch")
public class DispatchController {

    @Autowired
    private DispatchService dispatchService;

    /** 待派工明细 */
    @GetMapping("/pending")
    public Result<List<ScheduleResultDetail>> pending() {
        return Result.ok(dispatchService.listPending());
    }

    /** 已派工列表 */
    @GetMapping("/list")
    public Result<List<DispatchTask>> list(
            @RequestParam(required = false) String workOrderNo,
            @RequestParam(required = false) String employeeNo) {
        return Result.ok(dispatchService.listDispatched(workOrderNo, employeeNo));
    }

    @GetMapping("/{id}")
    public Result<DispatchTask> getById(@PathVariable Long id) {
        return Result.ok(dispatchService.getById(id));
    }

    /** 提交派工 */
    @PostMapping
    public Result<DispatchTask> dispatch(@Valid @RequestBody DispatchDTO dto) {
        return Result.ok(dispatchService.dispatch(dto));
    }
}
