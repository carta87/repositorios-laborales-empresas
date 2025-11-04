/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

/**
 *
 * @author cesar.cañas
 */

@FacesConverter(value="factorRhConverter")
public class FactorRhConverter extends EntityAbstractConverter{
    
    final public static String TOKEN_RH_SIN_VALOR = "RH_SIN_VALOR";
    final private String EMPTY_STRING = "";
    
    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if(value == null || value.equals(EMPTY_STRING)){
           return null;
        } else if(value.equals(TOKEN_RH_SIN_VALOR)){
            return EMPTY_STRING;
        } else {
            return value;
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {

        if(value == null){
            return EMPTY_STRING;
        }else if(((String)value).isEmpty()){
            return TOKEN_RH_SIN_VALOR;
        } else {
            return (String)value;
        }
    }
}
