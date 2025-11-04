/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * <p>Entidad modelo para mapear la tabla equivalenciaLugar.</p>
 * <p>Fecha de Creación: 23/05/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "equivalenciaLugar")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "EquivalenciaLugar.findAll", query = "SELECT e FROM EquivalenciaLugar e"),
    @NamedQuery(name = "EquivalenciaLugar.findByPais", query = "SELECT e FROM EquivalenciaLugar e WHERE e.pais = :pais"),
    @NamedQuery(name = "EquivalenciaLugar.findByDepto", query = "SELECT e FROM EquivalenciaLugar e WHERE e.depto = :depto"),
    @NamedQuery(name = "EquivalenciaLugar.findByMpio", query = "SELECT e FROM EquivalenciaLugar e WHERE e.mpio = :mpio"),
    @NamedQuery(name = "EquivalenciaLugar.findByCorreg", query = "SELECT e FROM EquivalenciaLugar e WHERE e.correg = :correg"),
    @NamedQuery(name = "EquivalenciaLugar.findByLugId", query = "SELECT e FROM EquivalenciaLugar e WHERE e.pais = :pais AND e.depto = :depto AND e.mpio = :mpio AND e.correg = :correg"),
    @NamedQuery(name = "EquivalenciaLugar.findByIdCorreg", query = "SELECT e FROM EquivalenciaLugar e WHERE e.idCorreg = :idCorreg")})
public class EquivalenciaLugar implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** Identificador del corregimiento de la tabla correg. */
    @Id
    @Basic(optional = false)
    @Column(name = "idCorreg")
    private Integer idCorreg;
    
    /** Código del país en la base de datos ani. */
    @Column(name = "pais")
    private Short pais;
    
    /** Código del departamento en la base de datos ani. */
    @Column(name = "depto")
    private Short depto;
    
    /** Código del municipio en la base de datos ani. */
    @Column(name = "mpio")
    private Short mpio;
    
    /** Código del corregimiento en la base de datos ani. */
    @Column(name = "correg")
    private Short correg;
    
    /** Descripción del lugar. */
    @Column(name = "locDescCompleta")
    private String locDescCompleta;
    
    /**
     * Objeto {@link co.gov.rnec.srcw.model.Correg Correg} con la información del 
     * corregimiento en la tabla correg.
     */
    @JoinColumn(name = "idCorreg", referencedColumnName = "idCorreg", insertable = false, updatable = false)
    @OneToOne(optional = false, fetch = FetchType.EAGER)
    private Correg corregimiento;
    
    /**
     * <p>Constructor vacio.</p>
     */
    public EquivalenciaLugar() {
    }
    
    /**
     * <p>Inicializa un objeto con el identificador de corregimiento.</p>
     * @param idCorreg identificador del corregimiento de la tabla correg.
     */
    public EquivalenciaLugar(Integer idCorreg) {
        this.idCorreg = idCorreg;
    }
    
    public Short getPais() {
        return pais;
    }
    
    public void setPais(Short pais) {
        this.pais = pais;
    }
    
    public Short getDepto() {
        return depto;
    }
    
    public void setDepto(Short depto) {
        this.depto = depto;
    }
    
    public Short getMpio() {
        return mpio;
    }
    
    public void setMpio(Short mpio) {
        this.mpio = mpio;
    }
    
    public Short getCorreg() {
        return correg;
    }
    
    public void setCorreg(Short correg) {
        this.correg = correg;
    }
    
    public String getLocDescCompleta() {
        return locDescCompleta;
    }
    
    public void setLocDescCompleta(String locDescCompleta) {
        this.locDescCompleta = locDescCompleta;
    }
    
    public Integer getIdCorreg() {
        return idCorreg;
    }
    
    /**
     * <p>Establece el identificador del corregimiento.</p>
     * @param idCorreg identificador del corregimiento de la tabla correg.
     */
    public void setIdCorreg(Integer idCorreg) {
        this.idCorreg = idCorreg;
    }
    
    public Correg getCorregimiento() {
        return corregimiento;
    }
    
    public void setCorregimiento(Correg corregimiento) {
        this.corregimiento = corregimiento;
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
        if (!(object instanceof EquivalenciaLugar)) {
            return false;
        }
        
        EquivalenciaLugar other = (EquivalenciaLugar) object;
        if ((this.idCorreg == null && other.idCorreg != null) || (this.idCorreg != null && !this.idCorreg.equals(other.idCorreg))) {
            return false;
        }
        
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.EquivalenciaLugar[ idCorreg=" + idCorreg + " ]";
    }
}
