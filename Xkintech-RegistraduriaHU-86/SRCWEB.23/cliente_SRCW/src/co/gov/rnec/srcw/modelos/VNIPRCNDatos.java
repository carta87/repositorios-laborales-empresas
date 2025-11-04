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
 * web service al realizar consultas por VNIPRCN
 * @author user
 */
public class VNIPRCNDatos {
    private String serial;
    private String fechaInscripcion;
    private String estado;
    private String codOficina;
    private String claseDoc;
    private String numDoc;
    private String nombre1;
    private String nombre2;
    private String apellido1;
    private String apellido2;
    private String genero;
    private String fechaNacimiento;
    private BigInteger paisNacimiento;
    private BigInteger deptoNacimiento;
    private BigInteger mpioNacimiento;
    private BigInteger corregNacimiento;    
    private String nip;
    private List<String> estados;

    public VNIPRCNDatos() {
    }
    
    public VNIPRCNDatos(String nip) {
        this.nip = nip;
    }

    public VNIPRCNDatos(String serial, String fechaInscripcion) {
        this.serial = serial;
        this.fechaInscripcion = fechaInscripcion;
    }

    public VNIPRCNDatos(String serial, String fechaInscripcion, String codOficina) {
        this.serial = serial;
        this.fechaInscripcion = fechaInscripcion;
        this.codOficina = codOficina;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(String fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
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

    public String getNumDoc() {
        return numDoc;
    }

    public void setNumDoc(String numDoc) {
        this.numDoc = numDoc;
    }

    public String getNombre1() {
        return nombre1;
    }

    public void setNombre1(String nombre1) {
        this.nombre1 = nombre1;
    }

    public String getNombre2() {
        return nombre2;
    }

    public void setNombre2(String nombre2) {
        this.nombre2 = nombre2;
    }

    public String getApellido1() {
        return apellido1;
    }

    public void setApellido1(String apellido1) {
        this.apellido1 = apellido1;
    }

    public String getApellido2() {
        return apellido2;
    }

    public void setApellido2(String apellido2) {
        this.apellido2 = apellido2;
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

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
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
