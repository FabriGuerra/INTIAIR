package com.intiair.dao;

import com.intiair.dto.UsuarioDTO;
import com.intiair.util.Conexion;
import com.intiair.util.DatosException;
import com.intiair.util.NegocioException;
import com.intiair.util.Seguridad;
import com.intiair.util.Config;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private static final String COLS = "id,nombre,correo,rol,documento,telefono,activo,creado,ultimo_acceso,foto_ver,"
            + "(google_id IS NOT NULL) AS es_google,(clave NOT LIKE 'pbkdf2$%') AS sin_clave";

    private static final String CLAVE_GOOGLE = "!google";

    private UsuarioDTO mapear(ResultSet r) throws SQLException {
        UsuarioDTO u = new UsuarioDTO();
        u.setId(r.getInt("id"));
        u.setNombre(r.getString("nombre"));
        u.setCorreo(r.getString("correo"));
        u.setRol(r.getString("rol"));
        u.setDocumento(r.getString("documento"));
        u.setTelefono(r.getString("telefono"));
        u.setActivo(r.getInt("activo") == 1);
        u.setCreado(r.getObject("creado", LocalDateTime.class));
        u.setUltimoAcceso(r.getObject("ultimo_acceso", LocalDateTime.class));
        u.setFotoVer(r.getLong("foto_ver"));
        u.setGoogle(r.getInt("es_google") == 1);
        u.setSinClave(r.getInt("sin_clave") == 1);
        return u;
    }

    public UsuarioDTO login(String correo, String clave) {
        String sql = "SELECT " + COLS + ",clave FROM usuarios WHERE correo=?";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, correo == null ? "" : correo.trim().toLowerCase());
            try (ResultSet r = p.executeQuery()) {
                if (!r.next() || !Seguridad.verificar(clave, r.getString("clave"))) return null;
                UsuarioDTO u = mapear(r);
                if (u.isActivo()) {
                    try (PreparedStatement up = c.prepareStatement("UPDATE usuarios SET ultimo_acceso=? WHERE id=?")) {
                        up.setObject(1, Config.ahora());
                        up.setInt(2, u.getId());
                        up.executeUpdate();
                    }
                }
                return u;
            }
        } catch (SQLException e) { throw new DatosException("login", e); }
    }

    public UsuarioDTO porId(int id) {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement("SELECT " + COLS + " FROM usuarios WHERE id=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) { return r.next() ? mapear(r) : null; }
        } catch (SQLException e) { throw new DatosException("porId", e); }
    }

    public UsuarioDTO registrar(String nombre, String correo, String clave, String documento, String telefono) throws NegocioException {
        String sql = "INSERT INTO usuarios(nombre,correo,clave,rol,documento,telefono,activo,creado) VALUES(?,?,?,'PASAJERO',?,?,1,?)";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, nombre);
            p.setString(2, correo.toLowerCase());
            p.setString(3, Seguridad.hash(clave));
            p.setString(4, documento.isEmpty() ? null : documento);
            p.setString(5, telefono.isEmpty() ? null : telefono);
            p.setObject(6, Config.ahora());
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) { k.next(); return porId(k.getInt(1)); }
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) throw new NegocioException("Ya existe una cuenta con ese correo.");
            throw new DatosException("registrar", e);
        }
    }

    public void actualizarPerfil(int id, String nombre, String documento, String telefono) {
        String sql = "UPDATE usuarios SET nombre=?, documento=?, telefono=? WHERE id=?";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, nombre);
            p.setString(2, documento.isEmpty() ? null : documento);
            p.setString(3, telefono.isEmpty() ? null : telefono);
            p.setInt(4, id);
            p.executeUpdate();
        } catch (SQLException e) { throw new DatosException("actualizarPerfil", e); }
    }

    public void cambiarClave(int id, String actual, String nueva) throws NegocioException {
        try (Connection c = Conexion.abrir()) {
            String hash;
            try (PreparedStatement p = c.prepareStatement("SELECT clave FROM usuarios WHERE id=?")) {
                p.setInt(1, id);
                try (ResultSet r = p.executeQuery()) { hash = r.next() ? r.getString(1) : null; }
            }
            if (hash == null) throw new NegocioException("Usuario no encontrado.");
            boolean tieneClave = hash.startsWith("pbkdf2$");       
            if (tieneClave && !Seguridad.verificar(actual, hash)) throw new NegocioException("La contraseña actual no es correcta.");
            asignarClave(c, id, nueva);
        } catch (SQLException e) { throw new DatosException("cambiarClave", e); }
    }

    public void restablecerClave(int id, String nueva) {
        try (Connection c = Conexion.abrir()) { asignarClave(c, id, nueva); }
        catch (SQLException e) { throw new DatosException("restablecerClave", e); }
    }

    private void asignarClave(Connection c, int id, String nueva) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("UPDATE usuarios SET clave=? WHERE id=?")) {
            p.setString(1, Seguridad.hash(nueva));
            p.setInt(2, id);
            p.executeUpdate();
        }
    }

    public List<UsuarioDTO> listar(String q, String rol) {
        StringBuilder sql = new StringBuilder("SELECT " + COLS + " FROM usuarios WHERE 1=1");
        List<String> args = new ArrayList<>();
        if (q != null && !q.isEmpty()) {
            sql.append(" AND (nombre LIKE ? OR correo LIKE ? OR documento LIKE ?)");
            String like = "%" + q + "%";
            args.add(like); args.add(like); args.add(like);
        }
        if (rol != null && !rol.isEmpty()) { sql.append(" AND rol=?"); args.add(rol); }
        sql.append(" ORDER BY creado DESC, id DESC LIMIT 300");
        List<UsuarioDTO> lista = new ArrayList<>();
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < args.size(); i++) p.setString(i + 1, args.get(i));
            try (ResultSet r = p.executeQuery()) { while (r.next()) lista.add(mapear(r)); }
        } catch (SQLException e) { throw new DatosException("listar usuarios", e); }
        return lista;
    }

    public void cambiarEstado(int id, boolean activo) { actualizar("UPDATE usuarios SET activo=? WHERE id=?", activo ? 1 : 0, id); }
    public void cambiarRol(int id, String rol) {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement("UPDATE usuarios SET rol=? WHERE id=?")) {
            p.setString(1, rol); p.setInt(2, id); p.executeUpdate();
        } catch (SQLException e) { throw new DatosException("cambiarRol", e); }
    }
    private void actualizar(String sql, int a, int b) {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, a); p.setInt(2, b); p.executeUpdate();
        } catch (SQLException e) { throw new DatosException("actualizar usuario", e); }
    }
    public int contarAdminsActivos() {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM usuarios WHERE rol='ADMIN' AND activo=1");
             ResultSet r = p.executeQuery()) { r.next(); return r.getInt(1); }
        catch (SQLException e) { throw new DatosException("contar admins", e); }
    }

    public void guardarFoto(int id, byte[] jpeg) {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement("UPDATE usuarios SET foto=?, foto_ver=? WHERE id=?")) {
            p.setBytes(1, jpeg);
            p.setLong(2, System.currentTimeMillis());
            p.setInt(3, id);
            p.executeUpdate();
        } catch (SQLException e) { throw new DatosException("guardarFoto", e); }
    }

    public void quitarFoto(int id) {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement("UPDATE usuarios SET foto=NULL, foto_ver=0 WHERE id=?")) {
            p.setInt(1, id);
            p.executeUpdate();
        } catch (SQLException e) { throw new DatosException("quitarFoto", e); }
    }

    public byte[] obtenerFoto(int id) {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement("SELECT foto FROM usuarios WHERE id=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) { return r.next() ? r.getBytes(1) : null; }
        } catch (SQLException e) { throw new DatosException("obtenerFoto", e); }
    }

    public static final class ResultadoGoogle {
        public final UsuarioDTO usuario;
        public final boolean nuevo;
        ResultadoGoogle(UsuarioDTO usuario, boolean nuevo) { this.usuario = usuario; this.nuevo = nuevo; }
    }

    public ResultadoGoogle porGoogle(com.intiair.util.GoogleAuth.Perfil g) throws NegocioException {
        try (Connection c = Conexion.abrir()) {
            Integer id = idPor(c, "SELECT id FROM usuarios WHERE google_id=?", g.sub);
            boolean nuevo = false;
            if (id == null) {
                try (PreparedStatement p = c.prepareStatement("SELECT id, google_id FROM usuarios WHERE correo=?")) {
                    p.setString(1, g.correo);
                    try (ResultSet r = p.executeQuery()) {
                        if (r.next()) {
                            id = r.getInt(1);
                            String otro = r.getString(2);
                            if (otro != null && !otro.equals(g.sub)) throw new NegocioException("Ese correo ya está vinculado a otra cuenta de Google.");
                        }
                    }
                }
                if (id != null) {
                    try (PreparedStatement p = c.prepareStatement("UPDATE usuarios SET google_id=? WHERE id=?")) {
                        p.setString(1, g.sub); p.setInt(2, id); p.executeUpdate();
                    }
                } else {
                    try (PreparedStatement p = c.prepareStatement(
                            "INSERT INTO usuarios(nombre,correo,clave,rol,activo,creado,google_id) VALUES(?,?,?,'PASAJERO',1,?,?)",
                            java.sql.Statement.RETURN_GENERATED_KEYS)) {
                        p.setString(1, g.nombre); p.setString(2, g.correo); p.setString(3, CLAVE_GOOGLE);
                        p.setObject(4, Config.ahora()); p.setString(5, g.sub);
                        p.executeUpdate();
                        try (ResultSet k = p.getGeneratedKeys()) { k.next(); id = k.getInt(1); }
                        nuevo = true;
                    } catch (SQLException e) {
                        if (e.getSQLState() == null || !e.getSQLState().startsWith("23")) throw e;
                        id = idPor(c, "SELECT id FROM usuarios WHERE correo=?", g.correo);      
                        if (id == null) throw e;
                    }
                }
            }
            try (PreparedStatement p = c.prepareStatement("UPDATE usuarios SET ultimo_acceso=? WHERE id=? AND activo=1")) {
                p.setObject(1, Config.ahora()); p.setInt(2, id); p.executeUpdate();
            }
            return new ResultadoGoogle(porId(id), nuevo);
        } catch (SQLException e) { throw new DatosException("porGoogle", e); }
    }

    private Integer idPor(Connection c, String sql, String arg) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, arg);
            try (ResultSet r = p.executeQuery()) { return r.next() ? r.getInt(1) : null; }
        }
    }
}
