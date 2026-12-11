package com.intiair.jsf;

import java.util.ResourceBundle;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

final class JsfUtil {
    private JsfUtil() { }

    static String texto(String clave) {
        FacesContext fc = FacesContext.getCurrentInstance();
        ResourceBundle rb = fc.getApplication().getResourceBundle(fc, "msg");
        return rb.containsKey(clave) ? rb.getString(clave) : clave;
    }

    static void error(String texto) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, texto, null));
    }

    static void conservarMensajes() {
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
    }
}
