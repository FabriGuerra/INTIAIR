package com.intiair.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Intentos {
    private Intentos() { }
    private static final int MAX = 5;
    private static final long BLOQUEO_MS = 10 * 60 * 1000L;
    private static final Map<String, long[]> REGISTRO = new ConcurrentHashMap<>(); 

    public static long segundosBloqueado(String clave) {
        long[] r = REGISTRO.get(clave);
        if (r == null || r[1] == 0) return 0;
        long falta = r[1] - System.currentTimeMillis();
        if (falta <= 0) { REGISTRO.remove(clave); return 0; }
        return (falta + 999) / 1000;
    }
    public static void fallo(String clave) {
        REGISTRO.compute(clave, (k, r) -> {
            if (r == null) r = new long[]{0, 0};
            r[0]++;
            if (r[0] >= MAX) r[1] = System.currentTimeMillis() + BLOQUEO_MS;
            return r;
        });
        if (REGISTRO.size() > 5000) REGISTRO.entrySet().removeIf(e -> e.getValue()[1] != 0 && e.getValue()[1] < System.currentTimeMillis());
    }
    public static void exito(String clave) { REGISTRO.remove(clave); }
}
