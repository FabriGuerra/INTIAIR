package com.intiair.api;

import com.intiair.dao.VueloDAO;
import com.intiair.dto.UsuarioDTO;
import com.intiair.dto.VueloDTO;
import com.intiair.util.Cabina;
import com.intiair.util.NegocioException;
import com.intiair.util.VueloValidador;
import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("vuelos")
@Produces(MediaType.APPLICATION_JSON)
public class VueloRecurso {
    private final VueloDAO dao = new VueloDAO();
    @Context private HttpServletRequest req;

    @GET
    public List<VueloJson> listar(@QueryParam("origen") String origen, @QueryParam("destino") String destino,
                                  @QueryParam("fecha") String fecha, @QueryParam("todos") @DefaultValue("false") boolean todos,
                                  @QueryParam("estado") String estado) {
        List<VueloDTO> vuelos;
        if (todos) {                                           
            Acceso.admin(req);
            vuelos = dao.listarAdmin(estado == null ? "" : estado, "todos");
        } else {
            LocalDate dia = null;
            if (fecha != null && !fecha.isEmpty()) {
                try { dia = LocalDate.parse(fecha); }
                catch (DateTimeParseException e) { throw ApiException.solicitudInvalida("La fecha debe tener el formato AAAA-MM-DD."); }
            }
            vuelos = dao.buscar(origen, destino, dia);
        }
        return vuelos.stream().map(VueloJson::de).collect(Collectors.toList());
    }

    @GET @Path("{id: \\d+}")
    public VueloJson detalle(@PathParam("id") int id) { return VueloJson.de(buscar(id)); }

    @GET @Path("{id: \\d+}/asientos")
    public Map<String, Object> asientos(@PathParam("id") int id) {
        VueloDTO v = buscar(id);
        TreeSet<String> ocupados = new TreeSet<>(dao.asientosOcupados(id));
        Map<String, Map<String, Object>> clases = new LinkedHashMap<>();
        List<String> libres = new ArrayList<>();
        int filas = Cabina.filas(v.getCapacidad());
        for (int f = 1; f <= filas; f++) {
            String clase = Cabina.clasePorFila(f);
            Map<String, Object> c = clases.computeIfAbsent(clase, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("clase", Cabina.nombreClase(k));
                m.put("precio", Cabina.precio(v.getPrecio(), k));
                m.put("libres", 0); m.put("ocupados", 0);
                return m;
            });
            for (String l : Cabina.LETRAS) {
                String asiento = f + l;
                if (!Cabina.existe(asiento, v.getCapacidad())) continue;
                boolean ocupado = ocupados.contains(asiento);
                c.merge(ocupado ? "ocupados" : "libres", 1, (a, b) -> (Integer) a + (Integer) b);
                if (!ocupado) libres.add(asiento);
            }
        }
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("vueloId", id);
        r.put("codigo", v.getCodigo());
        r.put("capacidad", v.getCapacidad());
        r.put("clases", clases.values());
        r.put("ocupados", ocupados);
        r.put("libres", libres);
        return r;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response crear(VueloEntrada e) throws NegocioException {
        Acceso.admin(req);
        VueloDTO v = desde(0, e);
        dao.guardar(v);
        VueloDTO creado = dao.listarAdmin("", "futuros").stream()
                .filter(x -> x.getCodigo().equals(v.getCodigo()) && x.getSalida().equals(v.getSalida()))
                .findFirst().orElse(v);
        return Response.created(URI.create(req.getContextPath() + "/api/v1/vuelos/" + creado.getId()))
                .entity(VueloJson.de(creado)).build();
    }

    @PUT @Path("{id: \\d+}")
    @Consumes(MediaType.APPLICATION_JSON)
    public VueloJson modificar(@PathParam("id") int id, VueloEntrada e) throws NegocioException {
        Acceso.admin(req);
        VueloDTO actual = buscar(id);
        if ("Cancelado".equals(actual.getEstado())) throw new NegocioException("No se puede modificar un vuelo cancelado.");
        dao.guardar(desde(id, e));
        return VueloJson.de(buscar(id));
    }

    @DELETE @Path("{id: \\d+}")
    public Map<String, Object> cancelar(@PathParam("id") int id) {
        UsuarioDTO admin = Acceso.admin(req);
        VueloDTO v = buscar(id);
        if ("Cancelado".equals(v.getEstado())) throw new ApiException(409, "El vuelo ya estaba cancelado.");
        int reembolsados = dao.cancelar(id);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("vuelo", v.getCodigo());
        r.put("estado", "Cancelado");
        r.put("ticketsReembolsados", reembolsados);
        r.put("canceladoPor", admin.getCorreo());
        return r;
    }

    private VueloDTO buscar(int id) {
        VueloDTO v = dao.porId(id);
        if (v == null) throw ApiException.noEncontrado("Vuelo");
        return v;
    }

    private static VueloDTO desde(int id, VueloEntrada e) throws NegocioException {
        if (e == null) throw ApiException.solicitudInvalida("Falta el cuerpo JSON del vuelo.");
        return VueloValidador.construir(id, e.codigo, e.rutaId == null ? 0 : e.rutaId,
                e.duracionMin == null ? null : String.valueOf(e.duracionMin), e.salida, e.precio,
                e.aeronaveId == null ? 0 : e.aeronaveId, e.puerta, e.terminal, e.estado == null ? "Programado" : e.estado);
    }
}
