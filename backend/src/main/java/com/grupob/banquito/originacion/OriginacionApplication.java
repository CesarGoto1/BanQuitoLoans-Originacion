package com.grupob.banquito.originacion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.modulith.Modulithic;

@Modulithic(systemName = "Originacion")
@SpringBootApplication
public class OriginacionApplication {

    public static void main(String[] args) {
        SpringApplication.run(OriginacionApplication.class, args);
    }
}
