package com.intiair.dto;

import com.intiair.util.Cabina;
import java.io.Serializable;
import java.math.BigDecimal;

public class ItemReservaDTO implements Serializable {
    public String asiento, nombre, documento, clase;
    public BigDecimal precio = BigDecimal.ZERO;

    public String getAsiento() { return asiento; }
    public String getNombre() { return nombre; }
    public String getDocumento() { return documento; }
    public String getClase() { return clase; }
    public String getClaseNombre() { return Cabina.nombreClase(clase); }
    public BigDecimal getPrecio() { return precio; }
}
