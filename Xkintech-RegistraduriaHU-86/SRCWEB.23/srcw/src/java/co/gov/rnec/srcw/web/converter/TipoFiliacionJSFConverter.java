/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.TipoFiliacion;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author Leonardo Herrera Rojas
 */
@FacesConverter(value="tipoFiliacionJSFConverter", forClass = co.gov.rnec.srcw.model.TipoFiliacion.class)
public class TipoFiliacionJSFConverter extends EntityAbstractConverter{
    
    private JpaGenericController<TipoFiliacion> tipoFiliacionFacade = new JpaGenericController<TipoFiliacion>(TipoFiliacion.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if(value == null || value.isEmpty() || super.seleccione.equals(value)){
            return null;
        } else {
            return tipoFiliacionFacade.find(value.charAt(0));            
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if(value instanceof TipoFiliacion){
            return ((TipoFiliacion)value).getCodTipoFiliacion() + "";
        } else {
            return null;
        }
    }
}


