/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;

/**
 *
 * @author Manuel Fernando Soto Rey 29-08-2017
 */
public class ConsultaSeriales implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long idSerialRcxDigital;
    private String codOficina;
    private String tipoRegistro;
    private String tipoProceso;
    private BigInteger valorInicial;
    private BigInteger valorFinal;
    private String estadoRango;
    private BigInteger ultimoSerialUtilizado;
    private String numDocAdjudicacion;
    private Date fechaDocAdjudicacion;
    private String comentario;
    private Date fechaHoraGrabacion;
    private String usuario;
    private Integer periodo;
    private Integer numLibro;

    public Long getIdSerialRcxDigital() {
        return idSerialRcxDigital;
    }

    public void setIdSerialRcxDigital(Long idSerialRcxDigital) {
        this.idSerialRcxDigital = idSerialRcxDigital;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public String getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    public String getTipoProceso() {
        return tipoProceso;
    }

    public void setTipoProceso(String tipoProceso) {
        this.tipoProceso = tipoProceso;
    }

    public BigInteger getValorInicial() {
        return valorInicial;
    }

    public void setValorInicial(BigInteger valorInicial) {
        this.valorInicial = valorInicial;
    }

    public BigInteger getValorFinal() {
        return valorFinal;
    }

    public void setValorFinal(BigInteger valorFinal) {
        this.valorFinal = valorFinal;
    }

    public String getEstadoRango() {
        return estadoRango;
    }

    public void setEstadoRango(String estadoRango) {
        this.estadoRango = estadoRango;
    }

    public BigInteger getUltimoSerialUtilizado() {
        return ultimoSerialUtilizado;
    }

    public void setUltimoSerialUtilizado(BigInteger ultimoSerialUtilizado) {
        this.ultimoSerialUtilizado = ultimoSerialUtilizado;
    }

    public String getNumDocAdjudicacion() {
        return numDocAdjudicacion;
    }

    public void setNumDocAdjudicacion(String numDocAdjudicacion) {
        this.numDocAdjudicacion = numDocAdjudicacion;
    }

    public Date getFechaDocAdjudicacion() {
        return fechaDocAdjudicacion;
    }

    public void setFechaDocAdjudicacion(Date fechaDocAdjudicacion) {
        this.fechaDocAdjudicacion = fechaDocAdjudicacion;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Date getFechaHoraGrabacion() {
        return fechaHoraGrabacion;
    }

    public void setFechaHoraGrabacion(Date fechaHoraGrabacion) {
        this.fechaHoraGrabacion = fechaHoraGrabacion;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public Integer getPeriodo() {
        return periodo;
    }

    public void setPeriodo(Integer periodo) {
        this.periodo = periodo;
    }

    public Integer getNumLibro() {
        return numLibro;
    }

    public void setNumLibro(Integer consecutivo) {
        this.numLibro = consecutivo;
    }
}
