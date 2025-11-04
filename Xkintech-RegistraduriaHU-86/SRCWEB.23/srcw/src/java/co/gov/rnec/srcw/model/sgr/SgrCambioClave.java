/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.sgr;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * Clase modelo de la tabla SGR_CAMBIO_CLAVE.
 * 
 * <p>Fecha de creación: 2018-09-19.</p>
 * 
 * @author Leonardo Reyes.
 */
@Entity
@Table(name = "SGR_CAMBIO_CLAVE")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SgrCambioClave.findAll", query = "SELECT s FROM SgrCambioClave s")
    , @NamedQuery(name = "SgrCambioClave.findById", query = "SELECT s FROM SgrCambioClave s WHERE s.id = :id")
    , @NamedQuery(name = "SgrCambioClave.findByFechaCambioClave", query = "SELECT s FROM SgrCambioClave s WHERE s.fechaCambioClave = :fechaCambioClave")})
public class SgrCambioClave implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** Identificador de registro de Cambio de Clave. */
    @Id
    @Basic(optional = false)
    @Column(name = "Id")
    private Long id;
    
    /** Fecha en que se cambia la clave. */
    @Basic(optional = false)
    @Column(name = "FechaCambioClave")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCambioClave;
    
    /** Identificador del tipo de cambio realizado al registro. */
    @JoinColumn(name = "IdTipoCambio", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrCatalogo idTipoCambio;
    
    /** Identificador de usuario que presentó cambio de clave. */
    @JoinColumn(name = "IdUsuario", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuario;
    
    /** Identificador de usuario que cambia la clave. */
    @JoinColumn(name = "IdUsuarioCambioClave", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuarioCambioClave;

    public SgrCambioClave() {
    }

    public SgrCambioClave(Long id) {
        this.id = id;
    }

    public SgrCambioClave(Long id, Date fechaCambioClave) {
        this.id = id;
        this.fechaCambioClave = fechaCambioClave;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getFechaCambioClave() {
        return fechaCambioClave;
    }

    public void setFechaCambioClave(Date fechaCambioClave) {
        this.fechaCambioClave = fechaCambioClave;
    }

    public SgrCatalogo getIdTipoCambio() {
        return idTipoCambio;
    }

    public void setIdTipoCambio(SgrCatalogo idTipoCambio) {
        this.idTipoCambio = idTipoCambio;
    }

    public SgrUsuario getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(SgrUsuario idUsuario) {
        this.idUsuario = idUsuario;
    }

    public SgrUsuario getIdUsuarioCambioClave() {
        return idUsuarioCambioClave;
    }

    public void setIdUsuarioCambioClave(SgrUsuario idUsuarioCambioClave) {
        this.idUsuarioCambioClave = idUsuarioCambioClave;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SgrCambioClave)) {
            return false;
        }
        SgrCambioClave other = (SgrCambioClave) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.SgrCambioClave[ id=" + id + " ]";
    }
    
}
