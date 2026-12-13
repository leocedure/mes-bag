package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.Result;
import com.example.demo.pojo.ProcessPrice;
import com.example.demo.service.ProcessPriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/process-price")
public class ProcessPriceController {

    @Autowired
    private ProcessPriceService processPriceService;

    @GetMapping("/page")
    public Result<IPage<ProcessPrice>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String processCode,
            @RequestParam(required = false) String status) {
        return Result.ok(processPriceService.pageQuery(pageNum, pageSize, processCode, status));
    }

    @GetMapping("/list")
    public Result<List<ProcessPrice>> list() {
        return Result.ok(processPriceService.listEffective());
    }

    @GetMapping("/{id}")
    public Result<ProcessPrice> getById(@PathVariable Long id) {
        return Result.ok(processPriceService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ProcessPrice price) {
        processPriceService.create(price);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ProcessPrice price) {
        processPriceService.update(id, price);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        processPriceService.delete(id);
        return Result.ok();
    }
}
