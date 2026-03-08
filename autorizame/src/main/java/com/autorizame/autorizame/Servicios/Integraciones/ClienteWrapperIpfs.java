package com.autorizame.autorizame.Servicios.Integraciones;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class ClienteWrapperIpfs {

	private final RestClient restClient;

	public ClienteWrapperIpfs(@Qualifier("restClientWrapperIpfs") RestClient restClient) {
		this.restClient = restClient;
	}

	/**
	 * ms_wrapper_ipfs (Pinata/IPFS)
	 * Endpoint: POST /subirMetadata
	 */
	public RespuestaSubirMetadata subirMetadata(PeticionSubirMetadata peticion) {
		try {
			return restClient.post()
					.uri("/subirMetadata")
					.contentType(MediaType.APPLICATION_JSON)
					.body(peticion)
					.retrieve()
					.body(RespuestaSubirMetadata.class);
		} catch (RestClientResponseException ex) {
			throw new IllegalStateException(
					"Error llamando a ms_wrapper_ipfs /subirMetadata: " + ex.getResponseBodyAsString(), ex);
		}
	}

	/**
	 * ms_wrapper_ipfs (Pinata/IPFS)
	 * Endpoint: GET /recuperarMetadata/{cid}
	 */
	public RespuestaRecuperarMetadata recuperarMetadata(String cid) {
		try {
			return restClient.get()
					.uri("/recuperarMetadata/{cid}", cid)
					.retrieve()
					.body(RespuestaRecuperarMetadata.class);
		} catch (RestClientResponseException ex) {
			throw new IllegalStateException(
					"Error llamando a ms_wrapper_ipfs /recuperarMetadata: " + ex.getResponseBodyAsString(), ex);
		}
	}

	public record PeticionSubirMetadata(Long idPedido, String addressCliente, String addressAutorizado) {
	}

	public record RespuestaSubirMetadata(boolean success, String cid, String error) {
	}

	public record RespuestaRecuperarMetadata(boolean success, Object metadata, String error) {
	}
}
