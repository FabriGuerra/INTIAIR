package com.intiair.jsf;

import com.intiair.util.Config;
import java.time.LocalDate;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

@FacesValidator("fechaFutura")
public class FechaFuturaValidator implements Validator<LocalDate> {
    @Override
    public void validate(FacesContext fc, UIComponent c, LocalDate valor) {
        if (valor != null && valor.isBefore(Config.ahora().toLocalDate()))
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR, JsfUtil.texto("validacion.fechaPasada"), null));
    }
}
