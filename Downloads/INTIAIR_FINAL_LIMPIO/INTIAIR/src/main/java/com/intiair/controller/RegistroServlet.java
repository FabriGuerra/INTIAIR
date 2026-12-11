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
import javax.servlet.http.HttpSession;

@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (Web.usuario(req) != null) { resp.sendRedirect(req.getContextPath() + "/vuelos"); return; }
        req.setAttribute("next", Web.destinoSeguro(req.getParameter("next")));
        req.getRequestDispatcher("/WEB-INF/views/publico/registro.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String nombre = Web.texto(req, "nombre").replaceAll("\\s+", " ");
        String correo = Web.texto(req, "correo").toLowerCase();
        String documento = Web.texto(req, "documento");
        String telefono = Web.texto(req, "telefono");
        String next = Web.destinoSeguro(req.getParameter("next"));
        String clave = req.getParameter("clave") == null ? "" : req.getParameter("clave");
        String confirma = req.getParameter("clave2") == null ? "" : req.getParameter("clave2");

        String error = null;
        if (nombre.length() < 3 || nombre.length() > 100 || nombre.indexOf(' ') < 0) error = "Ingresa tus nombres y apellidos completos.";
        else if (!correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$") || correo.length() > 100) error = "Ingresa un correo válido.";
        else if (!documento.isEmpty() && !documento.matches("[A-Za-z0-9]{6,12}")) error = "El documento debe tener entre 6 y 12 letras o números.";
        else if (!telefono.isEmpty() && !telefono.matches("[0-9+ ]{6,20}")) error = "El teléfono solo puede contener números, espacios y +.";
        else if (!Seguridad.claveValida(clave)) error = "La contraseña debe tener al menos 8 caracteres, con letras y números.";
        else if (!clave.equals(confirma)) error = "Las contraseñas no coinciden.";
        else if (req.getParameter("terminos") == null) error = "Debes aceptar los términos y condiciones.";

        if (error == null) {
            try {
                UsuarioDTO u = new UsuarioDAO().registrar(nombre, correo, clave, documento.toUpperCase(), telefono);
                HttpSession s = req.getSession(true);
                req.changeSessionId();
                s.setAttribute("usuario", u);
                s.setAttribute("csrf", Seguridad.tokenCsrf());
                Web.flash(req, "ok", "¡Bienvenido a INTI AIR, " + u.getPrimerNombre() + "! Tu cuenta fue creada.");
                resp.sendRedirect(req.getContextPath() + (next != null && !next.startsWith("/admin") ? next : "/vuelos"));
                return;
            } catch (NegocioException e) { error = e.getMessage(); }
        }
        req.setAttribute("error", error);
        req.setAttribute("nombre", nombre);
        req.setAttribute("correo", correo);
        req.setAttribute("documento", documento);
        req.setAttribute("telefono", telefono);
        req.setAttribute("next", next);
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        req.getRequestDispatcher("/WEB-INF/views/publico/registro.jsp").forward(req, resp);
    }
}
