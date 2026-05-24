package com.sovereigncipher;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Sovereign Cipher — Anonymous Crime Reporting System
 * SDG 16: Peace, Justice, and Strong Institutions
 *
 * Entry point. Virtual threads are activated via application.properties
 * (spring.threads.virtual.enabled=true) — no code changes needed here.
 */
@SpringBootApplication
public class SovereignCipherApplication {

    public static void main(String[] args) {
        SpringApplication.run(SovereignCipherApplication.class, args);
    }
}
