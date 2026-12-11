package com.intiair.controller;

import com.intiair.dao.PanelDAO;
import com.intiair.dao.ReservaDAO;
import com.intiair.dao.VueloDAO;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/panel")
public class AdminPanelServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        PanelDAO dao = new PanelDAO();
        List<List<String>> serie = dao.ventasPorDia(14);
        req.setAttribute("k", dao.indicadores());
        req.setAttribute("etiquetas", String.join(",", serie.get(0)));
        req.setAttribute("valores", String.join(",", serie.get(1)));
        req.setAttribute("topRutas", dao.topRutas(5));
        req.setAttribute("proximos", new VueloDAO().proximos(7));
        List<com.intiair.dto.ReservaDTO> recientes = new ReservaDAO().buscarAdmin("", "");
        req.setAttribute("recientes", recientes.size() > 8 ? recientes.subList(0, 8) : recientes);
        req.getRequestDispatcher("/WEB-INF/views/admin/panel.jsp").forward(req, resp);
    }
}
