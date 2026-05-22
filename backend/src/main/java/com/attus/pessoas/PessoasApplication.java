package com.attus.pessoas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class PessoasApplication {

    public static void main(String[] args) {
        SpringApplication.run(PessoasApplication.class, args);
    }
}
