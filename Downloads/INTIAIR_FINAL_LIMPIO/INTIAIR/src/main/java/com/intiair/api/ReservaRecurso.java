package com.intiair.api;

import com.intiair.dao.ReservaDAO;
import com.intiair.dto.ReservaDTO;
import com.intiair.dto.UsuarioDTO;
import com.intiair.util.NegocioException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

@Path("reservas")
@Produces(MediaType.APPLICATION_JSON)
public class ReservaRecurso {
    private final ReservaDAO dao = new ReservaDAO();
    @Context private HttpServletRequest req;

    @GET
    public List<ReservaJson> mias(@QueryParam("estado") String estado) {
        UsuarioDTO u = Acceso.usuario(req);
        return dao.delUsuario(u.getId()).stream()
                .filter(r -> estado == null || estado.isEmpty() || estado.equalsIgnoreCase(r.getEstado()))
                .map(ReservaJson::de).collect(Collectors.toList());
    }

    @GET @Path("{pnr: [A-Za-z0-9]{6}}")
    public List<ReservaJson> porPnr(@PathParam("pnr") String pnr) {
        UsuarioDTO u = Acceso.usuario(req);
        List<ReservaDTO> l = dao.porPnr(pnr.toUpperCase(), u.isAdmin() ? 0 : u.getId());
        if (l.isEmpty()) throw ApiException.noEncontrado("Localizador");
        return l.stream().map(ReservaJson::de).collect(Collectors.toList());
    }

    @POST @Path("{id: \\d+}/checkin")
    public ReservaJson checkin(@PathParam("id") int id) throws NegocioException {
        UsuarioDTO u = Acceso.usuario(req);
        dao.checkin(id, u.getId(), false);
        return ReservaJson.de(dao.porId(id, u.getId()));
    }

    @DELETE @Path("{id: \\d+}")
    public Map<String, Object> cancelar(@PathParam("id") int id) throws NegocioException {
        UsuarioDTO u = Acceso.usuario(req);
        BigDecimal reembolso = dao.cancelar(id, u.getId(), false);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("reserva", ReservaJson.de(dao.porId(id, u.getId())));
        r.put("reembolso", reembolso);
        return r;
    }
}
