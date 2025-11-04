/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos.notasRcx;

import java.math.BigInteger;

/**
 *
 * @author jdsanchez
 */
public class WSNotaRCx2 {
    
    private BigInteger idComentario;
    private String tipoComentario;
    private String detalle;
    private String codOficina;
    private String tipoOperacion;
    private String fechaCreacion;

    public WSNotaRCx2() {
    }

    public WSNotaRCx2(BigInteger idComentario, String tipoComentario, String detalle, String codOficina, String tipoOperacion, String fechaCreacion) {
        this.idComentario = idComentario;
        this.tipoComentario = tipoComentario;
        this.detalle = detalle;
        this.codOficina = codOficina;
        this.tipoOperacion = tipoOperacion;
        this.fechaCreacion = fechaCreacion;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public BigInteger getIdComentario() {
        return idComentario;
    }

    public void setIdComentario(BigInteger idComentario) {
        this.idComentario = idComentario;
    }

    public String getTipoComentario() {
        return tipoComentario;
    }

    public void setTipoComentario(String tipoComentario) {
        this.tipoComentario = tipoComentario;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public String getTipoOperacion() {
        return tipoOperacion;
    }

    public void setTipoOperacion(String tipoOperacion) {
        this.tipoOperacion = tipoOperacion;
    }
    
    
    
}
