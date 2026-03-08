package com.autorizame.autorizame;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "Autorizame API",
        version = "1.0",
        description = "Documentación de la API para el sistema Autorizame"
    )
)
public class AutorizameApplication {

	public static void main(String[] args) {
		SpringApplication.run(AutorizameApplication.class, args);
	}

}
