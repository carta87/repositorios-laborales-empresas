/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos;

/**
 * Clase que contiene los datos del registro civil de nacimiento vinculado a una 
 * cédula consultada.
 * 
 * @author ljreyes
 */
public class WSResultadoConsultaVinculacion {
    /** Cédula asociada al RCN. */
    private String nuip;
    /** Serial del RCN asociado a la cédula. */
    private String serial;
    /** Fecha de Inscripción del RCN asociado a la cédula. */
    private String fechaInscripcion;

    /**
     * Constructor vacio.
     */
    public WSResultadoConsultaVinculacion() {
    }

    /**
     * Inicializa el objeto con los valores de los parámetros.
     * 
     * @param nuipNip Número de Identificación de la CC o del RCN.
     * @param RCNSerial Serial del RCN asociado a la cédula.
     * @param RCNFecha Fecha de Inscripción del RCN asociado a la cédula.
     */
    public WSResultadoConsultaVinculacion(String nuipNip, String RCNSerial, String RCNFecha) {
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
     * Retorna el serial del RCN.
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
    public String getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     * Establece el valor de la fecha de inscripción del RCN.
     * <p>Se espera que la fecha tenga el formato yyyyMMdd</p>
     * @param fechaInscripcion
     *        fecha de inscripción del RCN asociado a la cédula.
     */
    public void setFechaInscripcion(String fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    @Override
    public String toString() {
        return "RCNVinculado{" + "nuipNip=" + nuip + ", RCNSerial=" + serial + ", RCNFecha=" + fechaInscripcion + '}';
    }
}
