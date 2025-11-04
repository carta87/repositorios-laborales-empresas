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
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
//import javax.validation.constraints.NotNull;
//import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author ljreyes
 */
@Entity
@Table(name = "SGR_USUARIO_SESION")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SgrUsuarioSesion.findAll", query = "SELECT s FROM SgrUsuarioSesion s")
    , @NamedQuery(name = "SgrUsuarioSesion.findByIdUsuario", query = "SELECT s FROM SgrUsuarioSesion s WHERE s.idUsuario = :idUsuario")
    , @NamedQuery(name = "SgrUsuarioSesion.findByIdSesion", query = "SELECT s FROM SgrUsuarioSesion s WHERE s.idSesion = :idSesion")
    , @NamedQuery(name = "SgrUsuarioSesion.findByFechaRegistro", query = "SELECT s FROM SgrUsuarioSesion s WHERE s.fechaRegistro = :fechaRegistro")
})
public class SgrUsuarioSesion implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    //@NotNull
    @Column(name = "IdUsuario")
    private Long idUsuario;
    @Basic(optional = false)
    //@NotNull
    //@Size(min = 1, max = 100)
    @Column(name = "IdSesion")
    private String idSesion;
    @Basic(optional = false)
    //@NotNull
    @Column(name = "fechaRegistro")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaRegistro;

    public SgrUsuarioSesion() {
    }

    public SgrUsuarioSesion(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public SgrUsuarioSesion(Long idUsuario, String idSesion, Date fechaRegistro) {
        this.idUsuario = idUsuario;
        this.idSesion = idSesion;
        this.fechaRegistro = fechaRegistro;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getIdSesion() {
        return idSesion;
    }

    public void setIdSesion(String idSesion) {
        this.idSesion = idSesion;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idUsuario != null ? idUsuario.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SgrUsuarioSesion)) {
            return false;
        }
        SgrUsuarioSesion other = (SgrUsuarioSesion) object;
        if ((this.idUsuario == null && other.idUsuario != null) || (this.idUsuario != null && !this.idUsuario.equals(other.idUsuario))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.SgrUsuarioSesion[ idUsuario=" + idUsuario + " ]";
    }
    
}
