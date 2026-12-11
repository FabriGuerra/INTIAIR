package com.intiair.api;

import com.intiair.util.DatosException;
import com.intiair.util.NegocioException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class ManejadorErrores implements ExceptionMapper<Throwable> {
    private static final Logger LOG = Logger.getLogger(ManejadorErrores.class.getName());
    @Context private UriInfo uri;

    @Override
    public Response toResponse(Throwable e) {
        int estado; String mensaje;
        if (e instanceof ApiException) { estado = ((ApiException) e).getEstado(); mensaje = e.getMessage(); }
        else if (e instanceof NegocioException) { estado = 422; mensaje = e.getMessage(); }
        else if (e instanceof WebApplicationException) {
            estado = ((WebApplicationException) e).getResponse().getStatus();
            mensaje = estado == 404 ? "Recurso no encontrado." : estado == 405 ? "Método HTTP no permitido en este recurso."
                    : estado == 415 ? "Envía el cuerpo como application/json." : "Solicitud no válida.";
        } else if (e instanceof DatosException) {
            LOG.log(Level.SEVERE, "Error de base de datos en la API", e);
            estado = 503; mensaje = "Servicio de datos no disponible. Inténtalo más tarde.";
        } else {
            LOG.log(Level.SEVERE, "Error inesperado en la API", e);
            estado = 500; mensaje = "Error interno del servidor.";
        }
        String ruta = uri == null ? null : "/api/v1/" + uri.getPath();
        return Response.status(estado).type(MediaType.APPLICATION_JSON).entity(new ErrorJson(estado, mensaje, ruta)).build();
    }
}
