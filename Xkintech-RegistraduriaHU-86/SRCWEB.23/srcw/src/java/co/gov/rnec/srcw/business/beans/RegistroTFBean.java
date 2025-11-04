package co.gov.rnec.srcw.business.beans;


import java.io.Serializable;

import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

import org.primefaces.context.RequestContext;

@ManagedBean(name = "registroTFBean")
@SessionScoped
public class RegistroTFBean implements Serializable{
   private String opciones; 
   
  
   
    public RegistroTFBean() {   
    }

    public String getOpciones() {
    	return opciones;
    
    }

    public void setOpciones(String opciones) {
        this.opciones = opciones;
        opcion(opciones);
    }
   
    
    public void opcion(String opcion) {
        RequestContext context = RequestContext.getCurrentInstance();
        boolean loggedIn = false;
        FacesMessage msg = null;
 
        String ruta ="";
        if (opcion != null && opcion.equals("PS")) {
            loggedIn = true;
            ruta = MyUtil.basepathlogin()+ "index.jsp";
            msg = new FacesMessage(FacesMessage.SEVERITY_INFO, "Welcome", "Post Grabacion");
            
        }else if(opcion != null && opcion=="PTF"){
        	loggedIn = true;
            ruta = MyUtil.basepathlogin()+ "inicio.xhtml";
        } else {
        	loggedIn = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, "Login Error", "Invalid credentials");
        }

        //FacesContext.getCurrentInstance().addMessage(null, msg);
       
        context.addCallbackParam("ruta", ruta);
    }
}
