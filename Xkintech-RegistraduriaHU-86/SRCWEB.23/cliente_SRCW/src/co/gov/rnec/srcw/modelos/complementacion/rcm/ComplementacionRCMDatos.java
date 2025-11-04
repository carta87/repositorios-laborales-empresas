/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.complementacion.rcm;

import co.gov.rnec.srcw.modelos.complementacion.NotasDatos;

/**
 * Clase encargada de contener los parametros de la complementacion rcm que se le enviaran al 
 * web service al resalizar la complementación
 * @author jdsanchez
 */
public class ComplementacionRCMDatos {
    private String serial;
    private String inscrFecha;
    private String esposoIdDocTipo;
    private String esposoIdDoc;
    private String esposaIdDocTipo;
    private String esposaIdDoc;
    private String oficina;
    private NotasDatos notas;

    public ComplementacionRCMDatos() {
    }

    public ComplementacionRCMDatos(String serial, String inscrFecha, String esposoIdDocTipo, String esposoIdDoc, String esposaIdDocTipo, String esposaIdDoc, String oficina, NotasDatos notas) {
        this.serial = serial;
        this.inscrFecha = inscrFecha;
        this.esposoIdDocTipo = esposoIdDocTipo;
        this.esposoIdDoc = esposoIdDoc;
        this.esposaIdDocTipo = esposaIdDocTipo;
        this.esposaIdDoc = esposaIdDoc;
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

    public String getEsposoIdDocTipo() {
        return esposoIdDocTipo;
    }

    public void setEsposoIdDocTipo(String esposoIdDocTipo) {
        this.esposoIdDocTipo = esposoIdDocTipo;
    }

    public String getEsposoIdDoc() {
        return esposoIdDoc;
    }

    public void setEsposoIdDoc(String esposoIdDoc) {
        this.esposoIdDoc = esposoIdDoc;
    }

    public String getEsposaIdDocTipo() {
        return esposaIdDocTipo;
    }

    public void setEsposaIdDocTipo(String esposaIdDocTipo) {
        this.esposaIdDocTipo = esposaIdDocTipo;
    }

    public String getEsposaIdDoc() {
        return esposaIdDoc;
    }

    public void setEsposaIdDoc(String esposaIdDoc) {
        this.esposaIdDoc = esposaIdDoc;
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
