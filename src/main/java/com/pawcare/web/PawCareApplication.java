package com.pawcare.web;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PawCareApplication {
    public static void main(String[] args) {
        // Las citas se validan contra "ahora": en Docker/Render la JVM corre en UTC y desfasaría 5 horas.
        TimeZone.setDefault(TimeZone.getTimeZone("America/Bogota"));
        SpringApplication.run(PawCareApplication.class, args);
    }
}
