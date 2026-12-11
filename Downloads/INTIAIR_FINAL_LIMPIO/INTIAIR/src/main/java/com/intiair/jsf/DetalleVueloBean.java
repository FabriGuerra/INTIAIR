package com.intiair.jsf;

import com.intiair.dao.VueloDAO;
import com.intiair.dto.VueloDTO;
import com.intiair.util.Cabina;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

@ManagedBean(name = "detalleVuelo")
@ViewScoped
public class DetalleVueloBean implements Serializable {
    private static final long serialVersionUID = 1L;

    public static class ClaseCabina implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String clase; private final BigDecimal precio; private int libres, ocupados;
        ClaseCabina(String clase, BigDecimal precio) { this.clase = clase; this.precio = precio; }
        public String getClase() { return clase; }
        public BigDecimal getPrecio() { return precio; }
        public int getLibres() { return libres; }
        public int getOcupados() { return ocupados; }
        public int getTotal() { return libres + ocupados; }
    }

    private int id;
    private VueloDTO vuelo;
    private List<ClaseCabina> cabina = new ArrayList<>();

    public String cargar() {
        vuelo = new VueloDAO().porId(id);
        if (vuelo == null) {
            JsfUtil.error(JsfUtil.texto("detalle.noExiste"));
            JsfUtil.conservarMensajes();
            return "buscar";                       
        }
        Set<String> ocupados = new VueloDAO().asientosOcupados(id);
        Map<String, ClaseCabina> m = new LinkedHashMap<>();
        for (int f = 1; f <= Cabina.filas(vuelo.getCapacidad()); f++) {
            String k = Cabina.clasePorFila(f);
            ClaseCabina c = m.computeIfAbsent(k, x -> new ClaseCabina(Cabina.nombreClase(x), Cabina.precio(vuelo.getPrecio(), x)));
            for (String l : Cabina.LETRAS) {
                String a = f + l;
                if (!Cabina.existe(a, vuelo.getCapacidad())) continue;
                if (ocupados.contains(a)) c.ocupados++; else c.libres++;
            }
        }
        cabina = new ArrayList<>(m.values());
        return null;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public VueloDTO getVuelo() { return vuelo; }
    public List<ClaseCabina> getCabina() { return cabina; }
}
