/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

/**
 * <p>
 * JavaBean que permite mapear la tabla vigencia de la base de datos.
 * <br>
 * Fecha de Creación: 3/12/2012
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class Vigencia {
    /** Código de vigencia del NUIP - Estado del Documento de Identidad (Alta o Baja). */
    private Integer vigId;
    
    /** Descripción de la vigencia del documento. */
    private String vigDescr;
    
    private String VIGObservacion;
    
    private String NOVTipo;
    
    private String NOVTipoDescr;
    
    /**
     * Constructor vacio.
     */
    public Vigencia() {
        this.vigId = -1;
        this.vigDescr = "";
    }

    /**
     * <p>Constructor que inicializa los atributos de la clase.</p>
     * 
     * @param vigId código de la vigencia.
     * @param vigDescr descripción de la vigencia.
     */
    public Vigencia(Integer vigId, String vigDescr) {
        this.vigId = vigId;
        this.vigDescr = vigDescr;
    }
    
    /**
     * Retorna el identificador de la vigencia del documento de identidad de un ciudadano.
     * @return {@link #vigId}.
     */
    public Integer getVIGId() {
        return vigId;
    }
    
    /**
     * Retorna la descripción de la vigencia del documento de identidad de un ciudadano.
     * @return {@link #vigDescr}.
     */
    public String getVIGDescr() {
        return vigDescr;
    }
    
    /**
     * Guarda en el objeto el identificador de la vigencia del documento de identidad de un ciudadano.
     * @param vigId identificador de la vigencia.
     */
    public void setVIGId(Integer vigId) {
        this.vigId = vigId;
    }
    
    /**
     * Guarda en el objeto la descripción de la vigencia del documento de identidad de un ciudadano.
     * @param vigDescr descripción de la vigencia.
     */
    public void setVIGDescr(String vigDescr) {
        this.vigDescr = vigDescr;
    }
}
