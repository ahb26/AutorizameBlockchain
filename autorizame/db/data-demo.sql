
SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM `pedido_productos`;
DELETE FROM `cliente_autorizados`;
DELETE FROM `empresa_repartidores`;
DELETE FROM `autorizaciones_recogida`;
DELETE FROM `pedidos`;
DELETE FROM `productos`;
DELETE FROM `usuarios`;

SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO `usuarios` (
  `id`, `tipo_usuario`, `estado_cuenta`, `nombre`, `email`, `contrasenia`, `direccion_blockchain`,
  `fecha_registro`, `fecha_baja`,
  `telefono_empresa`, `telefono_repartidor`, `estado_repartidor`,
  `identificacion`, `telefono`
) VALUES
  (1,  'ADMIN',     'REGISTRADO', 'Alvaro', 'alvaro1@email.com', 'Contrasenia1@', 'direccionBlockchain1', CURRENT_TIMESTAMP(6), NULL, NULL, NULL, NULL, NULL, NULL),
  (2,  'ADMIN',     'REGISTRADO', 'Jorge',  'jorge2@email.com',  'Contrasenia2@', 'direccionBlockchain2', CURRENT_TIMESTAMP(6), NULL, NULL, NULL, NULL, NULL, NULL),
  (10, 'CLIENTE',   'REGISTRADO', 'Marta',   'marta3@email.com',   'Contrasenia3@', 'direccionBlockchain3', CURRENT_TIMESTAMP(6), NULL, NULL, NULL, NULL, NULL, NULL),
  (11, 'CLIENTE',   'REGISTRADO', 'Llorens', 'llorens4@email.com', 'Contrasenia4@', 'direccionBlockchain4', CURRENT_TIMESTAMP(6), NULL, NULL, NULL, NULL, NULL, NULL),
  (12, 'CLIENTE',   'REGISTRADO', 'Miguel',  'miguel5@email.com',  'Contrasenia5@', 'direccionBlockchain5', CURRENT_TIMESTAMP(6), NULL, NULL, NULL, NULL, NULL, NULL),
  (20, 'EMPRESA',   'REGISTRADO', 'Empresa1', 'empresa1@email.com', 'Contrasenia6@', 'direccionBlockchain8', CURRENT_TIMESTAMP(6), NULL, '+34111222333', NULL, NULL, NULL, NULL),
  (21, 'EMPRESA',   'REGISTRADO', 'Empresa2', 'empresa2@email.com', 'Contrasenia7@', 'direccionBlockchain9', CURRENT_TIMESTAMP(6), NULL, '+34999888777', NULL, NULL, NULL, NULL),
  (30, 'REPARTIDOR','REGISTRADO', 'Repartidor1', 'repartidor1@email.com', NULL, NULL, CURRENT_TIMESTAMP(6), NULL, NULL, '+34123456789', 'FICHADO_SALIDA', NULL, NULL),
  (31, 'REPARTIDOR','REGISTRADO', 'Repartidor2', 'repartidor2@email.com', NULL, NULL, CURRENT_TIMESTAMP(6), NULL, NULL, '+34987654321', 'FICHADO_SALIDA', NULL, NULL),
  (40, 'AUTORIZADO','NOREGISTRADO', 'Ana',  NULL, NULL, 'direccionBlockchain6', CURRENT_TIMESTAMP(6), NULL, NULL, NULL, NULL, '12345678A', '+34123456789'),
  (41, 'AUTORIZADO','NOREGISTRADO', 'Luis', NULL, NULL, 'direccionBlockchain7', CURRENT_TIMESTAMP(6), NULL, NULL, NULL, NULL, '87654321B', '+34987654321');

INSERT INTO `cliente_autorizados` (`cliente_id`, `autorizado_id`) VALUES
  (10, 40),
  (10, 41),
  (12, 41);

INSERT INTO `empresa_repartidores` (`empresa_id`, `repartidor_id`) VALUES
  (20, 30),
  (21, 31);

INSERT INTO `productos` (`id`, `nombre`, `marca`, `precio`) VALUES
  (100, 'Producto A', 'Marca X', 10.99),
  (101, 'Producto B', 'Marca Y', 15.49),
  (102, 'Producto C', 'Marca Z', 7.99);

INSERT INTO `pedidos` (`id`, `descripcion`, `estado`, `destinatario_id`, `empresa_id`, `repartidor_id`) VALUES
  (1000, 'Pedido 1: compra inicial', 'COMPRA_REALIZADA', 10, 20, NULL),
  (1001, 'Pedido 2: en reparto',     'EN_REPARTO',       11, 21, 31),
  (1002, 'Pedido 3: entregado',      'ENTREGADO',        12, 20, 30);

INSERT INTO `pedido_productos` (`pedido_id`, `producto_id`) VALUES
  (1000, 100),
  (1000, 102),
  (1001, 101),
  (1002, 100),
  (1002, 101),
  (1002, 102);
