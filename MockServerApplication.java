package com.mock.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MockServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(MockServerApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  API Mock Server Started!");
        System.out.println("  http://localhost:8080");
        System.out.println("  Place JSON stubs in /mocks folder");
        System.out.println("========================================\n");
    }
}
