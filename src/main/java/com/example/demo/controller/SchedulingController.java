package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.pojo.ScheduleResultDetail;
import com.example.demo.service.SchedulingEngineService;
import com.example.demo.vo.ScheduleResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
public class SchedulingController {

    @Autowired
    private SchedulingEngineService engineService;

    /** 执行排产，写结果主表与明细表 */
    @PostMapping("/execute")
    public Result<List<ScheduleResultVO>> execute(
            @RequestParam String taskNo,
            @RequestParam(required = false) String strategyType) {
        return Result.ok(engineService.execute(taskNo, strategyType));
    }

    /** 按工单查排产结果 */
    @GetMapping("/result")
    public Result<ScheduleResultVO> result(@RequestParam String workOrderNo) {
        return Result.ok(engineService.getResultByOrder(workOrderNo));
    }

    /** 按任务查全部结果 */
    @GetMapping("/result/all")
    public Result<List<ScheduleResultVO>> resultAll(@RequestParam String taskNo) {
        return Result.ok(engineService.listByTask(taskNo));
    }

    /** 查某工单的工序明细 */
    @GetMapping("/result/detail")
    public Result<List<ScheduleResultDetail>> detail(@RequestParam String workOrderNo) {
        return Result.ok(engineService.getDetail(workOrderNo));
    }
}
