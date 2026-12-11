package com.intiair.controller;

import com.intiair.util.Aeropuertos;
import com.intiair.util.Conexion;
import com.intiair.util.NegocioException;
import com.intiair.util.Web;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/aeronaves-rutas")
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try (Connection c = Conexion.abrir()) {
            List<Map<String, Object>> aeronaves = new ArrayList<>(), rutas = new ArrayList<>(), ciudades = new ArrayList<>();
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(
                    "SELECT a.*, (SELECT COUNT(*) FROM vuelos v WHERE v.aeronave_id=a.id AND v.salida>'" + com.intiair.util.Config.ahora().withNano(0).toString().replace('T', ' ') + "' AND v.estado<>'Cancelado') proximos FROM aeronaves a ORDER BY a.id")) {
                while (rs.next()) {
                    Map<String, Object> m = new HashMap<>();
                    for (String col : new String[]{"id", "matricula", "modelo", "capacidad", "estado", "proximos"}) m.put(col, rs.getObject(col));
                    aeronaves.add(m);
                }
            }
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM rutas ORDER BY codigo")) {
                while (rs.next()) {
                    Map<String, Object> m = new HashMap<>();
                    for (String col : new String[]{"id", "codigo", "origen", "destino", "estado", "duracion_min"}) m.put(col, rs.getObject(col));
                    rutas.add(m);
                }
            }
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT iata, ciudad, pais FROM aeropuertos ORDER BY ciudad")) {
                while (rs.next()) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("iata", rs.getString(1)); m.put("ciudad", rs.getString(2)); m.put("pais", rs.getString(3));
                    ciudades.add(m);
                }
            }
            req.setAttribute("aeronaves", aeronaves);
            req.setAttribute("rutas", rutas);
            req.setAttribute("aeropuertos", ciudades);
            req.setAttribute("seccion", "rutas".equals(req.getParameter("seccion")) ? "rutas" : "aeronaves");
            req.getRequestDispatcher("/WEB-INF/views/admin/flota-rutas.jsp").forward(req, resp);
        } catch (SQLException e) { throw new ServletException("No se pudo leer la flota y las rutas.", e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tipo = Web.texto(req, "tipo");
        try (Connection c = Conexion.abrir()) {
            if ("aeronave".equals(tipo)) guardarAeronave(req, c);
            else if ("ruta".equals(tipo)) guardarRuta(req, c);
            else throw new NegocioException("Acción no válida.");
            Web.flash(req, "ok", "Los cambios se guardaron correctamente.");
        } catch (NegocioException e) {
            Web.flash(req, "error", e.getMessage());
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) Web.flash(req, "error", "Ya existe un registro con ese código o matrícula.");
            else throw new ServletException("No se pudo guardar.", e);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/aeronaves-rutas?seccion=" + ("ruta".equals(tipo) ? "rutas" : "aeronaves"));
    }

    private void guardarAeronave(HttpServletRequest req, Connection c) throws NegocioException, SQLException {
        String matricula = Web.texto(req, "matricula").toUpperCase(), modelo = Web.texto(req, "modelo"), estado = Web.texto(req, "estado");
        int capacidad = Web.entero(req, "capacidad", 0), id = Web.entero(req, "id", 0);
        if (matricula.isEmpty() || matricula.length() > 30 || modelo.isEmpty() || modelo.length() > 100) throw new NegocioException("Completa matrícula y modelo.");
        if (capacidad < 6 || capacidad > 600 || capacidad % 6 != 0) throw new NegocioException("La capacidad debe ser un múltiplo de 6 (filas de 6 asientos), entre 6 y 600.");
        if (!Arrays.asList("Disponible", "En vuelo", "Mantenimiento").contains(estado)) throw new NegocioException("Estado de aeronave no válido.");
        String sql = id > 0 ? "UPDATE aeronaves SET matricula=?,modelo=?,capacidad=?,estado=? WHERE id=?" : "INSERT INTO aeronaves(matricula,modelo,capacidad,estado) VALUES(?,?,?,?)";
        try (PreparedStatement st = c.prepareStatement(sql)) {
            st.setString(1, matricula); st.setString(2, modelo); st.setInt(3, capacidad); st.setString(4, estado);
            if (id > 0) st.setInt(5, id);
            st.executeUpdate();
        }
    }

    private void guardarRuta(HttpServletRequest req, Connection c) throws NegocioException, SQLException {
        String origen = Web.texto(req, "origen"), destino = Web.texto(req, "destino"), estado = Web.texto(req, "estado");
        int id = Web.entero(req, "id", 0), dur = Web.entero(req, "duracion", 0);
        if (origen.isEmpty() || destino.isEmpty() || origen.equalsIgnoreCase(destino)) throw new NegocioException("Elige un origen y un destino distintos.");
        if (dur < 20 || dur > 1200) throw new NegocioException("La duración estimada debe estar entre 20 y 1200 minutos.");
        if (!Arrays.asList("Activa", "Inactiva").contains(estado)) throw new NegocioException("Estado de ruta no válido.");
        for (String ciudad : new String[]{origen, destino}) {
            try (PreparedStatement st = c.prepareStatement("SELECT 1 FROM aeropuertos WHERE ciudad=?")) {
                st.setString(1, ciudad);
                try (ResultSet rs = st.executeQuery()) { if (!rs.next()) throw new NegocioException("La ciudad \"" + ciudad + "\" no está en el catálogo de aeropuertos."); }
            }
        }
        String codigo = Web.texto(req, "codigo").toUpperCase();
        if (codigo.isEmpty()) codigo = Aeropuertos.iata(origen) + "-" + Aeropuertos.iata(destino);
        if (codigo.length() > 20) throw new NegocioException("El código de ruta es demasiado largo.");
        String sql = id > 0 ? "UPDATE rutas SET codigo=?,origen=?,destino=?,estado=?,duracion_min=? WHERE id=?" : "INSERT INTO rutas(codigo,origen,destino,estado,duracion_min) VALUES(?,?,?,?,?)";
        try (PreparedStatement st = c.prepareStatement(sql)) {
            st.setString(1, codigo); st.setString(2, origen); st.setString(3, destino); st.setString(4, estado); st.setInt(5, dur);
            if (id > 0) st.setInt(6, id);
            st.executeUpdate();
        }
    }
}
