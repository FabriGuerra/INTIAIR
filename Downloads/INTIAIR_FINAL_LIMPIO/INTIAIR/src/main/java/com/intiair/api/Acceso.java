package com.intiair.api;

import com.intiair.dto.UsuarioDTO;
import com.intiair.util.Web;
import javax.servlet.http.HttpServletRequest;

final class Acceso {
    private Acceso() { }

    static UsuarioDTO usuario(HttpServletRequest req) {
        UsuarioDTO u = Web.usuario(req);
        if (u == null) throw new ApiException(401, "Inicia sesión para usar este recurso.");
        if (!u.isActivo()) throw new ApiException(403, "Tu cuenta está desactivada.");
        return u;
    }

    static UsuarioDTO admin(HttpServletRequest req) {
        UsuarioDTO u = usuario(req);
        if (!u.isAdmin()) throw new ApiException(403, "Recurso exclusivo para administradores.");
        return u;
    }
}
