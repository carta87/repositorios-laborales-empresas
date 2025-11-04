/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.dto;

import java.math.BigInteger;
import java.util.Date;

/**
 * Estructura de una anomalia reportada desde el webservice de consulta de estado.
 * @author ljreyes
 */
public class AnomaliasSircDTO {
    private BigInteger codigo;
    private String descripcion;
    private String codigoOficina;
    private Date fechaHora;

    public AnomaliasSircDTO() {
    }

    public AnomaliasSircDTO(BigInteger codigo, String descripcion, String codigoOficina, Date fechaHora) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.codigoOficina = codigoOficina;
        this.fechaHora = fechaHora;
    }
    
    public BigInteger getCodigo() {
        return codigo;
    }

    public void setCodigo(BigInteger codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCodigoOficina() {
        return codigoOficina;
    }

    public void setCodigoOficina(String codigoOficina) {
        this.codigoOficina = codigoOficina;
    }

    public Date getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Date fechaHora) {
        this.fechaHora = fechaHora;
    }
}
