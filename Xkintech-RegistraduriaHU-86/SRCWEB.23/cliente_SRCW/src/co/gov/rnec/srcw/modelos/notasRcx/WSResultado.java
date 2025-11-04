/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.notasRcx;

/**
 *
 * @author jdsanchez
 */
public class WSResultado {
    
    private Long nut;
    
    private WSCodigoRespuesta codigoRespuesta;

    public WSResultado() {
    }

    public WSResultado(Long nut, WSCodigoRespuesta codigoRespuesta) {
        this.nut = nut;
        this.codigoRespuesta = codigoRespuesta;
    }
    
    

    public Long getNut() {
        return nut;
    }

    public void setNut(Long nut) {
        this.nut = nut;
    }

    public WSCodigoRespuesta getCodigoRespuesta() {
        return codigoRespuesta;
    }

    public void setCodigoRespuesta(WSCodigoRespuesta codigoRespuesta) {
        this.codigoRespuesta = codigoRespuesta;
    }
    
    
    
}
