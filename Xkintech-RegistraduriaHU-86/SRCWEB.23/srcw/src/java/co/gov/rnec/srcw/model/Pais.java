/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import co.gov.rnec.srcw.modelreader.ModelChecker;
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
@Cache(usage=CacheConcurrencyStrategy.READ_ONLY)
@Table(name = "pais")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Pais.findAll", query = "SELECT p FROM Pais p ORDER BY p.descripcion ASC"),
    @NamedQuery(name = "Pais.findByCodPais", query = "SELECT p FROM Pais p WHERE p.codPais = :codPais"),
    @NamedQuery(name = "Pais.findByDescripcion", query = "SELECT p FROM Pais p WHERE p.descripcion = :descripcion"),
    @NamedQuery(name = "Pais.findByTieneDpto", query = "SELECT p FROM Pais p WHERE p.tieneDpto = :tieneDpto"),
    @NamedQuery(name = "Pais.findByCodAni", query = "SELECT p from Pais p WHERE p.codAni = :codAni")
})
public class Pais implements Serializable {
    private static final long serialVersionUID = 11000011L;
    
    @Id
    @Basic(optional = false)
    @ModelChecker(numberLenght=5)
    @Column(name = "codPais")   
    private Integer codPais;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @Column(name = "tieneDpto")
    private Boolean tieneDpto;
    
    /** Código del pais en el sistema ANI. */
    @Column(name = "codAni")
    private Integer codAni;
    
    @OneToMany(mappedBy = "paisDefuncion", fetch = FetchType.LAZY)
    private List<Rd> rdList;
    
    @OneToMany(mappedBy = "pais", fetch = FetchType.LAZY)
    private List<Oficina> oficinaList;
    
    @OneToMany(mappedBy = "pais", fetch = FetchType.LAZY)
    private List<Mpio> mpioList;
    
    @OneToMany(mappedBy = "segundaNacionalidadPadre", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    @OneToMany(mappedBy = "segundaNacionalidadMadre", fetch = FetchType.LAZY)
    private List<Rcn> rcnList1;
    
    @OneToMany(mappedBy = "segundaNacionalidadInscrito", fetch = FetchType.LAZY)
    private List<Rcn> rcnList2;
    
    @OneToMany(mappedBy = "primeraNacionalidadPadre", fetch = FetchType.LAZY)
    private List<Rcn> rcnList3;
    
    @OneToMany(mappedBy = "primeraNacionalidadMadre", fetch = FetchType.LAZY)
    private List<Rcn> rcnList4;
    
    @OneToMany(mappedBy = "paisNacimientoInscrito", fetch = FetchType.LAZY)
    private List<Rcn> rcnList5;
    
    @OneToMany(mappedBy = "primeraNacionalidadInscrito", fetch = FetchType.LAZY)
    private List<Rcn> rcnList6;
    
    @OneToMany(mappedBy = "paisCelebracion", fetch = FetchType.LAZY)
    private List<Rcm> rcmList;
    
    @OneToMany(mappedBy = "paisDefuncion", fetch = FetchType.LAZY)
    private List<Rcd> rcdList;
    
    public Pais() {
    }
    
    public Pais(Integer codPais) {
        this.codPais = codPais;
    }
    
    public Integer getCodPais() {
        return codPais;
    }
    
    public void setCodPais(Integer codPais) {
        this.codPais = codPais;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public Boolean getTieneDpto() {
        return tieneDpto;
    }
    
    public void setTieneDpto(Boolean tieneDpto) {
        this.tieneDpto = tieneDpto;
    }
    
    /**
     * <p>Retorna el código del país en el sistema ANI.</p>
     * 
     * @return {@link #codAni}.
     */
    public Integer getCodAni() {
        return codAni;
    }
    
    /**
     * <p>Establece el código del país en el sistema ANI.</p>
     * 
     * @param codAni
     *        código a asignar.
     */
    public void setCodAni(Integer codAni) {
        this.codAni = codAni;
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
    public List<Rcn> getRcnList1() {
        return rcnList1;
    }
    
    public void setRcnList1(List<Rcn> rcnList1) {
        this.rcnList1 = rcnList1;
    }
    
    @XmlTransient
    public List<Rcn> getRcnList2() {
        return rcnList2;
    }
    
    public void setRcnList2(List<Rcn> rcnList2) {
        this.rcnList2 = rcnList2;
    }
    
    @XmlTransient
    public List<Rcn> getRcnList3() {
        return rcnList3;
    }
    
    public void setRcnList3(List<Rcn> rcnList3) {
        this.rcnList3 = rcnList3;
    }
    
    @XmlTransient
    public List<Rcn> getRcnList4() {
        return rcnList4;
    }
    
    public void setRcnList4(List<Rcn> rcnList4) {
        this.rcnList4 = rcnList4;
    }
    
    @XmlTransient
    public List<Rcn> getRcnList5() {
        return rcnList5;
    }
    
    public void setRcnList5(List<Rcn> rcnList5) {
        this.rcnList5 = rcnList5;
    }
    
    @XmlTransient
    public List<Rcn> getRcnList6() {
        return rcnList6;
    }
    
    public void setRcnList6(List<Rcn> rcnList6) {
        this.rcnList6 = rcnList6;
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
        hash += (codPais != null ? codPais.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Pais)) {
            return false;
        }
        Pais other = (Pais) object;
        if ((this.codPais == null && other.codPais != null) || (this.codPais != null && !this.codPais.equals(other.codPais))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.Pais[ codPais=" + codPais + " ]";
    }
}