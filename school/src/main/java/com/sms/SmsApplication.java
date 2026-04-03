package com.sms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
// @SpringBootApplication(scanBasePackages = { "com.sms", "com.config", "com.controller", "com.dto", "com.entity",
//         "com.enums", "com.exception", "com.mapper", "com.repopsitory", "com.service", "com.service.impl", "com.util"
// })
@EnableJpaAuditing
@EnableCaching
public class SmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmsApplication.class, args);
    }

}
