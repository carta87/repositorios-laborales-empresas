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
 * <p></p>
 * <p>Fecha de Creación: 7/05/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "estados")
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Estados.findAll", query = "SELECT e FROM Estados e ORDER BY e.descripcion ASC"),
    @NamedQuery(name = "Estados.findByCodEstados", query = "SELECT e FROM Estados e WHERE e.codEstados = :codEstados"),
    @NamedQuery(name = "Estados.findByDescripcion", query = "SELECT e FROM Estados e WHERE e.descripcion = :descripcion")
})
public class Estados implements Serializable {
    private static final long serialVersionUID = 11000010L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "codEstados")
    private String codEstados;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "estadoProceso", fetch = FetchType.LAZY)
    private List<ActualizacionesSirc> actualizacionesSircList;
    
    @OneToMany(mappedBy = "estadoProceso", fetch = FetchType.LAZY)
    private List<Rd> rdList;
    
    @OneToMany(mappedBy = "estadoProceso", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    @OneToMany(mappedBy = "estadoProceso", fetch = FetchType.LAZY)
    private List<Rcm> rcmList;
    
    @OneToMany(mappedBy = "estadoProceso", fetch = FetchType.LAZY)
    private List<Rcd> rcdList;
    
    @OneToMany(mappedBy = "estado")
    private List<EstadisticoReportesRCN> estadisticoReportesRCNList;
    
    @OneToMany(mappedBy = "estado")
    private List<EstadisticoReportesRCM> estadisticoReportesRCMList;
    
    @OneToMany(mappedBy = "estado")
    private List<EstadisticoReportesRCD> estadisticoReportesRCDList;
    
    /** 
     * HU-39 Relacion con gestionEstadosRCX
     * Raul Barrios - Nitolo
     * 20230202
    */
    @OneToMany(mappedBy = "estadoProcesoActual")
    private List<GestionEstadosRCX> gestionEstadosRCXCollection;
    @OneToMany(mappedBy = "estadoProcesoNuevo")
    private List<GestionEstadosRCX> gestionEstadosRCXCollection1;
    
    
    public Estados() {
    }
    
    public Estados(String codEstados) {
        this.codEstados = codEstados;
    }
    
    public String getCodEstados() {
        return codEstados;
    }
    
    public void setCodEstados(String codEstados) {
        this.codEstados = codEstados;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public List<ActualizacionesSirc> getActualizacionesSircList() {
        return actualizacionesSircList;
    }
    
    public void setActualizacionesSircList(List<ActualizacionesSirc> actualizacionesSircList) {
        this.actualizacionesSircList = actualizacionesSircList;
    }
    
    @XmlTransient
    public List<Rd> getRdList() {
        return rdList;
    }
    
    public void setRdList(List<Rd> rdList) {
        this.rdList = rdList;
    }
    
    @XmlTransient
    public List<Rcn> getRcnList() {
        return rcnList;
    }
    
    public void setRcnList(List<Rcn> rcnList) {
        this.rcnList = rcnList;
    }
    
    @XmlTransient
    public List<Rcm> getRcmList() {
        return rcmList;
    }
    
    public void setRcmList(List<Rcm> rcmList) {
        this.rcmList = rcmList;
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
    public List<EstadisticoReportesRCM> getEstadisticoReportesRCMList() {
        return estadisticoReportesRCMList;
    }

    public void setEstadisticoReportesRCMList(List<EstadisticoReportesRCM> estadisticoReportesRCMList) {
        this.estadisticoReportesRCMList = estadisticoReportesRCMList;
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
        hash += (codEstados != null ? codEstados.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Estados)) {
            return false;
        }
        Estados other = (Estados) object;
        if ((this.codEstados == null && other.codEstados != null) || (this.codEstados != null && !this.codEstados.equals(other.codEstados))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Estados[ codEstados=" + codEstados + " ]";
    }

    @XmlTransient
    public List<GestionEstadosRCX> getGestionEstadosRCXCollection() {
        return gestionEstadosRCXCollection;
    }

    public void setGestionEstadosRCXCollection(List<GestionEstadosRCX> gestionEstadosRCXCollection) {
        this.gestionEstadosRCXCollection = gestionEstadosRCXCollection;
    }

    @XmlTransient
    public List<GestionEstadosRCX> getGestionEstadosRCXCollection1() {
        return gestionEstadosRCXCollection1;
    }

    public void setGestionEstadosRCXCollection1(List<GestionEstadosRCX> gestionEstadosRCXCollection1) {
        this.gestionEstadosRCXCollection1 = gestionEstadosRCXCollection1;
    }
}
