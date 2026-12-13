package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.service.WageService;
import com.example.demo.vo.WageResultVO;
import com.example.demo.vo.WageSummaryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wage")
public class WageController {

    @Autowired
    private WageService wageService;

    /** 按员工汇总某月工资 */
    @GetMapping("/summary")
    public Result<List<WageSummaryVO>> summary(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) String shiftCode) {
        return Result.ok(wageService.summary(month, deptName, shiftCode));
    }

    /** 某员工某月工资明细与合计 */
    @GetMapping("/detail")
    public Result<WageResultVO> detail(
            @RequestParam String employeeNo,
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String shiftCode) {
        return Result.ok(wageService.detail(employeeNo, month, shiftCode));
    }
}
