/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;

/**
 * Clase privada para el manejo de la tupla número y nombre de un mes.
 * 
 * @author Leonardo Reyes
 */
public class Mes implements Serializable {
    private static final long serialVersionUID = 200110011L;
    
    /** Indica el valor numérico del mes. */
    private int numeroMes;
    
    /** Nombre del mes. */
    private String nombreMes;
    
    /**
     * 
     * @param numeroMes
     *        número del mes.
     * 
     * @param nombreMes
     *        nombre del mes.
     */
    public Mes(int numeroMes, String nombreMes) {
        this.numeroMes = numeroMes;
        this.nombreMes = nombreMes;
    }
    
    /**
     * Retorna el valor numérico del mes.
     * 
     * @return {@link #numeroMes}.
     */
    public int getNumeroMes() {
        return numeroMes;
    }
    
    /**
     * Establece el valor numérico del mes.
     * 
     * @param numeroMes
     *        número del mes.
     */
    public void setNumeroMes(int numeroMes) {
        this.numeroMes = numeroMes;
    }
    
    /**
     * Retorna el nombre del mes.
     * 
     * @return {@link #nombreMes}
     */
    public String getNombreMes() {
        return nombreMes;
    }
    
    /**
     * Establece el nombre del mes.
     * 
     * @param nombreMes
     *        nombre del mes.
     */
    public void setNombreMes(String nombreMes) {
        this.nombreMes = nombreMes;
    }
}
