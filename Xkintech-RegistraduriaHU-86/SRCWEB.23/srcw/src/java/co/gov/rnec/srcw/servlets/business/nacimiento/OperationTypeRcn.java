/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.nacimiento;

/**
 * Creada para establecer el flujo de operaciones presentes en RCN
 * Fecha Creacion: 10/10/2016
 * 
 * @author Jaime Aguilar IDSYSTEM
 */
public enum OperationTypeRcn {
    
    VALIDAR("V"),
    CONTINUAR("CN"),
    GUARDAR("G"),
    IMPRIMIR_BORRADOR("B"),
    CANCELAR("C");
    
    private final String operation;

    private OperationTypeRcn(String operation) {
        this.operation = operation;
    }
    
    public String getOpertion(){
        return operation;
    }

    @Override
    public String toString() {
        return "OperationTypeRcn{" + "operation=" + operation + '}';
    }
    
    
    
}
