package com.intiair.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Cabina {
    private Cabina() { }

    public static final String[] LETRAS = {"A", "B", "C", "D", "E", "F"};
    public static final int FILAS_PREMIUM = 2;       
    public static final int FILAS_EJECUTIVA_HASTA = 6; 

    public static String clasePorFila(int fila) {
        if (fila <= FILAS_PREMIUM) return "Premium";
        if (fila <= FILAS_EJECUTIVA_HASTA) return "Ejecutiva";
        return "Economica";
    }
    public static BigDecimal factor(String clase) {
        switch (clase) {
            case "Premium": return new BigDecimal("1.80");
            case "Ejecutiva": return new BigDecimal("1.40");
            default: return BigDecimal.ONE;
        }
    }
    public static BigDecimal precio(BigDecimal base, String clase) {
        return base.multiply(factor(clase)).setScale(2, RoundingMode.HALF_UP);
    }
    public static int filas(int capacidad) { return (capacidad + 5) / 6; }

    public static int fila(String asiento) {
        if (asiento == null || !asiento.matches("[0-9]{1,2}[A-F]")) return -1;
        return Integer.parseInt(asiento.substring(0, asiento.length() - 1));
    }

    public static boolean existe(String asiento, int capacidad) {
        int f = fila(asiento);
        if (f < 1 || f > filas(capacidad)) return false;
        int col = asiento.charAt(asiento.length() - 1) - 'A';
        return (f - 1) * 6 + col < capacidad;
    }

    public static int grupoEmbarque(String clase) {
        return "Premium".equals(clase) ? 1 : "Ejecutiva".equals(clase) ? 2 : 3;
    }
    public static String nombreClase(String clase) {
        return "Economica".equals(clase) ? "Económica" : clase;
    }
}
