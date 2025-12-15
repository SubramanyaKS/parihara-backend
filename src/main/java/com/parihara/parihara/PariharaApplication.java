package com.parihara.parihara;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;

@SpringBootApplication
@PropertySource("file:${user.dir}/.env")
public class PariharaApplication {

    public static void main(String[] args) {
        SpringApplication.run(PariharaApplication.class, args);
    }

}