/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Sexo;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author Leonardo Herrera Rojas
 */
@FacesConverter(value="sexoJSFConverter", forClass = co.gov.rnec.srcw.model.Sexo.class)
public class SexoJSFConverter extends EntityAbstractConverter{
    
    private final JpaGenericController<Sexo> sexoFacade = new JpaGenericController<>(Sexo.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if(value == null || value.isEmpty() || super.seleccione.equals(value)){
            return null;
        } else {
            return sexoFacade.find(value);
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if(value instanceof Sexo){
            return ((Sexo)value).getCodSexo();
        } else {
            return null;
        }
    }
}
