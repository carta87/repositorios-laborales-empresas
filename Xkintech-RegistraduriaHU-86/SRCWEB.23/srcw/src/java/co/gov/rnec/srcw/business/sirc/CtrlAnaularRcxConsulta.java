/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import java.io.Serializable;
import java.util.Date;

/**
 * Clase usada como modelo para consultar los registros que pueden ser anulados
 *
 * Leonardo Herrera Rojas  09-25-2018
 */
public class CtrlAnaularRcxConsulta implements Serializable {

    /**
     * Id de la instancia de la clase
     */
    private Integer id;
    /**
     * ID del registro civil
     */
    private Integer idRcx;
    /**
     * código de la oficina
     */
    private Oficina oficina;
    /**
     * Nombre del insacrito
     */
    private String inscrito;
    /**
     * Fecha de inscripción del registro
     */
    private Date fechaInscripcion;
    /**
     * Fecha del acto del registro (nacimiento, celebración o defunción)
     */
    private Date fechaActo;
    /**
     * Tipo de evento del registro (inscripción o remplazo)
     */
    private String evento;
    /**
     * número de identificación del inscrito
     */
    private String idInscrito;
    /**
     * Estado del registro
     */
    private String estado;
    /**
     * Tabla en la cual se encuentra el registro
     */
    private String tabla;
    /**
     * Objeto para RCD
     */
    private Rcd rcd;
    /**
     * Objeto para RCM
     */
    private Rcm rcm;
    /**
     * Objeto para RCN
     */
    private Rcn rcn;

    /**
     * Instancia de clase
     */
    public CtrlAnaularRcxConsulta() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdRcx() {
        return idRcx;
    }

    public void setIdRcx(Integer idRcx) {
        this.idRcx = idRcx;
    }

    public Oficina getOficina() {
        return oficina;
    }

    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    public String getInscrito() {
        return inscrito;
    }

    public void setInscrito(String inscrito) {
        this.inscrito = inscrito;
    }

    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public Date getFechaActo() {
        return fechaActo;
    }

    public void setFechaActo(Date fechaActo) {
        this.fechaActo = fechaActo;
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento;
    }

    public String getIdInscrito() {
        return idInscrito;
    }

    public void setIdInscrito(String idInscrito) {
        this.idInscrito = idInscrito;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getTabla() {
        return tabla;
    }

    public void setTabla(String tabla) {
        this.tabla = tabla;
    }

    public Rcd getRcd() {
        return rcd;
    }

    public void setRcd(Rcd rcd) {
        this.rcd = rcd;
    }

    public Rcm getRcm() {
        return rcm;
    }

    public void setRcm(Rcm rcm) {
        this.rcm = rcm;
    }

    public Rcn getRcn() {
        return rcn;
    }

    public void setRcn(Rcn rcn) {
        this.rcn = rcn;
    }

}
