package com.intiair.api;

public class ApiException extends RuntimeException {
    private final int estado;
    public ApiException(int estado, String mensaje) { super(mensaje); this.estado = estado; }
    public int getEstado() { return estado; }

    public static ApiException noEncontrado(String que) { return new ApiException(404, que + " no encontrado."); }
    public static ApiException solicitudInvalida(String mensaje) { return new ApiException(400, mensaje); }
}
