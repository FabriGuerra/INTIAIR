package com.intiair.jsf;

import com.intiair.dao.VueloDAO;
import com.intiair.dto.VueloDTO;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.model.SelectItem;

@ManagedBean(name = "busquedaVuelos")
@ViewScoped
public class BusquedaVuelosBean implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int POR_PAGINA = 10;

    private String origen = "", destino = "";
    private LocalDate fecha;
    private List<SelectItem> ciudades = new ArrayList<>();
    private List<VueloDTO> vuelos = new ArrayList<>();
    private String orden = "salida";
    private boolean ascendente = true;
    private int pagina = 0;

    @PostConstruct
    public void cargarCiudades() {
        for (String c : new VueloDAO().ciudades()) ciudades.add(new SelectItem(c, c));
    }

    public void iniciar() { buscar(); }

    public String buscar() {
        if (!origen.isEmpty() && origen.equals(destino)) {
            JsfUtil.error(JsfUtil.texto("vuelos.error.mismaCiudad"));
            return null;
        }
        vuelos = new VueloDAO().buscar(origen, destino, fecha);
        pagina = 0;
        ordenar();
        return null;
    }

    public String ordenarPor(String campo) {
        if (campo.equals(orden)) ascendente = !ascendente; else { orden = campo; ascendente = true; }
        ordenar();
        return null;
    }

    private void ordenar() {
        Comparator<VueloDTO> c = "precio".equals(orden)
                ? Comparator.comparing(VueloDTO::getPrecio)
                : Comparator.comparing(VueloDTO::getSalida);
        vuelos.sort(ascendente ? c : c.reversed());
    }

    public String flecha(String campo) { return !campo.equals(orden) ? "" : (ascendente ? " ▲" : " ▼"); }

    public List<VueloDTO> getPaginaActual() {
        int desde = pagina * POR_PAGINA;
        return vuelos.subList(Math.min(desde, vuelos.size()), Math.min(vuelos.size(), desde + POR_PAGINA));
    }
    public int getTotalPaginas() { return Math.max(1, (vuelos.size() + POR_PAGINA - 1) / POR_PAGINA); }
    public String siguiente() { if (pagina + 1 < getTotalPaginas()) pagina++; return null; }
    public String anterior() { if (pagina > 0) pagina--; return null; }
    public int getPagina() { return pagina + 1; }
    public boolean isPrimera() { return pagina == 0; }
    public boolean isUltima() { return pagina + 1 >= getTotalPaginas(); }

    public String getOrigen() { return origen; }
    public void setOrigen(String v) { origen = v == null ? "" : v; }
    public String getDestino() { return destino; }
    public void setDestino(String v) { destino = v == null ? "" : v; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate v) { fecha = v; }
    public List<SelectItem> getCiudades() { return ciudades; }
    public List<VueloDTO> getVuelos() { return vuelos; }
    public String getHoy() { return com.intiair.util.Config.ahora().toLocalDate().toString(); }
}
