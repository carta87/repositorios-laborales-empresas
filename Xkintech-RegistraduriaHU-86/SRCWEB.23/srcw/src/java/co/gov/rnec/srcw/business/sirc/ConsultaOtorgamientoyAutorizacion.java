/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import java.io.Serializable;
import java.util.Date;

/**
 * Clase para cargar los registros de la consulta
 * 
 * Fecha Modificacion: 18/01/2016 Sergio Andres Reyes Lopez
 *
 * @author Leonardo Herrera Rojas
 */
public class ConsultaOtorgamientoyAutorizacion implements Cloneable, Serializable {

    private Integer ID;
    private Integer IdRegistro;
    private String serial;
    private Date fechaInscripcion;
    private String nombreInscrito;
    private String tipoRegistro;
    private String evento;
    private Boolean autorizado;
    private Boolean otorgado;
    private String oficina;
    private String numeroDocumento;
    private String codOficina;

    public ConsultaOtorgamientoyAutorizacion() {
    }

    public ConsultaOtorgamientoyAutorizacion(Integer ID, Integer IdRegistro, String serial, Date fechaInscripcion, String nombreInscrito, String tipoRegistro, String evento, Boolean autorizado, Boolean otorgado,String oficina,String numeroDocumento,String codOficina) {
        this.ID = ID;
        this.IdRegistro = IdRegistro;
        this.serial = serial;
        this.fechaInscripcion = fechaInscripcion;
        this.nombreInscrito = nombreInscrito;
        this.tipoRegistro = tipoRegistro;
        this.evento = evento;
        this.autorizado = autorizado;
        this.otorgado = otorgado;
        this.oficina = oficina;
        this.numeroDocumento = numeroDocumento;
        this.codOficina = codOficina;
    }

    public Integer getID() {
        return ID;
    }

    public void setID(Integer ID) {
        this.ID = ID;
    }

    public Integer getIdRegistro() {
        return IdRegistro;
    }

    public void setIdRegistro(Integer IdRegistro) {
        this.IdRegistro = IdRegistro;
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

    public String getNombreInscrito() {
        return nombreInscrito;
    }

    public void setNombreInscrito(String nombreInscrito) {
        this.nombreInscrito = nombreInscrito;
    }

    public String getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento;
    }

    public Boolean getAutorizado() {
        return autorizado;
    }

    public void setAutorizado(Boolean autorizado) {
        this.autorizado = autorizado;
    }

    public Boolean getOtorgado() {
        return otorgado;
    }

    public void setOtorgado(Boolean otorgado) {
        this.otorgado = otorgado;
    }

    public String getOficina() {
        return oficina;
    }

    public void setOficina(String oficina) {
        this.oficina = oficina;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }
    
    
}
