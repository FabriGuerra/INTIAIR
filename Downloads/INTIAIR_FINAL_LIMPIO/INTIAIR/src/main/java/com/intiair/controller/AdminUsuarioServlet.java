package com.intiair.controller;

import com.intiair.dao.UsuarioDAO;
import com.intiair.dto.UsuarioDTO;
import com.intiair.util.NegocioException;
import com.intiair.util.Seguridad;
import com.intiair.util.Web;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/usuarios")
public class AdminUsuarioServlet extends HttpServlet {
    private final UsuarioDAO dao = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = Web.texto(req, "q"), rol = Web.texto(req, "rol");
        req.setAttribute("usuarios", dao.listar(q, rol));
        req.setAttribute("q", q);
        req.setAttribute("fRol", rol);
        req.getRequestDispatcher("/WEB-INF/views/admin/usuarios.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UsuarioDTO yo = Web.usuario(req);
        int id = Web.entero(req, "id", 0);
        String accion = Web.texto(req, "accion");
        try {
            UsuarioDTO objetivo = dao.porId(id);
            if (objetivo == null) throw new NegocioException("Usuario no encontrado.");
            boolean esYo = objetivo.getId() == yo.getId();
            switch (accion) {
                case "estado":
                    if (esYo) throw new NegocioException("No puedes desactivar tu propia cuenta.");
                    if (objetivo.isAdmin() && objetivo.isActivo() && dao.contarAdminsActivos() <= 1) throw new NegocioException("Debe existir al menos un administrador activo.");
                    dao.cambiarEstado(id, !objetivo.isActivo());
                    Web.flash(req, "ok", "Cuenta de " + objetivo.getNombre() + (objetivo.isActivo() ? " desactivada." : " activada."));
                    break;
                case "rol":
                    if (esYo) throw new NegocioException("No puedes cambiar tu propio rol.");
                    dao.cambiarRol(id, objetivo.isAdmin() ? "PASAJERO" : "ADMIN");
                    Web.flash(req, "ok", "Rol de " + objetivo.getNombre() + " actualizado.");
                    break;
                case "clave":
                    String nueva = req.getParameter("nueva") == null ? "" : req.getParameter("nueva");
                    if (!Seguridad.claveValida(nueva)) throw new NegocioException("La contraseña debe tener al menos 8 caracteres, con letras y números.");
                    dao.restablecerClave(id, nueva);
                    Web.flash(req, "ok", "Contraseña de " + objetivo.getNombre() + " restablecida.");
                    break;
                default: throw new NegocioException("Acción no válida.");
            }
        } catch (NegocioException e) { Web.flash(req, "error", e.getMessage()); }
        String q = Web.texto(req, "q");
        resp.sendRedirect(req.getContextPath() + "/admin/usuarios" + (q.isEmpty() ? "" : "?q=" + java.net.URLEncoder.encode(q, "UTF-8")));
    }
}
