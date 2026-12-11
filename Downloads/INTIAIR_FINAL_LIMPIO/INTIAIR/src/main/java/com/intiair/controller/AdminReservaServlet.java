package com.intiair.controller;

import com.intiair.dao.ReservaDAO;
import com.intiair.util.Fmt;
import com.intiair.util.NegocioException;
import com.intiair.util.Web;
import java.io.IOException;
import java.math.BigDecimal;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/reservas")
public class AdminReservaServlet extends HttpServlet {
    private final ReservaDAO dao = new ReservaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = Web.texto(req, "q"), estado = Web.texto(req, "estado");
        req.setAttribute("reservas", dao.buscarAdmin(q, estado));
        req.setAttribute("q", q);
        req.setAttribute("fEstado", estado);
        req.getRequestDispatcher("/WEB-INF/views/admin/reservas.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Web.entero(req, "reservaId", 0);
        try {
            if ("cancelar".equals(Web.texto(req, "accion"))) {
                BigDecimal r = dao.cancelar(id, 0, true);
                Web.flash(req, "ok", "Ticket cancelado. Reembolso total: S/ " + Fmt.money(r) + ".");
            } else if ("checkin".equals(Web.texto(req, "accion"))) {
                dao.checkin(id, 0, true);
                Web.flash(req, "ok", "Check-in registrado en mostrador.");
            } else throw new NegocioException("Acción no válida.");
        } catch (NegocioException e) { Web.flash(req, "error", e.getMessage()); }
        String q = Web.texto(req, "q"), estado = Web.texto(req, "estado");
        resp.sendRedirect(req.getContextPath() + "/admin/reservas?q=" + java.net.URLEncoder.encode(q, "UTF-8") + "&estado=" + java.net.URLEncoder.encode(estado, "UTF-8"));
    }
}
