/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.TipoOficina;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author Andrés
 */
@FacesConverter(value="tipoOficinaJSFConverter", forClass = co.gov.rnec.srcw.model.TipoOficina.class)
public class TipoOficinaJSFConverter extends EntityAbstractConverter{
    
    private final JpaGenericController<TipoOficina> tipoOficinaFacade = new JpaGenericController<TipoOficina>(TipoOficina.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if(value == null || value.isEmpty() || super.seleccione.equals(value)){
            return null;
        } else {
            return tipoOficinaFacade.find(value);            
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if(value instanceof TipoOficina){
            return ((TipoOficina)value).getTipoOficina();
        } else {
            return null;
        }
    }
    
}
