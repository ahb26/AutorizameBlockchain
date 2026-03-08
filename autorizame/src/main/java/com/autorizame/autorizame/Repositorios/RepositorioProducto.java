package com.autorizame.autorizame.Repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.autorizame.autorizame.Modelos.Producto;

@Repository
public interface RepositorioProducto extends JpaRepository<Producto, Long> {

	@Query("select p from Producto p")
	List<Producto> listarProductos();

	@Query("select p from Producto p where p.id in :ids")
	List<Producto> encontrarProductosPorIds(@Param("ids") List<Long> ids);
}
