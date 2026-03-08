package com.autorizame.autorizame.Repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.autorizame.autorizame.Modelos.AutorizacionRecogida;

@Repository
public interface RepositorioAutorizacionRecogida extends JpaRepository<AutorizacionRecogida, Long> {

    Optional<AutorizacionRecogida> findByPedido_Id(Long pedidoId);

    long countByAutorizado_Id(Long autorizadoId);
}
