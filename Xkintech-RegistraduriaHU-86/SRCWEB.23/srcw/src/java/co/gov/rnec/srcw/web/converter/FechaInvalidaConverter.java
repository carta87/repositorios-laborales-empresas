/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

/**
 * Este es el convertidor a emplear en los campos de texto que permiten el
 * ingreso de fechas inválidas
 *
 * @author Sergio
 */
@FacesConverter(value = "fechaInvalidaConverter")
public class FechaInvalidaConverter implements Converter {

    /**
     * Implementación del método de la interfaz <code>Converter</code> la cual
     * nos retorna un objeto <code>FechaInvalidaDataModel</code> a partir del
     * <code>String</code> ingresado en el campo de texto
     *
     * @param context Contexto de la aplicación del componente que emplea el
     * convertidor
     * @param component El componente que emplea en convertidor
     * @param value El valor ingresado en el convertidor
     * @return Un objeto <code>FechaInvalidaDataModel</code>
     */
    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        ///OJO, PARA QUE SEA GENÉRICO, LA LÓGICA DE ASIGNACIÓN DE OBSERVACIONES DEBE IR EN EL DATAMODEL
        //Debe tomar el ID de componente y le asigna las observaciones en el mapa
        FechaInvalidaDataModel f = new FechaInvalidaDataModel();
        f.setFechaString(value);
        if (value == null || value.equals("")) {
            return f;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        try {
            Date d = sdf.parse(value);
            f.setFechaDate(d);
        } catch (ParseException ex) {
        }
        return f;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) {
            return null;
        }
        FechaInvalidaDataModel fidm = (FechaInvalidaDataModel) value;
        return fidm.toString();
    }

}
