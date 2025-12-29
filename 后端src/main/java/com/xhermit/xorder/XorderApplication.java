package com.xhermit.xorder;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.xhermit.xorder.mapper")
@SpringBootApplication
public class XorderApplication {

    public static void main(String[] args) {
        SpringApplication.run(XorderApplication.class, args);
    }

}
