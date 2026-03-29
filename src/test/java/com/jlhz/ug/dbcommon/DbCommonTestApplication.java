package com.jlhz.ug.dbcommon;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * DB Common 测试启动类
 */
@SpringBootApplication(scanBasePackages = "com.jlhz.ug.dbcommon")
public class DbCommonTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(DbCommonTestApplication.class, args);
    }
}
