package com.intiair.dao;

import com.intiair.dto.VueloDTO;
import com.intiair.util.Config;
import com.intiair.util.Conexion;
import com.intiair.util.DatosException;
import com.intiair.util.NegocioException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VueloDAO {
    static final String SELECT = "SELECT v.id,v.codigo,v.origen,v.destino,v.salida,v.duracion_min,v.precio,v.capacidad,v.asientos,"
            + "v.aeronave_id,v.puerta,v.terminal,v.estado,a.matricula,a.modelo "
            + "FROM vuelos v LEFT JOIN aeronaves a ON a.id=v.aeronave_id ";

    static VueloDTO mapear(ResultSet r) throws SQLException {
        VueloDTO v = new VueloDTO();
        v.setId(r.getInt("id"));
        v.setCodigo(r.getString("codigo"));
        v.setOrigen(r.getString("origen"));
        v.setDestino(r.getString("destino"));
        v.setSalida(r.getObject("salida", LocalDateTime.class));
        v.setDuracionMin(r.getInt("duracion_min"));
        v.setPrecio(r.getBigDecimal("precio"));
        v.setCapacidad(r.getInt("capacidad"));
        v.setAsientos(r.getInt("asientos"));
        v.setAeronaveId(r.getInt("aeronave_id"));
        v.setPuerta(r.getString("puerta"));
        v.setTerminal(r.getString("terminal"));
        v.setEstado(r.getString("estado"));
        v.setMatricula(r.getString("matricula"));
        v.setModelo(r.getString("modelo"));
        return v;
    }

    public List<VueloDTO> listar() { return consultar(SELECT + "ORDER BY v.salida DESC"); }

    public List<VueloDTO> buscar(String origen, String destino, LocalDate fecha) {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE v.salida > ? AND v.estado<>'Cancelado' ");
        List<Object> args = new ArrayList<>();
        args.add(Config.ahora());
        if (origen != null && !origen.isEmpty()) { sql.append("AND v.origen=? "); args.add(origen); }
        if (destino != null && !destino.isEmpty()) { sql.append("AND v.destino=? "); args.add(destino); }
        if (fecha != null) {
            sql.append("AND v.salida>=? AND v.salida<? ");
            args.add(fecha.atStartOfDay()); args.add(fecha.plusDays(1).atStartOfDay());
        }
        sql.append("ORDER BY v.salida LIMIT 100");
        return consultar(sql.toString(), args.toArray());
    }

    public List<VueloDTO> proximos(int limite) {
        return consultar(SELECT + "WHERE v.salida > ? AND v.estado<>'Cancelado' ORDER BY v.salida LIMIT " + limite, Config.ahora());
    }

    public List<VueloDTO> listarAdmin(String estado, String periodo) {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1=1 ");
        List<Object> args = new ArrayList<>();
        if (estado != null && !estado.isEmpty()) { sql.append("AND v.estado=? "); args.add(estado); }
        if ("futuros".equals(periodo)) { sql.append("AND v.salida>=? ORDER BY v.salida"); args.add(Config.ahora()); }
        else if ("pasados".equals(periodo)) { sql.append("AND v.salida<? ORDER BY v.salida DESC"); args.add(Config.ahora()); }
        else sql.append("ORDER BY v.salida DESC");
        sql.append(" LIMIT 300");
        return consultar(sql.toString(), args.toArray());
    }

    public VueloDTO porId(int id) {
        List<VueloDTO> l = consultar(SELECT + "WHERE v.id=?", id);
        return l.isEmpty() ? null : l.get(0);
    }

    private List<VueloDTO> consultar(String sql, Object... args) {
        List<VueloDTO> lista = new ArrayList<>();
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
            try (ResultSet r = p.executeQuery()) { while (r.next()) lista.add(mapear(r)); }
        } catch (SQLException e) { throw new DatosException("consultar vuelos", e); }
        return lista;
    }

    public Set<String> asientosOcupados(int vueloId) {
        Set<String> s = new HashSet<>();
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(
                "SELECT asiento FROM reservas WHERE vuelo_id=? AND estado='Confirmada' AND asiento IS NOT NULL")) {
            p.setInt(1, vueloId);
            try (ResultSet r = p.executeQuery()) { while (r.next()) s.add(r.getString(1)); }
        } catch (SQLException e) { throw new DatosException("asientos ocupados", e); }
        return s;
    }

    public List<String> ciudades() {
        List<String> l = new ArrayList<>();
        String sql = "SELECT origen c FROM rutas WHERE estado='Activa' UNION SELECT destino FROM rutas WHERE estado='Activa' ORDER BY c";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) l.add(r.getString(1));
        } catch (SQLException e) { throw new DatosException("ciudades", e); }
        return l;
    }

    public List<Map<String, Object>> destinosPopulares(int limite) {
        String sql = "SELECT origen, destino, MIN(precio) desde, COUNT(*) vuelos, MIN(duracion_min) dur FROM vuelos "
                + "WHERE salida > ? AND estado<>'Cancelado' AND asientos>0 GROUP BY origen, destino "
                + "ORDER BY vuelos DESC, desde LIMIT " + limite;
        List<Map<String, Object>> l = new ArrayList<>();
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setObject(1, Config.ahora());
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("origen", r.getString("origen"));
                    m.put("destino", r.getString("destino"));
                    m.put("desde", r.getBigDecimal("desde"));
                    m.put("vuelos", r.getInt("vuelos"));
                    m.put("duracion", r.getInt("dur"));
                    l.add(m);
                }
            }
        } catch (SQLException e) { throw new DatosException("destinos", e); }
        return l;
    }

    public void guardar(VueloDTO v) throws NegocioException {
        try (Connection c = Conexion.abrir()) {
            c.setAutoCommit(false);
            try {
                int capacidad; String estadoAero;
                try (PreparedStatement p = c.prepareStatement("SELECT capacidad, estado FROM aeronaves WHERE id=?")) {
                    p.setInt(1, v.getAeronaveId());
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new NegocioException("Selecciona una aeronave válida.");
                        capacidad = r.getInt(1); estadoAero = r.getString(2);
                    }
                }
                if ("Mantenimiento".equals(estadoAero)) throw new NegocioException("La aeronave está en mantenimiento y no puede asignarse.");
                LocalDateTime fin = v.getSalida().plusMinutes(v.getDuracionMin() + 45L);
                try (PreparedStatement p = c.prepareStatement("SELECT codigo FROM vuelos WHERE aeronave_id=? AND estado<>'Cancelado' AND id<>? "
                        + "AND salida < ? AND DATE_ADD(salida, INTERVAL duracion_min + 45 MINUTE) > ? LIMIT 1")) {
                    p.setInt(1, v.getAeronaveId()); p.setInt(2, v.getId()); p.setObject(3, fin); p.setObject(4, v.getSalida());
                    try (ResultSet r = p.executeQuery()) {
                        if (r.next()) throw new NegocioException("La aeronave ya está asignada al vuelo " + r.getString(1) + " en ese horario (se requieren 45 min de servicio en tierra).");
                    }
                }
                if (v.getId() == 0) {
                    String sql = "INSERT INTO vuelos(codigo,origen,destino,salida,duracion_min,precio,capacidad,asientos,aeronave_id,puerta,terminal,estado,creado) "
                            + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";
                    try (PreparedStatement p = c.prepareStatement(sql)) {
                        p.setString(1, v.getCodigo()); p.setString(2, v.getOrigen()); p.setString(3, v.getDestino());
                        p.setObject(4, v.getSalida()); p.setInt(5, v.getDuracionMin()); p.setBigDecimal(6, v.getPrecio());
                        p.setInt(7, capacidad); p.setInt(8, capacidad); p.setInt(9, v.getAeronaveId());
                        p.setString(10, v.getPuerta()); p.setString(11, v.getTerminal()); p.setString(12, v.getEstado());
                        p.setObject(13, Config.ahora());
                        p.executeUpdate();
                    }
                } else {
                    int vendidos;
                    try (PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM reservas WHERE vuelo_id=? AND estado='Confirmada'")) {
                        p.setInt(1, v.getId());
                        try (ResultSet r = p.executeQuery()) { r.next(); vendidos = r.getInt(1); }
                    }
                    if (capacidad < vendidos) throw new NegocioException("La aeronave elegida tiene " + capacidad + " asientos y el vuelo ya tiene " + vendidos + " vendidos.");
                    String sql = "UPDATE vuelos SET codigo=?,origen=?,destino=?,salida=?,duracion_min=?,precio=?,capacidad=?,asientos=?,aeronave_id=?,puerta=?,terminal=?,estado=? WHERE id=?";
                    try (PreparedStatement p = c.prepareStatement(sql)) {
                        p.setString(1, v.getCodigo()); p.setString(2, v.getOrigen()); p.setString(3, v.getDestino());
                        p.setObject(4, v.getSalida()); p.setInt(5, v.getDuracionMin()); p.setBigDecimal(6, v.getPrecio());
                        p.setInt(7, capacidad); p.setInt(8, capacidad - vendidos); p.setInt(9, v.getAeronaveId());
                        p.setString(10, v.getPuerta()); p.setString(11, v.getTerminal()); p.setString(12, v.getEstado());
                        p.setInt(13, v.getId());
                        p.executeUpdate();
                    }
                }
                c.commit();
            } catch (NegocioException e) { c.rollback(); throw e; }
            catch (SQLException e) {
                c.rollback();
                if (e.getSQLState() != null && e.getSQLState().startsWith("23")) throw new NegocioException("Ya existe un vuelo con ese código y esa fecha/hora de salida.");
                throw e;
            }
        } catch (SQLException e) { throw new DatosException("guardar vuelo", e); }
    }

    public int cancelar(int vueloId) {
        try (Connection c = Conexion.abrir()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement("SELECT capacidad FROM vuelos WHERE id=? FOR UPDATE")) {
                    p.setInt(1, vueloId);
                    try (ResultSet r = p.executeQuery()) { if (!r.next()) { c.rollback(); return 0; } }
                }
                int n;
                try (PreparedStatement p = c.prepareStatement("UPDATE reservas SET estado='Reembolsada', reembolso=total, cancelada_en=?, "
                        + "asiento_original=asiento, asiento=NULL WHERE vuelo_id=? AND estado='Confirmada'")) {
                    p.setObject(1, Config.ahora()); p.setInt(2, vueloId); n = p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE vuelos SET estado='Cancelado', asientos=capacidad WHERE id=?")) {
                    p.setInt(1, vueloId); p.executeUpdate();
                }
                c.commit();
                return n;
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) { throw new DatosException("cancelar vuelo", e); }
    }

    public List<Map<String, Object>> rutasActivas() {
        List<Map<String, Object>> l = new ArrayList<>();
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(
                "SELECT id,codigo,origen,destino,duracion_min FROM rutas WHERE estado='Activa' ORDER BY codigo"); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", r.getInt(1)); m.put("codigo", r.getString(2)); m.put("origen", r.getString(3));
                m.put("destino", r.getString(4)); m.put("duracion", r.getInt(5));
                l.add(m);
            }
        } catch (SQLException e) { throw new DatosException("rutas activas", e); }
        return l;
    }

    public List<Map<String, Object>> aeronavesAsignables() {
        List<Map<String, Object>> l = new ArrayList<>();
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(
                "SELECT id,matricula,modelo,capacidad,estado FROM aeronaves WHERE estado<>'Mantenimiento' ORDER BY matricula"); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", r.getInt(1)); m.put("matricula", r.getString(2)); m.put("modelo", r.getString(3));
                m.put("capacidad", r.getInt(4)); m.put("estado", r.getString(5));
                l.add(m);
            }
        } catch (SQLException e) { throw new DatosException("aeronaves", e); }
        return l;
    }
}
