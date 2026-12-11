package com.intiair.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public class UsuarioDTO implements Serializable {
    private int id;
    private String nombre, correo, rol, documento, telefono;
    private boolean activo = true;
    private LocalDateTime creado, ultimoAcceso;
    private long fotoVer;                 
    private boolean google, sinClave;      

    public int getId() { return id; }
    public void setId(int v) { id = v; }
    public String getNombre() { return nombre; }
    public void setNombre(String v) { nombre = v; }
    public String getCorreo() { return correo; }
    public void setCorreo(String v) { correo = v; }
    public String getRol() { return rol; }
    public void setRol(String v) { rol = v; }
    public String getDocumento() { return documento; }
    public void setDocumento(String v) { documento = v; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String v) { telefono = v; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean v) { activo = v; }
    public LocalDateTime getCreado() { return creado; }
    public void setCreado(LocalDateTime v) { creado = v; }
    public LocalDateTime getUltimoAcceso() { return ultimoAcceso; }
    public void setUltimoAcceso(LocalDateTime v) { ultimoAcceso = v; }

    public long getFotoVer() { return fotoVer; }
    public void setFotoVer(long v) { fotoVer = v; }
    public boolean isTieneFoto() { return fotoVer > 0; }
    public boolean isGoogle() { return google; }
    public void setGoogle(boolean v) { google = v; }
    public boolean isSinClave() { return sinClave; }
    public void setSinClave(boolean v) { sinClave = v; }

    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(rol) || "ADMINISTRADOR".equalsIgnoreCase(rol); }
    public String getPrimerNombre() {
        if (nombre == null) return "";
        int i = nombre.trim().indexOf(' ');
        return i < 0 ? nombre.trim() : nombre.trim().substring(0, i);
    }
}
