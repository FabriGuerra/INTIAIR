package com.intiair.api;

import com.intiair.dto.ReservaDTO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReservaJson {
    public int id, vueloId;
    public String pnr, ticket, pasajero, asiento, clase, estado, checkin, vuelo, origen, destino, puerta, terminal;
    public LocalDateTime salida, fechaCompra;
    public BigDecimal total, reembolso;
    public boolean checkinAbierto, puedeCancelar;
    public Map<String, String> enlaces = new LinkedHashMap<>();

    public static ReservaJson de(ReservaDTO r) {
        ReservaJson j = new ReservaJson();
        j.id = r.getId(); j.vueloId = r.getVueloId(); j.pnr = r.getPnr(); j.ticket = r.getTicket();
        j.pasajero = r.getPasajeroNombre(); j.asiento = r.getAsiento(); j.clase = r.getClase();
        j.estado = r.getEstado(); j.checkin = r.getCheckinEstado(); j.vuelo = r.getCodigoVuelo();
        j.origen = r.getOrigen(); j.destino = r.getDestino(); j.puerta = r.getPuerta(); j.terminal = r.getTerminal();
        j.salida = r.getSalida(); j.fechaCompra = r.getFecha(); j.total = r.getTotal();
        j.reembolso = r.getReembolso() != null && r.getReembolso().signum() > 0 ? r.getReembolso() : null;
        j.checkinAbierto = r.isCheckinAbierto(); j.puedeCancelar = r.isPuedeCancelar();
        j.enlaces.put("self", "/api/v1/reservas/" + r.getPnr());
        j.enlaces.put("vuelo", "/api/v1/vuelos/" + r.getVueloId());
        j.enlaces.put("detalle", "/pasajero/reserva?pnr=" + r.getPnr());
        return j;
    }
}
