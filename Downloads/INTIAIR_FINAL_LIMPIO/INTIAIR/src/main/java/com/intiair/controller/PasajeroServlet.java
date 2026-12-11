package com.intiair.controller;

import com.intiair.dao.ReservaDAO;
import com.intiair.dao.UsuarioDAO;
import com.intiair.dto.ReservaDTO;
import com.intiair.dto.UsuarioDTO;
import com.intiair.util.Config;
import com.intiair.util.Fmt;
import com.intiair.util.NegocioException;
import com.intiair.util.Seguridad;
import com.intiair.util.Web;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/pasajero/*")
public class PasajeroServlet extends HttpServlet {
    private final ReservaDAO reservas = new ReservaDAO();
    private static final String V = "/WEB-INF/views/pasajero/";

    private static String ruta(HttpServletRequest req) { return req.getPathInfo() == null ? "" : req.getPathInfo(); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (ruta(req)) {
            case "/historial": historial(req, resp); break;
            case "/reserva": detalle(req, resp); break;
            case "/boarding-pass": boardingPass(req, resp); break;
            case "/perfil": req.setAttribute("perfil", new UsuarioDAO().porId(Web.usuario(req).getId()));
                req.getRequestDispatcher(V + "perfil.jsp").forward(req, resp); break;
            default: resp.sendRedirect(req.getContextPath() + "/pasajero/historial");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (ruta(req)) {
            case "/checkin": checkin(req, resp); break;
            case "/cancelar": cancelar(req, resp); break;
            case "/perfil": perfil(req, resp); break;
            default: resp.sendError(404);
        }
    }

    private void historial(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<String, List<ReservaDTO>> porPnr = new LinkedHashMap<>();
        for (ReservaDTO r : reservas.delUsuario(Web.usuario(req).getId()))
            porPnr.computeIfAbsent(r.getPnr() + "#" + r.getVueloId(), k -> new ArrayList<>()).add(r);
        List<List<ReservaDTO>> proximas = new ArrayList<>(), pasadas = new ArrayList<>(), canceladas = new ArrayList<>();
        for (List<ReservaDTO> g : porPnr.values()) {
            boolean activa = g.stream().anyMatch(ReservaDTO::isConfirmada);
            ReservaDTO r = g.get(0);
            if (!activa || r.isVueloCancelado()) canceladas.add(g);
            else if (r.isPasado()) pasadas.add(g);
            else proximas.add(g);
        }

        proximas.sort((a, b) -> a.get(0).getSalida().compareTo(b.get(0).getSalida()));
        req.setAttribute("proximas", proximas);
        req.setAttribute("pasadas", pasadas);
        req.setAttribute("canceladas", canceladas);
        req.getRequestDispatcher(V + "historial.jsp").forward(req, resp);
    }

    private List<ReservaDTO> ticketsDe(HttpServletRequest req) {
        String pnr = Web.texto(req, "pnr").toUpperCase();
        return pnr.matches("[A-Z0-9]{6}") ? reservas.porPnr(pnr, Web.usuario(req).getId()) : new ArrayList<>();
    }

    private void detalle(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ReservaDTO> tickets = ticketsDe(req);
        if (tickets.isEmpty()) { Web.flash(req, "error", "No encontramos esa reserva."); resp.sendRedirect(req.getContextPath() + "/pasajero/historial"); return; }
        java.math.BigDecimal suma = java.math.BigDecimal.ZERO;
        for (ReservaDTO t : tickets) if (t.isConfirmada()) suma = suma.add(t.getTotal());
        req.setAttribute("tickets", tickets);
        req.setAttribute("r0", tickets.get(0));
        req.setAttribute("totalActivo", suma);
        req.setAttribute("nueva", "1".equals(req.getParameter("nueva")));
        req.setAttribute("hayCheckinHecho", tickets.stream().anyMatch(t -> t.isConfirmada() && t.isCheckinRealizado()));
        req.setAttribute("hayBoarding", tickets.stream().anyMatch(ReservaDTO::isPuedeBoarding));
        req.getRequestDispatcher(V + "reserva.jsp").forward(req, resp);
    }

    private void boardingPass(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ReservaDTO> todos = ticketsDe(req), pases = new ArrayList<>();
        int unico = Web.entero(req, "id", 0);
        for (ReservaDTO t : todos) if (t.isPuedeBoarding() && (unico == 0 || t.getId() == unico)) pases.add(t);
        if (pases.isEmpty()) {
            Web.flash(req, "error", "El pase de abordar se habilita después de completar el check-in.");
            resp.sendRedirect(req.getContextPath() + "/pasajero/reserva?pnr=" + Web.texto(req, "pnr")); return;
        }
        req.setAttribute("pases", pases);
        req.setAttribute("pnr", pases.get(0).getPnr());
        req.getRequestDispatcher(V + "boarding-pass.jsp").forward(req, resp);
    }

    private void checkin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pnr = Web.texto(req, "pnr");
        String[] ids = req.getParameterValues("reservaId");
        int hechos = 0; String error = null;
        if (ids != null) for (String s : ids) {
            try { reservas.checkin(Integer.parseInt(s), Web.usuario(req).getId(), false); hechos++; }
            catch (NegocioException e) { error = e.getMessage(); }
            catch (NumberFormatException e) { error = "Solicitud no válida."; }
        }
        if (hechos > 0) Web.flash(req, "ok", "Check-in completado. Ya puedes ver y descargar tu pase de abordar.");
        else Web.flash(req, "error", error == null ? "Selecciona al menos un pasajero." : error);
        resp.sendRedirect(req.getContextPath() + "/pasajero/reserva?pnr=" + pnr);
    }

    private void cancelar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pnr = Web.texto(req, "pnr");
        try {
            java.math.BigDecimal reembolso = reservas.cancelar(Web.entero(req, "reservaId", 0), Web.usuario(req).getId(), false);
            Web.flash(req, "ok", "Ticket cancelado. Reembolso a tu medio de pago: S/ " + Fmt.money(reembolso) + ".");
        } catch (NegocioException e) { Web.flash(req, "error", e.getMessage()); }
        resp.sendRedirect(req.getContextPath() + "/pasajero/reserva?pnr=" + pnr);
    }

    private void perfil(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioDTO u = Web.usuario(req);
        UsuarioDAO dao = new UsuarioDAO();
        String accion = Web.texto(req, "accion");
        try {
            if ("clave".equals(accion)) {
                String nueva = req.getParameter("nueva") == null ? "" : req.getParameter("nueva");
                if (!Seguridad.claveValida(nueva)) throw new NegocioException("La nueva contraseña debe tener al menos 8 caracteres, con letras y números.");
                if (!nueva.equals(req.getParameter("nueva2"))) throw new NegocioException("Las contraseñas nuevas no coinciden.");
                dao.cambiarClave(u.getId(), req.getParameter("actual") == null ? "" : req.getParameter("actual"), nueva);
                Web.flash(req, "ok", "Contraseña actualizada correctamente.");
            } else if ("foto".equals(accion)) {
                dao.guardarFoto(u.getId(), com.intiair.util.FotoUtil.desdeDataUrl(req.getParameter("foto")));
                req.getSession().setAttribute("usuario", dao.porId(u.getId()));
                Web.flash(req, "ok", "Tu foto de perfil fue actualizada.");
            } else if ("quitarfoto".equals(accion)) {
                dao.quitarFoto(u.getId());
                req.getSession().setAttribute("usuario", dao.porId(u.getId()));
                Web.flash(req, "ok", "Quitamos tu foto de perfil.");
            } else {
                String nombre = Web.texto(req, "nombre").replaceAll("\\s+", " "), doc = Web.texto(req, "documento").toUpperCase(), tel = Web.texto(req, "telefono");
                if (nombre.length() < 3 || nombre.length() > 100 || nombre.indexOf(' ') < 0) throw new NegocioException("Ingresa tus nombres y apellidos completos.");
                if (!doc.isEmpty() && !doc.matches("[A-Z0-9]{6,12}")) throw new NegocioException("El documento debe tener entre 6 y 12 letras o números.");
                if (!tel.isEmpty() && !tel.matches("[0-9+ ]{6,20}")) throw new NegocioException("El teléfono no es válido.");
                dao.actualizarPerfil(u.getId(), nombre, doc, tel);
                req.getSession().setAttribute("usuario", dao.porId(u.getId()));
                Web.flash(req, "ok", "Tus datos fueron actualizados.");
            }
        } catch (NegocioException e) { Web.flash(req, "error", e.getMessage()); }
        resp.sendRedirect(req.getContextPath() + "/pasajero/perfil");
    }
}
