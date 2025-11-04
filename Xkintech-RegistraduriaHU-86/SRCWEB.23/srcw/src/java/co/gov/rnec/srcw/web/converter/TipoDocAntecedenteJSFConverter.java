/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author Andrés
 */
@FacesConverter(value="tipoDocAntecedenteJSFConverter", forClass = co.gov.rnec.srcw.model.TipoDocAntecedente.class)
public class TipoDocAntecedenteJSFConverter extends EntityAbstractConverter {
    
    private JpaGenericController<TipoDocAntecedente> tipoDocAntecedenteFacade = 
            new JpaGenericController<TipoDocAntecedente>(TipoDocAntecedente.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if(value == null || value.isEmpty() || super.seleccione.equals(value)){
            return null;
        } else {
            return tipoDocAntecedenteFacade.find(value);
            
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if(value instanceof TipoDocAntecedente){
            return ((TipoDocAntecedente)value).getCodTipoDocAntecedente();
        } else {
            return null;
        }
    }
    
}
