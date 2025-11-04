/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.web.AbstractCtrl;
import java.util.Calendar;
import java.util.Date;
import java.util.ResourceBundle;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

/**
 * Validador Faces de presentacion, que valida que una fecha no sea mayor que la
 * fecha actual
 *
 * @author Angel Andres Rojas
 */
@FacesValidator("dateJSFValidator")
public class DateJSFValidator implements Validator {

    /**
     * Metodo que valida que la fecha no sea mayor que la fecha actual
     *
     * @param context
     * @param component
     * @param value
     * @throws ValidatorException
     */
    @Override
    public void validate(FacesContext context, UIComponent component, Object value) throws ValidatorException {
        if (value != null) {
            FacesMessage msg;
            ResourceBundle properties = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
            try {            
                if (value instanceof Date) {
                    Calendar calendar = Calendar.getInstance();
                    Date toCheck = (Date) value;
                    calendar.setTime(toCheck);
                } else {
                    msg = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            properties.getString("dateCastingError"),
                            properties.getString("dateCastingError"));
                    throw new ValidatorException(msg);
                }
            } catch (Exception ex) {
                msg = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            properties.getString("dateCastingError"),
                            properties.getString("dateCastingError"));
                    throw new ValidatorException(msg);
            }
        }
    }
}
