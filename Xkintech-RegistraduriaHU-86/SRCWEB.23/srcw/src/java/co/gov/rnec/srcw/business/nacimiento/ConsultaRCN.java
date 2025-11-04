/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.nacimiento;

import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import java.io.Serializable;
import java.util.Date;

/**
 * Clase para almacenar los resultados de las búsquedas en las tablas de RCN y
 * Sirc
 *
 * @author Leonardo Herrera Rojas Creation date 25-02-2014
 */
public class ConsultaRCN implements Serializable {

    private Integer id;
    private Integer idRCN;
    private String serial;
    private Date fechaInscripcion;
    private String fechaInscripcionINV;
    private Date fechaNacimiento;
    private String sexo;
    private String numeroDocIdentidadInscrito;
    private String claseDocIdentidadInscrito;
    private String primerApellidoInscrito;
    private String segundoApellidoInscrito;
    private String primerNombreInscrito;
    private String segundoNombreInscrito;
    private String particulaInscrito;
    private Date fechaNacimientoInscrito;
    private Integer tomo;
    private Integer folio;
    private String tipoEventoRCx;
    private String fuente;
    private String fuenteMostrar;
    private String oficina;
    private String lugNac;
    private Rcn rcn;
    private SircRCNNuip sircRCNNuip;
    private SircRCNNip sircRCNNip;

    /**
     *
     */
    public ConsultaRCN() {

    }

    /**
     *
     * @param id
     * @param idRCN
     * @param serial
     * @param fechaInscripcion
     * @param fechaInscripcionINV
     * @param fechaNacimiento
     * @param sexo
     * @param numeroDocIdentidadInscrito
     * @param claseDocIdentidadInscrito
     * @param primerApellidoInscrito
     * @param segundoApellidoInscrito
     * @param primerNombreInscrito
     * @param segundoNombreInscrito
     * @param particulaInscrito
     * @param fechaNacimientoInscrito
     * @param tomo
     * @param folio
     * @param tipoEventoRCx
     * @param fuente
     * @param fuenteMostrar
     * @param oficina
     * @param lugNac
     * @param rcn
     * @param sircRCNNuip
     * @param sircRCNNip
     */
    public ConsultaRCN(
            Integer id,
            Integer idRCN,
            String serial,
            Date fechaInscripcion,
            String fechaInscripcionINV,
            Date fechaNacimiento,
            String sexo,
            String numeroDocIdentidadInscrito,
            String claseDocIdentidadInscrito,
            String primerApellidoInscrito,
            String segundoApellidoInscrito,
            String primerNombreInscrito,
            String segundoNombreInscrito,
            String particulaInscrito,
            Date fechaNacimientoInscrito,
            Integer tomo,
            Integer folio,
            String tipoEventoRCx,
            String fuente,
            String fuenteMostrar,
            String oficina,
            String lugNac,
            Rcn rcn,
            SircRCNNuip sircRCNNuip,
            SircRCNNip sircRCNNip) {
        this.id = id;
        this.idRCN = idRCN;
        this.serial = serial;
        this.fechaInscripcion = fechaInscripcion;
        this.fechaInscripcionINV = fechaInscripcionINV;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo = sexo;
        this.numeroDocIdentidadInscrito = numeroDocIdentidadInscrito;
        this.claseDocIdentidadInscrito = claseDocIdentidadInscrito;
        this.primerApellidoInscrito = primerApellidoInscrito;
        this.segundoApellidoInscrito = segundoApellidoInscrito;
        this.primerNombreInscrito = primerNombreInscrito;
        this.segundoNombreInscrito = segundoNombreInscrito;
        this.particulaInscrito = particulaInscrito;
        this.fechaNacimientoInscrito = fechaNacimientoInscrito;
        this.tomo = tomo;
        this.folio = folio;
        this.tipoEventoRCx = tipoEventoRCx;
        this.fuente = fuente;
        this.fuenteMostrar = fuenteMostrar;
        this.oficina = oficina;
        this.lugNac = lugNac;
        this.rcn = rcn;
        this.sircRCNNuip =  sircRCNNuip;
        this.sircRCNNip = sircRCNNip;
    }

    /**
     *
     * @return
     */
    public Integer getId() {
        return id;
    }

    /**
     *
     * @param id
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     *
     * @return
     */
    public Integer getIdRCN() {
        return idRCN;
    }

    /**
     *
     * @param idRCN
     */
    public void setIdRCN(Integer idRCN) {
        this.idRCN = idRCN;
    }

    /**
     *
     * @return
     */
    public String getSerial() {
        return serial;
    }

    /**
     *
     * @param serial
     */
    public void setSerial(String serial) {
        this.serial = serial;
    }

    /**
     *
     * @return
     */
    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     *
     * @param fechaInscripcion
     */
    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    /**
     *
     * @return
     */
    public String getNumeroDocIdentidadInscrito() {
        return numeroDocIdentidadInscrito;
    }

    /**
     *
     * @param numeroDocIdentidadInscrito
     */
    public void setNumeroDocIdentidadInscrito(String numeroDocIdentidadInscrito) {
        this.numeroDocIdentidadInscrito = numeroDocIdentidadInscrito;
    }

    /**
     *
     * @return
     */
    public String getClaseDocIdentidadInscrito() {
        return claseDocIdentidadInscrito;
    }

    /**
     *
     * @param claseDocIdentidadInscrito
     */
    public void setClaseDocIdentidadInscrito(String claseDocIdentidadInscrito) {
        this.claseDocIdentidadInscrito = claseDocIdentidadInscrito;
    }

    /**
     *
     * @return
     */
    public String getPrimerApellidoInscrito() {
        return primerApellidoInscrito;
    }

    /**
     *
     * @param primerApellidoInscrito
     */
    public void setPrimerApellidoInscrito(String primerApellidoInscrito) {
        this.primerApellidoInscrito = primerApellidoInscrito;
    }

    /**
     *
     * @return
     */
    public String getSegundoApellidoInscrito() {
        return segundoApellidoInscrito;
    }

    /**
     *
     * @param segundoApellidoInscrito
     */
    public void setSegundoApellidoInscrito(String segundoApellidoInscrito) {
        this.segundoApellidoInscrito = segundoApellidoInscrito;
    }

    /**
     *
     * @return
     */
    public String getPrimerNombreInscrito() {
        return primerNombreInscrito;
    }

    /**
     *
     * @param primerNombreInscrito
     */
    public void setPrimerNombreInscrito(String primerNombreInscrito) {
        this.primerNombreInscrito = primerNombreInscrito;
    }

    /**
     *
     * @return
     */
    public String getSegundoNombreInscrito() {
        return segundoNombreInscrito;
    }

    /**
     *
     * @param segundoNombreInscrito
     */
    public void setSegundoNombreInscrito(String segundoNombreInscrito) {
        this.segundoNombreInscrito = segundoNombreInscrito;
    }

    /**
     *
     * @return
     */
    public String getParticulaInscrito() {
        return particulaInscrito;
    }

    /**
     *
     * @param particulaInscrito
     */
    public void setParticulaInscrito(String particulaInscrito) {
        this.particulaInscrito = particulaInscrito;
    }

    /**
     *
     * @return
     */
    public Date getFechaNacimientoInscrito() {
        return fechaNacimientoInscrito;
    }

    /**
     *
     * @param fechaNacimientoInscrito
     */
    public void setFechaNacimientoInscrito(Date fechaNacimientoInscrito) {
        this.fechaNacimientoInscrito = fechaNacimientoInscrito;
    }

    /**
     *
     * @return
     */
    public Integer getTomo() {
        return tomo;
    }

    /**
     *
     * @param tomo
     */
    public void setTomo(Integer tomo) {
        this.tomo = tomo;
    }

    /**
     *
     * @return
     */
    public Integer getFolio() {
        return folio;
    }

    /**
     *
     * @param folio
     */
    public void setFolio(Integer folio) {
        this.folio = folio;
    }

    /**
     *
     * @return
     */
    public String getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    /**
     *
     * @param tipoEventoRCx
     */
    public void setTipoEventoRCx(String tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }

    /**
     *
     * @return
     */
    public String getFuente() {
        return fuente;
    }

    /**
     *
     * @param fuente
     */
    public void setFuente(String fuente) {
        this.fuente = fuente;
    }

    public String getFuenteMostrar() {
        return fuenteMostrar;
    }

    public void setFuenteMostrar(String fuenteMostrar) {
        this.fuenteMostrar = fuenteMostrar;
    }

    
    /**
     *
     * @return
     */
    public String getOficina() {
        return oficina;
    }

    /**
     *
     * @param oficina
     */
    public void setOficina(String oficina) {
        this.oficina = oficina;
    }

    /**
     *
     * @return
     */
    public Rcn getRcn() {
        return rcn;
    }

    /**
     *
     * @param rcn
     */
    public void setRcn(Rcn rcn) {
        this.rcn = rcn;
    }

    /**
     *
     * @return
     */
    public SircRCNNuip getSircRCNNuip() {
        return sircRCNNuip;
    }

    /**
     *
     * @param sircRCNNuip
     */
    public void setSircRCNNuip(SircRCNNuip sircRCNNuip) {
        this.sircRCNNuip = sircRCNNuip;
    }

    /**
     *
     * @return
     */
    public SircRCNNip getSircRCNNip() {
        return sircRCNNip;
    }

    /**
     *
     * @param sircRCNNip
     */
    public void setSircRCNNip(SircRCNNip sircRCNNip) {
        this.sircRCNNip = sircRCNNip;
    }

    public String getLugNac() {
        return lugNac;
    }

    public void setLugNac(String lugNac) {
        this.lugNac = lugNac;
    }

    public Date getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(Date fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getFechaInscripcionINV() {
        return fechaInscripcionINV;
    }

    public void setFechaInscripcionINV(String fechaInscripcionINV) {
        this.fechaInscripcionINV = fechaInscripcionINV;
    }
    
    
    

}
