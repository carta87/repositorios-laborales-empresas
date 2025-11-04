/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos;

import java.math.BigInteger;
import java.util.List;

/**
 * Clase encargada de contener los parametros de busquedad que se le enviaran al
 * web service al realizar consultas por RCN
 * @author Jose Polo
 */
public class RCNDatos {
    private String serial;
    private String fechaInscrip;
    private String estado;
    private String codOficina;
    private String claseDoc;
    private String nuip;    
    private String primerNombre;
    private String segundoNombre;
    private String primerApellido;
    private String segundoApellido;
    private String genero;
    private String fechaNacimiento;
    private BigInteger paisNacimiento;
    private BigInteger deptoNacimiento;
    private BigInteger mpioNacimiento;
    private BigInteger corregNacimiento;
    private List<String> estados;

    public RCNDatos(String serial) {
        this.serial = serial;
    }

    public RCNDatos(String serial, String fechaInscrip) {
        this.serial = serial;
        this.fechaInscrip = fechaInscrip;
    }

    public RCNDatos(String serial, String fechaInscrip, String codOficina) {
        this.serial = serial;
        this.fechaInscrip = fechaInscrip;
        this.codOficina = codOficina;
    }

    public RCNDatos(String primerNombre, String segundoNombre, String primerApellido, String segundoApellido, String sexo, String fechaNacimiento) {
        this.primerNombre = primerNombre;
        this.segundoNombre = segundoNombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.genero = sexo;
        this.fechaNacimiento = fechaNacimiento;
    }

    public RCNDatos() {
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

    public String getClaseDoc() {
        return claseDoc;
    }

    public void setClaseDoc(String claseDoc) {
        this.claseDoc = claseDoc;
    }

    public String getNuip() {
        return nuip;
    }

    public void setNuip(String nuip) {
        this.nuip = nuip;
    }   

    public String getPrimerNombre() {
        return primerNombre;
    }

    public void setPrimerNombre(String primerNombre) {
        this.primerNombre = primerNombre;
    }

    public String getSegundoNombre() {
        return segundoNombre;
    }

    public void setSegundoNombre(String segundoNombre) {
        this.segundoNombre = segundoNombre;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(String fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public BigInteger getPaisNacimiento() {
        return paisNacimiento;
    }

    public void setPaisNacimiento(BigInteger paisNacimiento) {
        this.paisNacimiento = paisNacimiento;
    }

    public BigInteger getDeptoNacimiento() {
        return deptoNacimiento;
    }

    public void setDeptoNacimiento(BigInteger deptoNacimiento) {
        this.deptoNacimiento = deptoNacimiento;
    }

    public BigInteger getMpioNacimiento() {
        return mpioNacimiento;
    }

    public void setMpioNacimiento(BigInteger mpioNacimiento) {
        this.mpioNacimiento = mpioNacimiento;
    }

    public BigInteger getCorregNacimiento() {
        return corregNacimiento;
    }

    public void setCorregNacimiento(BigInteger corregNacimiento) {
        this.corregNacimiento = corregNacimiento;
    }

    public List<String> getEstados() {
        return estados;
    }

    public void setEstados(List<String> estados) {
        this.estados = estados;
    }
    
}
