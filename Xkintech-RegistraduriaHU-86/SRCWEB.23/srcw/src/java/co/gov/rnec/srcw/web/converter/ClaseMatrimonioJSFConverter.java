/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseMatrimonio;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author Andrés
 */
@FacesConverter(value="claseMatrimonioJSFConverter", forClass = co.gov.rnec.srcw.model.ClaseMatrimonio.class)
public class ClaseMatrimonioJSFConverter extends EntityAbstractConverter {
    
    private JpaGenericController<ClaseMatrimonio> claseMatrimonioFacade = new JpaGenericController<ClaseMatrimonio>(ClaseMatrimonio.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if(value == null || value.isEmpty() || super.seleccione.equals(value)){
            return null;
        } else {
            return claseMatrimonioFacade.find(value);            
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if(value instanceof ClaseMatrimonio){
            return ((ClaseMatrimonio)value).getCodClaseMatrimonio();
        } else {
            return null;
        }
    }
    
}
