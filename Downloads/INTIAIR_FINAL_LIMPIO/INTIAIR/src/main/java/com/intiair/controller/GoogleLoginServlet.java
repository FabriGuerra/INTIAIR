package com.intiair.controller;

import com.intiair.dao.UsuarioDAO;
import com.intiair.dto.UsuarioDTO;
import com.intiair.util.FotoUtil;
import com.intiair.util.GoogleAuth;
import com.intiair.util.Intentos;
import com.intiair.util.Json;
import com.intiair.util.NegocioException;
import com.intiair.util.Web;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/login/google")
public class GoogleLoginServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(GoogleLoginServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        String llave = "google|" + Web.ip(req);
        if (Intentos.segundosBloqueado(llave) > 0) { error(resp, 429, "Demasiados intentos. Inténtalo de nuevo en unos minutos."); return; }
        try {
            GoogleAuth.Perfil g = GoogleAuth.verificar(req.getParameter("credential"));
            UsuarioDAO dao = new UsuarioDAO();
            UsuarioDAO.ResultadoGoogle r = dao.porGoogle(g);
            UsuarioDTO u = r.usuario;
            if (!u.isActivo()) { error(resp, 403, "Tu cuenta está desactivada. Comunícate con INTI AIR."); return; }

            if (!u.isTieneFoto() && g.fotoUrl != null) {
                try {
                    byte[] bruta = GoogleAuth.descargarFoto(g.fotoUrl);
                    if (bruta != null) { dao.guardarFoto(u.getId(), FotoUtil.normalizar(bruta)); u = dao.porId(u.getId()); }
                } catch (NegocioException | RuntimeException e) { LOG.log(Level.INFO, "Foto de Google omitida: " + e.getMessage()); }
            }
            Intentos.exito(llave);
            Web.iniciarSesion(req, u);
            if (r.nuevo) Web.flash(req, "ok", "¡Bienvenido a INTI AIR, " + u.getPrimerNombre() + "! Creamos tu cuenta con tus datos de Google.");
            String destino = req.getContextPath() + Web.inicioPara(u, Web.destinoSeguro(req.getParameter("next")));
            resp.getWriter().write("{\"ok\":true,\"redirect\":\"" + Json.escapar(destino) + "\"}");
        } catch (NegocioException e) {
            Intentos.fallo(llave);
            error(resp, 401, e.getMessage());
        }
    }

    private void error(HttpServletResponse resp, int estado, String mensaje) throws IOException {
        resp.setStatus(estado);
        resp.getWriter().write("{\"ok\":false,\"error\":\"" + Json.escapar(mensaje) + "\"}");
    }
}
