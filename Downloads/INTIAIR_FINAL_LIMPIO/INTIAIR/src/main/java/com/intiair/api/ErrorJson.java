package com.intiair.api;

import java.time.LocalDateTime;
import com.intiair.util.Config;

public class ErrorJson {
    public final int estado;
    public final String error;
    public final String ruta;
    public final LocalDateTime fecha = Config.ahora();

    public ErrorJson(int estado, String error, String ruta) { this.estado = estado; this.error = error; this.ruta = ruta; }
}
