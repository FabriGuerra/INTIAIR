package com.intiair.controller;

import com.intiair.dao.RecuperacionDAO;
import com.intiair.dao.UsuarioDAO;
import com.intiair.dto.UsuarioDTO;
import com.intiair.util.Config;
import com.intiair.util.Intentos;
import com.intiair.util.NegocioException;
import com.intiair.util.Seguridad;
import com.intiair.util.SmtpMailer;
import com.intiair.util.Web;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/recuperar")
public class RecuperarServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(RecuperarServlet.class.getName());
    private static final String CORREO_RX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (Web.usuario(req) != null) { resp.sendRedirect(req.getContextPath() + "/vuelos"); return; }
        HttpSession s = req.getSession(true);
        String paso = s.getAttribute("rec_uid") != null ? "nueva" : (s.getAttribute("rec_correo") != null ? "codigo" : "correo");
        Object msg = s.getAttribute("rec_msg");
        if (msg != null) { req.setAttribute("msg", msg); s.removeAttribute("rec_msg"); }
        req.setAttribute("paso", paso);
        req.setAttribute("correo", s.getAttribute("rec_correo"));
        req.setAttribute("correoDisponible", Config.smtpActivo() || Config.RECUPERACION_CONSOLA);
        req.setAttribute("vigencia", RecuperacionDAO.VIGENCIA_MIN);
        req.getRequestDispatcher("/WEB-INF/views/publico/recuperar.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession s = req.getSession(true);
        String accion = Web.texto(req, "accion");
        String ctx = req.getContextPath();
        switch (accion) {
            case "solicitar": solicitar(req, s); break;
            case "verificar": verificar(req, s); break;
            case "nueva":
                UsuarioDTO u = nueva(req, s);
                if (u != null) { resp.sendRedirect(ctx + Web.inicioPara(u, null)); return; }
                break;
            case "reiniciar": s.removeAttribute("rec_correo"); s.removeAttribute("rec_uid"); break;
            default: break;
        }
        resp.sendRedirect(ctx + "/recuperar");
    }

    private void solicitar(HttpServletRequest req, HttpSession s) {
        String correo = Web.texto(req, "correo").toLowerCase();
        if (correo.isEmpty() && s.getAttribute("rec_correo") != null) correo = (String) s.getAttribute("rec_correo");   
        if (!correo.matches(CORREO_RX) || correo.length() > 100) { mensaje(s, "error", "Ingresa un correo válido."); return; }
        if (!Config.smtpActivo() && !Config.RECUPERACION_CONSOLA) {
            mensaje(s, "error", "La recuperación por correo aún no está disponible: falta configurar el envío de correos en el servidor.");
            return;
        }
        String llave = "rec|" + Web.ip(req);
        long espera = Intentos.segundosBloqueado(llave);
        if (espera > 0) { mensaje(s, "error", "Demasiadas solicitudes. Inténtalo de nuevo en " + ((espera + 59) / 60) + " minuto(s)."); return; }
        Intentos.fallo(llave);                                    

        RecuperacionDAO.Codigo cod = new RecuperacionDAO().crear(correo);
        if (cod != null) {
            try { enviar(cod); }
            catch (IOException e) {
                LOG.log(Level.SEVERE, "No se pudo enviar el correo de recuperación (revisa INTIAIR_SMTP_*): " + e.getMessage(), e);
                mensaje(s, "error", "No pudimos enviar el correo en este momento. Inténtalo de nuevo en unos minutos.");
                return;
            }
        }
        s.removeAttribute("rec_uid");
        s.setAttribute("rec_correo", correo);
        mensaje(s, "info", "Si el correo está registrado, te enviamos un código de 6 dígitos. Vence en " + RecuperacionDAO.VIGENCIA_MIN
                + " minutos. Revisa también la carpeta de spam.");
    }

    private void verificar(HttpServletRequest req, HttpSession s) {
        String correo = (String) s.getAttribute("rec_correo");
        if (correo == null) return;
        String codigo = Web.texto(req, "codigo").replaceAll("\\s", "");
        String llave = "recv|" + Web.ip(req) + "|" + correo;
        long espera = Intentos.segundosBloqueado(llave);
        if (espera > 0) { mensaje(s, "error", "Demasiados intentos. Inténtalo de nuevo en " + ((espera + 59) / 60) + " minuto(s)."); return; }
        if (!codigo.matches("\\d{6}")) { mensaje(s, "error", "El código tiene 6 dígitos."); return; }
        try {
            int uid = new RecuperacionDAO().verificar(correo, codigo);
            Intentos.exito(llave);
            req.changeSessionId();
            s.setAttribute("rec_uid", uid);
            mensaje(s, "ok", "Código verificado. Elige tu nueva contraseña.");
        } catch (NegocioException e) {
            Intentos.fallo(llave);
            mensaje(s, "error", e.getMessage());
        }
    }

    private UsuarioDTO nueva(HttpServletRequest req, HttpSession s) {
        Integer uid = (Integer) s.getAttribute("rec_uid");
        if (uid == null) return null;
        String clave = req.getParameter("clave") == null ? "" : req.getParameter("clave");
        if (!Seguridad.claveValida(clave)) { mensaje(s, "error", "La contraseña debe tener al menos 8 caracteres, con letras y números."); return null; }
        if (!clave.equals(req.getParameter("clave2"))) { mensaje(s, "error", "Las contraseñas no coinciden."); return null; }
        UsuarioDAO dao = new UsuarioDAO();
        UsuarioDTO u = dao.porId(uid);
        if (u == null || !u.isActivo()) { s.removeAttribute("rec_uid"); mensaje(s, "error", "No se pudo restablecer la contraseña."); return null; }
        dao.restablecerClave(uid, clave);
        u = dao.porId(uid);
        Web.iniciarSesion(req, u);
        Web.flash(req, "ok", "Contraseña actualizada. Ya iniciaste sesión, " + u.getPrimerNombre() + ".");
        return u;
    }

    private void enviar(RecuperacionDAO.Codigo c) throws IOException {
        if (!Config.smtpActivo()) {                                
            LOG.warning("[INTIAIR · SOLO DESARROLLO] Código de recuperación para " + c.correo + ": " + c.codigo);
            return;
        }
        String primero = c.nombre.contains(" ") ? c.nombre.substring(0, c.nombre.indexOf(' ')) : c.nombre;
        String asunto = "Tu código de INTI AIR: " + c.codigo;
        String texto = "Hola " + primero + ",\n\nTu código para recuperar el acceso a INTI AIR es: " + c.codigo
                + "\n\nVence en " + RecuperacionDAO.VIGENCIA_MIN + " minutos. Si tú no lo pediste, ignora este mensaje: tu cuenta sigue segura.\n\nINTI AIR";
        String html = "<div style=\"font-family:Segoe UI,Arial,sans-serif;max-width:480px;margin:auto;padding:24px;border:1px solid #E1DEEF;border-radius:14px\">"
                + "<h2 style=\"color:#15005D;margin:0 0 12px\">INTI AIR</h2><p>Hola " + escapar(primero) + ",</p>"
                + "<p>Tu código para recuperar el acceso es:</p>"
                + "<p style=\"font-size:34px;font-weight:800;letter-spacing:8px;color:#E81A40;margin:16px 0\">" + c.codigo + "</p>"
                + "<p style=\"color:#665D88;font-size:14px\">Vence en " + RecuperacionDAO.VIGENCIA_MIN
                + " minutos. Si tú no lo pediste, ignora este mensaje: tu cuenta sigue segura.</p></div>";
        SmtpMailer.enviar(c.correo, asunto, texto, html);
    }

    private static String escapar(String t) { return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;"); }

    private static void mensaje(HttpSession s, String tipo, String texto) { s.setAttribute("rec_msg", new String[]{tipo, texto}); }
}
