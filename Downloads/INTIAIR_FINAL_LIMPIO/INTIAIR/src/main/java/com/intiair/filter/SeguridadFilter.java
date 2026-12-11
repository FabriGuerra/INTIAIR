package com.intiair.filter;

import com.intiair.util.Config;
import com.intiair.util.Seguridad;
import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter(filterName = "SeguridadFilter", urlPatterns = "/*")
public class SeguridadFilter implements Filter {

    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse resp = (HttpServletResponse) rs;
        req.setCharacterEncoding("UTF-8");
        String rutaPeticion = req.getRequestURI().substring(req.getContextPath().length());
        if (!rutaPeticion.equals("/foto")) resp.setCharacterEncoding("UTF-8");     

        String ruta = req.getRequestURI().substring(req.getContextPath().length());
        boolean estatico = ruta.startsWith("/css/") || ruta.startsWith("/js/") || ruta.startsWith("/img/")
                || ruta.startsWith("/webjars/");                                   
        boolean api = ruta.startsWith("/api/");                                     

        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        boolean conGoogle = Config.googleActivo() && (ruta.equals("/login") || ruta.equals("/registro"));
        resp.setHeader("Content-Security-Policy", conGoogle
                ? "default-src 'self'; img-src 'self' data:; style-src 'self' 'unsafe-inline' https://accounts.google.com/gsi/style; "
                  + "script-src 'self' https://accounts.google.com/gsi/client; frame-src https://accounts.google.com/gsi/; "
                  + "connect-src 'self' https://accounts.google.com/gsi/; frame-ancestors 'none'; form-action 'self'; base-uri 'self'"
                : "default-src 'self'; img-src 'self' data:; style-src 'self' 'unsafe-inline'; "
                  + "script-src 'self'; frame-ancestors 'none'; form-action 'self'; base-uri 'self'");
        req.setAttribute("googleClientId", Config.GOOGLE_CLIENT_ID);

        if (estatico) {
            resp.setHeader("Cache-Control", "public, max-age=3600");
            chain.doFilter(rq, rs);
            return;
        }
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        resp.setHeader("Pragma", "no-cache");

        HttpSession s = req.getSession(true);
        if (s.getAttribute("csrf") == null) s.setAttribute("csrf", Seguridad.tokenCsrf());

        String metodo = req.getMethod();
        boolean modifica = !("GET".equals(metodo) || "HEAD".equals(metodo) || "OPTIONS".equals(metodo));

        if (api && modifica) {

            if (!Seguridad.iguales(req.getHeader("X-CSRF-Token"), (String) s.getAttribute("csrf"))) {
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                resp.setContentType("application/json");
                resp.getWriter().write("{\"estado\":403,\"error\":\"Falta la cabecera X-CSRF-Token o no es valida.\"}");
                return;
            }
        } else if ("POST".equals(metodo)) {

            String enviado = req.getParameter("_csrf");
            if (!Seguridad.iguales(enviado, (String) s.getAttribute("csrf"))) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Sesión expirada o formulario no válido. Recarga la página e inténtalo de nuevo.");
                return;
            }
        }
        Object flash = s.getAttribute("flash");
        if (flash != null) { req.setAttribute("flash", flash); s.removeAttribute("flash"); }
        chain.doFilter(rq, rs);
    }
}