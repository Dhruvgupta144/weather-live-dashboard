package com.dhruv.weather;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WeatherLiveDashboardApplication {
    public static void main(String[] args) {

        SpringApplication.run(WeatherLiveDashboardApplication.class, args);
        Thread a =new Thread();
    }
}
