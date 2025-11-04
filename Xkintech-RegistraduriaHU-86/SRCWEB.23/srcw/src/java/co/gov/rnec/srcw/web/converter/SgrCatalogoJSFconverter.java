/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SgrCatalogoDao;
import co.gov.rnec.srcw.model.sgr.SgrCatalogo;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 * Clase converter para manejar los estados de los usuarios
 * 
 * <p>sergio.portilla - Fecha de creación: 23/11/2018</p>
 */
@FacesConverter(value ="sgrCatalogoJSFconverter", forClass = co.gov.rnec.srcw.model.sgr.SgrCatalogo.class)
public class SgrCatalogoJSFconverter extends EntityAbstractConverter {

    private JpaGenericController<SgrCatalogo> estadoUsuario = new JpaGenericController<SgrCatalogo>(SgrCatalogo.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        SgrCatalogoDao catalogoDao = new SgrCatalogoDao();
        if (value == null || value.isEmpty() || super.seleccione.equals(value)) {
            return null;
        } else {
            return estadoUsuario.find(catalogoDao.buscarPorCodigo(value).getId());

        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value instanceof SgrCatalogo) {
            return ((SgrCatalogo) value).getCodigo();
        } else {
            return null;
        }
    }

}

