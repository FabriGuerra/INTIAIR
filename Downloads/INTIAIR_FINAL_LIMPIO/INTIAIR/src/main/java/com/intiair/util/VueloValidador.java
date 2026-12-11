package com.intiair.util;

import com.intiair.dao.VueloDAO;
import com.intiair.dto.VueloDTO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public final class VueloValidador {
    private VueloValidador() { }

    public static VueloDTO construir(int id, String codigo, int rutaId, String duracion, String salida, String precio,
                                     int aeronaveId, String puerta, String terminal, String estado) throws NegocioException {
        VueloDAO dao = new VueloDAO();
        VueloDTO v = new VueloDTO();
        v.setId(id);
        v.setCodigo(limpio(codigo).toUpperCase());
        if (!v.getCodigo().matches("[A-Z]{2}[0-9]{2,4}")) throw new NegocioException("El código de vuelo debe tener el formato IA123.");
        Map<String, Object> ruta = null;
        List<Map<String, Object>> rutas = dao.rutasActivas();
        for (Map<String, Object> r : rutas) if ((Integer) r.get("id") == rutaId) ruta = r;
        if (ruta == null) throw new NegocioException("Selecciona una ruta activa.");
        v.setOrigen((String) ruta.get("origen"));
        v.setDestino((String) ruta.get("destino"));
        int dur;
        try { dur = limpio(duracion).isEmpty() ? (Integer) ruta.get("duracion") : Integer.parseInt(limpio(duracion)); }
        catch (NumberFormatException e) { dur = (Integer) ruta.get("duracion"); }
        if (dur < 20 || dur > 1200) throw new NegocioException("La duración debe estar entre 20 y 1200 minutos.");
        v.setDuracionMin(dur);
        try { v.setSalida(LocalDateTime.parse(limpio(salida))); }
        catch (DateTimeParseException e) { throw new NegocioException("Ingresa una fecha y hora de salida válidas."); }
        if (v.getId() == 0 && v.getSalida().isBefore(Config.ahora())) throw new NegocioException("La salida de un vuelo nuevo debe ser futura.");
        try {
            BigDecimal p = new BigDecimal(limpio(precio));
            if (p.signum() <= 0 || p.compareTo(new BigDecimal("20000")) > 0) throw new NumberFormatException();
            v.setPrecio(p.setScale(2, RoundingMode.HALF_UP));
        } catch (NumberFormatException e) { throw new NegocioException("La tarifa base debe ser un monto entre 1 y 20 000 soles."); }
        v.setAeronaveId(aeronaveId);
        String pu = limpio(puerta).toUpperCase(), te = limpio(terminal).toUpperCase();
        if (!pu.isEmpty() && !pu.matches("[A-Z]?[0-9]{1,3}")) throw new NegocioException("La puerta de embarque no es válida (ej. 12 o B7).");
        if (!te.isEmpty() && !te.matches("[A-Z0-9]{1,3}")) throw new NegocioException("La terminal no es válida.");
        v.setPuerta(pu.isEmpty() ? null : pu);
        v.setTerminal(te.isEmpty() ? null : te);
        String es = limpio(estado);
        if (!"Programado".equals(es) && !"Retrasado".equals(es)) throw new NegocioException("Estado de vuelo no válido.");
        v.setEstado(es);
        return v;
    }

    private static String limpio(String s) { return s == null ? "" : s.trim(); }
}