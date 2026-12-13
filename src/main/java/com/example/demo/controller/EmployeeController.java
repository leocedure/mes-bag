package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.Result;
import com.example.demo.pojo.Employee;
import com.example.demo.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping("/page")
    public Result<IPage<Employee>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String employeeNo,
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) String status) {
        return Result.ok(employeeService.pageQuery(pageNum, pageSize, employeeNo, deptName, status));
    }

    @GetMapping("/list")
    public Result<List<Employee>> list() {
        return Result.ok(employeeService.listAll());
    }

    @GetMapping("/no/{employeeNo}")
    public Result<Employee> getByNo(@PathVariable String employeeNo) {
        return Result.ok(employeeService.getByEmployeeNo(employeeNo));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Employee employee) {
        employeeService.create(employee);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Employee employee) {
        employeeService.update(id, employee);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return Result.ok();
    }
}
