package com.zync;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot backend — runs embedded Tomcat on localhost:8080
 * JavaFX frontend calls this via HTTP and WebSocket
 */
@SpringBootApplication
public class ZyncServer {

    public static void main(String[] args) {
        SpringApplication.run(ZyncServer.class, args);
    }
}
