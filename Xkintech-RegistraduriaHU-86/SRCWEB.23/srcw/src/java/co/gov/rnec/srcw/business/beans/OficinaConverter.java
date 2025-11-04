package co.gov.rnec.srcw.business.beans;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;

import co.gov.rnec.srcw.dataaccess.dao.IViewOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.ViewOficinaDao;
import co.gov.rnec.srcw.model.ViewOficina;

@FacesConverter("oficinaConverter")
public class OficinaConverter implements Converter{
	String valor;
	

	
 
	@Override
	public Object getAsObject(FacesContext arg0, UIComponent arg1, String value) {
		IViewOficinaDao dao = new ViewOficinaDao();
		String descripcion="";
		try {
			descripcion=value;
		} catch (NumberFormatException exception) {
			throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR, "Digite o Seleccione una oficina", ""));  
		}
		 return	dao.buscarPorDes(descripcion.toString());
 	
	}

	@Override
	public String getAsString(FacesContext arg0, UIComponent arg1, Object value) {
		if(value==null)
			return"";
		ViewOficina oficina = (ViewOficina) value;
		return String.valueOf(oficina.getCodOficina());
	}   
	
    
    
    
    
//    public Object getAsObject(FacesContext fc, UIComponent uic, String value) {
//		this.valor= value;
//        if(value != null && value.trim().length() > 0) {
//            try {
//            	PostGrabacionRCNBeans service = (PostGrabacionRCNBeans) fc.getExternalContext().getApplicationMap().get("PostGrabacionRCNBeans");
//                return service.getListTodasOficinas().get(Integer.parseInt(value));
//            } catch(NumberFormatException e) {
//                throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR, "Conversion Error", "Not a valid theme."));
//            }
//        }
//        else {
//            return null;
//        }
//    }
// 
//    public String getAsString(FacesContext fc, UIComponent uic, Object object) {
//    	PostGrabacionRCNBeans service = (PostGrabacionRCNBeans) fc.getExternalContext().getApplicationMap().get("PostGrabacionRCNBeans");
//    	service.getListTodasOficinas();
//        if(object != null  && !object.equals("")) {
//            return String.valueOf(((ViewOficina) object).getCodOficina());
//        }
//        else {
//            return null;
//        }
//    }
    

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}

	
}
