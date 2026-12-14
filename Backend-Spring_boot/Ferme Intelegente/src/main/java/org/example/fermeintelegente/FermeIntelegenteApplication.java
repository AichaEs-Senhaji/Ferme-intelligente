package org.example.fermeintelegente;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FermeIntelegenteApplication {

    public static void main(String[] args) {
        SpringApplication.run(FermeIntelegenteApplication.class, args);
    }
}