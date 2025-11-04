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
@Table(name = "sexo")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Sexo.findAll", query = "SELECT s FROM Sexo s WHERE s.estado IS TRUE ORDER BY s.descripcion"),
    @NamedQuery(name = "Sexo.findByCodSexo", query = "SELECT s FROM Sexo s WHERE s.codSexo = :codSexo"),
    @NamedQuery(name = "Sexo.findByDescripcion", query = "SELECT s FROM Sexo s WHERE s.descripcion = :descripcion")
})
public class Sexo implements Serializable {
    private static final long serialVersionUID = 11000007L;

    @Id
    @Basic(optional = false)
    @Column(name = "codSexo")
    private String codSexo;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @Column(name = "estado")
    private Boolean estado;
    
    @OneToMany(mappedBy = "sexo", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    @OneToMany(mappedBy = "sexo", fetch = FetchType.LAZY)
    private List<Rcd> rcdList;
    
    @OneToMany(mappedBy = "sexo")
    private List<EstadisticoReportesRCN> estadisticoReportesRCNList;
    
    @OneToMany(mappedBy = "sexo")
    private List<EstadisticoReportesRCD> estadisticoReportesRCDList;
    
    public Sexo() {
    }

    public Sexo(String codSexo) {
        this.codSexo = codSexo;
    }

    public String getCodSexo() {
        return codSexo;
    }

    public void setCodSexo(String codSexo) {
        this.codSexo = codSexo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    @XmlTransient
    public List<Rcn> getRcnList() {
        return rcnList;
    }

    public void setRcnList(List<Rcn> rcnList) {
        this.rcnList = rcnList;
    }
    
    @XmlTransient
    public List<Rcd> getRcdList() {
        return rcdList;
    }

    public void setRcdList(List<Rcd> rcdList) {
        this.rcdList = rcdList;
    }

    @XmlTransient
    public List<EstadisticoReportesRCN> getEstadisticoReportesRCNList() {
        return estadisticoReportesRCNList;
    }

    public void setEstadisticoReportesRCNList(List<EstadisticoReportesRCN> estadisticoReportesRCNList) {
        this.estadisticoReportesRCNList = estadisticoReportesRCNList;
    }

    @XmlTransient
    public List<EstadisticoReportesRCD> getEstadisticoReportesRCDList() {
        return estadisticoReportesRCDList;
    }

    public void setEstadisticoReportesRCDList(List<EstadisticoReportesRCD> estadisticoReportesRCDList) {
        this.estadisticoReportesRCDList = estadisticoReportesRCDList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codSexo != null ? codSexo.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Sexo)) {
            return false;
        }
        Sexo other = (Sexo) object;
        if ((this.codSexo == null && other.codSexo != null) || (this.codSexo != null && !this.codSexo.equals(other.codSexo))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.Sexo[ codSexo=" + codSexo + " ]";
    }
}
