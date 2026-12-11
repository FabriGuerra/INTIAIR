package com.intiair.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BorradorDTO implements Serializable {
    private int vueloId;
    private List<ItemReservaDTO> items = new ArrayList<>();

    public int getVueloId() { return vueloId; }
    public void setVueloId(int v) { vueloId = v; }
    public List<ItemReservaDTO> getItems() { return items; }
    public void setItems(List<ItemReservaDTO> v) { items = v; }
    public BigDecimal getTotal() {
        BigDecimal t = BigDecimal.ZERO;
        for (ItemReservaDTO i : items) t = t.add(i.precio);
        return t;
    }
}
