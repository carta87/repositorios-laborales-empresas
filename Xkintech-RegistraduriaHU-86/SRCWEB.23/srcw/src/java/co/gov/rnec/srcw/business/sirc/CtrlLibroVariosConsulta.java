/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import java.io.Serializable;
import java.util.Date;

/**
 *
 * @author LEONARDO HERRERA
 */
public class CtrlLibroVariosConsulta implements Serializable {

    private Integer id;

    private Integer idRcx;
    private LibroVarios libro;
    private Oficina oficina;
    private String inscrito;
    private String serial;
    private Date fechaInscripcion;
    private Date fechaActo;
    private String evento;
    private String idInscrito;
    private String sexo;
    
    private String tabla;
    private Rcd rcd;
    private Rcm rcm;
    private Rcn rcn;
    private SircRCD sircRCD;
    private SircRCM sircRCM;
    private SircRCNNuip sircRCNNuip;
    private SircRCNNip sircRCNNip;
    
    
    

    public CtrlLibroVariosConsulta() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public Integer getIdRcx() {
        return idRcx;
    }

    public void setIdRcx(Integer idRcx) {
        this.idRcx = idRcx;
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

    public SircRCNNuip getSircRCNNuip() {
        return sircRCNNuip;
    }

    public void setSircRCNNuip(SircRCNNuip sircRCNNuip) {
        this.sircRCNNuip = sircRCNNuip;
    }

    public SircRCNNip getSircRCNNip() {
        return sircRCNNip;
    }

    public void setSircRCNNip(SircRCNNip sircRCNNip) {
        this.sircRCNNip = sircRCNNip;
    }

    public SircRCD getSircRCD() {
        return sircRCD;
    }

    public void setSircRCD(SircRCD sircRCD) {
        this.sircRCD = sircRCD;
    }

    public SircRCM getSircRCM() {
        return sircRCM;
    }

    public void setSircRCM(SircRCM sircRCM) {
        this.sircRCM = sircRCM;
    }

    public String getIdInscrito() {
        return idInscrito;
    }

    public void setIdInscrito(String idInscrito) {
        this.idInscrito = idInscrito;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public LibroVarios getLibro() {
        return libro;
    }

    public void setLibro(LibroVarios libro) {
        this.libro = libro;
    }
    
    
    
}
