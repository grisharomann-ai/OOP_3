package com.music.instruments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MusicalInstrumentsApp {
    public static void main(String[] args) {
        SpringApplication.run(MusicalInstrumentsApp.class, args);
        System.out.println("Приложение запущено");
        System.out.println("http://localhost:8080");
    }
}