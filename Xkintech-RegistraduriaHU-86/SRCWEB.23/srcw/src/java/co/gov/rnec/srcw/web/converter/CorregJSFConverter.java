/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Correg;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author Leonardo Herrera Rojas
 * <ul>
 *     <li>Modificación: se Cambia el valor de retorno en getAsString de codCorr -> idCorr. Cesar David Cañas GAmboa - 2020/03/02</li>
 * </ul>
 */
@FacesConverter(value="corregJSFConverter", forClass = co.gov.rnec.srcw.model.Correg.class)
public class CorregJSFConverter extends EntityAbstractConverter {
    
    private JpaGenericController<Correg> corregFacade = new JpaGenericController<Correg>(Correg.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if(value == null || value.isEmpty() || super.seleccione.equals(value.trim())){
            return null;
        } else {
            return corregFacade.find(Integer.parseInt(value));            
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if(value instanceof Correg){
            return ((Correg)value).getIdCorreg()+ "";
        } else if(value == null){
            return super.seleccione;
        }else{
            return null;
        }
    }
}