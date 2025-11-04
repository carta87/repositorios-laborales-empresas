/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package test.validacion;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.RangosNUIP;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

/**
 *
 * @author SIE-Jhovany
 */
@ManagedBean
@ViewScoped
public class ValidacionBean implements Serializable {

    private Date fechaRegistro;
    private String numeroDocumento;
    private String codigoOficina;

    /**
     * Creates a new instance of ValidacionBean
     */
    public ValidacionBean() {
    }

    @PostConstruct
    public void init() {
    }

    public void validarInformacion() {
        controlCupos(fechaRegistro, numeroDocumento, codigoOficina);
    }

    /**
     * Metodo que valida lo ingresado en el campo nuip.
     * @param fechaRegistro
     * @param numeroDocumento
     * @param codigoOficina
     * @return true si todo es correcto, permite continuar con el caso de uso
     * false si se presenta algún error, termina el caso de uso
     */
    private boolean controlCupos(Date fechaRegistro, String numeroDocumento, String codigoOficina) {
        FacesContext context = FacesContext.getCurrentInstance();
        JpaGenericController<Oficina> oficinaDao = new JpaGenericController<Oficina>(Oficina.class, JpaGenericController.SRCW);
        //Capturar oficina
        Oficina oficinaSeleccionada = oficinaDao.find("Oficina.findByCodOficina", new String[]{"codOficina"}, codigoOficina);
        if (oficinaSeleccionada != null) {
            //Validar que la fecha de registro sea mayor a la fecha de la oficina
            if (fechaRegistro.compareTo(oficinaSeleccionada.getInicioAsignacionNuipNumero()) >= 0) {
                //valida que el numero de documento no este vacio que sea numerico y que la longitud sea menor o igual a 10
                boolean validarNuip = numeroDocumento != null && !numeroDocumento.isEmpty() ? (numeroDocumento.matches("[0-9]+") ? (numeroDocumento.length() <= 10) : false) : false;
                if (validarNuip) {
                    //verificar que el nuip este en el rango de oficinas
                    JpaGenericController<RangosNUIP> rangosNuipController = new JpaGenericController<RangosNUIP>(RangosNUIP.class, JpaGenericController.SRCW);
                    RangosNUIP rangosNuip = rangosNuipController.find("RangosNUIP.findByOficinaEstadoRango", new String[]{"estadoRango", "codigoOficina"}, "CERRADO", codigoOficina);
                    long nuipTemp = Long.valueOf(numeroDocumento);
                    if (nuipTemp >= rangosNuip.getValorInicial().longValue() && nuipTemp <= rangosNuip.getValorFinal().longValue()) {
                        context.addMessage(null, new FacesMessage("Nuip cumple con los requisitos"));
                        return true;
                    } else {
                        context.addMessage(null, new FacesMessage("Nuip fuera del rango"));
                    }
                } else if (fechaRegistro.compareTo(oficinaSeleccionada.getInicioAsignacionNuipNumero()) < 0) {
                    boolean valAlfaNu = (numeroDocumento != null && !numeroDocumento.isEmpty() ? (numeroDocumento.matches("[a-zA-Z0-9]+") ? (numeroDocumento.length() == 10 || numeroDocumento.length() == 11) : false) : false);
                    if (valAlfaNu) {
                        context.addMessage(null, new FacesMessage("Nuip cumple con los requisitos, puede CONTINUAR con el caso de uso"));
                        return true;
                    } else {
                        context.addMessage(null, new FacesMessage("Nuip no cumple con los requisitos TERMINAR caso de uso"));
                    }
                }
            } else {
                context.addMessage(null, new FacesMessage("La fecha de registro es menor a la fecha de asignacion de nuip de oficina"));
            }
        } else {
            context.addMessage(null, new FacesMessage("No se encontró la oficina"));
        }
        return false;
    }

    /**
     * @return the fechaRegistro
     */
    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    /**
     * @param fechaRegistro the fechaRegistro to set
     */
    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    /**
     * @return the numeroDocumento
     */
    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    /**
     * @param numeroDocumento the numeroDocumento to set
     */
    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    /**
     * @return the codigoOficina
     */
    public String getNumeroOficina() {
        return codigoOficina;
    }

    /**
     * @param numeroOficina the codigoOficina to set
     */
    public void setNumeroOficina(String numeroOficina) {
        this.codigoOficina = numeroOficina;
    }

}
