package com.campus.launch;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.campus.launch.mapper")
public class CampusLaunchApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusLaunchApplication.class, args);
    }
}
