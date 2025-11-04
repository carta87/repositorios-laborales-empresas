/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author Leonardo Herrera Rojas
 */
@FacesConverter(value="tipoAntecedenteNotaRCxJSFConverter", forClass = co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx.class)
public class TipoAntecedenteNotaRCxJSFConverter extends EntityAbstractConverter {
    
    private JpaGenericController<TipoAntecedenteNotaRCx> jpaTipoAntecedenteNotaRCx = 
            new JpaGenericController<TipoAntecedenteNotaRCx>(TipoAntecedenteNotaRCx.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if(value == null || value.isEmpty() || super.seleccione.equals(value)){
            return null;
        } else {
            return jpaTipoAntecedenteNotaRCx.find(Integer.parseInt(value));
            
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if(value instanceof TipoAntecedenteNotaRCx){
            return ((TipoAntecedenteNotaRCx)value).getIdAntecedenteNota().toString();
        } else {
            return null;
        }
    }
    
}


