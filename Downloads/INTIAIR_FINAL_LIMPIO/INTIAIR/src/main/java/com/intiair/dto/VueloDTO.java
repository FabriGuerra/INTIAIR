package com.intiair.dto;

import com.intiair.util.Config;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class VueloDTO implements Serializable {
    private int id, capacidad, asientos, duracionMin, aeronaveId;
    private String codigo, origen, destino, puerta, terminal, estado = "Programado", matricula, modelo;
    private LocalDateTime salida;
    private BigDecimal precio = BigDecimal.ZERO;

    public int getId() { return id; }
    public void setId(int v) { id = v; }
    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int v) { capacidad = v; }

    public int getAsientos() { return asientos; }
    public void setAsientos(int v) { asientos = v; }
    public int getDuracionMin() { return duracionMin; }
    public void setDuracionMin(int v) { duracionMin = v; }
    public int getAeronaveId() { return aeronaveId; }
    public void setAeronaveId(int v) { aeronaveId = v; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String v) { codigo = v; }
    public String getOrigen() { return origen; }
    public void setOrigen(String v) { origen = v; }
    public String getDestino() { return destino; }
    public void setDestino(String v) { destino = v; }
    public String getPuerta() { return puerta; }
    public void setPuerta(String v) { puerta = v; }
    public String getTerminal() { return terminal; }
    public void setTerminal(String v) { terminal = v; }
    public String getEstado() { return estado; }
    public void setEstado(String v) { estado = v; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String v) { matricula = v; }
    public String getModelo() { return modelo; }
    public void setModelo(String v) { modelo = v; }
    public LocalDateTime getSalida() { return salida; }
    public void setSalida(LocalDateTime v) { salida = v; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal v) { precio = v; }

    public LocalDateTime getLlegada() { return salida == null ? null : salida.plusMinutes(duracionMin); }
    public int getVendidos() { return Math.max(0, capacidad - asientos); }
    public int getOcupacion() { return capacidad == 0 ? 0 : (int) Math.round(100.0 * getVendidos() / capacidad); }
    public LocalDateTime getEmbarque() { return salida == null ? null : salida.minusMinutes(Config.EMBARQUE_ANTES_MIN); }

    public String getEstadoVisible() {
        if ("Cancelado".equals(estado)) return "Cancelado";
        LocalDateTime ahora = Config.ahora();
        if (salida != null) {
            if (ahora.isAfter(getLlegada())) return "Finalizado";
            if (ahora.isAfter(salida)) return "En vuelo";
        }
        return estado;
    }

    public boolean isVendible() {
        return salida != null && !"Cancelado".equals(estado) && asientos > 0
                && Config.ahora().isBefore(salida.minusMinutes(Config.VENTA_CIERRE_MIN));
    }
    public boolean isPocosAsientos() { return asientos > 0 && asientos <= 10; }
}
