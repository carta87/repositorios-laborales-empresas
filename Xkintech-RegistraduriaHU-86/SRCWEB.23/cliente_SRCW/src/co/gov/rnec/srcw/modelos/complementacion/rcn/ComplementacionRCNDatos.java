/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.complementacion.rcn;

import co.gov.rnec.srcw.modelos.complementacion.NotasDatos;

/**
 * Clase encargada de contener los parametros de la complementacion rcn que se le enviaran al 
 * web service al resalizar la complementación
 * @author jdsanchez
 */
public class ComplementacionRCNDatos {

    private String serial;
    private String inscrFecha;
    private String tipoRCN;
    private String nuip;
    private String nip;
    private String oficina;
    private NotasDatos notas;

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getInscrFecha() {
        return inscrFecha;
    }

    public void setInscrFecha(String inscrFecha) {
        this.inscrFecha = inscrFecha;
    }

    public String getTipoRCN() {
        return tipoRCN;
    }

    public void setTipoRCN(String tipoRCN) {
        this.tipoRCN = tipoRCN;
    }

    public String getNuip() {
        return nuip;
    }

    public void setNuip(String nuip) {
        this.nuip = nuip;
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }

    public String getOficina() {
        return oficina;
    }

    public void setOficina(String oficina) {
        this.oficina = oficina;
    }

    public NotasDatos getNotas() {
        return notas;
    }

    public void setNotas(NotasDatos notas) {
        this.notas = notas;
    }
    
    
}
