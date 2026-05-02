package com.talentbridge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.scheduling.annotation.EnableScheduling
public class TalentBridgeApplication {

    public static void main(String[] args) {
        SpringApplication.run(TalentBridgeApplication.class, args);
    }
}
