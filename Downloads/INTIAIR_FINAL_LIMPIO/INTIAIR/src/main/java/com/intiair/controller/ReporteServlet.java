package com.intiair.controller;

import com.intiair.dao.ReporteDAO;
import com.intiair.dto.ReporteDTO;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/reportes")
public class ReporteServlet extends HttpServlet {

    private final ReporteDAO dao = new ReporteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        LocalDate hoy = LocalDate.now(com.intiair.util.Config.ZONA);
        LocalDate desde, hasta;
        try {
            desde = req.getParameter("desde") == null || req.getParameter("desde").isEmpty()
                    ? hoy.withDayOfMonth(1) : LocalDate.parse(req.getParameter("desde"));
            hasta = req.getParameter("hasta") == null || req.getParameter("hasta").isEmpty()
                    ? hoy.withDayOfMonth(hoy.lengthOfMonth()) : LocalDate.parse(req.getParameter("hasta"));
            if (hasta.isBefore(desde) || hasta.getYear() >= 9999) {
                throw new IllegalArgumentException("La fecha Hasta debe ser igual o posterior a Desde.");
            }
        } catch (DateTimeParseException | IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Fechas incorrectas: selecciona un rango válido.");
            return;
        }
        String ruta = req.getParameter("ruta");
        if (ruta == null || ruta.isEmpty()) {
            ruta = "";
        }
        try {
            List<ReporteDTO.RutaFiltro> rutas = dao.listarRutas();
            boolean valida = ruta.isEmpty();
            for (ReporteDTO.RutaFiltro opcion : rutas) {
                if (opcion.getClave().equals(ruta)) {
                    valida = true;
                }
            }
            if (!valida) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "La ruta solicitada no existe.");
                return;
            }
            ReporteDTO datos = dao.consultar(desde, hasta, ruta);
            if ("csv".equalsIgnoreCase(req.getParameter("export"))) {
                exportarCSV(resp, datos, desde, hasta, ruta);
                return;
            }
            req.setAttribute("reporte", datos);
            req.setAttribute("rutasFiltro", rutas);
            req.setAttribute("desde", desde.toString());
            req.setAttribute("hasta", hasta.toString());
            req.setAttribute("rutaElegida", ruta);
            req.getRequestDispatcher("/WEB-INF/views/admin/reportes.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error al consultar reportes. Verifica que la base de datos se instaló con sql/INTIAIR_BASE_DATOS_COMPLETA.sql", e);
        }
    }

    private static void exportarCSV(HttpServletResponse resp, ReporteDTO r,
            LocalDate desde, LocalDate hasta, String ruta) throws IOException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"INTIAIR_reportes_"
                + desde + "_" + hasta + ".csv\"");
        try (PrintWriter out = resp.getWriter()) {
            out.print('\ufeff');
            escribir(out, "INTI AIR", "Reportes de ocupación y ventas");
            escribir(out, "Desde", desde.toString());
            escribir(out, "Hasta", hasta.toString());
            escribir(out, "Ruta", ruta.isEmpty() ? "Todas" : ruta.replace("|", " → "));
            out.println();
            escribir(out, "Indicador", "Valor");
            escribir(out, "Vuelos con salida pasada", Integer.toString(r.getVuelosRealizados()));
            escribir(out, "Ocupación promedio (%)", Integer.toString(r.getOcupacionPromedio()));
            escribir(out, "Tickets vendidos", Integer.toString(r.getReservasConfirmadas()));
            escribir(out, "Ventas confirmadas (S/)", r.getVentasTotales().toPlainString());
            out.println();
            escribir(out, "Ruta", "Origen", "Destino", "Ocupación (%)", "Reservas");
            for (ReporteDTO.RutaOcupacion fila : r.getOcupacionPorRuta()) {
                escribir(out, fila.getCodigo(), fila.getOrigen(), fila.getDestino(),
                        Integer.toString(fila.getPorcentaje()), Integer.toString(fila.getReservas()));
            }
            out.println();
            escribir(out, "Clase", "Ventas (S/)");
            for (ReporteDTO.VentaClase fila : r.getVentasPorClase()) {
                escribir(out, fila.getNombre(), fila.getImporte().toPlainString());
            }
            out.println();
            escribir(out, "Nota", "Todas las fechas se filtran por salida del vuelo. "
                    + "Solo se cuentan tickets en estado Confirmada; los cancelados y reembolsados no suman.");
        }
    }

    private static void escribir(PrintWriter out, String... celdas) {
        for (int i = 0; i < celdas.length; i++) {
            if (i > 0) {
                out.print(';');
            }
            String s = celdas[i] == null ? "" : celdas[i];
            if (s.matches("(?s)^\\s*[=+@-].*")) {
                s = "'" + s;
            }
            out.print('"' + s.replace("\"", "\"\"") + '"');
        }
        out.println();
    }
}
