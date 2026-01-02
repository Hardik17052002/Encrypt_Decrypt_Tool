package com.anu.encrypttool;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EncryptToolApplication {

    public static void main(String[] args) {
        SpringApplication.run(EncryptToolApplication.class, args);
        
        // Print index link to console
        System.out.println("\n🚀 Encrypt/Decrypt Tool Started Successfully!");
        System.out.println("run this in browser to go to index: http://localhost:8080/");
    }
}

