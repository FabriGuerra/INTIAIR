package com.intiair.controller;

import com.intiair.dao.ReservaDAO;
import com.intiair.dao.VueloDAO;
import com.intiair.dto.BorradorDTO;
import com.intiair.dto.ItemReservaDTO;
import com.intiair.dto.UsuarioDTO;
import com.intiair.dto.VueloDTO;
import com.intiair.util.Cabina;
import com.intiair.util.Config;
import com.intiair.util.Web;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/asientos")
public class AsientoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        VueloDTO v = new VueloDAO().porId(Web.entero(req, "vuelo", 0));
        if (v == null) { Web.flash(req, "error", "El vuelo solicitado no existe."); resp.sendRedirect(req.getContextPath() + "/vuelos"); return; }
        if (!v.isVendible()) {
            Web.flash(req, "error", "El vuelo " + v.getCodigo() + " ya no está disponible para la venta.");
            resp.sendRedirect(req.getContextPath() + "/vuelos"); return;
        }
        UsuarioDTO u = Web.usuario(req);
        req.setAttribute("vuelo", v);
        req.setAttribute("ocupados", new VueloDAO().asientosOcupados(v.getId()));
        req.setAttribute("filas", Cabina.filas(v.getCapacidad()));
        req.setAttribute("letras", Cabina.LETRAS);
        req.setAttribute("maxAsientos", Config.MAX_ASIENTOS_POR_COMPRA);
        req.setAttribute("filasPremium", Cabina.FILAS_PREMIUM);
        req.setAttribute("filasEjecutiva", Cabina.FILAS_EJECUTIVA_HASTA);
        req.setAttribute("perfil", u);
        req.getRequestDispatcher("/WEB-INF/views/pasajero/asientos.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int vueloId = Web.entero(req, "vuelo", 0);
        String volver = req.getContextPath() + "/asientos?vuelo=" + vueloId;
        VueloDTO v = new VueloDAO().porId(vueloId);
        if (v == null || !v.isVendible()) {
            Web.flash(req, "error", "Este vuelo ya no está disponible.");
            resp.sendRedirect(req.getContextPath() + "/vuelos"); return;
        }
        String[] asientos = req.getParameterValues("asiento"), nombres = req.getParameterValues("nombre"), docs = req.getParameterValues("documento");
        if (asientos == null || nombres == null || docs == null || asientos.length != nombres.length || asientos.length != docs.length
                || asientos.length == 0 || asientos.length > Config.MAX_ASIENTOS_POR_COMPRA) {
            Web.flash(req, "error", "Selecciona entre 1 y " + Config.MAX_ASIENTOS_POR_COMPRA + " asientos e ingresa los datos de cada pasajero.");
            resp.sendRedirect(volver); return;
        }
        Set<String> ocupados = new VueloDAO().asientosOcupados(vueloId), vistos = new HashSet<>();
        List<ItemReservaDTO> items = new ArrayList<>();
        for (int i = 0; i < asientos.length; i++) {
            ItemReservaDTO it = new ItemReservaDTO();
            it.asiento = asientos[i].trim().toUpperCase();
            it.nombre = nombres[i].trim().replaceAll("\\s+", " ");
            it.documento = docs[i].trim().toUpperCase();
            if (!Cabina.existe(it.asiento, v.getCapacidad()) || !vistos.add(it.asiento)) {
                Web.flash(req, "error", "Selección de asientos no válida."); resp.sendRedirect(volver); return;
            }
            if (ocupados.contains(it.asiento)) {
                Web.flash(req, "error", "El asiento " + it.asiento + " ya fue ocupado. Elige otro."); resp.sendRedirect(volver); return;
            }
            if (it.nombre.length() < 3 || it.nombre.length() > 100 || !it.nombre.matches("[\\p{L} .'-]+")) {
                Web.flash(req, "error", "Revisa el nombre del pasajero del asiento " + it.asiento + " (solo letras)."); resp.sendRedirect(volver); return;
            }
            if (!it.documento.matches("[A-Z0-9]{6,12}")) {
                Web.flash(req, "error", "El documento del asiento " + it.asiento + " debe tener entre 6 y 12 letras o números."); resp.sendRedirect(volver); return;
            }
            it.clase = Cabina.clasePorFila(Cabina.fila(it.asiento));
            it.precio = Cabina.precio(v.getPrecio(), it.clase);
            items.add(it);
        }
        BorradorDTO b = new BorradorDTO();
        b.setVueloId(vueloId);
        b.setItems(items);
        req.getSession().setAttribute("borrador", b);
        resp.sendRedirect(req.getContextPath() + "/checkout");
    }
}
