/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.utilities;

import java.io.Serializable;
import java.util.Calendar;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;

/**
 * Este controlador se crea con el fin de unificar la muestra de mensajes de 
 * error y de información
 * @author Sergio
 */
@ManagedBean
@SessionScoped
public class MensajesBean implements Serializable{

    /**
     * Creates a new instance of MensajesBean
     */
    public MensajesBean() {
    }
    
    /**
     * Este método debe emplearse al capturar excepciones propias del sistema. Es útil al momento 
     * de revisar el registro de errores, dado que se sugiere al usuario copiar el contenido del 
     * mensaje, dentro del cual está la fecha y hora
     * @param ex La <code>Exception</code> capturada
     */
    public void mostrarMensajeError(Exception ex) {
        String message = "ERROR DE SISTEMA, LE AGRADECEMOS COPIAR EL SIGUIENTE TEXTO Y "
                + "REPORTARLO AL DEPARTAMENTO TÉCNICO:" + " " + Calendar.getInstance().getTime()
                + "Cause: " + ex.getCause() + " Message: " + ex.getLocalizedMessage();
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", message));
    }

    /**
     * Este método debe emplearse para mostrar errores propios de validación o 
     * cualquier otro error en el que desee mostrarse al usuario un mensaje de 
     * error con fines informativos
     * @param detalle El mensaje a mostrar al usuario
     */
    public void mostrarMensajeError(String detalle) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", detalle));
    }

    /**
     * Este método debe emplearse para mostrar mensajes informativos al usario
     * @param detalle El mensaje a mostrar al usuario
     */
    public void mostrarMensajeInformacion(String detalle) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Información", detalle));
    }
    
    /**
     * Este método debe emplearse para mostrar mensajes de advertencia al usuario
     * @param detalle El mensaje a mostrar al usuario 
     */
    public void mostrarMensajeAdvertencia(String detalle) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Advertencia", detalle));
    }
    
}
