package com.pulse.wag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WagApplication {

    public static void main(String[] args) {
        SpringApplication.run(WagApplication.class, args);
        System.out.println("WagApplication started");
    }

}
