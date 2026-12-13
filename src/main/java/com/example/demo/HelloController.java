package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String showInfo() {
        return "姓名：梁熙哲 学号：202410089001";
    }

}
