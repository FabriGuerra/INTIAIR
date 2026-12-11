package com.intiair.api;

import com.intiair.dto.VueloDTO;
import com.intiair.util.Aeropuertos;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class VueloJson {
    public int id;
    public String codigo, origen, destino, origenIata, destinoIata, estado, puerta, terminal, aeronave;
    public LocalDateTime salida, llegada, embarque;
    public int duracionMin, capacidad, asientosLibres, ocupacionPct;
    public BigDecimal tarifaBase;
    public boolean vendible;
    public Map<String, String> enlaces = new LinkedHashMap<>();

    public static VueloJson de(VueloDTO v) {
        VueloJson j = new VueloJson();
        j.id = v.getId(); j.codigo = v.getCodigo();
        j.origen = v.getOrigen(); j.destino = v.getDestino();
        j.origenIata = Aeropuertos.iata(v.getOrigen()); j.destinoIata = Aeropuertos.iata(v.getDestino());
        j.estado = v.getEstadoVisible(); j.puerta = v.getPuerta(); j.terminal = v.getTerminal();
        j.aeronave = v.getModelo() == null ? null : v.getModelo() + " (" + v.getMatricula() + ")";
        j.salida = v.getSalida(); j.llegada = v.getLlegada(); j.embarque = v.getEmbarque();
        j.duracionMin = v.getDuracionMin(); j.capacidad = v.getCapacidad(); j.asientosLibres = v.getAsientos();
        j.ocupacionPct = v.getOcupacion(); j.tarifaBase = v.getPrecio(); j.vendible = v.isVendible();
        j.enlaces.put("self", "/api/v1/vuelos/" + v.getId());
        j.enlaces.put("asientos", "/api/v1/vuelos/" + v.getId() + "/asientos");
        j.enlaces.put("detalle", "/vuelo.xhtml?id=" + v.getId());
        if (j.vendible) j.enlaces.put("reservar", "/asientos?vuelo=" + v.getId());
        return j;
    }
}
