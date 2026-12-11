package com.intiair.dao;

import com.intiair.dto.ReporteDTO;
import com.intiair.util.Conexion;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAO {
    private static final String FECHAS = " salida >= ? AND salida < ? ";

    private static String AHORA() {
        return java.time.LocalDateTime.now(com.intiair.util.Config.ZONA).withNano(0).toString().replace('T', ' ');
    }

    private static class Filtro {
        private final String origen, destino;
        Filtro(String clave) {
            String[] p = clave == null ? new String[0] : clave.split("\\|", -1);
            origen = p.length == 2 ? p[0] : null;
            destino = p.length == 2 ? p[1] : null;
        }
        boolean tieneRuta() { return origen != null && destino != null; }
        String condicion() { return tieneRuta() ? " AND origen = ? AND destino = ? " : ""; }
        void cargar(PreparedStatement st, LocalDate desde, LocalDate hasta) throws SQLException {
            st.setDate(1, Date.valueOf(desde));
            st.setDate(2, Date.valueOf(hasta.plusDays(1)));
            if (tieneRuta()) {
                st.setString(3, origen);
                st.setString(4, destino);
            }
        }
    }

    public List<ReporteDTO.RutaFiltro> listarRutas() throws SQLException {
        List<ReporteDTO.RutaFiltro> lista = new ArrayList<>();
        String sql = "SELECT DISTINCT origen, destino FROM vuelos ORDER BY origen, destino";
        try (Connection c = Conexion.abrir();
             PreparedStatement st = c.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                String origen = rs.getString("origen"), destino = rs.getString("destino");
                lista.add(new ReporteDTO.RutaFiltro(origen + "|" + destino, origen + " → " + destino));
            }
        }
        return lista;
    }

    public ReporteDTO consultar(LocalDate desde, LocalDate hasta, String ruta) throws SQLException {
        Filtro f = new Filtro(ruta);
        ReporteDTO resultado = new ReporteDTO();
        try (Connection c = Conexion.abrir()) {
            String resumen = "SELECT COALESCE(SUM(CASE WHEN salida < '" + AHORA() + "' THEN 1 ELSE 0 END),0) realizados, "
                    + "COALESCE(SUM(reservas_registradas),0) reservas, "
                    + "COALESCE(SUM(asientos_disponibles),0) libres "
                    + "FROM vw_intiair_reportes_vuelos WHERE " + FECHAS + f.condicion();
            try (PreparedStatement st = c.prepareStatement(resumen)) {
                f.cargar(st, desde, hasta);
                try (ResultSet rs = st.executeQuery()) {
                    if (rs.next()) {
                        int reservas = rs.getInt("reservas");
                        int libres = rs.getInt("libres");
                        int total = reservas + libres;
                        resultado.setVuelosRealizados(rs.getInt("realizados"));
                        resultado.setReservasConfirmadas(reservas);
                        resultado.setOcupacionPromedio(total == 0 ? 0 :
                                (int)Math.round(100.0 * reservas / total));
                    }
                }
            }
            String ventas = "SELECT COALESCE(SUM(importe),0) ventas "
                    + "FROM vw_intiair_reportes_reservas WHERE " + FECHAS + f.condicion();
            try (PreparedStatement st = c.prepareStatement(ventas)) {
                f.cargar(st, desde, hasta);
                try (ResultSet rs = st.executeQuery()) {
                    if (rs.next()) resultado.setVentasTotales(rs.getBigDecimal("ventas"));
                }
            }
            String porRuta = "SELECT codigo_ruta, origen, destino, "
                    + "SUM(reservas_registradas) reservas, SUM(asientos_disponibles) libres "
                    + "FROM vw_intiair_reportes_vuelos WHERE " + FECHAS + f.condicion()
                    + " GROUP BY codigo_ruta, origen, destino ORDER BY codigo_ruta";
            List<ReporteDTO.RutaOcupacion> ocupacion = new ArrayList<>();
            try (PreparedStatement st = c.prepareStatement(porRuta)) {
                f.cargar(st, desde, hasta);
                try (ResultSet rs = st.executeQuery()) {
                    while (rs.next()) {
                        int reservados = rs.getInt("reservas");
                        int capacidad = reservados + rs.getInt("libres");
                        int porcentaje = capacidad == 0 ? 0 :
                                (int)Math.round(100.0 * reservados / capacidad);
                        ocupacion.add(new ReporteDTO.RutaOcupacion(
                                rs.getString("codigo_ruta"), rs.getString("origen"),
                                rs.getString("destino"), Math.max(0, Math.min(100, porcentaje)), reservados));
                    }
                }
            }
            resultado.setOcupacionPorRuta(ocupacion);
            String porClase = "SELECT clase, COALESCE(SUM(importe),0) importe "
                    + "FROM vw_intiair_reportes_reservas WHERE " + FECHAS + f.condicion()
                    + " GROUP BY clase ORDER BY clase";
            BigDecimal economica = BigDecimal.ZERO, ejecutiva = BigDecimal.ZERO;
            BigDecimal premium = BigDecimal.ZERO, sinClase = BigDecimal.ZERO;
            try (PreparedStatement st = c.prepareStatement(porClase)) {
                f.cargar(st, desde, hasta);
                try (ResultSet rs = st.executeQuery()) {
                    while (rs.next()) {
                        String nombre = rs.getString("clase");
                        BigDecimal monto = rs.getBigDecimal("importe");
                        if ("Economica".equalsIgnoreCase(nombre) || "Económica".equalsIgnoreCase(nombre)) economica = economica.add(monto);
                        else if ("Ejecutiva".equalsIgnoreCase(nombre)) ejecutiva = ejecutiva.add(monto);
                        else if ("Premium".equalsIgnoreCase(nombre)) premium = premium.add(monto);
                        else sinClase = sinClase.add(monto);
                    }
                }
            }
            List<ReporteDTO.VentaClase> clases = new ArrayList<>();
            clases.add(new ReporteDTO.VentaClase("Economica", "Económica", economica));
            clases.add(new ReporteDTO.VentaClase("Ejecutiva", "Ejecutiva", ejecutiva));
            clases.add(new ReporteDTO.VentaClase("Premium", "Premium", premium));
            if (sinClase.signum() != 0) clases.add(new ReporteDTO.VentaClase("SinClase", "Sin clase", sinClase));
            resultado.setVentasPorClase(clases);
        }
        return resultado;
    }
}
