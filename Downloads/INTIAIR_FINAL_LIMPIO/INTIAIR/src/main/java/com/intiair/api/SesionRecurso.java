package com.intiair.api;

import com.intiair.dto.UsuarioDTO;
import com.intiair.util.Web;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

@Path("sesion")
@Produces(MediaType.APPLICATION_JSON)
public class SesionRecurso {
    @Context private HttpServletRequest req;

    @GET
    public Map<String, Object> sesion() {
        Map<String, Object> r = new LinkedHashMap<>();
        UsuarioDTO u = Web.usuario(req);
        r.put("autenticado", u != null);
        if (u != null) {
            r.put("id", u.getId());
            r.put("nombre", u.getNombre());
            r.put("correo", u.getCorreo());
            r.put("rol", u.isAdmin() ? "ADMIN" : "PASAJERO");
        }
        HttpSession s = req.getSession(true);
        r.put("csrf", s.getAttribute("csrf"));
        return r;
    }
}
