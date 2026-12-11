package com.intiair.filter;

import com.intiair.dto.UsuarioDTO;
import com.intiair.util.Web;
import java.io.IOException;
import java.net.URLEncoder;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebFilter(filterName = "AuthFilter",
        urlPatterns = {"/vuelos", "/vuelos.xhtml", "/vuelo.xhtml", "/asientos", "/checkout", "/pasajero/*", "/admin/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse resp = (HttpServletResponse) rs;
        UsuarioDTO u = Web.usuario(req);
        String ctx = req.getContextPath();
        if (u == null) {
            String destino = req.getRequestURI().substring(ctx.length())
                    + ("GET".equals(req.getMethod()) && req.getQueryString() != null ? "?" + req.getQueryString() : "");
            boolean volver = "GET".equals(req.getMethod());
            resp.sendRedirect(ctx + "/login" + (volver ? "?next=" + URLEncoder.encode(destino, "UTF-8") : ""));
            return;
        }
        if (req.getRequestURI().startsWith(ctx + "/admin") && !u.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso exclusivo para administradores.");
            return;
        }
        chain.doFilter(rq, rs);
    }
}
