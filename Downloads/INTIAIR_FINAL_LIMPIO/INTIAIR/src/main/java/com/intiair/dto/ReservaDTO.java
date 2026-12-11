package com.intiair.dto;

import com.intiair.util.Cabina;
import com.intiair.util.Config;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class ReservaDTO implements Serializable {
    private int id, usuarioId, vueloId, duracionMin;
    private String pnr, ticket, asiento, clase, checkinEstado, estado, pasajeroNombre, pasajeroDocumento,
            metodoPago, tarjetaUlt4, codigoVuelo, origen, destino, puerta, terminal, estadoVuelo,
            usuarioNombre, usuarioCorreo;
    private LocalDateTime fecha, salida, canceladaEn;
    private BigDecimal total = BigDecimal.ZERO, reembolso = BigDecimal.ZERO;

    public int getId() { return id; }
    public void setId(int v) { id = v; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int v) { usuarioId = v; }
    public int getVueloId() { return vueloId; }
    public void setVueloId(int v) { vueloId = v; }
    public int getDuracionMin() { return duracionMin; }
    public void setDuracionMin(int v) { duracionMin = v; }
    public String getPnr() { return pnr; }
    public void setPnr(String v) { pnr = v; }
    public String getTicket() { return ticket; }
    public void setTicket(String v) { ticket = v; }
    public String getAsiento() { return asiento; }
    public void setAsiento(String v) { asiento = v; }
    public String getClase() { return clase; }
    public void setClase(String v) { clase = v; }
    public String getCheckinEstado() { return checkinEstado; }
    public void setCheckinEstado(String v) { checkinEstado = v; }
    public String getEstado() { return estado; }
    public void setEstado(String v) { estado = v; }
    public String getPasajeroNombre() { return pasajeroNombre; }
    public void setPasajeroNombre(String v) { pasajeroNombre = v; }
    public String getPasajeroDocumento() { return pasajeroDocumento; }
    public void setPasajeroDocumento(String v) { pasajeroDocumento = v; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String v) { metodoPago = v; }
    public String getTarjetaUlt4() { return tarjetaUlt4; }
    public void setTarjetaUlt4(String v) { tarjetaUlt4 = v; }
    public String getCodigoVuelo() { return codigoVuelo; }
    public void setCodigoVuelo(String v) { codigoVuelo = v; }
    public String getOrigen() { return origen; }
    public void setOrigen(String v) { origen = v; }
    public String getDestino() { return destino; }
    public void setDestino(String v) { destino = v; }
    public String getPuerta() { return puerta; }
    public void setPuerta(String v) { puerta = v; }
    public String getTerminal() { return terminal; }
    public void setTerminal(String v) { terminal = v; }
    public String getEstadoVuelo() { return estadoVuelo; }
    public void setEstadoVuelo(String v) { estadoVuelo = v; }
    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String v) { usuarioNombre = v; }
    public String getUsuarioCorreo() { return usuarioCorreo; }
    public void setUsuarioCorreo(String v) { usuarioCorreo = v; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime v) { fecha = v; }
    public LocalDateTime getSalida() { return salida; }
    public void setSalida(LocalDateTime v) { salida = v; }
    public LocalDateTime getCanceladaEn() { return canceladaEn; }
    public void setCanceladaEn(LocalDateTime v) { canceladaEn = v; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal v) { total = v; }
    public BigDecimal getReembolso() { return reembolso; }
    public void setReembolso(BigDecimal v) { reembolso = v; }

    public boolean isConfirmada() { return "Confirmada".equals(estado); }
    public boolean isCheckinRealizado() { return "Realizado".equals(checkinEstado); }
    public boolean isVueloCancelado() { return "Cancelado".equals(estadoVuelo); }
    public LocalDateTime getLlegada() { return salida == null ? null : salida.plusMinutes(duracionMin); }
    public LocalDateTime getEmbarque() { return salida == null ? null : salida.minusMinutes(Config.EMBARQUE_ANTES_MIN); }
    public LocalDateTime getCheckinApertura() { return salida == null ? null : salida.minusHours(Config.CHECKIN_APERTURA_HORAS); }
    public LocalDateTime getCheckinCierre() { return salida == null ? null : salida.minusMinutes(Config.CHECKIN_CIERRE_MIN); }
    public boolean isPasado() { return salida != null && Config.ahora().isAfter(salida); }

    public boolean isCheckinAbierto() {
        if (!isConfirmada() || isCheckinRealizado() || isVueloCancelado() || salida == null) return false;
        LocalDateTime ahora = Config.ahora();
        return !ahora.isBefore(getCheckinApertura()) && ahora.isBefore(getCheckinCierre());
    }
    public boolean isCheckinPorAbrir() {
        return isConfirmada() && !isCheckinRealizado() && !isVueloCancelado() && salida != null
                && Config.ahora().isBefore(getCheckinApertura());
    }
    public boolean isPuedeBoarding() { return isConfirmada() && isCheckinRealizado() && !isVueloCancelado(); }
    public boolean isPuedeCancelar() {
        return isConfirmada() && salida != null
                && Config.ahora().isBefore(salida.minusHours(Config.CANCELACION_LIMITE_HORAS));
    }

    public BigDecimal getReembolsoEstimado() {
        if (!isPuedeCancelar()) return BigDecimal.ZERO;
        boolean mas24 = Config.ahora().isBefore(salida.minusHours(24));
        return total.multiply(new BigDecimal(mas24 ? "0.90" : "0.50")).setScale(2, RoundingMode.HALF_UP);
    }
    public String getClaseNombre() { return Cabina.nombreClase(clase); }
    public int getGrupo() { return Cabina.grupoEmbarque(clase); }

    public String getEstadoVisible() {
        if (!isConfirmada()) return estado;
        if (isVueloCancelado()) return "Cancelado";
        return isPasado() ? "Finalizado" : "Confirmada";
    }

    public String getCodigoBcbp() {
        String nombre = pasajeroNombre == null ? "" : pasajeroNombre.toUpperCase().replaceAll("[^A-Z ]", "");
        String[] p = nombre.trim().split("\\s+");
        String apellido = p.length > 1 ? p[p.length - 2] : p[0];
        String resto = p.length > 1 ? p[0] : "";
        String ident = (apellido + "/" + resto + "                       ").substring(0, 20);
        int dia = salida == null ? 1 : salida.getDayOfYear();
        String asi = asiento == null ? "" : String.format("%4s", asiento).replace(' ', '0');
        return "M1" + ident + "E" + pnr + " " + com.intiair.util.Aeropuertos.iata(origen)
                + com.intiair.util.Aeropuertos.iata(destino) + Config.CODIGO_AEROLINEA + " "
                + String.format("%5s", codigoVuelo.replace(Config.CODIGO_AEROLINEA, "")).replace(' ', '0') + " "
                + String.format("%03d", dia) + (clase == null ? "Y" : clase.substring(0, 1)) + asi
                + String.format("%04d", id % 10000) + "100";
    }
}
