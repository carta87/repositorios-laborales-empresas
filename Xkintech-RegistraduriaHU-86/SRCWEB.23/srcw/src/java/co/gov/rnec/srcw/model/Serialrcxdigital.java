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
 * <p>Modificado
 * <br>MANUEL FERNANDO SOTO REY 29-08-2017 
 * <br>Se Modifican consultas findByRangoNuevo, findByRangoNuevoCont, 
 * findByRangoEditar, findByRangoEditarCont, findByOficinaRegistroEstado.
 * <br>Se crean consultas findByEstadoEditar y findByRangoValorInTipoRegistro
 * <br>Se crea variable comentario con el respectivo GET y SET.</p>
 *
 * @author Camilo
 */
@Entity
@Table(name = "serialRcxDigital")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Serialrcxdigital.findAll", query = "SELECT s FROM Serialrcxdigital s"),
    @NamedQuery(name = "Serialrcxdigital.findByIdSerialRcxDigital", query = "SELECT s FROM Serialrcxdigital s WHERE s.idSerialRcxDigital = :idSerialRcxDigital"),
    @NamedQuery(name = "Serialrcxdigital.findByCodOficina", query = "SELECT s FROM Serialrcxdigital s WHERE s.codOficina = :codOficina"),
    @NamedQuery(name = "Serialrcxdigital.findByTipoRegistro", query = "SELECT s FROM Serialrcxdigital s WHERE s.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "Serialrcxdigital.findByValorInicial", query = "SELECT s FROM Serialrcxdigital s WHERE s.valorInicial = :valorInicial"),
    @NamedQuery(name = "Serialrcxdigital.findByValorFinal", query = "SELECT s FROM Serialrcxdigital s WHERE s.valorFinal = :valorFinal"),
    @NamedQuery(name = "Serialrcxdigital.findByEstadoRango", query = "SELECT s FROM Serialrcxdigital s WHERE s.estadoRango = :estadoRango"),
    @NamedQuery(name = "Serialrcxdigital.findByEstadoRangoYTipoRegistro", query = "SELECT s FROM Serialrcxdigital s WHERE s.estadoRango = :estadoRango AND s.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "Serialrcxdigital.findByEstadoRangoYTipoRegistroOficina", query = "SELECT s FROM Serialrcxdigital s WHERE s.estadoRango = :estadoRango AND s.tipoRegistro = :tipoRegistro and s.codOficina = :codOficina"),
    @NamedQuery(name = "Serialrcxdigital.findByInEstadoRangoTipoRegistroOficina", query = "SELECT s FROM Serialrcxdigital s WHERE s.estadoRango IN (:estadoRango) AND s.tipoRegistro = :tipoRegistro and s.codOficina = :codOficina"),
    @NamedQuery(name = "Serialrcxdigital.findByUltimoSerialUtilizado", query = "SELECT s FROM Serialrcxdigital s WHERE s.ultimoSerialUtilizado = :ultimoSerialUtilizado"),
    @NamedQuery(name = "Serialrcxdigital.findByNumDocAdjudicacion", query = "SELECT s FROM Serialrcxdigital s WHERE s.numDocAdjudicacion = :numDocAdjudicacion"),
    @NamedQuery(name = "Serialrcxdigital.findByFechaDocAdjudicacion", query = "SELECT s FROM Serialrcxdigital s WHERE s.fechaDocAdjudicacion = :fechaDocAdjudicacion"),
    @NamedQuery(name = "Serialrcxdigital.findByFechaHoraGrabacion", query = "SELECT s FROM Serialrcxdigital s WHERE s.fechaHoraGrabacion = :fechaHoraGrabacion"),
    @NamedQuery(name = "Serialrcxdigital.findByRangoNuevo", query = "SELECT s FROM Serialrcxdigital s WHERE s.valorInicial <= :valor AND s.valorFinal >= :valor AND s.tipoRegistro = :tipoRegistro "),
    @NamedQuery(name = "Serialrcxdigital.findByRangoNuevoCont", query = "SELECT s FROM Serialrcxdigital s WHERE s.valorInicial >= :valor1 AND s.valorFinal <= :valor2 AND s.tipoRegistro = :tipoRegistro "),
    @NamedQuery(name = "Serialrcxdigital.findByRangoEditar", query = "SELECT s FROM Serialrcxdigital s WHERE s.valorInicial <= :valor AND s.valorFinal >= :valor AND s.idSerialRcxDigital <> :id AND s.tipoRegistro = :tipoRegistro "),
    @NamedQuery(name = "Serialrcxdigital.findByRangoEditarCont", query = "SELECT s FROM Serialrcxdigital s WHERE s.valorInicial >= :valor1 AND s.valorFinal <= :valor2 AND s.idSerialRcxDigital <> :id AND s.tipoRegistro = :tipoRegistro "),
    @NamedQuery(name = "Serialrcxdigital.findByUsuario", query = "SELECT s FROM Serialrcxdigital s WHERE s.usuario = :usuario"),
    @NamedQuery(name = "Serialrcxdigital.findByComentario", query = "SELECT s FROM Serialrcxdigital s WHERE s.comentario = :comentario "),
    @NamedQuery(name = "Serialrcxdigital.findByEstadoEditar", query = "SELECT s FROM Serialrcxdigital s WHERE s.estadoRango = :estadoRango AND s.codOficina = :codOficina AND s.tipoRegistro = :tipoRegistro AND s.idSerialRcxDigital <> :id "),
    @NamedQuery(name = "Serialrcxdigital.findByRangoValorInTipoRegistro", query = "SELECT s FROM Serialrcxdigital s WHERE s.valorInicial <= :valor AND s.valorFinal >= :valor AND s.tipoRegistro IN ('RCN','RCM','RCD')")
})
public class Serialrcxdigital implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idSerialRcxDigital")
    private Long idSerialRcxDigital;
    
    @Column(name = "codOficina")
    private String codOficina;
    
    @Basic(optional = false)
    @Column(name = "tipoRegistro")
    private String tipoRegistro;
    
    @Basic(optional = false)
    @Column(name = "valorInicial")
    private BigInteger valorInicial;
    
    @Basic(optional = false)
    @Column(name = "valorFinal")
    private BigInteger valorFinal;
    
    @Column(name = "estadoRango")
    private String estadoRango;
    
    @Column(name = "ultimoSerialUtilizado")  
    private BigInteger ultimoSerialUtilizado;
    
    @Column(name = "numDocAdjudicacion")
    private String numDocAdjudicacion;
    
    @Column(name = "fechaDocAdjudicacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaDocAdjudicacion;
    
    @Column(name = "comentario")
    private String comentario;
    
    @Column(name = "fechaHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHoraGrabacion;
    
    @Column(name = "usuario")
    private String usuario;

    public Serialrcxdigital() {
    }

    public Serialrcxdigital(Long idSerialRcxDigital) {
        this.idSerialRcxDigital = idSerialRcxDigital;
    }

    public Serialrcxdigital(Long idSerialRcxDigital, String tipoRegistro, BigInteger valorInicial, BigInteger valorFinal) {
        this.idSerialRcxDigital = idSerialRcxDigital;
        this.tipoRegistro = tipoRegistro;
        this.valorInicial = valorInicial;
        this.valorFinal = valorFinal;
    }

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
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idSerialRcxDigital != null ? idSerialRcxDigital.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Serialrcxdigital)) {
            return false;
        }
        Serialrcxdigital other = (Serialrcxdigital) object;
        if ((this.idSerialRcxDigital == null && other.idSerialRcxDigital != null) || (this.idSerialRcxDigital != null && !this.idSerialRcxDigital.equals(other.idSerialRcxDigital))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Serialrcxdigital[ idSerialRcxDigital=" + idSerialRcxDigital + " ]";
    }

}
