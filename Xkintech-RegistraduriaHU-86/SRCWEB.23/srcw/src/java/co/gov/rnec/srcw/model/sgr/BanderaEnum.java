/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.sgr;

/**
 * Enumeración a usar como bandera para activo o inactivo.<br>
 * Retorna '1' para activo y '0' para inactivo.
 * 
 * <p>Fecha de creación: 2018-09-19.</p>
 * 
 * @author Leonardo Reyes/Jose Polo.
 */
public enum BanderaEnum {
    INACTIVO('0'), 
    ACTIVO('1');
    
    /**
     * Variable usada para devolver el valor char de la enumeracion
     */
    private char value;
    
    /**
     * Constructor de la enumeracion.
     * @param value 
     */
    private BanderaEnum(char value){
        this.value = value;
    }

    /**
     * Retorna el valor de la enumeracion.
     * @return 
     */
    public char getValue() {
        return value;
    }
    
}
