/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.web.AbstractCtrl;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author Andrés
 */
@FacesConverter(value = "dateJSFConverter")
public class DateJSFConverter implements Converter {

    private SimpleDateFormat simpleDateFormat = this.simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
    private FacesMessage msg;
    private ResourceBundle properties = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null) {
            return null;
        }
        try {

            Pattern pattern = Pattern.compile("^([0-2][0-9]|3[0-1])(\\/)(0[1-9]|1[0-2])\\2(19[0-9][0-9]|2[0-9][0-9][0-9])$");

            Matcher mather = pattern.matcher(value);

            if (!mather.find() == true) {
                value = "";
                return null;
            } 
            simpleDateFormat.setLenient(false);
            Date ret = simpleDateFormat.parse(value);

            return ret;
        } catch (ParseException ex) {
            Logger.getLogger(DateJSFConverter.class.getName()).log(Level.SEVERE, null, ex);
            msg = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    properties.getString("dateCastingError"),
                    properties.getString("dateCastingError"));
            throw new ConverterException(msg);
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value instanceof Date) {
            Date check = (Date) value;
            return simpleDateFormat.format(check);
        } else {
            msg = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    properties.getString("dateCastingError"),
                    properties.getString("dateCastingError"));
            throw new ConverterException(msg);
        }
    }
}
