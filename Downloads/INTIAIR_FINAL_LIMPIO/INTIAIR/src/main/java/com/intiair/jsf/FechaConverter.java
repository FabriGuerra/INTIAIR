package com.intiair.jsf;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;

@FacesConverter("fechaConverter")
public class FechaConverter implements Converter<LocalDate> {
    @Override
    public LocalDate getAsObject(FacesContext fc, UIComponent c, String valor) {
        if (valor == null || valor.trim().isEmpty()) return null;
        try { return LocalDate.parse(valor.trim()); }
        catch (DateTimeParseException e) {
            throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR, JsfUtil.texto("validacion.fecha"), null));
        }
    }

    @Override
    public String getAsString(FacesContext fc, UIComponent c, LocalDate valor) { return valor == null ? "" : valor.toString(); }
}
