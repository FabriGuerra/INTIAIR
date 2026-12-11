package com.intiair.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class MigracionBD implements ServletContextListener {
    private static final Logger LOG = Logger.getLogger(MigracionBD.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent e) {
        try { ejecutar(); }
        catch (Exception ex) { LOG.log(Level.SEVERE, "No se pudo actualizar la base de datos (¿está MySQL encendido y creada la base 'intiair'?)", ex); }
    }

    public static void ejecutar() throws SQLException {
        try (Connection c = Conexion.abrir()) {
            paso("columna usuarios.google_id", () -> columna(c, "google_id", "VARCHAR(40) NULL"));
            paso("columna usuarios.foto", () -> columna(c, "foto", "MEDIUMBLOB NULL"));
            paso("columna usuarios.foto_ver", () -> columna(c, "foto_ver", "BIGINT NOT NULL DEFAULT 0"));
            paso("índice único de google_id", () -> {
                if (!existeIndice(c, "uq_usuarios_google"))
                    try (Statement s = c.createStatement()) { s.executeUpdate("ALTER TABLE usuarios ADD UNIQUE KEY uq_usuarios_google (google_id)"); }
            });
            paso("tabla recuperaciones", () -> {
                try (Statement s = c.createStatement()) {
                    s.executeUpdate("CREATE TABLE IF NOT EXISTS recuperaciones ("
                            + "id INT AUTO_INCREMENT PRIMARY KEY,"
                            + "usuario_id INT NOT NULL,"
                            + "sal VARCHAR(32) NOT NULL,"
                            + "codigo_hash CHAR(64) NOT NULL,"
                            + "creado DATETIME NOT NULL,"
                            + "expira DATETIME NOT NULL,"
                            + "intentos INT NOT NULL DEFAULT 0,"
                            + "INDEX idx_recuperaciones_usuario (usuario_id),"
                            + "CONSTRAINT fk_recuperacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE"
                            + ") ENGINE=InnoDB");
                }
            });
        }
    }

    private interface Paso { void ejecutar() throws SQLException; }

    private static void paso(String nombre, Paso p) {
        try { p.ejecutar(); }
        catch (SQLException e) { LOG.log(Level.SEVERE, "Migración: falló el paso '" + nombre + "'", e); }
    }

    private static void columna(Connection c, String nombre, String definicion) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='usuarios' AND COLUMN_NAME=?")) {
            p.setString(1, nombre);
            try (ResultSet r = p.executeQuery()) { r.next(); if (r.getInt(1) > 0) return; }
        }
        try (Statement s = c.createStatement()) { s.executeUpdate("ALTER TABLE usuarios ADD COLUMN " + nombre + " " + definicion); }
        LOG.info("Base de datos actualizada: columna usuarios." + nombre);
    }

    private static boolean existeIndice(Connection c, String indice) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='usuarios' AND INDEX_NAME=?")) {
            p.setString(1, indice);
            try (ResultSet r = p.executeQuery()) { r.next(); return r.getInt(1) > 0; }
        }
    }
}
