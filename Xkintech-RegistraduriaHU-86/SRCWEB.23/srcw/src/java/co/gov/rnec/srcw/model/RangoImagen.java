/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author LEONARDO HERRERA
 */
@Entity
@Table(name = "rangoImagen")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "RangoImagen.findAll", query = "SELECT r FROM RangoImagen r"),
    @NamedQuery(name = "RangoImagen.findByIdRangoImagen", query = "SELECT r FROM RangoImagen r WHERE r.idRangoImagen = :idRangoImagen"),
    @NamedQuery(name = "RangoImagen.findByValorInicial", query = "SELECT r FROM RangoImagen r WHERE r.valorInicial = :valorInicial"),
    @NamedQuery(name = "RangoImagen.findByValorFinal", query = "SELECT r FROM RangoImagen r WHERE r.valorFinal = :valorFinal"),
    @NamedQuery(name = "RangoImagen.findByConsecutivo", query = "SELECT r FROM RangoImagen r WHERE r.consecutivo = :consecutivo"),
    @NamedQuery(name = "RangoImagen.findByEstadoRango", query = "SELECT r FROM RangoImagen r WHERE r.estadoRango = :estadoRango"),
    @NamedQuery(name = "RangoImagen.findByInEstadoRango", query = "SELECT r FROM RangoImagen r WHERE r.estadoRango IN (:estadoRango)"),
    @NamedQuery(name = "RangoImagen.findByFechaHoraGrabacion", query = "SELECT r FROM RangoImagen r WHERE r.fechaHoraGrabacion = :fechaHoraGrabacion"),
    @NamedQuery(name = "RangoImagen.findByUsuario", query = "SELECT r FROM RangoImagen r WHERE r.usuario = :usuario")})
public class RangoImagen implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "idRangoImagen")
    private Integer idRangoImagen;
    @Column(name = "valorInicial")
    private BigInteger valorInicial;
    @Column(name = "valorFinal")
    private BigInteger valorFinal;
    @Column(name = "consecutivo")
    private BigInteger consecutivo;
    @Column(name = "estadoRango")
    private String estadoRango;
    @Column(name = "fechaHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraGrabacion;
    @Column(name = "usuario")
    private String usuario;

    public RangoImagen() {
    }

    public RangoImagen(Integer idRangoImagen) {
        this.idRangoImagen = idRangoImagen;
    }

    public Integer getIdRangoImagen() {
        return idRangoImagen;
    }

    public void setIdRangoImagen(Integer idRangoImagen) {
        this.idRangoImagen = idRangoImagen;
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

    public BigInteger getConsecutivo() {
        return consecutivo;
    }

    public void setConsecutivo(BigInteger consecutivo) {
        this.consecutivo = consecutivo;
    }

    public String getEstadoRango() {
        return estadoRango;
    }

    public void setEstadoRango(String estadoRango) {
        this.estadoRango = estadoRango;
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

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idRangoImagen != null ? idRangoImagen.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof RangoImagen)) {
            return false;
        }
        RangoImagen other = (RangoImagen) object;
        if ((this.idRangoImagen == null && other.idRangoImagen != null) || (this.idRangoImagen != null && !this.idRangoImagen.equals(other.idRangoImagen))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.RangoImagen[ idRangoImagen=" + idRangoImagen + " ]";
    }
    
}
