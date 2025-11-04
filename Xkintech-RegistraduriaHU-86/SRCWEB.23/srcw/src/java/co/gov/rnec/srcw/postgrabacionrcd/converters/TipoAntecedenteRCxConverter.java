/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.postgrabacionrcd.converters;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author SIE-DEV
 */
@FacesConverter(value = "tipoAntecedenteRCxConverter")
public class TipoAntecedenteRCxConverter implements Converter {

    private JpaGenericController<TipoAntecedenteRCx> daoTipoAntecedenteRCx;

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        daoTipoAntecedenteRCx = new JpaGenericController<TipoAntecedenteRCx>(TipoAntecedenteRCx.class);
        if (value == null || value.equals("")) {
            return null;
        }
        return daoTipoAntecedenteRCx.find(Integer.parseInt(value));
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) {
            return "";
        }
        TipoAntecedenteRCx tipoAntecedenteRCx = (TipoAntecedenteRCx) value;
        return tipoAntecedenteRCx.getIdTipoAntecedenteRCx() + "";
    }

}
