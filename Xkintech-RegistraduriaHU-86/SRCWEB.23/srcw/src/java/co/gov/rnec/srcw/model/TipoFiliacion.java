/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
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
 * <p>
 * 
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "tipoFiliacion")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TipoFiliacion.findAll", query = "SELECT t FROM TipoFiliacion t ORDER BY t.descripcion ASC"),
    @NamedQuery(name = "TipoFiliacion.findByCodTipoFiliacion", query = "SELECT t FROM TipoFiliacion t WHERE t.codTipoFiliacion = :codTipoFiliacion"),
    @NamedQuery(name = "TipoFiliacion.findByDescripcion", query = "SELECT t FROM TipoFiliacion t WHERE t.descripcion = :descripcion")})
public class TipoFiliacion implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "codTipoFiliacion")
    private Character codTipoFiliacion;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "tipoFiliacion", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;

    public TipoFiliacion() {
    }

    public TipoFiliacion(Character codTipoFiliacion) {
        this.codTipoFiliacion = codTipoFiliacion;
    }

    public Character getCodTipoFiliacion() {
        return codTipoFiliacion;
    }

    public void setCodTipoFiliacion(Character codTipoFiliacion) {
        this.codTipoFiliacion = codTipoFiliacion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @XmlTransient
    public List<Rcn> getRcnList() {
        return rcnList;
    }

    public void setRcnList(List<Rcn> rcnList) {
        this.rcnList = rcnList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codTipoFiliacion != null ? codTipoFiliacion.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TipoFiliacion)) {
            return false;
        }
        TipoFiliacion other = (TipoFiliacion) object;
        if ((this.codTipoFiliacion == null && other.codTipoFiliacion != null) || (this.codTipoFiliacion != null && !this.codTipoFiliacion.equals(other.codTipoFiliacion))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.TipoFiliacion[ codTipoFiliacion=" + codTipoFiliacion + " ]";
    }
}
