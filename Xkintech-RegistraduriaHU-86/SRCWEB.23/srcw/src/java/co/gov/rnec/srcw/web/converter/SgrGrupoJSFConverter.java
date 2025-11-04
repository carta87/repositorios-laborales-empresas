/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.AdministrarGruposDAO;
import co.gov.rnec.srcw.model.sgr.SgrGrupo;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

/**
 * Clase convertidor para el manejo de los grupos.
 * 
 * <p>Fecha de creación: 08-10-2018.</p>
 * 
 * @author María Paredes.
 */
@FacesConverter(value="sgrGrupoJSFConverter", forClass = co.gov.rnec.srcw.model.sgr.SgrGrupo.class)
public class SgrGrupoJSFConverter implements Converter {
    private final AdministrarGruposDAO gruposFacade = new AdministrarGruposDAO();

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty() || !value.matches("\\d+")) {
            return null;
        } else {
            return gruposFacade.find(Long.parseLong(value));            
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null || !(value instanceof SgrGrupo)) {
            return null;
        }
        
        return String.valueOf(((SgrGrupo) value).getId());
    }
}
