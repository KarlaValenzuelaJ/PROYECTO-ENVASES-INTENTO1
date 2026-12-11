DROP DATABASE IF EXISTS distribuidora_envases;
CREATE DATABASE distribuidora_envases CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE distribuidora_envases;

CREATE TABLE categorias (
                            id_categoria INT AUTO_INCREMENT PRIMARY KEY,
                            nombre VARCHAR(50) NOT NULL UNIQUE);

INSERT INTO categorias (nombre) VALUES
                                    ('Envase de Comida'),
                                    ('Vaso'),
                                    ('Bolsa');

CREATE TABLE productos (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           id_categoria INT NOT NULL,
                           subtipo VARCHAR(60) NOT NULL,
                           nombre VARCHAR(100) NOT NULL,
                           material VARCHAR(60) NOT NULL,
                           medida_capacidad VARCHAR(40) NOT NULL,
                           precio_base DECIMAL(10, 2) NOT NULL,
                           stock INT NOT NULL,
                           permite_extra BOOLEAN NOT NULL DEFAULT FALSE,
                           precio_extra DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                           venta_paquete_100 BOOLEAN NOT NULL DEFAULT FALSE,
                           CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria) REFERENCES categorias(id_categoria));


INSERT INTO productos (id_categoria, subtipo, nombre, material, medida_capacidad, precio_base, stock, permite_extra, precio_extra, venta_paquete_100) VALUES
                                                                                                                                                          (1, 'CT5', 'Envase Térmico CT5', 'Plumavit', 'Estándar', 120.00, 500, FALSE, 0.00, FALSE),
                                                                                                                                                          (1, 'Bowl Kraft', 'Bowl Kraft 16oz', 'Cartón Kraft', '16 oz', 170.00, 300, FALSE, 0.00, FALSE),
                                                                                                                                                          (1, 'Bowl Kraft', 'Bowl Kraft 26oz', 'Cartón Kraft', '26 oz', 180.00, 250, FALSE, 0.00, FALSE),
                                                                                                                                                          (1, 'Bowl Kraft', 'Bowl Kraft 32oz', 'Cartón Kraft', '32 oz', 210.00, 200, FALSE, 0.00, FALSE),
                                                                                                                                                          (1, 'Bowl Kraft', 'Bowl Kraft 44oz', 'Cartón Kraft', '44 oz', 250.00, 150, FALSE, 0.00, FALSE),
                                                                                                                                                          (1, 'Bandeja Blanca', 'Bandeja Rectangular N° 6', 'Cartón Blanco', 'N° 6', 120.00, 200, TRUE, 130.00, FALSE),
                                                                                                                                                          (1, 'Bandeja Blanca', 'Bandeja Rectangular N° 10', 'Cartón Blanco', 'N° 10', 190.00, 180, TRUE, 130.00, FALSE),
                                                                                                                                                          (1, 'Bandeja Blanca', 'Bandeja Rectangular N° 15', 'Cartón Blanco', 'N° 15', 200.00, 120, TRUE, 130.00, FALSE);


INSERT INTO productos (id_categoria, subtipo, nombre, material, medida_capacidad, precio_base, stock, permite_extra, precio_extra, venta_paquete_100) VALUES
                                                                                                                                                          (2, 'Plástico', 'Vaso Plástico 10oz (Pack 25)', 'Plástico', '10 oz', 1300.00, 80, TRUE, 20.00, FALSE),
                                                                                                                                                          (2, 'Plástico', 'Vaso Plástico 12oz (Pack 25)', 'Plástico', '12 oz', 1500.00, 75, TRUE, 20.00, FALSE),
                                                                                                                                                          (2, 'Plástico', 'Vaso Plástico 16oz (Pack 25)', 'Plástico', '16 oz', 3200.00, 60, TRUE, 20.00, FALSE),
                                                                                                                                                          (2, 'Plumavit', 'Vaso Plumavit 8oz (Pack 25)', 'Plumavit', '8 oz', 1300.00, 100, TRUE, 30.00, FALSE),
                                                                                                                                                          (2, 'Plumavit', 'Vaso Plumavit 10oz (Pack 25)', 'Plumavit', '10 oz', 1500.00, 90, TRUE, 30.00, FALSE),
                                                                                                                                                          (2, 'Corrugado', 'Vaso Corrugado 8oz (Pack 25)', 'Cartón Corrugado', '8 oz', 1800.00, 70, TRUE, 30.00, FALSE),
                                                                                                                                                          (2, 'Corrugado', 'Vaso Corrugado 12oz (Pack 25)', 'Cartón Corrugado', '12 oz', 2400.00, 65, TRUE, 30.00, FALSE);


INSERT INTO productos (id_categoria, subtipo, nombre, material, medida_capacidad, precio_base, stock, permite_extra, precio_extra, venta_paquete_100) VALUES
                                                                                                                                                          (3, 'Papel', 'Bolsa Papel 1/2 kg (100 un.)', 'Papel Kraft', '1/2 kg', 2500.00, 50, FALSE, 0.00, TRUE),
                                                                                                                                                          (3, 'Papel', 'Bolsa Papel 3 kg (100 un.)', 'Papel Kraft', '3 kg', 4200.00, 40, FALSE, 0.00, TRUE),
                                                                                                                                                          (3, 'Camiseta', 'Bolsa Camiseta 35x40 cm (Pack 100)', 'Plástico Color', '35x40 cm', 1800.00, 120, FALSE, 0.00, TRUE),
                                                                                                                                                          (3, 'Camiseta', 'Bolsa Camiseta 50x60 cm (Pack 100)', 'Plástico Color', '50x60 cm', 2900.00, 90, FALSE, 0.00, TRUE),
                                                                                                                                                          (3, 'Transparente', 'Bolsa Transparente 15x25 cm (100 un.)', 'Polietileno', '15x25 cm', 1300.00, 110, FALSE, 0.00, TRUE),
                                                                                                                                                          (3, 'Transparente', 'Bolsa Transparente 25x40 cm (100 un.)', 'Polietileno', '25x40 cm', 2400.00, 85, FALSE, 0.00, TRUE);

