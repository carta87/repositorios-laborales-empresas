/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Depto;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author Andrés
 */
@FacesConverter(value = "deptoJSFConverter")
public class DeptoJSFConverter implements Converter {

    private final JpaGenericController<Depto> deptoFacade = new JpaGenericController<Depto>(Depto.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.equals("")) {
            return null;
        }
        return deptoFacade.find(Short.parseShort(value));
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) {
            return "";
        }
        Depto depto = (Depto) value;
        return depto.getCodDepto() + "";
    }

}
