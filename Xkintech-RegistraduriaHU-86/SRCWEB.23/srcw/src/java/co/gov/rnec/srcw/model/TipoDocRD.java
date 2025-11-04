/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Collection;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * <p>
 * 
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "tipoDocRD")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TipoDocRD.findAll", query = "SELECT t FROM TipoDocRD t"),
    @NamedQuery(name = "TipoDocRD.findByAplica", query = "SELECT t FROM TipoDocRD t WHERE t.aplica = :aplica order by t.tipoDoc"),
    @NamedQuery(name = "TipoDocRD.findByTipoDoc", query = "SELECT t FROM TipoDocRD t WHERE t.tipoDoc = :tipoDoc")})
public class TipoDocRD implements Serializable {
    private static final long serialVersionUID = 1L;
    @Column(name = "aplica")
    private Boolean aplica;
    
    @Id
    @Basic(optional = false)
    @Column(name = "TipoDoc")
    private String tipoDoc;
    
    @JoinColumn(name = "TipoDoc", referencedColumnName = "claseDoc", insertable = false, updatable = false)
    @OneToOne(optional = false, fetch = FetchType.EAGER)
    private ClaseDoc claseDoc;
    
    @OneToMany(mappedBy = "claseDocIdentidadFallecido")
    private Collection<EstadisticoRD> estadisticoRDCollection;
    
    public TipoDocRD() {
    }

    public TipoDocRD(String tipoDoc) {
        this.tipoDoc = tipoDoc;
    }

    public Boolean getAplica() {
        return aplica;
    }

    public void setAplica(Boolean aplica) {
        this.aplica = aplica;
    }

    public String getTipoDoc() {
        return tipoDoc;
    }

    public void setTipoDoc(String tipoDoc) {
        this.tipoDoc = tipoDoc;
    }

    public ClaseDoc getClaseDoc() {
        return claseDoc;
    }

    public void setClaseDoc(ClaseDoc claseDoc) {
        this.claseDoc = claseDoc;
    }

    @XmlTransient
    public Collection<EstadisticoRD> getEstadisticoRDCollection() {
        return estadisticoRDCollection;
    }

    public void setEstadisticoRDCollection(Collection<EstadisticoRD> estadisticoRDCollection) {
        this.estadisticoRDCollection = estadisticoRDCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (tipoDoc != null ? tipoDoc.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TipoDocRD)) {
            return false;
        }
        TipoDocRD other = (TipoDocRD) object;
        if ((this.tipoDoc == null && other.tipoDoc != null) || (this.tipoDoc != null && !this.tipoDoc.equals(other.tipoDoc))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.TipoDocRD[ tipoDoc=" + tipoDoc + " ]";
    }
}
