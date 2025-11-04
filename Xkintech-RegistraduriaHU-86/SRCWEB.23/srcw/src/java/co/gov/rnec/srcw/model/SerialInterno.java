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
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author SIE-DEV
 */
@Entity
@Table(name = "serialInterno")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SerialInterno.findAll", query = "SELECT s FROM SerialInterno s"),
    @NamedQuery(name = "SerialInterno.findByIdSerialInterno", query = "SELECT s FROM SerialInterno s WHERE s.idSerialInterno = :idSerialInterno"),
    @NamedQuery(name = "SerialInterno.findByTipoRegistro", query = "SELECT s FROM SerialInterno s WHERE s.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "SerialInterno.findByValorInicial", query = "SELECT s FROM SerialInterno s WHERE s.valorInicial = :valorInicial"),
    @NamedQuery(name = "SerialInterno.findByValorFinal", query = "SELECT s FROM SerialInterno s WHERE s.valorFinal = :valorFinal"),
    @NamedQuery(name = "SerialInterno.findByEstadoRango", query = "SELECT s FROM SerialInterno s WHERE s.estadoRango = :estadoRango"),
    @NamedQuery(name = "SerialInterno.findByEstadoRangoYTipoRegistro", query = "SELECT s FROM SerialInterno s WHERE s.estadoRango = :estadoRango AND s.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "SerialInterno.findByUltimoSerialUtilizado", query = "SELECT s FROM SerialInterno s WHERE s.ultimoSerialUtilizado = :ultimoSerialUtilizado"),
    @NamedQuery(name = "SerialInterno.findByNumDocAdjudicacion", query = "SELECT s FROM SerialInterno s WHERE s.numDocAdjudicacion = :numDocAdjudicacion"),
    @NamedQuery(name = "SerialInterno.findByFechaDocAdjudicacion", query = "SELECT s FROM SerialInterno s WHERE s.fechaDocAdjudicacion = :fechaDocAdjudicacion"),
    @NamedQuery(name = "SerialInterno.findByComentario", query = "SELECT s FROM SerialInterno s WHERE s.comentario = :comentario"),
    @NamedQuery(name = "SerialInterno.findByFechaYHoraGrabacion", query = "SELECT s FROM SerialInterno s WHERE s.fechaYHoraGrabacion = :fechaYHoraGrabacion"),    
    @NamedQuery(name = "SerialInterno.findByUsuario", query = "SELECT s FROM SerialInterno s WHERE s.usuario = :usuario")})
public class SerialInterno implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idSerialInterno")
    private Long idSerialInterno;
    @Column(name = "tipoRegistro")
    private String tipoRegistro;
    @Column(name = "valorInicial")
    private BigInteger valorInicial;
    @Column(name = "valorFinal")
    private BigInteger valorFinal;
    @Column(name = "estadoRango")
    private String estadoRango;
    @Column(name = "ultimoSerialUtilizado")
    private BigInteger ultimoSerialUtilizado;
    @Column(name = "numDocAdjudicacion")
    private String numDocAdjudicacion;
    @Column(name = "fechaDocAdjudicacion")
    @Temporal(TemporalType.DATE)
    private Date fechaDocAdjudicacion;
    @Column(name = "comentario")
    private String comentario;
    @Column(name = "fechaYHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraGrabacion;
    @Column(name = "usuario")
    private String usuario;

    public SerialInterno() {
    }

    public SerialInterno(Long idSerialInterno) {
        this.idSerialInterno = idSerialInterno;
    }

    public Long getIdSerialInterno() {
        return idSerialInterno;
    }

    public void setIdSerialInterno(Long idSerialInterno) {
        this.idSerialInterno = idSerialInterno;
    }

    public String getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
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

    public Date getFechaYHoraGrabacion() {
        return fechaYHoraGrabacion;
    }

    public void setFechaYHoraGrabacion(Date fechaYHoraGrabacion) {
        this.fechaYHoraGrabacion = fechaYHoraGrabacion;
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
        hash += (idSerialInterno != null ? idSerialInterno.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SerialInterno)) {
            return false;
        }
        SerialInterno other = (SerialInterno) object;
        if ((this.idSerialInterno == null && other.idSerialInterno != null) || (this.idSerialInterno != null && !this.idSerialInterno.equals(other.idSerialInterno))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.SerialInterno[ idSerialInterno=" + idSerialInterno + " ]";
    }

}
