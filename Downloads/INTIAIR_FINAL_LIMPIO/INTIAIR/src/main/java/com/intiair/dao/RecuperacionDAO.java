package com.intiair.dao;

import com.intiair.util.Config;
import com.intiair.util.Conexion;
import com.intiair.util.DatosException;
import com.intiair.util.NegocioException;
import com.intiair.util.Seguridad;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class RecuperacionDAO {
    public static final int VIGENCIA_MIN = 10;
    public static final int MAX_INTENTOS = 5;
    public static final int ESPERA_REENVIO_SEG = 60;

    public static final class Codigo {
        public final String codigo, nombre, correo;
        Codigo(String codigo, String nombre, String correo) { this.codigo = codigo; this.nombre = nombre; this.correo = correo; }
    }

    private static String hash(String sal, String codigo, int usuarioId) { return Seguridad.sha256Hex(sal + ":" + codigo + ":" + usuarioId); }

    public Codigo crear(String correo) {
        LocalDateTime ahora = Config.ahora();
        try (Connection c = Conexion.abrir()) {
            int id; String nombre;
            try (PreparedStatement p = c.prepareStatement("SELECT id, nombre FROM usuarios WHERE correo=? AND activo=1")) {
                p.setString(1, correo);
                try (ResultSet r = p.executeQuery()) {
                    if (!r.next()) return null;
                    id = r.getInt(1); nombre = r.getString(2);
                }
            }
            try (PreparedStatement p = c.prepareStatement("SELECT MAX(creado) FROM recuperaciones WHERE usuario_id=?")) {
                p.setInt(1, id);
                try (ResultSet r = p.executeQuery()) {
                    if (r.next() && r.getObject(1, LocalDateTime.class) != null
                            && r.getObject(1, LocalDateTime.class).plusSeconds(ESPERA_REENVIO_SEG).isAfter(ahora)) return null;
                }
            }
            try (PreparedStatement p = c.prepareStatement("DELETE FROM recuperaciones WHERE usuario_id=? OR expira<?")) {
                p.setInt(1, id); p.setObject(2, ahora); p.executeUpdate();
            }
            String codigo = Seguridad.codigoNumerico(6), sal = Seguridad.saltHex(16);
            try (PreparedStatement p = c.prepareStatement("INSERT INTO recuperaciones(usuario_id,sal,codigo_hash,creado,expira,intentos) VALUES(?,?,?,?,?,0)")) {
                p.setInt(1, id); p.setString(2, sal); p.setString(3, hash(sal, codigo, id));
                p.setObject(4, ahora); p.setObject(5, ahora.plusMinutes(VIGENCIA_MIN));
                p.executeUpdate();
            }
            return new Codigo(codigo, nombre, correo);
        } catch (SQLException e) { throw new DatosException("crear código de recuperación", e); }
    }

    public int verificar(String correo, String codigo) throws NegocioException {
        final String generico = "El código no es correcto o ya venció. Revisa tu correo o pide uno nuevo.";
        LocalDateTime ahora = Config.ahora();
        try (Connection c = Conexion.abrir()) {
            int rid, uid, intentos; String sal, h; LocalDateTime expira;
            String sql = "SELECT r.id, r.usuario_id, r.sal, r.codigo_hash, r.expira, r.intentos FROM recuperaciones r "
                    + "JOIN usuarios u ON u.id=r.usuario_id WHERE u.correo=? AND u.activo=1 ORDER BY r.id DESC LIMIT 1";
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1, correo);
                try (ResultSet r = p.executeQuery()) {
                    if (!r.next()) throw new NegocioException(generico);
                    rid = r.getInt(1); uid = r.getInt(2); sal = r.getString(3); h = r.getString(4);
                    expira = r.getObject(5, LocalDateTime.class); intentos = r.getInt(6);
                }
            }
            if (!expira.isAfter(ahora) || intentos >= MAX_INTENTOS) { borrar(c, rid); throw new NegocioException(generico); }
            if (!Seguridad.iguales(h, hash(sal, codigo, uid))) {
                if (intentos + 1 >= MAX_INTENTOS) borrar(c, rid);
                else try (PreparedStatement p = c.prepareStatement("UPDATE recuperaciones SET intentos=intentos+1 WHERE id=?")) { p.setInt(1, rid); p.executeUpdate(); }
                throw new NegocioException(generico);
            }
            try (PreparedStatement p = c.prepareStatement("DELETE FROM recuperaciones WHERE usuario_id=?")) { p.setInt(1, uid); p.executeUpdate(); }
            return uid;
        } catch (SQLException e) { throw new DatosException("verificar código de recuperación", e); }
    }

    private void borrar(Connection c, int rid) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("DELETE FROM recuperaciones WHERE id=?")) { p.setInt(1, rid); p.executeUpdate(); }
    }
}
