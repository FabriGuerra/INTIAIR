package com.intiair.util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Aeropuertos {
    private Aeropuertos() { }
    private static volatile Map<String, String> cache;

    private static Map<String, String> cargar() {
        Map<String, String> m = new ConcurrentHashMap<>();
        try (Connection c = Conexion.abrir(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT ciudad, iata FROM aeropuertos")) {
            while (rs.next()) m.put(rs.getString(1).toLowerCase(), rs.getString(2));
        } catch (Exception e) {   }
        return m;
    }

    public static String iata(String ciudad) {
        if (ciudad == null || ciudad.isEmpty()) return "---";
        Map<String, String> m = cache;
        if (m == null || m.isEmpty()) { m = cargar(); cache = m; }
        String v = m.get(ciudad.toLowerCase());
        if (v != null) return v;
        String limpio = java.text.Normalizer.normalize(ciudad, java.text.Normalizer.Form.NFD)
                .replaceAll("[^A-Za-z]", "").toUpperCase();
        return limpio.length() >= 3 ? limpio.substring(0, 3) : (limpio + "XXX").substring(0, 3);
    }

    public static void recargar() { cache = null; }
}
