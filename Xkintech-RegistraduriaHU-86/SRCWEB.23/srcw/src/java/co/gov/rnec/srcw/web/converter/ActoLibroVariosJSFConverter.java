/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ActoLibroVarios;
import co.gov.rnec.srcw.model.TipoFiliacion;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author LEONARDO HERRERA ROJAS
 */
@FacesConverter(value = "actoLibroVariosJSFConverter", forClass = co.gov.rnec.srcw.model.ActoLibroVarios.class)
public class ActoLibroVariosJSFConverter extends EntityAbstractConverter {

    private JpaGenericController<ActoLibroVarios> jpaActoLibroVarios = new JpaGenericController<ActoLibroVarios>(ActoLibroVarios.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty() || super.seleccione.equals(value)) {
            return null;
        } else {
            return jpaActoLibroVarios.find(Integer.parseInt(value));
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value instanceof ActoLibroVarios) {
            return String.valueOf(((ActoLibroVarios) value).getCodActo());
        } else {
            return null;
        }
    }
}
