/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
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
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "oficinaCertificacion")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "OficinaCertificacion.findAll", query = "SELECT o FROM OficinaCertificacion o"),
    @NamedQuery(name = "OficinaCertificacion.findById", query = "SELECT o FROM OficinaCertificacion o WHERE o.id = :id"),
    @NamedQuery(name = "OficinaCertificacion.findByLogin", query = "SELECT o FROM OficinaCertificacion o WHERE o.login = :login"),
    @NamedQuery(name = "OficinaCertificacion.findByUsuarioGrabacion", query = "SELECT o FROM OficinaCertificacion o WHERE o.usuarioGrabacion = :usuarioGrabacion"),
    @NamedQuery(name = "OficinaCertificacion.findByFechaYHoraGrabacion", query = "SELECT o FROM OficinaCertificacion o WHERE o.fechaYHoraGrabacion = :fechaYHoraGrabacion"),
    @NamedQuery(name = "OficinaCertificacion.deleteByLogin", query = "DELETE FROM OficinaCertificacion o WHERE o.login = :login")
})
public class OficinaCertificacion implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Column(name = "login")
    private String login;
    
    @Column(name = "usuarioGrabacion")
    private String usuarioGrabacion;
    
    @Column(name = "fechaYHoraGrabacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaYHoraGrabacion;
    
    @JoinColumn(name = "codOficina", referencedColumnName = "codOficina")
    @ManyToOne(fetch = FetchType.LAZY)
    private Oficina codOficina;
    
    public OficinaCertificacion() {
    }

    public OficinaCertificacion(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getUsuarioGrabacion() {
        return usuarioGrabacion;
    }

    public void setUsuarioGrabacion(String usuarioGrabacion) {
        this.usuarioGrabacion = usuarioGrabacion;
    }

    public Date getFechaYHoraGrabacion() {
        return fechaYHoraGrabacion;
    }

    public void setFechaYHoraGrabacion(Date fechaYHoraGrabacion) {
        this.fechaYHoraGrabacion = fechaYHoraGrabacion;
    }

    public Oficina getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(Oficina codOficina) {
        this.codOficina = codOficina;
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
        if (!(object instanceof OficinaCertificacion)) {
            return false;
        }
        OficinaCertificacion other = (OficinaCertificacion) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.OficinaCertificacion[ id=" + id + " ]";
    }
    
}
