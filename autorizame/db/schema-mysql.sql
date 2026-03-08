
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `pedido_productos`;
DROP TABLE IF EXISTS `empresa_repartidores`;
DROP TABLE IF EXISTS `autorizaciones_recogida`;
DROP TABLE IF EXISTS `cliente_autorizados`;
DROP TABLE IF EXISTS `pedidos`;
DROP TABLE IF EXISTS `productos`;
DROP TABLE IF EXISTS `usuarios`;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE `usuarios` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,

  `tipo_usuario` VARCHAR(31) NOT NULL,

  `estado_cuenta` VARCHAR(50) NULL,
  `nombre` VARCHAR(255) NULL,

  `email` VARCHAR(255) NULL,
  `contrasenia` VARCHAR(255) NULL,
  `direccion_blockchain` VARCHAR(255) NULL,

  `fecha_registro` DATETIME(6) NULL,
  `fecha_baja` DATETIME(6) NULL,

  `telefono_empresa` VARCHAR(50) NULL,
  `telefono_repartidor` VARCHAR(50) NULL,
  `estado_repartidor` VARCHAR(50) NULL,

  `identificacion` VARCHAR(50) NULL,
  `telefono` VARCHAR(50) NULL,

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_usuarios_email` (`email`),
  UNIQUE KEY `uk_usuarios_identificacion` (`identificacion`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `productos` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(255) NULL,
  `marca` VARCHAR(255) NULL,
  `precio` DOUBLE NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `pedidos` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `descripcion` VARCHAR(255) NULL,
  `estado` VARCHAR(50) NULL,

  `destinatario_id` BIGINT NOT NULL,
  `empresa_id` BIGINT NOT NULL,
  `repartidor_id` BIGINT NULL,

  PRIMARY KEY (`id`),

  KEY `idx_pedidos_destinatario_id` (`destinatario_id`),
  KEY `idx_pedidos_empresa_id` (`empresa_id`),
  KEY `idx_pedidos_repartidor_id` (`repartidor_id`),

  CONSTRAINT `fk_pedidos_destinatario` FOREIGN KEY (`destinatario_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `fk_pedidos_empresa` FOREIGN KEY (`empresa_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `fk_pedidos_repartidor` FOREIGN KEY (`repartidor_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `autorizaciones_recogida` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `pedido_id` BIGINT NOT NULL,
  `autorizado_id` BIGINT NOT NULL,

  `cid` VARCHAR(255) NULL,
  `uri` VARCHAR(1024) NULL,
  `token_id` VARCHAR(128) NULL,
  `tx_hash_mint` VARCHAR(255) NULL,
  `tx_hash_transfer` VARCHAR(255) NULL,

  `fecha_creacion` DATETIME(6) NOT NULL,

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_autorizacion_pedido` (`pedido_id`),
  KEY `idx_autorizaciones_recogida_autorizado_id` (`autorizado_id`),
  CONSTRAINT `fk_autorizaciones_recogida_pedido` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_autorizaciones_recogida_autorizado` FOREIGN KEY (`autorizado_id`) REFERENCES `usuarios` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `pedido_productos` (
  `pedido_id` BIGINT NOT NULL,
  `producto_id` BIGINT NOT NULL,

  PRIMARY KEY (`pedido_id`, `producto_id`),

  KEY `idx_pedido_productos_producto_id` (`producto_id`),

  CONSTRAINT `fk_pedido_productos_pedido` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_pedido_productos_producto` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `empresa_repartidores` (
  `empresa_id` BIGINT NOT NULL,
  `repartidor_id` BIGINT NOT NULL,

  PRIMARY KEY (`empresa_id`, `repartidor_id`),

  KEY `idx_empresa_repartidores_repartidor_id` (`repartidor_id`),

  CONSTRAINT `fk_empresa_repartidores_empresa` FOREIGN KEY (`empresa_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_empresa_repartidores_repartidor` FOREIGN KEY (`repartidor_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `cliente_autorizados` (
  `cliente_id` BIGINT NOT NULL,
  `autorizado_id` BIGINT NOT NULL,

  PRIMARY KEY (`cliente_id`, `autorizado_id`),

  KEY `idx_cliente_autorizados_autorizado_id` (`autorizado_id`),

  CONSTRAINT `fk_cliente_autorizados_cliente` FOREIGN KEY (`cliente_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_cliente_autorizados_autorizado` FOREIGN KEY (`autorizado_id`) REFERENCES `usuarios` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
