package com.intiair.controller;

import com.intiair.dao.ReservaDAO;
import com.intiair.dao.VueloDAO;
import com.intiair.dto.BorradorDTO;
import com.intiair.dto.UsuarioDTO;
import com.intiair.dto.VueloDTO;
import com.intiair.util.NegocioException;
import com.intiair.util.Seguridad;
import com.intiair.util.Web;
import java.io.IOException;
import java.time.YearMonth;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private static final String TARJETA_RECHAZADA = "4000000000000002";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        BorradorDTO b = (BorradorDTO) req.getSession().getAttribute("borrador");
        if (b == null) { resp.sendRedirect(req.getContextPath() + "/vuelos"); return; }
        VueloDTO v = new VueloDAO().porId(b.getVueloId());
        if (v == null || !v.isVendible()) {
            req.getSession().removeAttribute("borrador");
            Web.flash(req, "error", "El vuelo ya no está disponible.");
            resp.sendRedirect(req.getContextPath() + "/vuelos"); return;
        }
        req.setAttribute("vuelo", v);
        req.setAttribute("borrador", b);
        req.getRequestDispatcher("/WEB-INF/views/pasajero/checkout.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioDTO u = Web.usuario(req);
        BorradorDTO b = (BorradorDTO) req.getSession().getAttribute("borrador");
        if (b == null) { resp.sendRedirect(req.getContextPath() + "/vuelos"); return; }
        String volver = req.getContextPath() + "/checkout";

        String titular = Web.texto(req, "titular").replaceAll("\\s+", " ");
        String numero = Web.texto(req, "numero").replaceAll("[\\s-]", "");
        String venc = Web.texto(req, "vencimiento");
        String cvv = Web.texto(req, "cvv");

        String error = null;
        if (titular.length() < 3) error = "Ingresa el nombre del titular tal como aparece en la tarjeta.";
        else if (!numero.matches("[0-9]{13,19}") || !Seguridad.luhn(numero)) error = "El número de tarjeta no es válido.";
        else if (!venc.matches("(0[1-9]|1[0-2])/[0-9]{2}") || YearMonth.of(2000 + Integer.parseInt(venc.substring(3)), Integer.parseInt(venc.substring(0, 2)))
                .isBefore(YearMonth.now(com.intiair.util.Config.ZONA))) error = "La tarjeta está vencida o la fecha es incorrecta (MM/AA).";
        else if (!cvv.matches("[0-9]{3,4}")) error = "El código de seguridad (CVV) no es válido.";
        else if (TARJETA_RECHAZADA.equals(numero)) error = "El banco rechazó el pago. Prueba con otra tarjeta.";
        if (error != null) { Web.flash(req, "error", error); resp.sendRedirect(volver); return; }

        try {
            String pnr = new ReservaDAO().crear(u.getId(), b.getVueloId(), b.getItems(),
                    Seguridad.marcaTarjeta(numero), numero.substring(numero.length() - 4));
            req.getSession().removeAttribute("borrador");
            resp.sendRedirect(req.getContextPath() + "/pasajero/reserva?pnr=" + pnr + "&nueva=1");
        } catch (NegocioException e) {
            Web.flash(req, "error", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/asientos?vuelo=" + b.getVueloId());
        }
    }
}
