package co.gov.rnec.srcw.modelos;

import java.math.BigInteger;
import java.util.List;

/**
 * Clase encargada de contener los parametros de busquedad que se le enviaran al
 * web service al realizar consultas por RCD
 * @author Manuel Fernando Soto Rey
 */
public class RCDDatos {

    String serial;
    String fechaInscrip;
    String estado;
    String codOficina;
    String tipodoc;
    String doc;
    String nombre1;
    String nombre2;
    String apellido1;
    String apellido2;
    String fechaDefuncion;
    String genero;
    BigInteger paisDefuncion;
    BigInteger deptoDefuncion;
    BigInteger mpioDefuncion;
    BigInteger corregDefuncion;
    BigInteger defextmpiocod;
    private List<String> estados;

    public RCDDatos() {
    }

    public RCDDatos(String serial) {
        this.serial = serial;
    }

    public RCDDatos(String serial, String fechaInscrip) {
        this.serial = serial;
        this.fechaInscrip = fechaInscrip;
    }

    public RCDDatos(String serial, String fechaInscrip, String estado) {
        this.serial = serial;
        this.fechaInscrip = fechaInscrip;
        this.estado = estado;
    }

    public RCDDatos(String serial, String fechaInscrip, String estado, String codOficina) {
        this.serial = serial;
        this.fechaInscrip = fechaInscrip;
        this.estado = estado;
        this.codOficina = codOficina;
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

    public String getTipodoc() {
        return tipodoc;
    }

    public void setTipodoc(String tipodoc) {
        this.tipodoc = tipodoc;
    }

    public String getDoc() {
        return doc;
    }

    public void setDoc(String doc) {
        this.doc = doc;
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

    public String getFechaDefuncion() {
        return fechaDefuncion;
    }

    public void setFechaDefuncion(String fechaDefuncion) {
        this.fechaDefuncion = fechaDefuncion;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public BigInteger getPaisDefuncion() {
        return paisDefuncion;
    }

    public void setPaisDefuncion(BigInteger paisDefuncion) {
        this.paisDefuncion = paisDefuncion;
    }

    public BigInteger getDeptoDefuncion() {
        return deptoDefuncion;
    }

    public void setDeptoDefuncion(BigInteger deptoDefuncion) {
        this.deptoDefuncion = deptoDefuncion;
    }

    public BigInteger getMpioDefuncion() {
        return mpioDefuncion;
    }

    public void setMpioDefuncion(BigInteger mpioDefuncion) {
        this.mpioDefuncion = mpioDefuncion;
    }

    public BigInteger getCorregDefuncion() {
        return corregDefuncion;
    }

    public void setCorregDefuncion(BigInteger corregDefuncion) {
        this.corregDefuncion = corregDefuncion;
    }

    public BigInteger getDefextmpiocod() {
        return defextmpiocod;
    }

    public void setDefextmpiocod(BigInteger defextmpiocod) {
        this.defextmpiocod = defextmpiocod;
    }

    public List<String> getEstados() {
        return estados;
    }

    public void setEstados(List<String> estados) {
        this.estados = estados;
    }
}
