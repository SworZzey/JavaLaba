package com.sworzzey.storecatalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
        "com.sworzzey.storecatalog.api",
        "com.sworzzey.storecatalog.config",
        "com.sworzzey.storecatalog.service"

})
public class ServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServerApplication.class, args);
    }
}
