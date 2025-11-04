/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.dto.vinculacion;

import java.util.Date;

/**
 * Clase que contiene los datos del registro civil de nacimiento vinculado a una 
 * cédula.
 * 
 * @author ljreyes
 */
public class ANIRCNVinculacionDTO {
    /** Cédula asociada al RCN. */
    private String nuip;
    /** Serial del RCN asociado a la cédula. */
    private String serial;
    /** Fecha de inscripción del RCN asociado a la cédula. */
    private Date fechaInscripcion;

    /**
     * Constructor vacio.
     */
    public ANIRCNVinculacionDTO() {
    }

    /**
     * Inicializa el objeto con los valores de los parámetros.
     * 
     * @param nuipNip cédula asociada al RCN.
     * @param RCNSerial serial del RCN asociado a la cédula.
     * @param RCNFecha fecha de inscripción del RCN asociado a la cédula.
     */
    public ANIRCNVinculacionDTO(String nuipNip, String RCNSerial, Date RCNFecha) {
        this.nuip = nuipNip;
        this.serial = RCNSerial;
        this.fechaInscripcion = RCNFecha;
    }

    /**
     * Retorna la cédula asociada al RCN.
     * @return {@link #nuip}.
     */
    public String getNuip() {
        return nuip;
    }

    /**
     * Establece el valor de la cédula asociada al RCN.
     * @param nuip
     *        cédula a asignar.
     */
    public void setNuip(String nuip) {
        this.nuip = nuip;
    }

    /**
     * Retorna el serial del RCN asociado a la cédula.
     * @return {@link #serial}.
     */
    public String getSerial() {
        return serial;
    }

    /**
     * Establece el valor del serial del RCN.
     * @param serial
     *        serial de RCN asociado a la cédula.
     */
    public void setSerial(String serial) {
        this.serial = serial;
    }

    /**
     * Retorna la fecha de inscripción del RCN.
     * <p>Presenta el formato yyyyMMdd</p>
     * @return {@link #fechaInscripcion}.
     */
    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     * Establece el valor de la fecha de onscripción del RCN.
     * <p>Se espera que la fecha tenga el formato yyyyMMdd</p>
     * @param fechaInscripcion
     *        fecha de onscripción del RCN asociado a la cédula.
     */
    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    @Override
    public String toString() {
        return "RCNVinculado{" + "nuipNip=" + nuip + ", RCNSerial=" + serial + ", RCNFecha=" + fechaInscripcion + '}';
    }
}
