/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.util.List;

/**
 *
 * @author root
 */
public class Resumen 
{
    private String anual;
    private String mes;
    private List detalle;
    private List totales;
    
    public Resumen( String anual, String mes, List detalle ){
        this.anual = anual;
        this.mes = mes;
        this.detalle = detalle;
    }

    /**
     * @return the anual
     */
    public String getAnual() {
        return anual;
    }

    /**
     * @param anual the anual to set
     */
    public void setAnual(String anual) {
        this.anual = anual;
    }

    /**
     * @return the mes
     */
    public String getMes() {
        return mes;
    }

    /**
     * @param mes the mes to set
     */
    public void setMes(String mes) {
        this.mes = mes;
    }

    /**
     * @return the detalle
     */
    public List getDetalle() {
        return detalle;
    }

    /**
     * @param detalle the detalle to set
     */
    public void setDetalle(List detalle) {
        this.detalle = detalle;
    }

    /**
     * @return the totales
     */
    public List getTotales() {
        return totales;
    }

    /**
     * @param totales the totales to set
     */
    public void setTotales(List totales) {
        this.totales = totales;
    }
    
    
}
