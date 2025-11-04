/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;


import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Cristian Camilo Chaparro Africano
 */
public class EstadisticoRDReporte 
{
    private String entidad = "";
    private String tipoentidad;
    private String mes;
    private String anual;
    
    private String departamento = "";
    private String municipio = "";
   
    
    
    private String tipoDocumento;
    private int registrosReportados = 0;
    private int numeroCotejados = 0;
    private double porcentajeCotejado = 0;
    private int numeroNoCotejados = 0; 
    private int totalCotejado = 0;
    private int rcd =0;
    private int sirc_rcd = 0 ;
    private int novedad = 0;
    private int ani = 0;
    
    /**
     * @return the registrosReportados
     */
    public int getRegistrosReportados() {
        return registrosReportados;
    }

    /**
     * @param registrosReportados the registrosReportados to set
     */
    public void setRegistrosReportados(int registrosReportados) {
        this.registrosReportados = registrosReportados;
    }

    /**
     * @return the numeroCotejados
     */
    public int getNumeroCotejados() {
        return numeroCotejados;
    }

    /**
     * @param numeroCotejados the numeroCotejados to set
     */
    public void setNumeroCotejados(int numeroCotejados) {
        this.numeroCotejados = numeroCotejados;
    }

    /**
     * @return the porcentajeCotejado
     */
    public double getPorcentajeCotejado() {
        return porcentajeCotejado;
    }

    /**
     * @param porcentajeCotejado the porcentajeCotejado to set
     */
    public void setPorcentajeCotejado(double porcentajeCotejado) {
        this.porcentajeCotejado = porcentajeCotejado;
    }

    /**
     * @return the numeroNoCotejados
     */
    public int getNumeroNoCotejados() {
        return numeroNoCotejados;
    }

    /**
     * @param numeroNoCotejados the numeroNoCotejados to set
     */
    public void setNumeroNoCotejados(int numeroNoCotejados) {
        this.numeroNoCotejados = numeroNoCotejados;
    }

    /**
     * @return the totalCotejado
     */
    public int getTotalCotejado() {
        return totalCotejado;
    }

    /**
     * @param totalCotejado the totalCotejado to set
     */
    public void setTotalCotejado(int totalCotejado) {
        this.totalCotejado = totalCotejado;
    }

    /**
     * @return the rcd
     */
    public int getRcd() {
        return rcd;
    }

    /**
     * @param rcd the rcd to set
     */
    public void setRcd(int rcd) {
        this.rcd = rcd;
    }

    /**
     * @return the sirc_rcd
     */
    public int getSirc_rcd() {
        return sirc_rcd;
    }

    /**
     * @param sirc_rcd the sirc_rcd to set
     */
    public void setSirc_rcd(int sirc_rcd) {
        this.sirc_rcd = sirc_rcd;
    }

    /**
     * @return the novedad
     */
    public int getNovedad() {
        return novedad;
    }

    /**
     * @param novedad the novedad to set
     */
    public void setNovedad(int novedad) {
        this.novedad = novedad;
    }

    /**
     * @return the ani
     */
    public int getAni() {
        return ani;
    }

    /**
     * @param ani the ani to set
     */
    public void setAni(int ani) {
        this.ani = ani;
    }

    /**
     * @return the departamento
     */
    public String getDepartamento() {
        return departamento;
    }

    /**
     * @param departamento the departamento to set
     */
    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    /**
     * @return the municipio
     */
    public String getMunicipio() {
        return municipio;
    }

    /**
     * @param municipio the municipio to set
     */
    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    /**
     * @return the tipoentidad
     */
    public String getTipoentidad() {
        return tipoentidad;
    }

    /**
     * @param tipoentidad the tipoentidad to set
     */
    public void setTipoentidad(String tipoentidad) {
        this.tipoentidad = tipoentidad;
    }

    /**
     * @return the entidad
     */
    public String getEntidad() {
        return entidad;
    }

    /**
     * @param entidad the entidad to set
     */
    public void setEntidad(String entidad) {
        this.entidad = entidad;
    }

    /**
     * @return the tipoDocumento
     */
    public String getTipoDocumento() {
        return tipoDocumento;
    }

    /**
     * @param tipoDocumento the tipoDocumento to set
     */
    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    /**
     * @return the mes
     */
    public String getMes() {
        return mes;
    }

    /**
     * @param mes the mes to set
     */
    public void setMes(String mes) {
        this.mes = mes;
    }

    /**
     * @return the anual
     */
    public String getAnual() {
        return anual;
    }

    /**
     * @param anual the anual to set
     */
    public void setAnual(String anual) {
        this.anual = anual;
    }

    public Object clone(){
       EstadisticoRDReporte cloned = null;
       try{
          cloned = (EstadisticoRDReporte)super.clone();
       }
       catch(CloneNotSupportedException e){
           return null;
       }
       return cloned;
    }
    
}
