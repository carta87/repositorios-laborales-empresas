/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.editarregistrocivil;

import co.gov.rnec.srcw.business.cucomunes.EdicionSerialesSessionBean;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

/**
 * Bean encargado de la interfaz de busqueda y seleccion del registro RCx a
 * editar
 *
 * @author Henry
 */
@ManagedBean(name = "editarRegistroCivilBean")
@ViewScoped
public class EditarRegistroCivilBean {

    /**
     * Define en donde se va a almacenar el registro (Origen o Postgrabacion)
     */
    private Integer opcionEditarRegistro;

    /**
     * Codigo que indica si el registro se edita en origen
     */
    private final Integer EDITAR_REGISTRO_EN_ORIGEN = 1;

    /**
     * Codigo que indica si el registro se edita en postgrabacion
     */
    private final Integer EDITAR_REGISTRO_EN_POSTGRABACION = 2;

    /**
     * Define cual es el tipo de registro a editar
     */
    private Integer opcionTipoRegistro;

    /**
     * Codigo que indica que el tipo de registro a editar es RCD
     */
    private final Integer TIPO_REGISTRO_RCD = 1;

    /**
     * Codigo que indica que el tipo de registro a editar es RCM
     */
    private final Integer TIPO_REGISTRO_RCM = 2;

    /**
     * Codigo que indica que el tipo de registro a editar es RCN
     */
    private final Integer TIPO_REGISTRO_RCN = 3;

    /**
     * Bean comun que maneja la edicion de seriales
     */
    @ManagedProperty(value = "#{edicionSerialesSessionBean}")
    private EdicionSerialesSessionBean edicionSerialesSessionBean;

    @PostConstruct
    public void init() {
        opcionTipoRegistro = null;
        opcionEditarRegistro = null;
        edicionSerialesSessionBean.init();
    }

    public void listenerBtCancelarEditarRegistro() {
        try {
            init();
            FacesContext.getCurrentInstance().getExternalContext().redirect("main.jsp");
        } catch (IOException ex) {
            Logger.getLogger(EditarRegistroCivilBean.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public String listenerBtAceptarEditarRegistro() {
        edicionSerialesSessionBean.init();
        if (opcionTipoRegistro != null) {
            if (opcionTipoRegistro.equals(TIPO_REGISTRO_RCD)) {
                if (opcionEditarRegistro != null) {
                    if (opcionEditarRegistro.equals(EDITAR_REGISTRO_EN_ORIGEN)) {

                    }
                    if (opcionEditarRegistro.equals(EDITAR_REGISTRO_EN_POSTGRABACION)) {
                        return "edicionRegistroCivil/postgrabacion/rcd/formulario.xhtml";
                    }
                }
            }
            if (opcionTipoRegistro.equals(TIPO_REGISTRO_RCM)) {                
                if (opcionEditarRegistro != null) {
                    if (opcionEditarRegistro.equals(EDITAR_REGISTRO_EN_ORIGEN)) {
                        
                    }
                    if (opcionEditarRegistro.equals(EDITAR_REGISTRO_EN_POSTGRABACION)) {                        
                        return "edicionRegistroCivil/postgrabacion/rcm/formulario.xhtml";
                    }
                }
            }
            if (opcionTipoRegistro.equals(TIPO_REGISTRO_RCN)) {                
                if (opcionEditarRegistro != null) {
                    if (opcionEditarRegistro.equals(EDITAR_REGISTRO_EN_ORIGEN)) {
                        
                    }
                    if (opcionEditarRegistro.equals(EDITAR_REGISTRO_EN_POSTGRABACION)) {                        
                        return "edicionRegistroCivil/postgrabacion/rcn/formulario.xhtml";
                    }
                }
            }
        }
        return null;
    }

    public EdicionSerialesSessionBean getEdicionSerialesSessionBean() {
        return edicionSerialesSessionBean;
    }

    public void setEdicionSerialesSessionBean(EdicionSerialesSessionBean edicionSerialesSessionBean) {
        this.edicionSerialesSessionBean = edicionSerialesSessionBean;
    }

    public Integer getOpcionEditarRegistro() {
        return opcionEditarRegistro;
    }

    public void setOpcionEditarRegistro(Integer opcionEditarRegistro) {
        this.opcionEditarRegistro = opcionEditarRegistro;
    }

    public Integer getEDITAR_REGISTRO_EN_ORIGEN() {
        return EDITAR_REGISTRO_EN_ORIGEN;
    }

    public Integer getEDITAR_REGISTRO_EN_POSTGRABACION() {
        return EDITAR_REGISTRO_EN_POSTGRABACION;
    }

    public Integer getOpcionTipoRegistro() {
        return opcionTipoRegistro;
    }

    public void setOpcionTipoRegistro(Integer opcionTipoRegistro) {
        this.opcionTipoRegistro = opcionTipoRegistro;
    }

    public Integer getTIPO_REGISTRO_RCD() {
        return TIPO_REGISTRO_RCD;
    }

    public Integer getTIPO_REGISTRO_RCM() {
        return TIPO_REGISTRO_RCM;
    }

    public Integer getTIPO_REGISTRO_RCN() {
        return TIPO_REGISTRO_RCN;
    }

}
