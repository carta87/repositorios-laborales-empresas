/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.List;

import javax.faces.model.ListDataModel;

import org.primefaces.model.SelectableDataModel;

import co.gov.rnec.srcw.business.dto.PostGrabacionRCNDTO;

/**
 *
 * @author Mauricio
 */
public class PostGrabacionDataModel extends ListDataModel<PostGrabacionRCNDTO> implements SelectableDataModel<PostGrabacionRCNDTO>, Serializable {

    public PostGrabacionDataModel() {  
    }  
  
    public PostGrabacionDataModel(List<PostGrabacionRCNDTO> data) {  
        super(data);  
    }  
      
    @Override  
    public PostGrabacionRCNDTO getRowData(String rowKey) {  
  
        List<PostGrabacionRCNDTO> listConmovinto = (List<PostGrabacionRCNDTO>) getWrappedData();  
        String id = null;
        for(PostGrabacionRCNDTO postGrabacion : listConmovinto) {  
            id = (String.valueOf(postGrabacion.getNombre1()));
            if(id.equals(rowKey))  
                return postGrabacion;  
        }  
          
        return null;  
    }  
  
    @Override  
    public Object getRowKey(PostGrabacionRCNDTO postGrabacion) {  
        if(postGrabacion!=null && postGrabacion.getApellido1()!=null && postGrabacion.getApellido2()!=null && postGrabacion.getNombre1()!=null && postGrabacion.getNombre2()!=null||
           postGrabacion!=null && postGrabacion.getApellido1()!=null && postGrabacion.getApellido2()!=null && postGrabacion.getNombre1()!=null ||
           postGrabacion!=null && postGrabacion.getApellido1()!=null && postGrabacion.getNombre1()!=null ||
           postGrabacion!=null && postGrabacion.getApellido1()!=null && postGrabacion.getNombre2()!=null ||
           postGrabacion!=null && postGrabacion.getApellido2()!=null && postGrabacion.getNombre1()!=null ||
           postGrabacion!=null && postGrabacion.getNombre1()!=null ||
           postGrabacion!=null && postGrabacion.getApellido1()!=null && postGrabacion.getNombre1()!=null && postGrabacion.getNombre2()==null
           
           ){
            return (String.valueOf(postGrabacion.getApellido1())+"|"+String.valueOf(postGrabacion.getApellido2())+"|"+String.valueOf
            	   (postGrabacion.getNombre1())+"|"+String.valueOf(postGrabacion.getNombre2())+"|"+String.valueOf
            	   (postGrabacion.getFechaNacimiento())+"|"+String.valueOf(postGrabacion.getSexo()));  
        }
        return null;       
    } 
    
}
