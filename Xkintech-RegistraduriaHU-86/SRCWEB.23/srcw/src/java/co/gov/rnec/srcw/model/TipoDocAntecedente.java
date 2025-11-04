/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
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
@Table(name = "tipoDocAntecedente")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TipoDocAntecedente.findAll", query = "SELECT t FROM TipoDocAntecedente t"),
    @NamedQuery(name = "TipoDocAntecedente.findByCodTipoDocAntecedente", query = "SELECT t FROM TipoDocAntecedente t WHERE t.codTipoDocAntecedente = :codTipoDocAntecedente"),
    @NamedQuery(name = "TipoDocAntecedente.findByCodigos", query = "SELECT t FROM TipoDocAntecedente t WHERE t.codTipoDocAntecedente IN (:codigos)"),
    @NamedQuery(name = "TipoDocAntecedente.findByDescripcion", query = "SELECT t FROM TipoDocAntecedente t WHERE t.descripcion = :descripcion")
})
public class TipoDocAntecedente implements Serializable {
    private static final long serialVersionUID = 11000014L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "codTipoDocAntecedente")
    private String codTipoDocAntecedente;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "tipoDocumentoAntecedente", fetch = FetchType.LAZY)
    private List<TipoAntecedenteRCx> tipoAntecedenteRCxList;
    
    @OneToMany(mappedBy = "tipoDocumentoAntecedente", fetch = FetchType.LAZY)
    private List<RDDiligenciaAntecedente> rDDiligenciaAntecedenteList;
    
    @OneToMany(mappedBy = "tipoDocAntecedente", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    @OneToMany(mappedBy = "tipoDocAntecedente", fetch = FetchType.LAZY)
    private List<Rcm> rcmList;
    
    @OneToMany(mappedBy = "docAntecedente", fetch = FetchType.LAZY)
    private List<Rcd> rcdList;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tipoDocAntecedente", fetch = FetchType.LAZY)
    private List<TipoAntecedenteNotaRCx> tipoAntecedenteNotaRCxList;

    public TipoDocAntecedente() {
    }

    public TipoDocAntecedente(String codTipoDocAntecedente) {
        this.codTipoDocAntecedente = codTipoDocAntecedente;
    }

    public String getCodTipoDocAntecedente() {
        return codTipoDocAntecedente;
    }

    public void setCodTipoDocAntecedente(String codTipoDocAntecedente) {
        this.codTipoDocAntecedente = codTipoDocAntecedente;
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
    public List<RDDiligenciaAntecedente> getRDDiligenciaAntecedenteList() {
        return rDDiligenciaAntecedenteList;
    }

    public void setRDDiligenciaAntecedenteList(List<RDDiligenciaAntecedente> rDDiligenciaAntecedenteList) {
        this.rDDiligenciaAntecedenteList = rDDiligenciaAntecedenteList;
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
    public List<TipoAntecedenteNotaRCx> getTipoAntecedenteNotaRCxList() {
        return tipoAntecedenteNotaRCxList;
    }

    public void setTipoAntecedenteNotaRCxList(List<TipoAntecedenteNotaRCx> tipoAntecedenteNotaRCxList) {
        this.tipoAntecedenteNotaRCxList = tipoAntecedenteNotaRCxList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codTipoDocAntecedente != null ? codTipoDocAntecedente.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TipoDocAntecedente)) {
            return false;
        }
        TipoDocAntecedente other = (TipoDocAntecedente) object;
        if ((this.codTipoDocAntecedente == null && other.codTipoDocAntecedente != null) || (this.codTipoDocAntecedente != null && !this.codTipoDocAntecedente.equals(other.codTipoDocAntecedente))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.TipoDocAntecedente[ codTipoDocAntecedente=" + codTipoDocAntecedente + " ]";
    }
}
