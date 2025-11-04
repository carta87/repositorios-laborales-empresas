/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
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
 * @author ljreyes
 */
@Entity
@Table(name = "OFICINA_MOVIL_RCX")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "OficinaMovilRcx.findAll", query = "SELECT o FROM OficinaMovilRcx o")
    , @NamedQuery(name = "OficinaMovilRcx.findById", query = "SELECT o FROM OficinaMovilRcx o WHERE o.id = :id")
    , @NamedQuery(name = "OficinaMovilRcx.findByFechaCreacion", query = "SELECT o FROM OficinaMovilRcx o WHERE o.fechaCreacion = :fechaCreacion")
    , @NamedQuery(name = "OficinaMovilRcx.findByCodOficinaMovil", query = "SELECT o FROM OficinaMovilRcx o WHERE o.codOficinaMovil = :codOficinaMovil")
    , @NamedQuery(name = "OficinaMovilRcx.findByCodOficinaFinal", query = "SELECT o FROM OficinaMovilRcx o WHERE o.codOficinaFinal = :codOficinaFinal")
    , @NamedQuery(name = "OficinaMovilRcx.findByOficinaRCX", query = "SELECT o FROM OficinaMovilRcx o WHERE o.codOficinaMovil = :codOficinaMovil AND o.tipoRCX = :tipoRCX AND o.idRegistroCivil = :idRegistroCivil")
    , @NamedQuery(name = "OficinaMovilRcx.findByRCX", query = "SELECT o FROM OficinaMovilRcx o WHERE o.tipoRCX = :tipoRCX AND o.idRegistroCivil = :idRegistroCivil")
    , @NamedQuery(name = "OficinaMovilRcx.findByUsuarioCreacion", query = "SELECT o FROM OficinaMovilRcx o WHERE o.usuarioCreacion = :usuarioCreacion")
})
public class OficinaMovilRcx implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Id")
    private Long id;
    @Basic(optional = false)
    @Column(name = "fechaCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCreacion;
    @Basic(optional = false)
    @Column(name = "codOficinaMovil")
    private String codOficinaMovil;
    @Basic(optional = false)
    @Column(name = "codOficinaFinal")
    private String codOficinaFinal;
    @Basic(optional = false)
    @Column(name = "tipoRCX")
    private String tipoRCX;
    @Basic(optional = false)
    @Column(name = "idRegistroCivil")
    private long idRegistroCivil;
    @Basic(optional = false)
    @Column(name = "usuarioCreacion")
    private String usuarioCreacion;

    public OficinaMovilRcx() {
    }

    public OficinaMovilRcx(Long id) {
        this.id = id;
    }

    public OficinaMovilRcx(Long id, Date fechaCreacion, String codOficinaMovil, String codOficinaFinal, String tipoRCX, long idRegistroCivil, String usuarioCreacion) {
        this.id = id;
        this.fechaCreacion = fechaCreacion;
        this.codOficinaMovil = codOficinaMovil;
        this.codOficinaFinal = codOficinaFinal;
        this.tipoRCX = tipoRCX;
        this.idRegistroCivil = idRegistroCivil;
        this.usuarioCreacion = usuarioCreacion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getCodOficinaMovil() {
        return codOficinaMovil;
    }

    public void setCodOficinaMovil(String codOficinaMovil) {
        this.codOficinaMovil = codOficinaMovil;
    }

    public String getCodOficinaFinal() {
        return codOficinaFinal;
    }

    public void setCodOficinaFinal(String codOficinaFinal) {
        this.codOficinaFinal = codOficinaFinal;
    }

    public String getTipoRCX() {
        return tipoRCX;
    }

    public void setTipoRCX(String tipoRCX) {
        this.tipoRCX = tipoRCX;
    }

    public long getIdRegistroCivil() {
        return idRegistroCivil;
    }

    public void setIdRegistroCivil(long idRegistroCivil) {
        this.idRegistroCivil = idRegistroCivil;
    }

    public String getUsuarioCreacion() {
        return usuarioCreacion;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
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
        if (!(object instanceof OficinaMovilRcx)) {
            return false;
        }
        OficinaMovilRcx other = (OficinaMovilRcx) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.OficinaMovilRcx[ id=" + id + " ]";
    }
    
}
