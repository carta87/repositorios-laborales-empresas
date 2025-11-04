/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

/**
 *
 * @author user
 */
public enum TipoRegistros{
    
    NACIMIENTO("RCN", 1),
    MATRIMONIO("RCM", 2),
    DEFUNCION("RCD",3);
    
    private final String tipo;
    private final int value;

    private TipoRegistros(String tipo, int value) {
        this.tipo = tipo;
        this.value = value;
    }

    public String getTipo() {
        return tipo;
    }

    public int getValue() {
        return value;
    }

    @Override
    public String toString() {
        return "TipoRegistros{" + "tipo=" + tipo + ", value=" + value + '}';
    }

    

    
}
