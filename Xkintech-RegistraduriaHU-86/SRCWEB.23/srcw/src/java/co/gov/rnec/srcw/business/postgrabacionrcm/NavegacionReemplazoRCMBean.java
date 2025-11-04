/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.business.postgrabacionrcm;

import java.io.Serializable;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

/**
 *
 * @author Sergio
 */
@ManagedBean
@SessionScoped
public class NavegacionReemplazoRCMBean implements Serializable{
    
    private String origen;
    private int opcionSeleccionada;
    private int guardarOpcionSeleccionada;
    

    /**
     * Creates a new instance of NavegacionReemplazoRCMBean
     */
    public NavegacionReemplazoRCMBean() {
    }
    
    @PostConstruct
    public void buildCtrl(){
         reiniciarCampos();
    }
    
    public void reiniciarCampos(){
        opcionSeleccionada=0;
        origen=null;
    }
    public int asignarOpcionserial(){
        opcionSeleccionada=1;
        return  opcionSeleccionada;
    }
    
    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public int getOpcionSeleccionada() {
        return opcionSeleccionada;
    }

    public void setOpcionSeleccionada(int opcionSeleccionada) {
        this.opcionSeleccionada = opcionSeleccionada;
    }

    public int getGuardarOpcionSeleccionada() {
        return guardarOpcionSeleccionada;
    }

    public void setGuardarOpcionSeleccionada(int guardarOpcionSeleccionada) {
        this.guardarOpcionSeleccionada = guardarOpcionSeleccionada;
    }
    
}
