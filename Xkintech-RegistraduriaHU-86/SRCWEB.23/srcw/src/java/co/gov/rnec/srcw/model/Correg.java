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
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 * <p>Entidad modelo para mapear la tabla equivalenciaLugar.</p>
 * <p>Fecha de Creación: 18/04/2013</p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "correg")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Correg.findAll", query = "SELECT c FROM Correg c"),
    @NamedQuery(name = "Correg.findByCodCorreg", query = "SELECT c FROM Correg c WHERE c.codCorreg = :codCorreg"),
    @NamedQuery(name = "Correg.findByMpio", query = "SELECT c FROM Correg c WHERE c.mpio = :mpio"),
    @NamedQuery(name = "Correg.findByDepto", query = "SELECT c FROM Correg c WHERE c.depto = :depto"),
    @NamedQuery(name = "Correg.findByDescripcion", query = "SELECT c FROM Correg c WHERE c.descripcion = :descripcion"),
    @NamedQuery(name = "Correg.findByIdCorreg", query = "SELECT c FROM Correg c WHERE c.idCorreg = :idCorreg"),
    @NamedQuery(name = "Correg.findByIdDeptoMpio", query = "SELECT c FROM Correg c WHERE c.depto = :depto AND c.mpio = :mpio ORDER BY c.descripcion ASC"),
    @NamedQuery(name = "Correg.findByIdDeptoMpioCorreg", query = "SELECT c FROM Correg c WHERE c.depto = :depto AND c.mpio = :mpio AND c.codCorreg = :codCorreg ORDER BY c.descripcion ASC"),
    @NamedQuery(name = "Correg.findByIdDeptoMpioAni", query = "SELECT c FROM Correg c WHERE c.depto = :depto AND c.mpio = :mpio AND SUBSTRING(c.codCorreg, 3) = :codCorregAni ORDER BY c.descripcion ASC")
})
public class Correg implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idCorreg")
    private Integer idCorreg;
    
    @Basic(optional = false)
    @Column(name = "codCorreg")
    private int codCorreg;
    
    @Basic(optional = false)
    @Column(name = "mpio")
    private int mpio;
    
    @Basic(optional = false)
    @Column(name = "depto")
    private short depto;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "corregDefuncion", fetch = FetchType.LAZY)
    private List<Rd> rdList;
    
    @OneToMany(mappedBy = "corregNacimientoInscrito", fetch = FetchType.LAZY)
    private List<Rcn> rcnList;
    
    @OneToMany(mappedBy = "corregDefuncion", fetch = FetchType.LAZY)
    private List<Rcd> rcdList;
    
    @OneToOne(cascade = CascadeType.ALL, mappedBy = "corregimiento", fetch = FetchType.EAGER)
    private EquivalenciaLugar equivalenciaLugar;
    
    public Correg() {
    }

    public Correg(Integer idCorreg) {
        this.idCorreg = idCorreg;
    }

    public Correg(Integer idCorreg, int codCorreg, int mpio, short depto) {
        this.idCorreg = idCorreg;
        this.codCorreg = codCorreg;
        this.mpio = mpio;
        this.depto = depto;
    }

    public int getCodCorreg() {
        return codCorreg;
    }

    public void setCodCorreg(int codCorreg) {
        this.codCorreg = codCorreg;
    }

    public int getMpio() {
        return mpio;
    }

    public void setMpio(int mpio) {
        this.mpio = mpio;
    }

    public short getDepto() {
        return depto;
    }

    public void setDepto(short depto) {
        this.depto = depto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getIdCorreg() {
        return idCorreg;
    }

    public void setIdCorreg(Integer idCorreg) {
        this.idCorreg = idCorreg;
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
    public List<Rcd> getRcdList() {
        return rcdList;
    }

    public void setRcdList(List<Rcd> rcdList) {
        this.rcdList = rcdList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idCorreg != null ? idCorreg.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Correg)) {
            return false;
        }
        Correg other = (Correg) object;
        if ((this.idCorreg == null && other.idCorreg != null) || (this.idCorreg != null && !this.idCorreg.equals(other.idCorreg))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.business.administrator.Correg[ idCorreg=" + idCorreg + " ]";
    }

    public EquivalenciaLugar getEquivalenciaLugar() {
        return equivalenciaLugar;
    }

    public void setEquivalenciaLugar(EquivalenciaLugar equivalenciaLugar) {
        this.equivalenciaLugar = equivalenciaLugar;
    }
}
