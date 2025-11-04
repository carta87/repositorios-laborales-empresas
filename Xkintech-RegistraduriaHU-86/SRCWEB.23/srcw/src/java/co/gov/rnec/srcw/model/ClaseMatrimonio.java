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
@Table(name = "claseMatrimonio")
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ClaseMatrimonio.findAll", query = "SELECT c FROM ClaseMatrimonio c"),
    @NamedQuery(name = "ClaseMatrimonio.findByCodClaseMatrimonio", query = "SELECT c FROM ClaseMatrimonio c WHERE c.codClaseMatrimonio = :codClaseMatrimonio"),
    @NamedQuery(name = "ClaseMatrimonio.findByDescripcion", query = "SELECT c FROM ClaseMatrimonio c WHERE c.descripcion = :descripcion")
})
public class ClaseMatrimonio implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "codClaseMatrimonio")
    private String codClaseMatrimonio;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "claseMatrimonio", fetch = FetchType.LAZY)
    private List<Rcm> rcmList;
    
    @OneToMany(mappedBy = "claseMatrimonio")
    private List<EstadisticoReportesRCM> estadisticoReportesRCMList;
    
    public ClaseMatrimonio() {
    }

    public ClaseMatrimonio(String codClaseMatrimonio) {
        this.codClaseMatrimonio = codClaseMatrimonio;
    }

    public String getCodClaseMatrimonio() {
        return codClaseMatrimonio;
    }

    public void setCodClaseMatrimonio(String codClaseMatrimonio) {
        this.codClaseMatrimonio = codClaseMatrimonio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @XmlTransient
    public List<Rcm> getRcmList() {
        return rcmList;
    }

    public void setRcmList(List<Rcm> rcmList) {
        this.rcmList = rcmList;
    }

    @XmlTransient
    public List<EstadisticoReportesRCM> getEstadisticoReportesRCMList() {
        return estadisticoReportesRCMList;
    }

    public void setEstadisticoReportesRCMList(List<EstadisticoReportesRCM> estadisticoReportesRCMList) {
        this.estadisticoReportesRCMList = estadisticoReportesRCMList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codClaseMatrimonio != null ? codClaseMatrimonio.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ClaseMatrimonio)) {
            return false;
        }
        ClaseMatrimonio other = (ClaseMatrimonio) object;
        if ((this.codClaseMatrimonio == null && other.codClaseMatrimonio != null) || (this.codClaseMatrimonio != null && !this.codClaseMatrimonio.equals(other.codClaseMatrimonio))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.ClaseMatrimonio[ codClaseMatrimonio=" + codClaseMatrimonio + " ]";
    }
}
