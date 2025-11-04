/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.complementacion;

/**
 *
 * @author jdsanchez
 */
public class NotaDatos {
    private String fecha;
    private String codigoNota;
    private String firma;
    private String textoNota;

    public NotaDatos() {
    }

    public NotaDatos(String fecha, String codigoNota, String firma, String textoNota) {
        this.fecha = fecha;
        this.codigoNota = codigoNota;
        this.firma = firma;
        this.textoNota = textoNota;
    }

    public String getTextoNota() {
        return textoNota;
    }

    public void setTextoNota(String textoNota) {
        this.textoNota = textoNota;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getCodigoNota() {
        return codigoNota;
    }

    public void setCodigoNota(String codigoNota) {
        this.codigoNota = codigoNota;
    }

    public String getFirma() {
        return firma;
    }

    public void setFirma(String firma) {
        this.firma = firma;
    }
    
    
}
