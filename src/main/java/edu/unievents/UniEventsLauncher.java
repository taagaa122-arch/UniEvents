package edu.unievents;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;

@SpringBootApplication
@PropertySource("classpath:unievents.properties")
public class UniEventsLauncher {
    public static void main(String[] args) {
        SpringApplication.run(UniEventsLauncher.class, args);
    }
}
