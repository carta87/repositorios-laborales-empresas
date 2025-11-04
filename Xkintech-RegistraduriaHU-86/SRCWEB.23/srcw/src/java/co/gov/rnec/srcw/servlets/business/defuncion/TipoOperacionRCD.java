/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.defuncion;


/**
 * Clase que enumera los tipos de operaciones para la expedicion de 
 * registro civil de defuncion
 * @author Leidy Rico
 */
public enum TipoOperacionRCD {
    
    validar("V"),
    continuar("CN"),
    guardar("G"),
    imprimir_borrador("B"),
    cancelar("C");
    
    private final String operacion;

    private TipoOperacionRCD(String operacion) {
        this.operacion = operacion;
    }

    public String getOperacion() {
        return operacion;
    }
    

    @Override
    public String toString() {
        return "TipoOperacionRCD{" + "operacion=" + operacion + '}';
    }
   
    
}
