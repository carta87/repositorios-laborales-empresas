/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.datamodel;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.SircRCM;
import java.util.Date;

/**
 * Esta clase permite tomar datos básicos de un RCM ya sea de clase Rcm o
 * SircRCM y mostrarlos en la tabla. La idea final es crear un RCM genérico que
 * sea empleable independientemente de si se encontró el registro en la tabla
 * rcm o en la vista vrcm
 *
 * @author Sergio Andrés Martínez Palacios
 */
public class RcmDataModel {

    private String tipoIdentificacionElContrayente;
    private String numeroIdentificacionElContrayente;
    private String primerApellidoElContrayente;
    private String segundoApellidoElContrayente;
    private String primerNombreElContrayente;
    private String segundoNombreElContrayente;
    private String tipoIdentificacionLaContrayente;
    private String numeroIdentificacionLaContrayente;
    private String primerApellidoLaContrayente;
    private String segundoApellidoLaContrayente;
    private String primerNombreLaContrayente;
    private String segundoNombreLaContrayente;
    private String lugarDeCelebracion;
    private Date fechaCelebracion;
    private String evento;
    private String tomo;
    private String folio;
    private String fuente;
    private Rcm rcm;
    private SircRCM sircRcm;
    private Integer paisCelebracionSirc;
    private Short departamentoCelebracionSirc;
    private Integer municipioCelebracionSirc;

    public RcmDataModel(Rcm rcm) {
        this.rcm = rcm;
        this.evento = rcm.getTipoEventoRCx().getDescripcion();
        this.fechaCelebracion = rcm.getFechaCelebracionMatrimonio();
        this.folio = "" + rcm.getFolio().intValue();
        this.fuente = PropertyGetter.getLanguegeProperty("postgrabacion.expedir.rcm.fuentesrcw");
        this.lugarDeCelebracion = rcm.getMpioCelebracion().getDescripcion();
        this.numeroIdentificacionElContrayente = rcm.getNumDocContrayente();
        this.primerApellidoElContrayente = rcm.getPrimerApellidoContrayente();
        this.segundoApellidoElContrayente = rcm.getSegundoApellidoContrayente();
        this.primerNombreElContrayente = rcm.getPrimerNombreContrayente();
        this.segundoNombreElContrayente = rcm.getSegundoNombreContrayente();
        this.numeroIdentificacionLaContrayente = rcm.getNumDocDeLaContrayente();
        this.primerApellidoLaContrayente = rcm.getPrimerApellidoDeLaContrayente();
        this.segundoApellidoLaContrayente = rcm.getSegundoApellidoDeLaContrayente();
        this.primerNombreLaContrayente = rcm.getPrimerNombreDeLaContrayente();
        this.segundoNombreLaContrayente = rcm.getSegundoNombreDeLaContrayente();
        this.tipoIdentificacionElContrayente = rcm.getClaseDocContrayente().getDescripcion();
        this.tipoIdentificacionLaContrayente = rcm.getClaseDocDeLaContrayente().getDescripcion();
        this.tomo = "" + rcm.getTomo().intValue();
    }

    public RcmDataModel(SircRCM sircRcm) {
        this.sircRcm = sircRcm;
        this.fechaCelebracion = sircRcm.getFechaCelebracionMatrimonio();
        this.fuente = PropertyGetter.getLanguegeProperty("postgrabacion.expedir.sircRcm.fuentesirc");
        this.paisCelebracionSirc = sircRcm.getPaisCelebracion();
        this.departamentoCelebracionSirc = sircRcm.getDepartamentoCelebracion();
        this.municipioCelebracionSirc = sircRcm.getMpioCelebracion();
        this.numeroIdentificacionElContrayente = sircRcm.getNumDocContrayente();
        this.primerApellidoElContrayente = sircRcm.getPrimerApellidoContrayente();
        this.segundoApellidoElContrayente = sircRcm.getSegundoApellidoContrayente();
        this.primerNombreElContrayente = sircRcm.getPrimerNombreContrayente();
        this.segundoNombreElContrayente = sircRcm.getSegundoNombreContrayente();
        this.numeroIdentificacionLaContrayente = sircRcm.getNumDocDeLaContrayente();
        this.primerApellidoLaContrayente = sircRcm.getPrimerApellidoDeLaContrayente();
        this.segundoApellidoLaContrayente = sircRcm.getSegundoApellidoDeLaContrayente();
        this.primerNombreLaContrayente = sircRcm.getPrimerNombreDeLaContrayente();
        this.segundoNombreLaContrayente = sircRcm.getSegundoNombreDeLaContrayente();
        this.tipoIdentificacionElContrayente = sircRcm.getClaseDocContrayente();
        this.tipoIdentificacionLaContrayente = sircRcm.getClaseDocDeLaContrayente();
    }

    //<editor-fold defaultstate="collapsed" desc="Accesores y mutadores">
    public String getTipoIdentificacionElContrayente() {
        return tipoIdentificacionElContrayente;
    }

    public void setTipoIdentificacionElContrayente(String tipoIdentificacionElContrayente) {
        this.tipoIdentificacionElContrayente = tipoIdentificacionElContrayente;
    }

    public String getNumeroIdentificacionElContrayente() {
        return numeroIdentificacionElContrayente;
    }

    public void setNumeroIdentificacionElContrayente(String numeroIdentificacionElContrayente) {
        this.numeroIdentificacionElContrayente = numeroIdentificacionElContrayente;
    }

    public String getPrimerApellidoElContrayente() {
        return primerApellidoElContrayente;
    }

    public void setPrimerApellidoElContrayente(String primerApellidoElContrayente) {
        this.primerApellidoElContrayente = primerApellidoElContrayente;
    }

    public String getSegundoApellidoElContrayente() {
        return segundoApellidoElContrayente;
    }

    public void setSegundoApellidoElContrayente(String segundoApellidoElContrayente) {
        this.segundoApellidoElContrayente = segundoApellidoElContrayente;
    }

    public String getPrimerNombreElContrayente() {
        return primerNombreElContrayente;
    }

    public void setPrimerNombreElContrayente(String primerNombreElContrayente) {
        this.primerNombreElContrayente = primerNombreElContrayente;
    }

    public String getSegundoNombreElContrayente() {
        return segundoNombreElContrayente;
    }

    public void setSegundoNombreElContrayente(String segundoNombreElContrayente) {
        this.segundoNombreElContrayente = segundoNombreElContrayente;
    }

    public String getTipoIdentificacionLaContrayente() {
        return tipoIdentificacionLaContrayente;
    }

    public void setTipoIdentificacionLaContrayente(String tipoIdentificacionLaContrayente) {
        this.tipoIdentificacionLaContrayente = tipoIdentificacionLaContrayente;
    }

    public String getNumeroIdentificacionLaContrayente() {
        return numeroIdentificacionLaContrayente;
    }

    public void setNumeroIdentificacionLaContrayente(String numeroIdentificacionLaContrayente) {
        this.numeroIdentificacionLaContrayente = numeroIdentificacionLaContrayente;
    }

    public String getPrimerApellidoLaContrayente() {
        return primerApellidoLaContrayente;
    }

    public void setPrimerApellidoLaContrayente(String primerApellidoLaContrayente) {
        this.primerApellidoLaContrayente = primerApellidoLaContrayente;
    }

    public String getSegundoApellidoLaContrayente() {
        return segundoApellidoLaContrayente;
    }

    public void setSegundoApellidoLaContrayente(String segundoApellidoLaContrayente) {
        this.segundoApellidoLaContrayente = segundoApellidoLaContrayente;
    }

    public String getPrimerNombreLaContrayente() {
        return primerNombreLaContrayente;
    }

    public void setPrimerNombreLaContrayente(String primerNombreLaContrayente) {
        this.primerNombreLaContrayente = primerNombreLaContrayente;
    }

    public String getSegundoNombreLaContrayente() {
        return segundoNombreLaContrayente;
    }

    public void setSegundoNombreLaContrayente(String segundoNombreLaContrayente) {
        this.segundoNombreLaContrayente = segundoNombreLaContrayente;
    }

    public String getLugarDeCelebracion() {
        return lugarDeCelebracion;
    }

    public void setLugarDeCelebracion(String lugarDeCelebracion) {
        this.lugarDeCelebracion = lugarDeCelebracion;
    }

    public Date getFechaCelebracion() {
        return fechaCelebracion;
    }

    public void setFechaCelebracion(Date fechaCelebracion) {
        this.fechaCelebracion = fechaCelebracion;
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento;
    }

    public String getTomo() {
        return tomo;
    }

    public void setTomo(String tomo) {
        this.tomo = tomo;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public String getFuente() {
        return fuente;
    }

    public void setFuente(String fuente) {
        this.fuente = fuente;
    }

    public Integer getPaisCelebracionSirc() {
        return paisCelebracionSirc;
    }

    public void setPaisCelebracionSirc(Integer paisCelebracionSirc) {
        this.paisCelebracionSirc = paisCelebracionSirc;
    }

    public Short getDepartamentoCelebracionSirc() {
        return departamentoCelebracionSirc;
    }

    public void setDepartamentoCelebracionSirc(Short departamentoCelebracionSirc) {
        this.departamentoCelebracionSirc = departamentoCelebracionSirc;
    }

    public Integer getMunicipioCelebracionSirc() {
        return municipioCelebracionSirc;
    }

    public void setMunicipioCelebracionSirc(Integer municipioCelebracionSirc) {
        this.municipioCelebracionSirc = municipioCelebracionSirc;
    }

    public Rcm getRcm() {
        return rcm;
    }

    public void setRcm(Rcm rcm) {
        this.rcm = rcm;
    }

    public SircRCM getSircRcm() {
        return sircRcm;
    }

    public void setSircRcm(SircRCM sircRcm) {
        this.sircRcm = sircRcm;
    }
    //</editor-fold>
}
