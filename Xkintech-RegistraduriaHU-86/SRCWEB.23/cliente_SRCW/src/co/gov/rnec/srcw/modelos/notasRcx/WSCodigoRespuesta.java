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
public class WSCodigoRespuesta {
     private String estado;
    private String codigoError;
    private String error;

    public WSCodigoRespuesta() {
    }

    public WSCodigoRespuesta(String estado, String codigoError, String error) {
        this.estado = estado;
        this.codigoError = codigoError;
        this.error = error;
    }

    
    
    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCodigoError() {
        return codigoError;
    }

    public void setCodigoError(String codigoError) {
        this.codigoError = codigoError;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
    
    
}
