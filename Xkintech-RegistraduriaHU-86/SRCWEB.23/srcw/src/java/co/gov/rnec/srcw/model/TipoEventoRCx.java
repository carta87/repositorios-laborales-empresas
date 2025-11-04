/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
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
@Table(name = "tipoEventoRCx")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TipoEventoRCx.findAll", query = "SELECT t FROM TipoEventoRCx t"),
    @NamedQuery(name = "TipoEventoRCx.findByCodTipoEventoRCx", query = "SELECT t FROM TipoEventoRCx t WHERE t.codTipoEventoRCx = :codTipoEventoRCx"),
    @NamedQuery(name = "TipoEventoRCx.findByDescripcion", query = "SELECT t FROM TipoEventoRCx t WHERE t.descripcion = :descripcion")
})
public class TipoEventoRCx implements Serializable {

     /** 
     * HU-39 Relacion con gestionEstadosRCX
     * Raul Barrios - Nitolo
     * 20230202
    */

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "codTipoEventoRCx")
    private Collection<GestionEstadosRCX> gestionEstadosRCXCollection;
    private static final long serialVersionUID = 11000008L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "codTipoEventoRCx")
    private String codTipoEventoRCx;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "tipoEventoRCx", fetch = FetchType.LAZY)
    private List<TipoAntecedenteRCx> tipoAntecedenteRCxList;
    
    @OneToMany(mappedBy = "tipoEventoRCx", fetch = FetchType.LAZY)
    private List<TipoDocRCx> tipoDocRCxList;
    
    @OneToMany(mappedBy = "tipoEventoRCx", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    @OneToMany(mappedBy = "tipoEventoRCx", fetch = FetchType.LAZY)
    private List<ActualizacionesSirc> actualizacionesSircList;
    
    @OneToMany(mappedBy = "tipoEventoRCx", fetch = FetchType.LAZY)
    private List<Rcm> rcmList;
    
    @OneToMany(mappedBy = "tipoEventoRCx", fetch = FetchType.LAZY)
    private List<Rcd> rcdList;
    
    @OneToMany(mappedBy = "tipoEventoRCx", fetch = FetchType.LAZY)
    private List<FormularioEvento> formularioEventoList;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tipoEventoRCx", fetch = FetchType.LAZY)
    private List<TipoAntecedenteNotaRCx> tipoAntecedenteNotaRCxList;
    
    @OneToMany(mappedBy = "tipoEventoRCx", fetch = FetchType.LAZY)
    private List<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoRCxList;
    
    @OneToMany(mappedBy = "tipoEventoRCx")
    private List<EstadisticoReportesRCN> estadisticoReportesRCNList;
    
    @OneToMany(mappedBy = "tipoEventoRCx")
    private List<EstadisticoReportesRCM> estadisticoReportesRCMList;
    
    @OneToMany(mappedBy = "tipoEventoRCx")
    private List<EstadisticoReportesRCD> estadisticoReportesRCDList;
    
    public TipoEventoRCx() {
    }

    public TipoEventoRCx(String codTipoEventoRCx) {
        this.codTipoEventoRCx = codTipoEventoRCx;
    }

    public String getCodTipoEventoRCx() {
        return codTipoEventoRCx;
    }

    public void setCodTipoEventoRCx(String codTipoEventoRCx) {
        this.codTipoEventoRCx = codTipoEventoRCx;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @XmlTransient
    public List<TipoAntecedenteRCx> getTipoAntecedenteRCxList() {
        return tipoAntecedenteRCxList;
    }

    public void setTipoAntecedenteRCxList(List<TipoAntecedenteRCx> tipoAntecedenteRCxList) {
        this.tipoAntecedenteRCxList = tipoAntecedenteRCxList;
    }

    @XmlTransient
    public List<TipoDocRCx> getTipoDocRCxList() {
        return tipoDocRCxList;
    }

    public void setTipoDocRCxList(List<TipoDocRCx> tipoDocRCxList) {
        this.tipoDocRCxList = tipoDocRCxList;
    }

    @XmlTransient
    public List<Rcn> getRcnList() {
        return rcnList;
    }

    public void setRcnList(List<Rcn> rcnList) {
        this.rcnList = rcnList;
    }

    @XmlTransient
    public List<ActualizacionesSirc> getActualizacionesSircList() {
        return actualizacionesSircList;
    }

    public void setActualizacionesSircList(List<ActualizacionesSirc> actualizacionesSircList) {
        this.actualizacionesSircList = actualizacionesSircList;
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
    public List<FormularioEvento> getFormularioEventoList() {
        return formularioEventoList;
    }

    public void setFormularioEventoList(List<FormularioEvento> formularioEventoList) {
        this.formularioEventoList = formularioEventoList;
    }

    @XmlTransient
    public List<TipoAntecedenteNotaRCx> getTipoAntecedenteNotaRCxList() {
        return tipoAntecedenteNotaRCxList;
    }

    public void setTipoAntecedenteNotaRCxList(List<TipoAntecedenteNotaRCx> tipoAntecedenteNotaRCxList) {
        this.tipoAntecedenteNotaRCxList = tipoAntecedenteNotaRCxList;
    }
    
    @XmlTransient
    public List<TipoDeclaranteJuridicoRCx> getTipoDeclaranteJuridicoRCxList() {
        return tipoDeclaranteJuridicoRCxList;
    }

    public void setTipoDeclaranteJuridicoRCxList(List<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoRCxList) {
        this.tipoDeclaranteJuridicoRCxList = tipoDeclaranteJuridicoRCxList;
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
        hash += (codTipoEventoRCx != null ? codTipoEventoRCx.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TipoEventoRCx)) {
            return false;
        }
        TipoEventoRCx other = (TipoEventoRCx) object;
        if ((this.codTipoEventoRCx == null && other.codTipoEventoRCx != null) || (this.codTipoEventoRCx != null && !this.codTipoEventoRCx.equals(other.codTipoEventoRCx))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.TipoEventoRCx[ codTipoEventoRCx=" + codTipoEventoRCx + " ]";
    }

    @XmlTransient
    public Collection<GestionEstadosRCX> getGestionEstadosRCXCollection() {
        return gestionEstadosRCXCollection;
    }

    public void setGestionEstadosRCXCollection(Collection<GestionEstadosRCX> gestionEstadosRCXCollection) {
        this.gestionEstadosRCXCollection = gestionEstadosRCXCollection;
    }
}
