package com.mjukvare.samplespringapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = {
        "com.mjukvare.samplespringapp",
        "com.mjukvare.simpleappsettings.springjpa"
})
@EntityScan(basePackages = {
        "com.mjukvare.samplespringapp",
        "com.mjukvare.simpleappsettings.springjpa"
})
public class SampleSpringAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(SampleSpringAppApplication.class, args);
    }

}
