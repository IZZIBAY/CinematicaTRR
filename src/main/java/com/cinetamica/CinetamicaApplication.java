package com.cinetamica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CinetamicaApplication {

    public static void main(String[] args) {
        SpringApplication.run(CinetamicaApplication.class, args);
    }

}

