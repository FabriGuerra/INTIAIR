package com.intiair.controller;

import com.intiair.dao.UsuarioDAO;
import com.intiair.dto.UsuarioDTO;
import com.intiair.util.Intentos;
import com.intiair.util.Seguridad;
import com.intiair.util.Web;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioDTO u = Web.usuario(req);
        if (u != null) { resp.sendRedirect(req.getContextPath() + (u.isAdmin() ? "/admin/panel" : "/vuelos")); return; }
        req.setAttribute("next", Web.destinoSeguro(req.getParameter("next")));
        req.setAttribute("mostrarDemo", com.intiair.util.Config.MOSTRAR_DEMO);
        req.getRequestDispatcher("/WEB-INF/views/publico/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String correo = Web.texto(req, "correo").toLowerCase();
        String clave = req.getParameter("clave") == null ? "" : req.getParameter("clave");
        String next = Web.destinoSeguro(req.getParameter("next"));
        String llave = Web.ip(req) + "|" + correo;

        long espera = Intentos.segundosBloqueado(llave);
        if (espera > 0) {
            volver(req, resp, "Demasiados intentos fallidos. Inténtalo de nuevo en " + ((espera + 59) / 60) + " minuto(s).", correo, next);
            return;
        }
        UsuarioDTO u = new UsuarioDAO().login(correo, clave);
        if (u == null) {
            Intentos.fallo(llave);
            volver(req, resp, "Correo o contraseña incorrectos.", correo, next);
            return;
        }
        if (!u.isActivo()) {
            volver(req, resp, "Tu cuenta está desactivada. Comunícate con INTI AIR.", correo, next);
            return;
        }
        Intentos.exito(llave);
        HttpSession s = req.getSession(true);
        req.changeSessionId();                       
        s.setAttribute("usuario", u);
        s.setAttribute("csrf", Seguridad.tokenCsrf());
        String ctx = req.getContextPath();
        if (u.isAdmin()) resp.sendRedirect(ctx + (next != null && next.startsWith("/admin") ? next : "/admin/panel"));
        else resp.sendRedirect(ctx + (next != null && !next.startsWith("/admin") ? next : "/vuelos"));
    }

    private void volver(HttpServletRequest req, HttpServletResponse resp, String error, String correo, String next)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        req.setAttribute("correo", correo);
        req.setAttribute("next", next);
        req.setAttribute("mostrarDemo", com.intiair.util.Config.MOSTRAR_DEMO);
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        req.getRequestDispatcher("/WEB-INF/views/publico/login.jsp").forward(req, resp);
    }
}
