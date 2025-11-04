/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.notasRcx;

/**
 * Estructura NAFS reportada por el web service de consulta de notas rcx
 * @author jdsanchez
 */
public class WSNAFSIRG {

    private WSNombres nombres;
    private WSApellidos apellidos;
    private String fecha;
    private String genero;

    public WSNAFSIRG() {
    }

    public WSNAFSIRG(WSNombres nombres, WSApellidos apellidos, String fecha, String genero) {
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fecha = fecha;
        this.genero = genero;
    }
    
    

    public WSNombres getNombres() {
        return nombres;
    }

    public void setNombres(WSNombres nombres) {
        this.nombres = nombres;
    }

    public WSApellidos getApellidos() {
        return apellidos;
    }

    public void setApellidos(WSApellidos apellidos) {
        this.apellidos = apellidos;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }
    
    

}
