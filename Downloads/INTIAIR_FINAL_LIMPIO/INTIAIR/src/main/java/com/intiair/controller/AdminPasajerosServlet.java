package com.intiair.controller;

import com.intiair.dao.ReservaDAO;
import com.intiair.dao.VueloDAO;
import com.intiair.dto.ReservaDTO;
import com.intiair.dto.VueloDTO;
import com.intiair.util.Aeropuertos;
import com.intiair.util.NegocioException;
import com.intiair.util.Web;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/pasajeros-vuelo")
public class AdminPasajerosServlet extends HttpServlet {
    private final ReservaDAO reservas = new ReservaDAO();
    private final VueloDAO vuelos = new VueloDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate fecha = null;
        String f = Web.texto(req, "fecha");
        try { if (!f.isEmpty()) fecha = LocalDate.parse(f); } catch (DateTimeParseException e) { resp.sendError(400, "Fecha no válida"); return; }
        int id = Web.entero(req, "vueloId", 0);

        List<VueloDTO> lista = new ArrayList<>();
        for (VueloDTO v : vuelos.listar()) if (fecha == null || v.getSalida().toLocalDate().equals(fecha)) lista.add(v);
        VueloDTO sel = id > 0 ? vuelos.porId(id) : null;
        if (id > 0 && sel == null) { resp.sendError(404, "Vuelo no encontrado"); return; }
        List<ReservaDTO> pasajeros = sel == null ? new ArrayList<>() : reservas.manifiesto(sel.getId());

        if ("csv".equals(req.getParameter("export"))) {
            if (sel == null) { resp.sendError(400, "Selecciona un vuelo para exportar"); return; }
            exportar(resp, sel, pasajeros);
            return;
        }
        int checkin = 0;
        for (ReservaDTO p : pasajeros) if (p.isCheckinRealizado()) checkin++;
        req.setAttribute("listaVuelos", lista);
        req.setAttribute("vueloSeleccionado", sel);
        req.setAttribute("listaPasajeros", pasajeros);
        req.setAttribute("totalPasajeros", pasajeros.size());
        req.setAttribute("totalCheckin", checkin);
        req.getRequestDispatcher("/WEB-INF/views/admin/pasajeros-vuelo.jsp").forward(req, resp);
    }

    private void exportar(HttpServletResponse resp, VueloDTO v, List<ReservaDTO> pasajeros) throws IOException {
        resp.setContentType("text/csv;charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=INTIAIR_pasajeros_" + v.getCodigo() + ".csv");
        try (PrintWriter out = resp.getWriter()) {
            out.print('\ufeff');
            out.println("Nro;Pasajero;Documento;Clase;Asiento;Reserva;Ticket;Check-in");
            int n = 1;
            for (ReservaDTO p : pasajeros) {
                String[] campos = {String.valueOf(n++), p.getPasajeroNombre(), p.getPasajeroDocumento() == null ? "" : p.getPasajeroDocumento(),
                    p.getClaseNombre(), p.getAsiento(), p.getPnr(), p.getTicket(), p.getCheckinEstado()};
                for (int i = 0; i < campos.length; i++) {
                    if (i > 0) out.print(';');
                    String s = campos[i] == null ? "" : campos[i];
                    if (s.matches("(?s)^\\s*[=+@-].*")) s = "'" + s;   
                    out.print('"' + s.replace("\r", " ").replace("\n", " ").replace("\"", "\"\"") + '"');
                }
                out.println();
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int vueloId = Web.entero(req, "vueloId", 0), reservaId = Web.entero(req, "reservaId", 0);
        String accion = Web.texto(req, "accion");
        try {
            if (vueloId <= 0 || reservaId <= 0) throw new NegocioException("Solicitud no válida.");
            if ("checkin".equals(accion)) {
                String estado = Web.texto(req, "estado");
                if (!"Pendiente".equals(estado) && !"Realizado".equals(estado)) throw new NegocioException("Estado de check-in no válido.");
                ReservaDTO r = reservas.porId(reservaId, 0);
                if (r == null || r.getVueloId() != vueloId) throw new NegocioException("Reserva no encontrada.");
                reservas.cambiarCheckin(reservaId, estado);
                Web.flash(req, "ok", "Check-in actualizado.");
            } else if ("documento".equals(accion)) {
                String doc = Web.texto(req, "documento").toUpperCase();
                if (!doc.matches("[A-Z0-9]{6,12}")) throw new NegocioException("El documento debe tener entre 6 y 12 letras o números.");
                reservas.actualizarDocumento(reservaId, vueloId, doc);
                Web.flash(req, "ok", "Documento registrado.");
            } else throw new NegocioException("Acción no válida.");
        } catch (NegocioException e) { Web.flash(req, "error", e.getMessage()); }
        String fecha = Web.texto(req, "fecha");
        resp.sendRedirect(req.getContextPath() + "/admin/pasajeros-vuelo?vueloId=" + vueloId
                + (fecha.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") ? "&fecha=" + fecha : ""));
    }
}
