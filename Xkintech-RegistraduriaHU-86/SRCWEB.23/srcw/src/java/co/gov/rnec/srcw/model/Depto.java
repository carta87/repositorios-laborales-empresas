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

import co.gov.rnec.srcw.modelreader.ModelChecker;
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
@Table(name = "depto")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Depto.findAll", query = "SELECT d FROM Depto d"),
    @NamedQuery(name = "Depto.findByCodDepto", query = "SELECT d FROM Depto d WHERE d.codDepto = :codDepto"),
    @NamedQuery(name = "Depto.findByDescripcion", query = "SELECT d FROM Depto d WHERE d.descripcion = :descripcion"),
    @NamedQuery(name = "Depto.findByColombia", query = "SELECT d FROM Depto d WHERE d.codDepto <> 0 ORDER BY d.descripcion ASC"),
    @NamedQuery(name = "Depto.findByExterior", query = "SELECT d FROM Depto d WHERE d.codDepto = 0 ORDER BY d.descripcion ASC")
})
public class Depto implements Serializable {
    private static final long serialVersionUID = 11000012L;
    
    @Id
    @Basic(optional = false)
    @ModelChecker(numberLenght=2)
    @Column(name = "codDepto")
    private Short codDepto;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "deptoDefuncion", fetch = FetchType.LAZY)
    private List<Rd> rdList;
    
    @OneToMany(mappedBy = "depto", fetch = FetchType.LAZY)
    private List<Oficina> oficinaList;
    
    @OneToMany(mappedBy = "depto", fetch = FetchType.LAZY)
    private List<Mpio> mpioList;
    
    @OneToMany(mappedBy = "deptoNacimientoInscrito", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    @OneToMany(mappedBy = "deptoCelebracion", fetch = FetchType.LAZY)
    private List<Rcm> rcmList;
    
    @OneToMany(mappedBy = "deptoDefuncion", fetch = FetchType.LAZY)
    private List<Rcd> rcdList;

    public Depto() {
    }

    public Depto(Short codDepto) {
        this.codDepto = codDepto;
    }

    public Short getCodDepto() {
        return codDepto;
    }

    public void setCodDepto(Short codDepto) {
        this.codDepto = codDepto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @XmlTransient
    public List<Rd> getRdList() {
        return rdList;
    }

    public void setRdList(List<Rd> rdList) {
        this.rdList = rdList;
    }

    @XmlTransient
    public List<Oficina> getOficinaList() {
        return oficinaList;
    }

    public void setOficinaList(List<Oficina> oficinaList) {
        this.oficinaList = oficinaList;
    }

    @XmlTransient
    public List<Mpio> getMpioList() {
        return mpioList;
    }

    public void setMpioList(List<Mpio> mpioList) {
        this.mpioList = mpioList;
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

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codDepto != null ? codDepto.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Depto)) {
            return false;
        }
        Depto other = (Depto) object;
        if ((this.codDepto == null && other.codDepto != null) || (this.codDepto != null && !this.codDepto.equals(other.codDepto))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.Depto[ codDepto=" + codDepto + " ]";
    }
}
