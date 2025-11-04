/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.notasRcx;

/**
 * Estructura de los apellidos reportado desde el web service de consulta de notas rcx
 * @author jdsanchez
 */
public class WSApellidos {
    
    private String apellido1;
    private String apellido2;

    public WSApellidos() {
    }

    public WSApellidos(String apellido1, String apellido2) {
        this.apellido1 = apellido1;
        this.apellido2 = apellido2;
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
    
    
    
}
