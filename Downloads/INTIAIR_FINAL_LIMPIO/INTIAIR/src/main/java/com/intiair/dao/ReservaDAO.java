package com.intiair.dao;

import com.intiair.dto.ItemReservaDTO;
import com.intiair.dto.ReservaDTO;
import com.intiair.util.Cabina;
import com.intiair.util.Config;
import com.intiair.util.Conexion;
import com.intiair.util.DatosException;
import com.intiair.util.NegocioException;
import com.intiair.util.Seguridad;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {

    private static final String SELECT =
            "SELECT r.id,r.pnr,r.ticket,r.usuario_id,r.vuelo_id,r.fecha,COALESCE(r.asiento,r.asiento_original) asiento,r.clase,r.total,"
            + "r.checkin_estado,r.estado,r.pasajero_nombre,r.pasajero_documento,r.metodo_pago,r.tarjeta_ult4,r.reembolso,r.cancelada_en,"
            + "v.codigo codigo_vuelo,v.origen,v.destino,v.salida,v.duracion_min,v.puerta,v.terminal,v.estado estado_vuelo,"
            + "u.nombre usuario_nombre,u.correo usuario_correo "
            + "FROM reservas r JOIN vuelos v ON v.id=r.vuelo_id JOIN usuarios u ON u.id=r.usuario_id ";

    private ReservaDTO mapear(ResultSet r) throws SQLException {
        ReservaDTO d = new ReservaDTO();
        d.setId(r.getInt("id"));
        d.setPnr(r.getString("pnr"));
        d.setTicket(r.getString("ticket"));
        d.setUsuarioId(r.getInt("usuario_id"));
        d.setVueloId(r.getInt("vuelo_id"));
        d.setFecha(r.getObject("fecha", LocalDateTime.class));
        d.setAsiento(r.getString("asiento"));
        d.setClase(r.getString("clase"));
        d.setTotal(r.getBigDecimal("total") == null ? BigDecimal.ZERO : r.getBigDecimal("total"));
        d.setCheckinEstado(r.getString("checkin_estado"));
        d.setEstado(r.getString("estado"));
        d.setPasajeroNombre(r.getString("pasajero_nombre"));
        d.setPasajeroDocumento(r.getString("pasajero_documento"));
        d.setMetodoPago(r.getString("metodo_pago"));
        d.setTarjetaUlt4(r.getString("tarjeta_ult4"));
        BigDecimal reemb = r.getBigDecimal("reembolso");
        d.setReembolso(reemb == null ? BigDecimal.ZERO : reemb);
        d.setCanceladaEn(r.getObject("cancelada_en", LocalDateTime.class));
        d.setCodigoVuelo(r.getString("codigo_vuelo"));
        d.setOrigen(r.getString("origen"));
        d.setDestino(r.getString("destino"));
        d.setSalida(r.getObject("salida", LocalDateTime.class));
        d.setDuracionMin(r.getInt("duracion_min"));
        d.setPuerta(r.getString("puerta"));
        d.setTerminal(r.getString("terminal"));
        d.setEstadoVuelo(r.getString("estado_vuelo"));
        d.setUsuarioNombre(r.getString("usuario_nombre"));
        d.setUsuarioCorreo(r.getString("usuario_correo"));
        return d;
    }

    private List<ReservaDTO> consultar(String sql, Object... args) {
        List<ReservaDTO> l = new ArrayList<>();
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
            try (ResultSet r = p.executeQuery()) { while (r.next()) l.add(mapear(r)); }
        } catch (SQLException e) { throw new DatosException("consultar reservas", e); }
        return l;
    }

    public List<ReservaDTO> delUsuario(int usuarioId) {
        return consultar(SELECT + "WHERE r.usuario_id=? ORDER BY v.salida DESC, r.id", usuarioId);
    }

    public List<ReservaDTO> porPnr(String pnr, int usuarioId) {
        return usuarioId == 0 ? consultar(SELECT + "WHERE r.pnr=? ORDER BY r.id", pnr)
                : consultar(SELECT + "WHERE r.pnr=? AND r.usuario_id=? ORDER BY r.id", pnr, usuarioId);
    }
    public ReservaDTO porId(int id, int usuarioId) {
        List<ReservaDTO> l = usuarioId == 0 ? consultar(SELECT + "WHERE r.id=?", id)
                : consultar(SELECT + "WHERE r.id=? AND r.usuario_id=?", id, usuarioId);
        return l.isEmpty() ? null : l.get(0);
    }
    public List<ReservaDTO> buscarAdmin(String q, String estado) {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1=1 ");
        List<Object> args = new ArrayList<>();
        if (q != null && !q.isEmpty()) {
            sql.append("AND (r.pnr LIKE ? OR r.ticket LIKE ? OR r.pasajero_nombre LIKE ? OR u.correo LIKE ? OR v.codigo LIKE ?) ");
            String like = "%" + q + "%";
            for (int i = 0; i < 5; i++) args.add(like);
        }
        if (estado != null && !estado.isEmpty()) { sql.append("AND r.estado=? "); args.add(estado); }
        sql.append("ORDER BY r.fecha DESC, r.id DESC LIMIT 300");
        return consultar(sql.toString(), args.toArray());
    }

    public String crear(int usuarioId, int vueloId, List<ItemReservaDTO> items, String metodoPago, String ult4) throws NegocioException {
        if (items == null || items.isEmpty()) throw new NegocioException("No hay asientos seleccionados.");
        try (Connection c = Conexion.abrir()) {
            c.setAutoCommit(false);
            try {
                int capacidad, disponibles; BigDecimal precio; LocalDateTime salida; String estado;
                try (PreparedStatement p = c.prepareStatement("SELECT capacidad,asientos,precio,salida,estado FROM vuelos WHERE id=? FOR UPDATE")) {
                    p.setInt(1, vueloId);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new NegocioException("El vuelo ya no existe.");
                        capacidad = r.getInt(1); disponibles = r.getInt(2); precio = r.getBigDecimal(3);
                        salida = r.getObject(4, LocalDateTime.class); estado = r.getString(5);
                    }
                }
                LocalDateTime ahora = Config.ahora();
                if ("Cancelado".equals(estado)) throw new NegocioException("Este vuelo fue cancelado.");
                if (!ahora.isBefore(salida.minusMinutes(Config.VENTA_CIERRE_MIN))) throw new NegocioException("La venta de este vuelo ya cerró.");
                if (disponibles < items.size()) throw new NegocioException("No quedan asientos suficientes en este vuelo.");

                for (ItemReservaDTO it : items) {
                    if (!Cabina.existe(it.asiento, capacidad)) throw new NegocioException("El asiento " + it.asiento + " no existe en esta aeronave.");
                    try (PreparedStatement p = c.prepareStatement("SELECT 1 FROM reservas WHERE vuelo_id=? AND asiento=? AND estado='Confirmada'")) {
                        p.setInt(1, vueloId); p.setString(2, it.asiento);
                        try (ResultSet r = p.executeQuery()) {
                            if (r.next()) throw new NegocioException("El asiento " + it.asiento + " acaba de ser ocupado. Elige otro.");
                        }
                    }
                    it.clase = Cabina.clasePorFila(Cabina.fila(it.asiento));
                    it.precio = Cabina.precio(precio, it.clase);
                }
                String pnr = Seguridad.generarPnr();
                String sql = "INSERT INTO reservas(pnr,ticket,usuario_id,vuelo_id,fecha,asiento,clase,total,checkin_estado,estado,"
                        + "pasajero_nombre,pasajero_documento,metodo_pago,tarjeta_ult4) VALUES(?,?,?,?,?,?,?,?,'Pendiente','Confirmada',?,?,?,?)";
                for (ItemReservaDTO it : items) {
                    boolean insertado = false;
                    for (int intento = 0; intento < 4 && !insertado; intento++) {
                        try (PreparedStatement p = c.prepareStatement(sql)) {
                            p.setString(1, pnr); p.setString(2, Seguridad.generarTicket()); p.setInt(3, usuarioId); p.setInt(4, vueloId);
                            p.setObject(5, ahora); p.setString(6, it.asiento); p.setString(7, it.clase); p.setBigDecimal(8, it.precio);
                            p.setString(9, it.nombre); p.setString(10, it.documento); p.setString(11, metodoPago); p.setString(12, ult4);
                            p.executeUpdate(); insertado = true;
                        } catch (SQLException e) {

                            if (e.getSQLState() == null || !e.getSQLState().startsWith("23") || intento == 3) throw e;
                        }
                    }
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE vuelos SET asientos=asientos-? WHERE id=?")) {
                    p.setInt(1, items.size()); p.setInt(2, vueloId); p.executeUpdate();
                }
                c.commit();
                return pnr;
            } catch (NegocioException e) { c.rollback(); throw e; }
            catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) { throw new DatosException("crear reserva", e); }
    }

    public void checkin(int reservaId, int usuarioId, boolean admin) throws NegocioException {
        ReservaDTO r = porId(reservaId, admin ? 0 : usuarioId);
        if (r == null) throw new NegocioException("Reserva no encontrada.");
        if (!r.isConfirmada()) throw new NegocioException("La reserva no está activa.");
        if (r.isVueloCancelado()) throw new NegocioException("El vuelo fue cancelado.");
        if (r.isCheckinRealizado()) return;
        if (!admin && !r.isCheckinAbierto()) throw new NegocioException("El check-in no está disponible en este momento.");
        cambiarCheckin(reservaId, "Realizado");
    }
    public void cambiarCheckin(int reservaId, String estado) {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement("UPDATE reservas SET checkin_estado=? WHERE id=? AND estado='Confirmada'")) {
            p.setString(1, estado); p.setInt(2, reservaId); p.executeUpdate();
        } catch (SQLException e) { throw new DatosException("check-in", e); }
    }

    public BigDecimal cancelar(int reservaId, int usuarioId, boolean admin) throws NegocioException {
        ReservaDTO previa = porId(reservaId, admin ? 0 : usuarioId);
        if (previa == null) throw new NegocioException("Reserva no encontrada.");
        try (Connection c = Conexion.abrir()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement("SELECT id FROM vuelos WHERE id=? FOR UPDATE")) {
                    p.setInt(1, previa.getVueloId()); p.executeQuery().close();
                }
                String estado; String asiento; BigDecimal total; LocalDateTime salida;
                try (PreparedStatement p = c.prepareStatement("SELECT r.estado,r.asiento,r.total,v.salida FROM reservas r JOIN vuelos v ON v.id=r.vuelo_id WHERE r.id=? FOR UPDATE")) {
                    p.setInt(1, reservaId);
                    try (ResultSet r = p.executeQuery()) {
                        r.next(); estado = r.getString(1); asiento = r.getString(2); total = r.getBigDecimal(3); salida = r.getObject(4, LocalDateTime.class);
                    }
                }
                LocalDateTime ahora = Config.ahora();
                if (!"Confirmada".equals(estado)) throw new NegocioException("La reserva ya no está activa.");
                if (admin ? !ahora.isBefore(salida) : !ahora.isBefore(salida.minusHours(Config.CANCELACION_LIMITE_HORAS)))
                    throw new NegocioException("Ya no es posible cancelar este ticket (límite: " + Config.CANCELACION_LIMITE_HORAS + " horas antes de la salida).");
                BigDecimal pct = admin ? BigDecimal.ONE : new BigDecimal(ahora.isBefore(salida.minusHours(24)) ? "0.90" : "0.50");
                BigDecimal reembolso = total.multiply(pct).setScale(2, RoundingMode.HALF_UP);
                try (PreparedStatement p = c.prepareStatement("UPDATE reservas SET estado='Cancelada', reembolso=?, cancelada_en=?, asiento_original=asiento, asiento=NULL WHERE id=?")) {
                    p.setBigDecimal(1, reembolso); p.setObject(2, ahora); p.setInt(3, reservaId); p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE vuelos SET asientos=LEAST(capacidad, asientos+1) WHERE id=?")) {
                    p.setInt(1, previa.getVueloId()); p.executeUpdate();
                }
                c.commit();
                return reembolso;
            } catch (NegocioException e) { c.rollback(); throw e; }
            catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) { throw new DatosException("cancelar reserva", e); }
    }

    public List<ReservaDTO> manifiesto(int vueloId) {
        return consultar(SELECT + "WHERE r.vuelo_id=? AND r.estado='Confirmada' ORDER BY r.pasajero_nombre, r.id", vueloId);
    }
    public void actualizarDocumento(int reservaId, int vueloId, String documento) throws NegocioException {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement("UPDATE reservas SET pasajero_documento=? WHERE id=? AND vuelo_id=?")) {
            p.setString(1, documento); p.setInt(2, reservaId); p.setInt(3, vueloId);
            if (p.executeUpdate() == 0) throw new NegocioException("Reserva no encontrada.");
        } catch (SQLException e) { throw new DatosException("documento", e); }
    }
}
