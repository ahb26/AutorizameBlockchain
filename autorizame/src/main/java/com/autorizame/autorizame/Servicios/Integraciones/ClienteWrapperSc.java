package com.autorizame.autorizame.Servicios.Integraciones;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class ClienteWrapperSc {

	private final RestClient restClient;

	public ClienteWrapperSc(@Qualifier("restClientWrapperSc") RestClient restClient) {
		this.restClient = restClient;
	}

	/**
	 * ms_wrapper_sc (Smart Contract)
	 * Endpoint: POST /mintarAutorizacion
	 */
	public RespuestaMintarAutorizacion mintarAutorizacion(PeticionMintarAutorizacion peticion) {
		try {
			return restClient.post()
					.uri("/mintarAutorizacion")
					.contentType(MediaType.APPLICATION_JSON)
					.body(peticion)
					.retrieve()
					.body(RespuestaMintarAutorizacion.class);
		} catch (RestClientResponseException ex) {
			throw new IllegalStateException(
					"Error llamando a ms_wrapper_sc /mintarAutorizacion: " + ex.getResponseBodyAsString(), ex);
		}
	}

	/**
	 * ms_wrapper_sc (Smart Contract)
	 * Endpoint: POST /transferirAutorizacion
	 */
	public RespuestaTransferirAutorizacion transferirAutorizacion(PeticionTransferirAutorizacion peticion) {
		try {
			return restClient.post()
					.uri("/transferirAutorizacion")
					.contentType(MediaType.APPLICATION_JSON)
					.body(peticion)
					.retrieve()
					.body(RespuestaTransferirAutorizacion.class);
		} catch (RestClientResponseException ex) {
			throw new IllegalStateException(
					"Error llamando a ms_wrapper_sc /transferirAutorizacion: " + ex.getResponseBodyAsString(), ex);
		}
	}

	/**
	 * ms_wrapper_sc (Smart Contract)
	 * Endpoint: GET /consultarPropietario/{tokenId}
	 */
	public RespuestaConsultarPropietario consultarPropietario(long tokenId) {
		try {
			return restClient.get()
					.uri("/consultarPropietario/{tokenId}", tokenId)
					.retrieve()
					.body(RespuestaConsultarPropietario.class);
		} catch (RestClientResponseException ex) {
			throw new IllegalStateException(
					"Error llamando a ms_wrapper_sc /consultarPropietario: " + ex.getResponseBodyAsString(), ex);
		}
	}


	public record PeticionMintarAutorizacion(String clienteAddress, String autorizadoAddress, Long idPedido, String uri) {
	}

	public record RespuestaMintarAutorizacion(boolean success, String message, String tokenId, String txHash, String error) {
	}

	public record PeticionTransferirAutorizacion(Long tokenId, String toAddress) {
	}

	public record RespuestaTransferirAutorizacion(boolean success, String message, String txHash, String error) {
	}

	public record RespuestaConsultarPropietario(boolean success, String tokenId, String propietarioActual, String mensaje,
			String error) {
	}

}
