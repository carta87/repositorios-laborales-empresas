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
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import co.gov.rnec.srcw.modelreader.ModelChecker;

/**
 * <p>
 * 
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "mpio")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Mpio.findAll", query = "SELECT m FROM Mpio m"),
    @NamedQuery(name = "Mpio.findByCodMpio", query = "SELECT m FROM Mpio m WHERE m.codMpio = :codMpio"),
    @NamedQuery(name = "Mpio.findByMpio", query = "SELECT m FROM Mpio m WHERE m.mpio = :mpio"),
    @NamedQuery(name = "Mpio.findByPaisMpioDepto", query = "SELECT m FROM Mpio m WHERE m.pais.codPais = :pais  AND m.mpio = :mpio AND m.depto.codDepto = :depto"),
    @NamedQuery(name = "Mpio.findByMpioDepto", query = "SELECT m FROM Mpio m WHERE m.mpio = :mpio AND m.depto.codDepto = :depto"),
    @NamedQuery(name = "Mpio.findByLugar", query = "SELECT m FROM Mpio m WHERE m.pais = :pais AND m.depto = :depto AND m.mpio = :mpio"),
    @NamedQuery(name = "Mpio.findByCodLugar", query = "SELECT m FROM Mpio m WHERE m.pais.codPais= :pais AND m.depto.codDepto = :depto AND m.codMpio = :codMpio"),
    @NamedQuery(name = "Mpio.findByDescripcion", query = "SELECT m FROM Mpio m WHERE m.descripcion = :descripcion"),
    @NamedQuery(name = "Mpio.findByPaisDepto", query = "SELECT m FROM Mpio m WHERE m.pais = :pais AND m.depto = :depto ORDER BY m.descripcion ASC"),
    @NamedQuery(name = "Mpio.findByDepto", query = "SELECT m FROM Mpio m WHERE m.depto = :depto ORDER BY m.descripcion ASC")
})
public class Mpio implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @Basic(optional = false)
    @ModelChecker(numberLenght=6)
    @Column(name = "codMpio")
    private Integer codMpio;
    
    @Column(name = "mpio")
    private Integer mpio;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "mpioDefuncion", fetch = FetchType.LAZY)
    private List<Rd> rdList;
    
    @JoinColumn(name = "pais", referencedColumnName = "codPais")
    @ManyToOne(fetch = FetchType.LAZY)
    private Pais pais;
    
    @JoinColumn(name = "depto", referencedColumnName = "codDepto")
    @ManyToOne(fetch = FetchType.LAZY)
    private Depto depto;
    
    @OneToMany(mappedBy = "mpioNacimientoInscrito", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    @OneToMany(mappedBy = "mpioCelebracion", fetch = FetchType.LAZY)
    private List<Rcm> rcmList;
    
    @OneToMany(mappedBy = "mpioDefuncion", fetch = FetchType.LAZY)
    private List<Rcd> rcdList;

    public Mpio() {
    }

    public Mpio(Integer codMpio) {
        this.codMpio = codMpio;
    }

    public Integer getCodMpio() {
        return codMpio;
    }

    public void setCodMpio(Integer codMpio) {
        this.codMpio = codMpio;
    }

    public Integer getMpio() {
        return mpio;
    }

    public void setMpio(Integer mpio) {
        this.mpio = mpio;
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

    public Pais getPais() {
        return pais;
    }

    public void setPais(Pais pais) {
        this.pais = pais;
    }

    public Depto getDepto() {
        return depto;
    }

    public void setDepto(Depto depto) {
        this.depto = depto;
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
        hash += (codMpio != null ? codMpio.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Mpio)) {
            return false;
        }
        Mpio other = (Mpio) object;
        if ((this.codMpio == null && other.codMpio != null) || (this.codMpio != null && !this.codMpio.equals(other.codMpio))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.Mpio[ codMpio=" + codMpio + " ]";
    }
}
