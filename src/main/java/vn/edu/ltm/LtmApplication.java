package vn.edu.ltm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class LtmApplication {

    public static void main(String[] args) {
        SpringApplication.run(LtmApplication.class, args);
    }
}
