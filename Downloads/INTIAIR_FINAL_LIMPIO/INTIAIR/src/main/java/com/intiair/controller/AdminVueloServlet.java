package com.intiair.controller;

import com.intiair.dao.VueloDAO;
import com.intiair.dto.VueloDTO;
import com.intiair.util.NegocioException;
import com.intiair.util.VueloValidador;
import com.intiair.util.Web;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/vuelos")
public class AdminVueloServlet extends HttpServlet {
    private final VueloDAO dao = new VueloDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String estado = Web.texto(req, "estado"), periodo = Web.texto(req, "periodo");
        if (periodo.isEmpty()) periodo = "futuros";
        req.setAttribute("vuelos", dao.listarAdmin(estado, periodo));
        req.setAttribute("rutas", dao.rutasActivas());
        req.setAttribute("aeronaves", dao.aeronavesAsignables());
        req.setAttribute("fEstado", estado);
        req.setAttribute("fPeriodo", periodo);
        req.getRequestDispatcher("/WEB-INF/views/admin/vuelos.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = Web.texto(req, "accion");
        String volver = req.getContextPath() + "/admin/vuelos";
        try {
            if ("cancelar".equals(accion)) {
                VueloDTO v = dao.porId(Web.entero(req, "id", 0));
                if (v == null) throw new NegocioException("Vuelo no encontrado.");
                int afectados = dao.cancelar(v.getId());
                Web.flash(req, "ok", "Vuelo " + v.getCodigo() + " cancelado. " + afectados + " ticket(s) reembolsados al 100 %.");
            } else if ("guardar".equals(accion)) {
                VueloDTO v = leer(req);
                boolean nuevo = v.getId() == 0;
                dao.guardar(v);
                Web.flash(req, "ok", nuevo ? "Vuelo " + v.getCodigo() + " programado correctamente." : "Vuelo " + v.getCodigo() + " actualizado.");
            } else throw new NegocioException("Acción no válida.");
        } catch (NegocioException e) { Web.flash(req, "error", e.getMessage()); }
        resp.sendRedirect(volver);
    }

    private VueloDTO leer(HttpServletRequest req) throws NegocioException {
        return VueloValidador.construir(Web.entero(req, "id", 0), Web.texto(req, "codigo"), Web.entero(req, "rutaId", 0),
                Web.texto(req, "duracion"), Web.texto(req, "salida"), Web.texto(req, "precio"), Web.entero(req, "aeronaveId", 0),
                Web.texto(req, "puerta"), Web.texto(req, "terminal"), Web.texto(req, "estado"));
    }
}
