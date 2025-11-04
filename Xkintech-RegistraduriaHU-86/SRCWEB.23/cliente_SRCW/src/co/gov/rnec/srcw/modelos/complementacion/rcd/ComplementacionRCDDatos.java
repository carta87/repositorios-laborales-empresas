/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.complementacion.rcd;

import co.gov.rnec.srcw.modelos.complementacion.NotasDatos;

/**
 * Clase encargada de contener los parametros de la complementacion rcd que se le enviaran al 
 * web service al resalizar la complementación
 * @author jdsanchez
 */
public class ComplementacionRCDDatos {
    private String serial;
    private String inscrFecha;
    private String idDocTipo;
    private String idDoc;
    private String oficina;
    private NotasDatos notas;

    public ComplementacionRCDDatos() {
    }

    public ComplementacionRCDDatos(String serial, String inscrFecha, String idDocTipo, String idDoc, String oficina, NotasDatos notas) {
        this.serial = serial;
        this.inscrFecha = inscrFecha;
        this.idDocTipo = idDocTipo;
        this.idDoc = idDoc;
        this.oficina = oficina;
        this.notas = notas;
    }
    
    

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

    public String getIdDocTipo() {
        return idDocTipo;
    }

    public void setIdDocTipo(String idDocTipo) {
        this.idDocTipo = idDocTipo;
    }

    public String getIdDoc() {
        return idDoc;
    }

    public void setIdDoc(String idDoc) {
        this.idDoc = idDoc;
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
