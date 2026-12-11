package com.intiair.dao;

import com.intiair.util.Config;
import com.intiair.util.Conexion;
import com.intiair.util.DatosException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PanelDAO {

    private BigDecimal decimal(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
            try (ResultSet r = p.executeQuery()) { return r.next() && r.getBigDecimal(1) != null ? r.getBigDecimal(1) : BigDecimal.ZERO; }
        }
    }

    public Map<String, Object> indicadores() {
        Map<String, Object> k = new LinkedHashMap<>();
        LocalDateTime ahora = Config.ahora();
        LocalDateTime inicioHoy = ahora.toLocalDate().atStartOfDay();
        LocalDateTime inicioMes = ahora.toLocalDate().withDayOfMonth(1).atStartOfDay();
        try (Connection c = Conexion.abrir()) {
            k.put("ventasTotal", decimal(c, "SELECT SUM(total) FROM reservas WHERE estado='Confirmada'"));
            k.put("ventasMes", decimal(c, "SELECT SUM(total) FROM reservas WHERE estado='Confirmada' AND fecha>=?", inicioMes));
            k.put("reservasHoy", decimal(c, "SELECT COUNT(*) FROM reservas WHERE estado='Confirmada' AND fecha>=?", inicioHoy).intValue());
            k.put("ticketsActivos", decimal(c, "SELECT COUNT(*) FROM reservas r JOIN vuelos v ON v.id=r.vuelo_id WHERE r.estado='Confirmada' AND v.salida>?", ahora).intValue());
            k.put("vuelosSemana", decimal(c, "SELECT COUNT(*) FROM vuelos WHERE estado<>'Cancelado' AND salida>? AND salida<?", ahora, ahora.plusDays(7)).intValue());
            k.put("ocupacionProx", decimal(c, "SELECT ROUND(100*SUM(capacidad-asientos)/NULLIF(SUM(capacidad),0)) FROM vuelos WHERE estado<>'Cancelado' AND salida>? AND salida<?", ahora, ahora.plusDays(14)).intValue());
            k.put("pasajeros", decimal(c, "SELECT COUNT(*) FROM usuarios WHERE rol='PASAJERO' AND activo=1").intValue());
            k.put("cancelaciones", decimal(c, "SELECT COUNT(*) FROM reservas WHERE estado<>'Confirmada' AND cancelada_en>=?", ahora.minusDays(30)).intValue());
            k.put("checkinsPendientes", decimal(c, "SELECT COUNT(*) FROM reservas r JOIN vuelos v ON v.id=r.vuelo_id WHERE r.estado='Confirmada' AND r.checkin_estado='Pendiente' AND v.salida>? AND v.salida<?", ahora, ahora.plusHours(Config.CHECKIN_APERTURA_HORAS)).intValue());
            Map<String, Integer> flota = new LinkedHashMap<>();
            flota.put("Disponible", 0); flota.put("En vuelo", 0); flota.put("Mantenimiento", 0);
            try (PreparedStatement p = c.prepareStatement("SELECT estado, COUNT(*) FROM aeronaves GROUP BY estado"); ResultSet r = p.executeQuery()) {
                while (r.next()) flota.put(r.getString(1), r.getInt(2));
            }
            k.put("flota", flota);
        } catch (SQLException e) { throw new DatosException("indicadores", e); }
        return k;
    }

    public List<List<String>> ventasPorDia(int dias) {
        LocalDate hoy = Config.ahora().toLocalDate();
        LocalDate desde = hoy.minusDays(dias - 1L);
        Map<LocalDate, BigDecimal> m = new LinkedHashMap<>();
        for (int i = 0; i < dias; i++) m.put(desde.plusDays(i), BigDecimal.ZERO);
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(
                "SELECT DATE(fecha) d, SUM(total) FROM reservas WHERE estado='Confirmada' AND fecha>=? GROUP BY DATE(fecha)")) {
            p.setObject(1, desde.atStartOfDay());
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) m.put(r.getObject(1, LocalDate.class), r.getBigDecimal(2));
            }
        } catch (SQLException e) { throw new DatosException("ventas por día", e); }
        List<String> et = new ArrayList<>(), val = new ArrayList<>();
        for (Map.Entry<LocalDate, BigDecimal> e : m.entrySet()) {
            et.add(e.getKey().getDayOfMonth() + "/" + e.getKey().getMonthValue());
            val.add(e.getValue().setScale(0, java.math.RoundingMode.HALF_UP).toPlainString());
        }
        List<List<String>> out = new ArrayList<>();
        out.add(et); out.add(val);
        return out;
    }

    public List<Map<String, Object>> topRutas(int limite) {
        List<Map<String, Object>> l = new ArrayList<>();
        String sql = "SELECT v.origen, v.destino, COUNT(*) tickets, SUM(r.total) ingresos FROM reservas r JOIN vuelos v ON v.id=r.vuelo_id "
                + "WHERE r.estado='Confirmada' GROUP BY v.origen, v.destino ORDER BY ingresos DESC LIMIT " + limite;
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("origen", r.getString(1)); m.put("destino", r.getString(2));
                m.put("tickets", r.getInt(3)); m.put("ingresos", r.getBigDecimal(4));
                l.add(m);
            }
        } catch (SQLException e) { throw new DatosException("top rutas", e); }
        return l;
    }
}
