package com.pro.eurekaservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class ConfigController {
    @Value("用docker内部文件的jar包")
    private String message;

    @GetMapping("/config")
    public String getConfig() {
        return "配置信息：" + message;
    }
}
