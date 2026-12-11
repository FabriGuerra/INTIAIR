package com.intiair.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

public final class Fmt {
    private Fmt() { }

    private static final String[] MESES = {"ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"};
    private static final String[] MESES_LARGO = {"enero", "febrero", "marzo", "abril", "mayo", "junio", "julio",
        "agosto", "septiembre", "octubre", "noviembre", "diciembre"};
    private static final String[] DIAS = {"lun", "mar", "mié", "jue", "vie", "sáb", "dom"};
    private static final String[] DIAS_LARGO = {"lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo"};

    private static LocalDateTime dt(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDateTime) return (LocalDateTime) o;
        if (o instanceof LocalDate) return ((LocalDate) o).atStartOfDay();
        if (o instanceof java.sql.Timestamp) return ((java.sql.Timestamp) o).toLocalDateTime();
        if (o instanceof java.util.Date) return new java.sql.Timestamp(((java.util.Date) o).getTime()).toLocalDateTime();
        String s = o.toString().trim().replace(' ', 'T');
        try { return s.length() <= 10 ? LocalDate.parse(s).atStartOfDay() : LocalDateTime.parse(s); }
        catch (RuntimeException e) { return null; }
    }
    private static String dos(int n) { return n < 10 ? "0" + n : String.valueOf(n); }

    public static String money(Object o) {
        if (o == null) return "0.00";
        BigDecimal v = o instanceof BigDecimal ? (BigDecimal) o : new BigDecimal(o.toString());
        DecimalFormat f = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return f.format(v);
    }
    public static String fecha(Object o) {
        LocalDateTime d = dt(o);
        return d == null ? "" : d.getDayOfMonth() + " " + MESES[d.getMonthValue() - 1] + " " + d.getYear();
    }
    public static String fechaLarga(Object o) {
        LocalDateTime d = dt(o);
        if (d == null) return "";
        return DIAS_LARGO[d.getDayOfWeek().getValue() - 1] + " " + d.getDayOfMonth() + " de "
                + MESES_LARGO[d.getMonthValue() - 1] + " de " + d.getYear();
    }
    public static String dia(Object o) {
        LocalDateTime d = dt(o);
        return d == null ? "" : DIAS[d.getDayOfWeek().getValue() - 1] + " " + d.getDayOfMonth() + " " + MESES[d.getMonthValue() - 1];
    }
    public static String hora(Object o) {
        LocalDateTime d = dt(o);
        return d == null ? "" : dos(d.getHour()) + ":" + dos(d.getMinute());
    }
    public static String fechaHora(Object o) {
        LocalDateTime d = dt(o);
        return d == null ? "" : fecha(d) + " · " + hora(d);
    }

    public static String iso(Object o) {
        LocalDateTime d = dt(o);
        return d == null ? "" : d.getYear() + "-" + dos(d.getMonthValue()) + "-" + dos(d.getDayOfMonth())
                + "T" + dos(d.getHour()) + ":" + dos(d.getMinute());
    }
    public static String isoFecha(Object o) {
        LocalDateTime d = dt(o);
        return d == null ? "" : d.getYear() + "-" + dos(d.getMonthValue()) + "-" + dos(d.getDayOfMonth());
    }
    public static String iata(String ciudad) { return Aeropuertos.iata(ciudad); }

    public static String duracion(Object minutos) {
        int m = minutos == null ? 0 : ((Number) minutos).intValue();
        return (m / 60) + " h " + dos(m % 60) + " min";
    }

    public static String badge(String estado) {
        if (estado == null) return "neutral";
        switch (estado) {
            case "Confirmada": case "Programado": case "Disponible": case "Activa": case "Realizado":
            case "Pagado": case "ADMIN": return "ok";
            case "Retrasado": case "En vuelo": case "Pendiente": case "Embarque": case "En curso": return "warn";
            case "Cancelada": case "Cancelado": case "Mantenimiento": case "Inactiva": case "Inactivo": case "Reembolsada": return "bad";
            case "Finalizado": case "PASAJERO": return "info";
            default: return "neutral";
        }
    }
    public static String mayus(String s) { return s == null ? "" : s.toUpperCase(new Locale("es", "PE")); }
    public static String iniciales(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) return "?";
        String[] p = nombre.trim().split("\\s+");
        String r = p[0].substring(0, 1) + (p.length > 1 ? p[p.length - 1].substring(0, 1) : "");
        return r.toUpperCase();
    }
}
