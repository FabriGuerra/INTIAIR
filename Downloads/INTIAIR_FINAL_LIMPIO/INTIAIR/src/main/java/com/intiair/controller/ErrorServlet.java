package com.intiair.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/error")
public class ErrorServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer codigo = (Integer) req.getAttribute("javax.servlet.error.status_code");
        Throwable t = (Throwable) req.getAttribute("javax.servlet.error.exception");
        String incidente = Long.toString(System.currentTimeMillis(), 36).toUpperCase();
        if (t != null) getServletContext().log("[INCIDENTE " + incidente + "] Error no controlado en " + req.getAttribute("javax.servlet.error.request_uri"), t);
        if (codigo == null) codigo = t != null ? 500 : 404;
        String mensaje = (String) req.getAttribute("javax.servlet.error.message");
        String titulo, texto;
        switch (codigo) {
            case 403: titulo = "Acceso denegado"; texto = mensaje != null && !mensaje.isEmpty() && !mensaje.startsWith("Forbidden") ? mensaje : "No tienes permiso para ver esta página."; break;
            case 404: titulo = "Página no encontrada"; texto = "El vuelo que buscas no está en esta ruta. Revisa la dirección o vuelve al inicio."; break;
            case 400: titulo = "Solicitud no válida"; texto = mensaje != null && !mensaje.isEmpty() && !mensaje.startsWith("Bad Request") ? mensaje : "No pudimos procesar la solicitud."; break;
            default: titulo = "Turbulencia inesperada"; texto = "Ocurrió un problema en el sistema. Ya fue registrado; inténtalo de nuevo en unos minutos."; codigo = 500;
        }
        req.setAttribute("codigoError", codigo);
        req.setAttribute("incidente", incidente);
        com.intiair.dto.UsuarioDTO u = com.intiair.util.Web.usuario(req);
        if (t != null && u != null && u.isAdmin()) {      
            StringBuilder d = new StringBuilder();
            for (Throwable c = t; c != null && d.length() < 1500; c = c.getCause() == c ? null : c.getCause())
                d.append(c.getClass().getSimpleName()).append(": ").append(c.getMessage()).append("\n");
            req.setAttribute("detalleError", d.toString());
            req.setAttribute("rutaError", req.getAttribute("javax.servlet.error.request_uri"));
        }
        req.setAttribute("tituloError", titulo);
        req.setAttribute("textoError", texto);
        resp.setStatus(codigo);
        req.getRequestDispatcher("/WEB-INF/views/publico/error.jsp").forward(req, resp);
    }
}
