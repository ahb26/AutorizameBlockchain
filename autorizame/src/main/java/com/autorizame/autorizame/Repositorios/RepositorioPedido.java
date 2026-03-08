package com.autorizame.autorizame.Repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.autorizame.autorizame.Modelos.Pedido;
import com.autorizame.autorizame.Modelos.Usuario;
import com.autorizame.autorizame.Modelos.UsuarioEmpresa;

@Repository
public interface RepositorioPedido extends JpaRepository<Pedido, Long> {

    @Query("select p from Pedido p where p.destinatario = :destinatario")
    List<Pedido> encontrarPedidoPorDestinatario(@Param("destinatario") Usuario destinatario);

    @Query("select p from Pedido p where p.empresa = :empresa")
    List<Pedido> encontrarPedidoPorEmpresa(@Param("empresa") UsuarioEmpresa empresa);

    @Query("select p from Pedido p")
    List<Pedido> listarPedidos();
}
