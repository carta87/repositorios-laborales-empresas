package co.gov.rnec.srcw.web.converter;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.HorarioIngreso;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

/**
 * Clase convertidor para el manejo de los horarios de ingreso de un grupo.
 * 
 * <p>Fecha de creación: 16-10-2018.</p>
 * 
 * @author María Paredes.
 */
@FacesConverter(value = "horarioIngresoJSFConverter", forClass = co.gov.rnec.srcw.model.HorarioIngreso.class)

public class HorarioIngresoJSFConverter implements Converter {

    private JpaGenericController<HorarioIngreso> horarioFacade = new JpaGenericController<HorarioIngreso>(HorarioIngreso.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty() || !value.matches("\\d+")) {
            return null;
        } else {
            return horarioFacade.find(Integer.parseInt(value));            
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null || !(value instanceof HorarioIngreso)) {
            return null;
        }
        
        return  String.valueOf(((HorarioIngreso) value).getHOICodigo());
    }


}
