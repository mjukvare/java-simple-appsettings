package com.mjukvare.samplespringapp;

import com.mjukvare.simpleappsettings.springenumvalidation.EnableAppSettingEnumValidation;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableAppSettingEnumValidation(Settings.class)
public class SampleSpringAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(SampleSpringAppApplication.class, args);
    }

}
