/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.capturafirmahuellaimplicados;

import java.io.Serializable;

/**
 * Objeto dto que se usa en cada implicado del formulario
 * @author EDUARDO
 */
public class ImplicadosDto implements Serializable {

    /**
     * Tipo de rcx
     */
    private String tipoRcx;
    /**
     * Id rcx
     */
    private int idRcx;
    /**
     * Tipo de documento
     */
    private String claseDoc;
    /**
     * Número de documento
     */
    private String numeroDocumento;
    //concatenación de nombres en el bean
    /**
     * Nombres
     */
    private String nombres;
    /**
     * Observaciones de la huella
     */
    private String observacionesHuella;
    /**
     * Observaciones de la firma
     */
    private String observacionesFirma;
    /**
     * Bandera imposibilidad firma
     */
    private boolean firma;
    /**
     * Bandera imposibilidad huella
     */
    private boolean huella;    
    //nombres y apellidos usados para insertar en la tabla 'firmahuellaimplicados'
    /**
     * Primer nombre
     */
    private String primerNombre;
    /**
     * Segundo nombre
     */
    private String segundoNombre;
    /**
     * Segundo apellido
     */
    private String segundoApellido;
    /**
     * Primer apellido
     */
    private String primerApellido;
    /**
     * Se utiliza unicamente para rcn
     */
    private String reconocimientoPaterno;
    /**
     * Se usa para indicar el tipo de filiacion que se tiene ocon el padre
     */
    private String filiacion;
    /**
     * Si cumple con las condiciones del caso de uso con respecto al padre
     * en la interfaz gráfica permitirá modificar el implicado padre
     */
    private boolean habilitaPadreFirma;

    public ImplicadosDto() {
    }

    /**
     * @return the claseDoc
     */
    public String getClaseDoc() {
        return claseDoc;
    }

    /**
     * @param claseDoc the claseDoc to set
     */
    public void setClaseDoc(String claseDoc) {
        this.claseDoc = claseDoc;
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
     * @return the nombres
     */
    public String getNombres() {
        return nombres;
    }

    /**
     * @param nombres the nombres to set
     */
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    /**
     * @return the observacionesHuella
     */
    public String getObservacionesHuella() {
        return observacionesHuella;
    }

    /**
     * @param observacionesHuella the observacionesHuella to set
     */
    public void setObservacionesHuella(String observacionesHuella) {
        this.observacionesHuella = observacionesHuella;
    }

    /**
     * @return the observacionesFirma
     */
    public String getObservacionesFirma() {
        return observacionesFirma;
    }

    /**
     * @param observacionesFirma the observacionesFirma to set
     */
    public void setObservacionesFirma(String observacionesFirma) {
        this.observacionesFirma = observacionesFirma;
    }

    /**
     * @return the firma
     */
    public boolean isFirma() {
        return firma;
    }

    /**
     * @param firma the firma to set
     */
    public void setFirma(boolean firma) {
        this.firma = firma;
    }

    /**
     * @return the huella
     */
    public boolean isHuella() {
        return huella;
    }

    /**
     * @param huella the huella to set
     */
    public void setHuella(boolean huella) {
        this.huella = huella;
    }

    /**
     * @return the reconocimientoPaterno
     */
    public String getReconocimientoPaterno() {
        return reconocimientoPaterno;
    }

    /**
     * @param reconocimientoPaterno the reconocimientoPaterno to set
     */
    public void setReconocimientoPaterno(String reconocimientoPaterno) {
        this.reconocimientoPaterno = reconocimientoPaterno;
    }

    /**
     * @return the filiacion
     */
    public String getFiliacion() {
        return filiacion;
    }

    /**
     * @param filiacion the filiacion to set
     */
    public void setFiliacion(String filiacion) {
        this.filiacion = filiacion;
    }

    /**
     * @return the habilitaPadreFirma
     */
    public boolean isHabilitaPadreFirma() {
        return habilitaPadreFirma;
    }

    /**
     * @param habilitaPadreFirma the habilitaPadreFirma to set
     */
    public void setHabilitaPadreFirma(boolean habilitaPadreFirma) {
        this.habilitaPadreFirma = habilitaPadreFirma;
    }

    /**
     * @return the tipoRcx
     */
    public String getTipoRcx() {
        return tipoRcx;
    }

    /**
     * @param tipoRcx the tipoRcx to set
     */
    public void setTipoRcx(String tipoRcx) {
        this.tipoRcx = tipoRcx;
    }

    /**
     * @return the idRcx
     */
    public int getIdRcx() {
        return idRcx;
    }

    /**
     * @param idRcx the idRcx to set
     */
    public void setIdRcx(int idRcx) {
        this.idRcx = idRcx;
    }

    /**
     * @return the primerNombre
     */
    public String getPrimerNombre() {
        return primerNombre;
    }

    /**
     * @param primerNombre the primerNombre to set
     */
    public void setPrimerNombre(String primerNombre) {
        this.primerNombre = primerNombre;
    }

    /**
     * @return the segundoNombre
     */
    public String getSegundoNombre() {
        return segundoNombre;
    }

    /**
     * @param segundoNombre the segundoNombre to set
     */
    public void setSegundoNombre(String segundoNombre) {
        this.segundoNombre = segundoNombre;
    }

    /**
     * @return the segundoApellido
     */
    public String getSegundoApellido() {
        return segundoApellido;
    }

    /**
     * @param segundoApellido the segundoApellido to set
     */
    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    /**
     * @return the primerApellido
     */
    public String getPrimerApellido() {
        return primerApellido;
    }

    /**
     * @param primerApellido the primerApellido to set
     */
    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

}
