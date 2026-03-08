package com.autorizame.autorizame.config;

import java.time.Duration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "microservicios")
public record PropiedadesMicroservicios(
		@Valid Servicio wrapperIpfs,
		@Valid Servicio wrapperSc,
		@DefaultValue("2s") Duration tiempoEsperaConexion,
		@DefaultValue("5s") Duration tiempoEsperaLectura
) {
	public record Servicio(@NotBlank String urlBase) {
	}
}
