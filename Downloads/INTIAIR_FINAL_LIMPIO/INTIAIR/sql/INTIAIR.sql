SET @accion_intiair = 'INSTALAR';

SET NAMES utf8mb4;
USE `intiair_final`;

DELIMITER $$
DROP PROCEDURE IF EXISTS intiair_ejecutar_sql_unificado$$
CREATE PROCEDURE intiair_ejecutar_sql_unificado(IN p_accion VARCHAR(20))
SQL SECURITY INVOKER
principal: BEGIN
    DECLARE hora_lima DATETIME;
    DECLARE modo_seguro_original INT DEFAULT 0;
    DECLARE en_transaccion BOOLEAN DEFAULT FALSE;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        IF en_transaccion THEN
            ROLLBACK;
        END IF;
        SET SESSION sql_safe_updates = modo_seguro_original;
        RESIGNAL;
    END;

    SET modo_seguro_original = @@SESSION.sql_safe_updates;

    IF p_accion = 'INSTALAR' THEN
        IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'intiair_final') THEN
            SELECT 'Instalación omitida. intiair_final ya contiene tablas o vistas. Se conservaron sus datos.' AS resultado;
            LEAVE principal;
        END IF;

        CREATE TABLE usuarios (
            id            INT AUTO_INCREMENT PRIMARY KEY,
            nombre        VARCHAR(100) NOT NULL,
            correo        VARCHAR(100) NOT NULL UNIQUE,
            clave         VARCHAR(255) NOT NULL,
            rol           VARCHAR(20)  NOT NULL DEFAULT 'PASAJERO',
            documento     VARCHAR(12)  NULL,
            telefono      VARCHAR(20)  NULL,
            activo        TINYINT(1)   NOT NULL DEFAULT 1,
            creado        DATETIME     NOT NULL,
            ultimo_acceso DATETIME     NULL,
            google_id     VARCHAR(40)  NULL,                      
            foto          MEDIUMBLOB   NULL,                      
            foto_ver      BIGINT       NOT NULL DEFAULT 0,        
            INDEX idx_usuarios_rol (rol),
            UNIQUE KEY uq_usuarios_google (google_id)
        ) ENGINE=InnoDB;

        CREATE TABLE recuperaciones (
            id          INT AUTO_INCREMENT PRIMARY KEY,
            usuario_id  INT         NOT NULL,
            sal         VARCHAR(32) NOT NULL,
            codigo_hash CHAR(64)    NOT NULL,
            creado      DATETIME    NOT NULL,
            expira      DATETIME    NOT NULL,
            intentos    INT         NOT NULL DEFAULT 0,
            INDEX idx_recuperaciones_usuario (usuario_id),
            CONSTRAINT fk_recuperacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
        ) ENGINE=InnoDB;

        CREATE TABLE aeropuertos (
            iata   CHAR(3) PRIMARY KEY,
            ciudad VARCHAR(60) NOT NULL UNIQUE,
            nombre VARCHAR(120) NOT NULL,
            pais   VARCHAR(40) NOT NULL
        ) ENGINE=InnoDB;

        CREATE TABLE aeronaves (
            id          INT AUTO_INCREMENT PRIMARY KEY,
            matricula   VARCHAR(30)  NOT NULL UNIQUE,
            modelo      VARCHAR(100) NOT NULL,
            capacidad   INT          NOT NULL,
            estado      VARCHAR(30)  NOT NULL DEFAULT 'Disponible',
            actualizado TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
        ) ENGINE=InnoDB;

        CREATE TABLE rutas (
            id           INT AUTO_INCREMENT PRIMARY KEY,
            codigo       VARCHAR(20) NOT NULL UNIQUE,
            origen       VARCHAR(60) NOT NULL,
            destino      VARCHAR(60) NOT NULL,
            duracion_min INT         NOT NULL DEFAULT 90,
            estado       VARCHAR(20) NOT NULL DEFAULT 'Activa'
        ) ENGINE=InnoDB;

        CREATE TABLE vuelos (
            id           INT AUTO_INCREMENT PRIMARY KEY,
            codigo       VARCHAR(10)   NOT NULL,
            origen       VARCHAR(60)   NOT NULL,
            destino      VARCHAR(60)   NOT NULL,
            salida       DATETIME      NOT NULL,
            duracion_min INT           NOT NULL DEFAULT 90,
            precio       DECIMAL(10,2) NOT NULL,
            capacidad    INT           NOT NULL,
            asientos     INT           NOT NULL,              
            aeronave_id  INT           NULL,
            puerta       VARCHAR(6)    NULL,
            terminal     VARCHAR(4)    NULL,
            estado       VARCHAR(20)   NOT NULL DEFAULT 'Programado',   
            creado       DATETIME      NULL,
            UNIQUE KEY uq_vuelo_codigo_salida (codigo, salida),
            INDEX idx_vuelos_salida (salida),
            INDEX idx_vuelos_ruta (origen, destino),
            CONSTRAINT fk_vuelo_aeronave FOREIGN KEY (aeronave_id) REFERENCES aeronaves(id)
        ) ENGINE=InnoDB;

        CREATE TABLE reservas (
            id                 INT AUTO_INCREMENT PRIMARY KEY,
            pnr                CHAR(6)       NOT NULL,              
            ticket             VARCHAR(16)   NOT NULL UNIQUE,       
            usuario_id         INT           NOT NULL,              
            vuelo_id           INT           NOT NULL,
            fecha              DATETIME      NOT NULL,
            asiento            VARCHAR(4)    NULL,
            asiento_original   VARCHAR(4)    NULL,                  
            clase              VARCHAR(20)   NOT NULL,
            total              DECIMAL(10,2) NOT NULL,
            checkin_estado     VARCHAR(20)   NOT NULL DEFAULT 'Pendiente',
            estado             VARCHAR(20)   NOT NULL DEFAULT 'Confirmada',  
            pasajero_nombre    VARCHAR(100)  NOT NULL,
            pasajero_documento VARCHAR(12)   NULL,
            metodo_pago        VARCHAR(30)   NULL,
            tarjeta_ult4       CHAR(4)       NULL,
            reembolso          DECIMAL(10,2) NOT NULL DEFAULT 0,
            cancelada_en       DATETIME      NULL,
            UNIQUE KEY uq_reserva_vuelo_asiento (vuelo_id, asiento),
            INDEX idx_reservas_pnr (pnr),
            INDEX idx_reservas_usuario (usuario_id),
            INDEX idx_reservas_fecha (fecha),
            CONSTRAINT fk_reserva_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
            CONSTRAINT fk_reserva_vuelo   FOREIGN KEY (vuelo_id)   REFERENCES vuelos(id)
        ) ENGINE=InnoDB;

        CREATE OR REPLACE VIEW vw_intiair_reportes_vuelos AS
        SELECT
            v.id AS vuelo_id,
            v.codigo AS codigo_vuelo,
            v.origen,
            v.destino,
            v.salida,
            v.asientos AS asientos_disponibles,
            COUNT(r.id) AS reservas_registradas,
            v.capacidad AS capacidad_base_estimada,
            COALESCE((SELECT MIN(rt.codigo) FROM rutas rt WHERE rt.origen = v.origen AND rt.destino = v.destino),
                     CONCAT(UPPER(LEFT(v.origen,3)),'-',UPPER(LEFT(v.destino,3)))) AS codigo_ruta
        FROM vuelos v
        LEFT JOIN reservas r ON r.vuelo_id = v.id AND r.estado = 'Confirmada'
        WHERE v.estado <> 'Cancelado'
        GROUP BY v.id, v.codigo, v.origen, v.destino, v.salida, v.asientos, v.capacidad;

        CREATE OR REPLACE VIEW vw_intiair_reportes_reservas AS
        SELECT
            r.id AS reserva_id,
            r.fecha AS fecha_reserva,
            r.vuelo_id,
            v.codigo AS codigo_vuelo,
            v.origen,
            v.destino,
            v.salida,
            COALESCE(NULLIF(TRIM(r.clase), ''), 'Sin clase') AS clase,
            COALESCE(r.total, 0.00) AS importe
        FROM reservas r
        INNER JOIN vuelos v ON v.id = r.vuelo_id
        WHERE r.estado = 'Confirmada';

        START TRANSACTION;
        SET en_transaccion = TRUE;
        SET hora_lima = UTC_TIMESTAMP() - INTERVAL 5 HOUR;
        INSERT INTO aeropuertos (iata, ciudad, nombre, pais) VALUES
        ('LIM','Lima','Aeropuerto Internacional Jorge Chávez','Perú'),
        ('CUZ','Cusco','Aeropuerto Internacional Alejandro Velasco Astete','Perú'),
        ('AQP','Arequipa','Aeropuerto Internacional Rodríguez Ballón','Perú'),
        ('PIU','Piura','Aeropuerto Capitán FAP Guillermo Concha Iberico','Perú'),
        ('IQT','Iquitos','Aeropuerto Internacional Coronel FAP Francisco Secada Vignetta','Perú'),
        ('TRU','Trujillo','Aeropuerto Internacional Carlos Martínez de Pinillos','Perú'),
        ('TPP','Tarapoto','Aeropuerto Internacional Cadete FAP Guillermo del Castillo Paredes','Perú'),
        ('BOG','Bogotá','Aeropuerto Internacional El Dorado','Colombia'),
        ('SCL','Santiago','Aeropuerto Internacional Arturo Merino Benítez','Chile'),
        ('UIO','Quito','Aeropuerto Internacional Mariscal Sucre','Ecuador');

        INSERT INTO usuarios (nombre, correo, clave, rol, documento, telefono, activo, creado) VALUES
        ('Administrador INTI AIR','admin@intiair.com','pbkdf2$120000$oNBRCeJIhTXoYlbhXt2/hA==$GQ3g5B6qdZ2+4z+Rf4IJ7CbAsbPc/tfi6DFpeVY4tic=','ADMIN',NULL,'+51 1 555 0100',1, hora_lima);

        INSERT INTO aeronaves (matricula, modelo, capacidad, estado) VALUES
        ('OB-2101','Airbus A320',180,'Disponible'),
        ('OB-2102','Airbus A319',144,'Disponible'),
        ('OB-2103','Airbus A320',180,'Disponible'),
        ('OB-2104','Airbus A319',144,'Mantenimiento'),
        ('OB-2105','Airbus A320neo',186,'Disponible'),
        ('OB-2106','Airbus A319',144,'Disponible');

        INSERT INTO rutas (codigo, origen, destino, duracion_min, estado) VALUES
        ('LIM-CUZ','Lima','Cusco',85,'Activa'),     ('CUZ-LIM','Cusco','Lima',85,'Activa'),
        ('LIM-AQP','Lima','Arequipa',100,'Activa'), ('AQP-LIM','Arequipa','Lima',100,'Activa'),
        ('LIM-PIU','Lima','Piura',105,'Activa'),    ('PIU-LIM','Piura','Lima',105,'Activa'),
        ('LIM-BOG','Lima','Bogotá',195,'Activa'),   ('BOG-LIM','Bogotá','Lima',195,'Activa'),
        ('LIM-IQT','Lima','Iquitos',120,'Activa'),
        ('LIM-TRU','Lima','Trujillo',70,'Activa'),
        ('LIM-TPP','Lima','Tarapoto',90,'Activa'),
        ('LIM-SCL','Lima','Santiago',210,'Activa'),
        ('LIM-UIO','Lima','Quito',150,'Inactiva');
        COMMIT;
        SET en_transaccion = FALSE;

    ELSEIF p_accion = 'MIGRAR' THEN
        IF NOT EXISTS (SELECT 1 FROM information_schema.tables
                       WHERE table_schema = 'intiair_final' AND table_name = 'usuarios') THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Se requiere una instalación previa de INTI AIR para migrar.';
        END IF;
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                       WHERE table_schema = 'intiair_final' AND table_name = 'usuarios'
                         AND column_name = 'google_id') THEN
            ALTER TABLE usuarios ADD COLUMN google_id VARCHAR(40) NULL;
        END IF;

        IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                       WHERE table_schema = 'intiair_final' AND table_name = 'usuarios'
                         AND column_name = 'foto') THEN
            ALTER TABLE usuarios ADD COLUMN foto MEDIUMBLOB NULL;
        END IF;

        IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                       WHERE table_schema = 'intiair_final' AND table_name = 'usuarios'
                         AND column_name = 'foto_ver') THEN
            ALTER TABLE usuarios ADD COLUMN foto_ver BIGINT NOT NULL DEFAULT 0;
        END IF;

        IF NOT EXISTS (SELECT 1 FROM information_schema.statistics
                       WHERE table_schema = 'intiair_final' AND table_name = 'usuarios'
                         AND index_name = 'uq_usuarios_google') THEN
            ALTER TABLE usuarios ADD UNIQUE KEY uq_usuarios_google (google_id);
        END IF;

        CREATE TABLE IF NOT EXISTS recuperaciones (
            id          INT AUTO_INCREMENT PRIMARY KEY,
            usuario_id  INT         NOT NULL,
            sal         VARCHAR(32) NOT NULL,
            codigo_hash CHAR(64)    NOT NULL,
            creado      DATETIME    NOT NULL,
            expira      DATETIME    NOT NULL,
            intentos    INT         NOT NULL DEFAULT 0,
            INDEX idx_recuperaciones_usuario (usuario_id),
            CONSTRAINT fk_recuperacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
        ) ENGINE=InnoDB;

    ELSEIF p_accion = 'REINICIAR' THEN
        SET SESSION sql_safe_updates = 0;
        START TRANSACTION;
        SET en_transaccion = TRUE;
        DELETE FROM reservas;
        DELETE FROM vuelos;

        DELETE FROM usuarios WHERE rol <> 'ADMIN';
        UPDATE aeronaves SET estado = 'Disponible' WHERE estado = 'En vuelo';
        COMMIT;
        SET en_transaccion = FALSE;
        SET SESSION sql_safe_updates = modo_seguro_original;

        ALTER TABLE reservas AUTO_INCREMENT = 1;
        ALTER TABLE vuelos AUTO_INCREMENT = 1;
        ALTER TABLE usuarios AUTO_INCREMENT = 1;
    ELSE
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Acción desconocida. Usa INSTALAR, MIGRAR o REINICIAR.';
    END IF;

    SELECT CONCAT(p_accion, ' completado') AS resultado,
           (SELECT COUNT(*) FROM usuarios) AS usuarios,
           (SELECT COUNT(*) FROM vuelos) AS vuelos,
           (SELECT COUNT(*) FROM reservas) AS reservas;
END$$
DELIMITER ;

CALL intiair_ejecutar_sql_unificado(@accion_intiair);
DROP PROCEDURE IF EXISTS intiair_ejecutar_sql_unificado;
