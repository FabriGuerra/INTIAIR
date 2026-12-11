package com.intiair.util;

import com.intiair.dto.UsuarioDTO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public final class Web {
    private Web() { }

    public static UsuarioDTO usuario(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (UsuarioDTO) s.getAttribute("usuario");
    }

    public static void flash(HttpServletRequest req, String tipo, String mensaje) {
        req.getSession(true).setAttribute("flash", new String[]{tipo, mensaje});
    }
    public static int entero(HttpServletRequest req, String nombre, int defecto) {
        try { return Integer.parseInt(req.getParameter(nombre).trim()); }
        catch (RuntimeException e) { return defecto; }
    }
    public static String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    public static String destinoSeguro(String next) {
        if (next != null && next.startsWith("/") && !next.startsWith("//") && !next.contains("\\")
                && !next.contains("\r") && !next.contains("\n")) return next;
        return null;
    }
    public static String ip(HttpServletRequest req) { return req.getRemoteAddr(); }

    public static void iniciarSesion(HttpServletRequest req, UsuarioDTO u) {
        HttpSession s = req.getSession(true);
        req.changeSessionId();
        s.removeAttribute("rec_correo");
        s.removeAttribute("rec_uid");
        s.setAttribute("usuario", u);
        s.setAttribute("csrf", Seguridad.tokenCsrf());
    }

    public static String inicioPara(UsuarioDTO u, String next) {
        if (u.isAdmin()) return next != null && next.startsWith("/admin") ? next : "/admin/panel";
        return next != null && !next.startsWith("/admin") ? next : "/vuelos";
    }
}
