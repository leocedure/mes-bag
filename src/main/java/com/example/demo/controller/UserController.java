package com.example.demo.controller;

import com.example.demo.dto.UserDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @PostMapping("/add")
    public String add(@Valid @RequestBody UserDTO user) {
        return "用户添加成功：" + user.getName() + "，年龄：" + user.getAge();
    }
}
