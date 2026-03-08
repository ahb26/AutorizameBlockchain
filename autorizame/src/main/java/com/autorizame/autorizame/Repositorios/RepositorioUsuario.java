package com.autorizame.autorizame.Repositorios;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.autorizame.autorizame.Modelos.Usuario;
import com.autorizame.autorizame.Modelos.UsuarioAutorizado;

@Repository
public interface RepositorioUsuario extends JpaRepository<Usuario, Long> {

    @Query("select u from Usuario u where u.email = :email")
    Usuario encontrarPorEmail(@Param("email") String email);

    @Query("select a from UsuarioAutorizado a where a.identificacion = :identificacion")
    UsuarioAutorizado encontrarAutorizadoPorIdentificacion(@Param("identificacion") String identificacion);

    @Query("select u from Usuario u where u.nombre = :nombre")
    Usuario encontrarUsuarioPorNombre(@Param("nombre") String nombre);

    @Query("select case when count(u) > 0 then true else false end from Usuario u where u.email = :email")
    boolean existeEmail(@Param("email") String email);

    @Query("select count(c) from UsuarioCliente c join c.lUsuariosAutorizados a where a.id = :autorizadoId")
    long contarClientesQueTienenAutorizado(@Param("autorizadoId") Long autorizadoId);

        @Modifying
        @Query(value = "delete from cliente_autorizados where cliente_id = :clienteId", nativeQuery = true)
        int eliminarAutorizacionesDeCliente(@Param("clienteId") Long clienteId);

        @Modifying
        @Query(value = "update usuarios set tipo_usuario = 'REPARTIDOR', telefono_repartidor = :telefonoRepartidor, estado_repartidor = 'FICHADO_SALIDA' where id = :id and tipo_usuario = 'CLIENTE'",
            nativeQuery = true)
        int convertirClienteARepartidor(@Param("id") Long id, @Param("telefonoRepartidor") String telefonoRepartidor);

    default boolean guardar(Usuario usuario) {
        if (usuario == null) {
            return false;
        }
        save(usuario);
        return true;
    }

    default boolean eliminar(Usuario usuario) {
        if (usuario == null) {
            return false;
        }
        delete(usuario);
        return true;
    }
}
