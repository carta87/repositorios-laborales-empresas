/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos;

import java.util.List;

/**
 * Clase encargada de contener los parametros de busquedad que se le enviaran al
 * web service al realizar consultas por RCM
 * @author Jose Polo
 */
public class RCMDatos {
    
    private String serial;
    private String fechaInscrip;
    private String estado;
    private String codOficina;
    private String claseDocContrayente;
    private String numDocContrayente;
    private String claseDocDeLaContrayente;
    private String numDocDeLaContrayente;
    private String primerApellidoContrayente;
    private String segundoApellidoContrayente;
    private String primerNombreContrayente;
    private String segundoNombreContrayente;
    private String primerApellidoDeLaContrayente;
    private String segundoApellidoDeLaContrayente;
    private String primerNombreDeLaContrayente;
    private String segundoNombreDeLaContrayente;
    private String fechaCelebracionMatrimonio;
    private String fechaNacimientoElContrayente;
    private String fechaNacimientoLaContrayente;
    private List<String> estados;

    public RCMDatos() {
    }

    public RCMDatos(String serial) {
        this.serial = serial;
    }

    public RCMDatos(String serial, String fechaInscrip) {
        this.serial = serial;
        this.fechaInscrip = fechaInscrip;
    }

    /**
     * Constructor para NAF
     * @param primerNombreContrayente
     * @param segundoNombreContrayente
     * @param primerApellidoContrayente
     * @param segundoApellidoContrayente
     * @param fechaCelebracionMatrimonio 
     */
    public RCMDatos(String primerNombreContrayente, String segundoNombreContrayente, 
            String primerApellidoContrayente, String segundoApellidoContrayente, String fechaCelebracionMatrimonio) {
        this.primerApellidoContrayente = primerApellidoContrayente;
        this.segundoApellidoContrayente = segundoApellidoContrayente;
        this.primerNombreContrayente = primerNombreContrayente;
        this.segundoNombreContrayente = segundoNombreContrayente;
        this.fechaCelebracionMatrimonio = fechaCelebracionMatrimonio;
    }
    
    
    
    public List getEstados() {
        return estados;
    }

    public void setEstados(List<String> estados) {
        this.estados = estados;
    }
    
    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getFechaInscrip() {
        return fechaInscrip;
    }

    public void setFechaInscrip(String fechaInscrip) {
        this.fechaInscrip = fechaInscrip;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public String getClaseDocContrayente() {
        return claseDocContrayente;
    }

    public void setClaseDocContrayente(String claseDocContrayente) {
        this.claseDocContrayente = claseDocContrayente;
    }

    public String getNumDocContrayente() {
        return numDocContrayente;
    }

    public void setNumDocContrayente(String numDocContrayente) {
        this.numDocContrayente = numDocContrayente;
    }

    public String getClaseDocDeLaContrayente() {
        return claseDocDeLaContrayente;
    }

    public void setClaseDocDeLaContrayente(String claseDocDeLaContrayente) {
        this.claseDocDeLaContrayente = claseDocDeLaContrayente;
    }

    public String getNumDocDeLaContrayente() {
        return numDocDeLaContrayente;
    }

    public void setNumDocDeLaContrayente(String numDocDeLaContrayente) {
        this.numDocDeLaContrayente = numDocDeLaContrayente;
    }

    public String getPrimerApellidoContrayente() {
        return primerApellidoContrayente;
    }

    public void setPrimerApellidoContrayente(String primerApellidoContrayente) {
        this.primerApellidoContrayente = primerApellidoContrayente;
    }

    public String getSegundoApellidoContrayente() {
        return segundoApellidoContrayente;
    }

    public void setSegundoApellidoContrayente(String segundoApellidoContrayente) {
        this.segundoApellidoContrayente = segundoApellidoContrayente;
    }

    public String getPrimerNombreContrayente() {
        return primerNombreContrayente;
    }

    public void setPrimerNombreContrayente(String primerNombreContrayente) {
        this.primerNombreContrayente = primerNombreContrayente;
    }

    public String getSegundoNombreContrayente() {
        return segundoNombreContrayente;
    }

    public void setSegundoNombreContrayente(String segundoNombreContrayente) {
        this.segundoNombreContrayente = segundoNombreContrayente;
    }

    public String getPrimerApellidoDeLaContrayente() {
        return primerApellidoDeLaContrayente;
    }

    public void setPrimerApellidoDeLaContrayente(String primerApellidoDeLaContrayente) {
        this.primerApellidoDeLaContrayente = primerApellidoDeLaContrayente;
    }

    public String getSegundoApellidoDeLaContrayente() {
        return segundoApellidoDeLaContrayente;
    }

    public void setSegundoApellidoDeLaContrayente(String segundoApellidoDeLaContrayente) {
        this.segundoApellidoDeLaContrayente = segundoApellidoDeLaContrayente;
    }

    public String getPrimerNombreDeLaContrayente() {
        return primerNombreDeLaContrayente;
    }

    public void setPrimerNombreDeLaContrayente(String primerNombreDeLaContrayente) {
        this.primerNombreDeLaContrayente = primerNombreDeLaContrayente;
    }

    public String getSegundoNombreDeLaContrayente() {
        return segundoNombreDeLaContrayente;
    }

    public void setSegundoNombreDeLaContrayente(String segundoNombreDeLaContrayente) {
        this.segundoNombreDeLaContrayente = segundoNombreDeLaContrayente;
    }

    public String getFechaCelebracionMatrimonio() {
        return fechaCelebracionMatrimonio;
    }

    public void setFechaCelebracionMatrimonio(String fechaCelebracionMatrimonio) {
        this.fechaCelebracionMatrimonio = fechaCelebracionMatrimonio;
    }

    public String getFechaNacimientoElContrayente() {
        return fechaNacimientoElContrayente;
    }

    public void setFechaNacimientoElContrayente(String fechaNacimientoElContrayente) {
        this.fechaNacimientoElContrayente = fechaNacimientoElContrayente;
    }

    public String getFechaNacimientoLaContrayente() {
        return fechaNacimientoLaContrayente;
    }

    public void setFechaNacimientoLaContrayente(String fechaNacimientoLaContrayente) {
        this.fechaNacimientoLaContrayente = fechaNacimientoLaContrayente;
    }
            
    
}
