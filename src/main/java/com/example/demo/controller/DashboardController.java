package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.service.DashboardService;
import com.example.demo.vo.DashboardVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /** 看板总览 */
    @GetMapping("/overview")
    public Result<DashboardVO> overview(@RequestParam(required = false) String month) {
        return Result.ok(dashboardService.overview(month));
    }
}
