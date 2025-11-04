/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmadigital.modelo;

/**
 *
 * @author lj_le
 */
public class GSEFirmaResponse {
    private int httpStatus;
    private String mensaje;
    private String codigoRespuesta;
    private String documentoFirmado;

    public GSEFirmaResponse() {
    }

    public GSEFirmaResponse(int httpStatus, String mensaje, String codigoRespuesta, String documentoFirmado) {
        this.httpStatus = httpStatus;
        this.mensaje = mensaje;
        this.codigoRespuesta = codigoRespuesta;
        this.documentoFirmado = documentoFirmado;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(int httpStatus) {
        this.httpStatus = httpStatus;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getCodigoRespuesta() {
        return codigoRespuesta;
    }

    public void setCodigoRespuesta(String codigoRespuesta) {
        this.codigoRespuesta = codigoRespuesta;
    }

    public String getDocumentoFirmado() {
        return documentoFirmado;
    }

    public void setDocumentoFirmado(String documentoFirmado) {
        this.documentoFirmado = documentoFirmado;
    }
    
    
}
