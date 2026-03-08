package com.autorizame.autorizame.Servicios.Integraciones;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ServicioAutorizacionBlockchain {

	private final ClienteWrapperIpfs clienteWrapperIpfs;
	private final ClienteWrapperSc clienteWrapperSc;

	public ServicioAutorizacionBlockchain(ClienteWrapperIpfs clienteWrapperIpfs, ClienteWrapperSc clienteWrapperSc) {
		this.clienteWrapperIpfs = clienteWrapperIpfs;
		this.clienteWrapperSc = clienteWrapperSc;
	}

	public ResultadoAutorizacion autorizarRecogida(long idPedido, String clienteAddress, String autorizadoAddress) {
		if (!StringUtils.hasText(clienteAddress) || !StringUtils.hasText(autorizadoAddress)) {
			throw new IllegalArgumentException("Direcciones blockchain obligatorias");
		}

		// 1) Subir metadata a IPFS (Pinata) y obtener CID
		var respuestaSubida = clienteWrapperIpfs.subirMetadata(
				new ClienteWrapperIpfs.PeticionSubirMetadata(idPedido, clienteAddress, autorizadoAddress));

		if (respuestaSubida == null || !respuestaSubida.success() || !StringUtils.hasText(respuestaSubida.cid())) {
			throw new IllegalStateException("No se pudo subir metadata a IPFS");
		}

		String cid = respuestaSubida.cid();
		String uri = "ipfs://" + cid;

		// 2) (Requerido) Comprobar que la metadata está accesible
		var respuestaRecuperacion = clienteWrapperIpfs.recuperarMetadata(cid);
		if (respuestaRecuperacion == null || !respuestaRecuperacion.success()) {
			throw new IllegalStateException("No se pudo recuperar la metadata desde IPFS");
		}

		// 3) Mintar en blockchain. El contrato transfiere el token al primer parámetro,
		// por eso se pasa autorizadoAddress primero (B recibe el token).
		// clienteAddress va como segundo parámetro (queda como metadato en el contrato).
		var respuestaMint = clienteWrapperSc.mintarAutorizacion(
				new ClienteWrapperSc.PeticionMintarAutorizacion(autorizadoAddress, clienteAddress, idPedido, uri));

		if (respuestaMint == null || !respuestaMint.success() || !StringUtils.hasText(respuestaMint.txHash())) {
			throw new IllegalStateException("No se pudo mintar la autorización en blockchain");
		}

		return new ResultadoAutorizacion(cid, uri, respuestaMint.tokenId(), respuestaMint.txHash(), null);
	}

	public ResultadoVerificacion verificarAutorizacion(Long tokenId, String direccionBlockchainClamante) {
		if (tokenId == null || !StringUtils.hasText(direccionBlockchainClamante)) {
			throw new IllegalArgumentException("El tokenId y la dirección blockchain son obligatorios");
		}

		var respuesta = clienteWrapperSc.consultarPropietario(tokenId);
		if (respuesta == null || !respuesta.success()) {
			throw new IllegalStateException("No se pudo consultar el propietario del token en blockchain");
		}

		boolean autorizado = direccionBlockchainClamante.equalsIgnoreCase(respuesta.propietarioActual());
		return new ResultadoVerificacion(autorizado, respuesta.propietarioActual(), String.valueOf(tokenId));
	}

	public record ResultadoAutorizacion(String cid, String uri, String idToken, String hashTransaccionMint,
			String hashTransaccionTransferencia) {
	}

	public record ResultadoVerificacion(boolean autorizado, String propietarioActual, String tokenId) {
	}
}
