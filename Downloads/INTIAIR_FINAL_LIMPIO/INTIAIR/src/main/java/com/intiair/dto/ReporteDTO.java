package com.intiair.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ReporteDTO {
    private int vuelosRealizados;
    private int reservasConfirmadas;
    private int ocupacionPromedio;
    private BigDecimal ventasTotales = BigDecimal.ZERO;
    private List<RutaOcupacion> ocupacionPorRuta = new ArrayList<>();
    private List<VentaClase> ventasPorClase = new ArrayList<>();

    public int getVuelosRealizados() { return vuelosRealizados; }
    public void setVuelosRealizados(int n) { vuelosRealizados = n; }
    public int getReservasConfirmadas() { return reservasConfirmadas; }
    public void setReservasConfirmadas(int n) { reservasConfirmadas = n; }
    public int getOcupacionPromedio() { return ocupacionPromedio; }
    public void setOcupacionPromedio(int n) { ocupacionPromedio = n; }
    public BigDecimal getVentasTotales() { return ventasTotales; }
    public void setVentasTotales(BigDecimal n) { ventasTotales = n; }
    public List<RutaOcupacion> getOcupacionPorRuta() { return ocupacionPorRuta; }
    public void setOcupacionPorRuta(List<RutaOcupacion> filas) { ocupacionPorRuta = filas; }
    public List<VentaClase> getVentasPorClase() { return ventasPorClase; }
    public void setVentasPorClase(List<VentaClase> filas) { ventasPorClase = filas; }

    public static class RutaOcupacion {
        private final String codigo, origen, destino;
        private final int porcentaje, reservas;
        public RutaOcupacion(String codigo, String origen, String destino,
                             int porcentaje, int reservas) {
            this.codigo = codigo; this.origen = origen; this.destino = destino;
            this.porcentaje = porcentaje; this.reservas = reservas;
        }
        public String getCodigo() { return codigo; }
        public String getOrigen() { return origen; }
        public String getDestino() { return destino; }
        public int getPorcentaje() { return porcentaje; }
        public int getReservas() { return reservas; }
    }
    public static class VentaClase {
        private final String clase, nombre;
        private final BigDecimal importe;
        public VentaClase(String clase, String nombre, BigDecimal importe) {
            this.clase = clase; this.nombre = nombre; this.importe = importe;
        }
        public String getClase() { return clase; }
        public String getNombre() { return nombre; }
        public BigDecimal getImporte() { return importe; }
    }
    public static class RutaFiltro {
        private final String clave, nombre;
        public RutaFiltro(String clave, String nombre) {
            this.clave = clave; this.nombre = nombre;
        }
        public String getClave() { return clave; }
        public String getNombre() { return nombre; }
    }
}
