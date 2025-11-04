/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>Clase DTO de los registros aptos para impresión de firma digital.</p>
 * <p>Fecha de creación: 2016-04-22.</p>
 * @author Leonardo Reyes.
 */
public class ImprimirRCXFirmaDigitalDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /** Identificador del registro civil. */
    private Integer idRC;
    /** Código de la oficina del registro civil. */
    private String codOficinaRegistro;
    /** Descripción de la oficina del registro civil. Contiene el código de la oficina. */
    private String descripcionOficinaRegistro;
    /** Tipo de registro civil. */
    private String tipoRegistro;
    /** Serial del registro civil. */
    private String serial;
    /** fecha de inscripción del registro civil. */
    private Date fechaInscripcion;
    /** Fecha de la firma digital del registro civil. */
    private Date fechaFirma;
    /**Nombres y apellidos del inscrito o de los contrayentes. */
    private String inscritoOContrayentes;
    /** Fecha de: nacimiento, matrimonio o defunción; según sea el tipo de registro civil. */
    private Date fechaActoHecho;
    /** Sexo del inscrito o de los contrayentes. */
    private String sexo;
    /** Código del evento origen del registro civil. */
    private String codEvento;
    /** Descripción del evento origen del registro civil. */
    private String descripcionEvento;
    /** Resultado de la impresión. */
    private String resultado;
    /** Valido para impresión. */
    private Boolean validoImpresion;
    /** Indica si la oficina que creo el registro es una oficina adscrita/autorizada o no. */
    private Boolean oficinaAdscritaAutorizada;
    /** Indica si el registro no ha sido impreso. */
    private Boolean primeraVez;
    
    public Integer getIdRC() {
        return idRC;
    }
    
    public void setIdRC(Integer idRC) {
        this.idRC = idRC;
    }
    
    public String getCodOficinaRegistro() {
        return codOficinaRegistro;
    }
    
    public void setCodOficinaRegistro(String codOficinaRegistro) {
        this.codOficinaRegistro = codOficinaRegistro;
    }
    
    public String getDescripcionOficinaRegistro() {
        return descripcionOficinaRegistro;
    }
    
    public void setDescripcionOficinaRegistro(String descripcionOficinaRegistro) {
        this.descripcionOficinaRegistro = descripcionOficinaRegistro;
    }
    
    public String getTipoRegistro() {
        return tipoRegistro;
    }
    
    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }
    
    public String getSerial() {
        return serial;
    }
    
    public void setSerial(String serial) {
        this.serial = serial;
    }
    
    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }
    
    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }
    
    public Date getFechaFirma() {
        return fechaFirma;
    }
    
    public void setFechaFirma(Date fechaFirma) {
        this.fechaFirma = fechaFirma;
    }
    
    public String getInscritoOContrayentes() {
        return inscritoOContrayentes;
    }
    
    public void setInscritoOContrayentes(String inscritoOContrayentes) {
        this.inscritoOContrayentes = inscritoOContrayentes;
    }
    
    public Date getFechaActoHecho() {
        return fechaActoHecho;
    }
    
    public void setFechaActoHecho(Date fechaActoHecho) {
        this.fechaActoHecho = fechaActoHecho;
    }
    
    public String getSexo() {
        return sexo;
    }
    
    public void setSexo(String sexo) {
        this.sexo = sexo;
    }
    
    public String getCodEvento() {
        return codEvento;
    }
    
    public void setCodEvento(String codEvento) {
        this.codEvento = codEvento;
    }
    
    public String getDescripcionEvento() {
        return descripcionEvento;
    }
    
    public void setDescripcionEvento(String descripcionEvento) {
        this.descripcionEvento = descripcionEvento;
    }
    
    public String getResultado() {
        return resultado;
    }
    
    public void setResultado(String resultado) {
        this.resultado = resultado;
    }
    
    public Boolean getValidoImpresion() {
        return validoImpresion;
    }
    
    public void setValidoImpresion(Boolean validoImpresion) {
        this.validoImpresion = validoImpresion;
    }
    
    public Boolean getOficinaAdscritaAutorizada() {
        return oficinaAdscritaAutorizada;
    }
    
    public void setOficinaAdscritaAutorizada(Boolean oficinaAdscritaAutorizada) {
        this.oficinaAdscritaAutorizada = oficinaAdscritaAutorizada;
    }
    
    public Boolean getPrimeraVez() {
        return primeraVez;
    }
    
    public void setPrimeraVez(Boolean primeraVez) {
        this.primeraVez = primeraVez;
    }
}
