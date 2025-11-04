/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 *
 * @author Desarrollo
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "observaciones")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Observaciones.findAll", query = "SELECT o FROM Observaciones o"),
    @NamedQuery(name = "Observaciones.findByCodObservacion", query = "SELECT o FROM Observaciones o WHERE o.codObservacion = :codObservacion"),
    @NamedQuery(name = "Observaciones.findByInCodObservacion", query = "SELECT o FROM Observaciones o WHERE o.codObservacion IN(:codObservacion)"),
    @NamedQuery(name = "Observaciones.findByObservacionesCodigoIn", query = "SELECT o FROM Observaciones o WHERE o.codObservacion IN (:observacionesCod)"),
    @NamedQuery(name = "Observaciones.findByDescrObservacion", query = "SELECT o FROM Observaciones o WHERE o.descrObservacion = :descrObservacion")})
public class Observaciones implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "codObservacion")
    private Integer codObservacion;
    @Column(name = "descrObservacion")
    private String descrObservacion;
    @OneToMany(mappedBy = "codObservacion")
    private Collection<ObservacionesRCD> observacionesRCDCollection;
    @OneToMany(mappedBy = "codObservacion")
    private Collection<ObservacionesRCN> observacionesRCNCollection;
    @OneToMany(mappedBy = "codObservacion")
    private Collection<ObservacionesRCM> observacionesRCMCollection;

    public Observaciones() {
    }

    public Observaciones(Integer codObservacion) {
        this.codObservacion = codObservacion;
    }

    public Integer getCodObservacion() {
        return codObservacion;
    }

    public void setCodObservacion(Integer codObservacion) {
        this.codObservacion = codObservacion;
    }

    public String getDescrObservacion() {
        return descrObservacion;
    }

    public void setDescrObservacion(String descrObservacion) {
        this.descrObservacion = descrObservacion;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codObservacion != null ? codObservacion.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Observaciones)) {
            return false;
        }
        Observaciones other = (Observaciones) object;
        if ((this.codObservacion == null && other.codObservacion != null) || (this.codObservacion != null && !this.codObservacion.equals(other.codObservacion))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Observaciones[ codObservacion=" + codObservacion + " ]";
    }

    @XmlTransient
    public Collection<ObservacionesRCD> getObservacionesRCDCollection() {
        return observacionesRCDCollection;
    }

    public void setObservacionesRCDCollection(Collection<ObservacionesRCD> observacionesRCDCollection) {
        this.observacionesRCDCollection = observacionesRCDCollection;
    }

    @XmlTransient
    public Collection<ObservacionesRCN> getObservacionesRCNCollection() {
        return observacionesRCNCollection;
    }

    public void setObservacionesRCNCollection(Collection<ObservacionesRCN> observacionesRCNCollection) {
        this.observacionesRCNCollection = observacionesRCNCollection;
    }

    @XmlTransient
    public Collection<ObservacionesRCM> getObservacionesRCMCollection() {
        return observacionesRCMCollection;
    }

    public void setObservacionesRCMCollection(Collection<ObservacionesRCM> observacionesRCMCollection) {
        this.observacionesRCMCollection = observacionesRCMCollection;
    }

}
