package com.autorizame.autorizame.config;

import java.time.Duration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(PropiedadesMicroservicios.class)
public class ConfiguracionRestClient {

	@Bean("restClientWrapperIpfs")
	public RestClient restClientWrapperIpfs(PropiedadesMicroservicios props) {
		return construirRestClient(
				props.wrapperIpfs().urlBase(),
				props.tiempoEsperaConexion(),
				props.tiempoEsperaLectura()
		);
	}

	@Bean("restClientWrapperSc")
	public RestClient restClientWrapperSc(PropiedadesMicroservicios props) {
		return construirRestClient(
				props.wrapperSc().urlBase(),
				props.tiempoEsperaConexion(),
				props.tiempoEsperaLectura()
		);
	}

	private RestClient construirRestClient(String urlBase, Duration tiempoEsperaConexion, Duration tiempoEsperaLectura) {
		return RestClient.builder()
				.baseUrl(urlBase)
				.requestFactory(fabricaRequest(tiempoEsperaConexion, tiempoEsperaLectura))
				.defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
				.build();
	}

	private ClientHttpRequestFactory fabricaRequest(Duration tiempoEsperaConexion, Duration tiempoEsperaLectura) {
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout((int) tiempoEsperaConexion.toMillis());
		factory.setReadTimeout((int) tiempoEsperaLectura.toMillis());
		return factory;
	}
}
