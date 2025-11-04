/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author Andrés
 */
@FacesConverter(value="claseDocJSFConverter", forClass = co.gov.rnec.srcw.model.ClaseDoc.class)
public class ClaseDocJSFConverter extends EntityAbstractConverter{
    
    private JpaGenericController<ClaseDoc> claseDocFacade = new JpaGenericController<ClaseDoc>(ClaseDoc.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if(value == null || value.isEmpty() || super.seleccione.equals(value)){
            return null;
        } else {
            return claseDocFacade.find(value);
            
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if(value instanceof ClaseDoc){
            return ((ClaseDoc)value).getClaseDoc();
        } else {
            return null;
        }
    }
    
}
