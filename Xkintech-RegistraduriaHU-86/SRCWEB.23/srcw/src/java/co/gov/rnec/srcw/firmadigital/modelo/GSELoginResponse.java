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
public class GSELoginResponse {
    private String token;
    private String expiracion;
    private int httpStatus;
    private String codigoRespuesta;
    private String descripcionRespuesta;
    private String detalleRespuesta;
    
    public GSELoginResponse() {
    }
    
    public GSELoginResponse(String token, String expiracion, int httpStatus, String codigoRespuesta, String descripcionRespuesta, String detalleRespuesta) {
        this.token = token;
        this.expiracion = expiracion;
        this.httpStatus = httpStatus;
        this.codigoRespuesta = codigoRespuesta;
        this.descripcionRespuesta = descripcionRespuesta;
        this.detalleRespuesta = detalleRespuesta;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getExpiracion() {
        return expiracion;
    }

    public void setExpiracion(String expiracion) {
        this.expiracion = expiracion;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(int httpStatus) {
        this.httpStatus = httpStatus;
    }

    public String getCodigoRespuesta() {
        return codigoRespuesta;
    }

    public void setCodigoRespuesta(String codigoRespuesta) {
        this.codigoRespuesta = codigoRespuesta;
    }

    public String getDescripcionRespuesta() {
        return descripcionRespuesta;
    }

    public void setDescripcionRespuesta(String descripcionRespuesta) {
        this.descripcionRespuesta = descripcionRespuesta;
    }

    public String getDetalleRespuesta() {
        return detalleRespuesta;
    }

    public void setDetalleRespuesta(String detalleRespuesta) {
        this.detalleRespuesta = detalleRespuesta;
    }

    @Override
    public String toString() {
        return "GSMLoginResponse{" + "token=" + token + ", expiracion=" + expiracion + ", httpStatus=" + httpStatus + ", codigoRespuesta=" + codigoRespuesta + ", descripcionRespuesta=" + descripcionRespuesta + ", detalleRespuesta=" + detalleRespuesta + '}';
    }
}
