/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Banco;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 * <p>Clase convertidor para el manejo de los bancos en los formularios.</p>
 * @author Leonardo Reyes.
 */
@FacesConverter(value="bancoJSFConverter", forClass = co.gov.rnec.srcw.model.Oficina.class)
public class BancoJSFConverter extends EntityAbstractConverter {
    
    private final JpaGenericController<Banco> bancoFacade = new JpaGenericController<Banco>(Banco.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty() || super.seleccione.equals(value) || !value.matches("\\d+")) {
            return null;
        } else {
            return bancoFacade.find(new Long(value));            
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null || !(value instanceof Banco)) {
            return null;
        }
        
        return ((Banco) value).getId() + "";
    }
    
}
