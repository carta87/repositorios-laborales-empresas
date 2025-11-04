/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author Andrés
 */
@FacesConverter(value="tipoDeclaranteJuridicoJSFConverter", forClass = co.gov.rnec.srcw.model.TipoDeclaranteJuridico.class)
public class TipoDeclaranteJuridicoJSFConverter extends EntityAbstractConverter {
    
    private final JpaGenericController<TipoDeclaranteJuridico> tipoDeclaranteJuridicoFacade = 
            new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if(value == null || value.isEmpty() || super.seleccione.equals(value)){
            return null;
        } else {
            return tipoDeclaranteJuridicoFacade.find(value);
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if(value instanceof TipoDeclaranteJuridico){
            return ((TipoDeclaranteJuridico)value).getCodTipoDeclaranteJuridico();
        } else {
            return null;
        }
    }
    
}
