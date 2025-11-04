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
@Table(name = "tipoDeclaranteJuridico")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TipoDeclaranteJuridico.findAll", query = "SELECT t FROM TipoDeclaranteJuridico t"),
    @NamedQuery(name = "TipoDeclaranteJuridico.findByCodTipoDeclaranteJuridico", query = "SELECT t FROM TipoDeclaranteJuridico t WHERE t.codTipoDeclaranteJuridico = :codTipoDeclaranteJuridico"),
    @NamedQuery(name = "TipoDeclaranteJuridico.findByDescripcion", query = "SELECT t FROM TipoDeclaranteJuridico t WHERE t.descripcion = :descripcion")})
public class TipoDeclaranteJuridico implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "codTipoDeclaranteJuridico")
    private String codTipoDeclaranteJuridico;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "tipoDeclaranteJuridico", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    @OneToMany(mappedBy = "tipoDeclaranteJuridico", fetch = FetchType.LAZY)
    private List<Rcm> rcmList;
    
    @OneToMany(mappedBy = "tipoDeclaranteJuridico", fetch = FetchType.LAZY)
    private List<Rcd> rcdList;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tipoDeclaranteJuridico", fetch = FetchType.LAZY)
    private List<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoRCxList;

    public TipoDeclaranteJuridico() {
    }

    public TipoDeclaranteJuridico(String codTipoDeclaranteJuridico) {
        this.codTipoDeclaranteJuridico = codTipoDeclaranteJuridico;
    }

    public String getCodTipoDeclaranteJuridico() {
        return codTipoDeclaranteJuridico;
    }

    public void setCodTipoDeclaranteJuridico(String codTipoDeclaranteJuridico) {
        this.codTipoDeclaranteJuridico = codTipoDeclaranteJuridico;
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
    public List<TipoDeclaranteJuridicoRCx> getTipoDeclaranteJuridicoRCxList() {
        return tipoDeclaranteJuridicoRCxList;
    }

    public void setTipoDeclaranteJuridicoRCxList(List<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoRCxList) {
        this.tipoDeclaranteJuridicoRCxList = tipoDeclaranteJuridicoRCxList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codTipoDeclaranteJuridico != null ? codTipoDeclaranteJuridico.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TipoDeclaranteJuridico)) {
            return false;
        }
        TipoDeclaranteJuridico other = (TipoDeclaranteJuridico) object;
        if ((this.codTipoDeclaranteJuridico == null && other.codTipoDeclaranteJuridico != null) || (this.codTipoDeclaranteJuridico != null && !this.codTipoDeclaranteJuridico.equals(other.codTipoDeclaranteJuridico))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.TipoDeclaranteJuridico[ codTipoDeclaranteJuridico=" + codTipoDeclaranteJuridico + " ]";
    }
}
