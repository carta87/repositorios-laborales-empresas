/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos;

/**
 * Clase encargada de contener los parametros de busqueda que se le enviaran al
 * web service al realizar consultas por VTI
 * @author José Polo
 */
public class VTIDatos {
    
    private String numDocIdentidad;
    private String nombre1;
    private String nombre2;
    private String apellido1;
    private String apellido2;
    private String genero;
    private String fechaNacimiento;

    public VTIDatos(String numDocIdentidad) {
        this.numDocIdentidad = numDocIdentidad;
    }

    public VTIDatos(String nombre1, String nombre2, String apellido1, String apellido2, String sexo, String fechaNacimiento) {
        this.nombre1 = nombre1;
        this.nombre2 = nombre2;
        this.apellido1 = apellido1;
        this.apellido2 = apellido2;
        this.genero = sexo;
        this.fechaNacimiento = fechaNacimiento;
    }

    public VTIDatos(String numDocIdentidad, String nombre1, String nombre2, String apellido1, String apellido2, String sexo, String fechaNacimiento) {
        this.numDocIdentidad = numDocIdentidad;
        this.nombre1 = nombre1;
        this.nombre2 = nombre2;
        this.apellido1 = apellido1;
        this.apellido2 = apellido2;
        this.genero = sexo;
        this.fechaNacimiento = fechaNacimiento;
    }
    
    public String getNumDocIdentidad() {
        return numDocIdentidad;
    }

    public void setNumDocIdentidad(String numDocIdentidad) {
        this.numDocIdentidad = numDocIdentidad;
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

}
