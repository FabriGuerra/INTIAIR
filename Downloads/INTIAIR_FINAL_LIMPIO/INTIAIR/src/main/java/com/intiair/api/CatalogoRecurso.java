package com.intiair.api;

import com.intiair.dao.PanelDAO;
import com.intiair.dao.VueloDAO;
import com.intiair.util.Aeropuertos;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

@Path("")
@Produces(MediaType.APPLICATION_JSON)
public class CatalogoRecurso {
    @Context private HttpServletRequest req;

    @GET @Path("ciudades")
    public List<Map<String, String>> ciudades() {
        return new VueloDAO().ciudades().stream().map(c -> {
            Map<String, String> m = new LinkedHashMap<>();
            m.put("ciudad", c);
            m.put("iata", Aeropuertos.iata(c));
            return m;
        }).collect(Collectors.toList());
    }

    @GET @Path("rutas")
    public List<Map<String, Object>> rutas() { Acceso.admin(req); return new VueloDAO().rutasActivas(); }

    @GET @Path("aeronaves")
    public List<Map<String, Object>> aeronaves() { Acceso.admin(req); return new VueloDAO().aeronavesAsignables(); }

    @GET @Path("indicadores")
    public Map<String, Object> indicadores() { Acceso.admin(req); return new PanelDAO().indicadores(); }
}
