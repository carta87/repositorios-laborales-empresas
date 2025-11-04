/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * <p>Modificación:</p>
 * <ul>
 * <li>Se agrega un @NamedQuery con una consulta a la tabla "Partícula" que ordena los registros por "ID" de manera ascendente</li>
 * </ul>
 * <p>Luis Ocampo - 08/11/2022.</p>
 *  
 * <br>
 * Fecha de Creación: 22/01/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "particula")
@NamedQueries({
    @NamedQuery(name = "Particula.findAll", query = "SELECT p FROM Particula p ORDER BY p.pARDescr"),
    @NamedQuery(name = "Particula.findByPARId", query = "SELECT p FROM Particula p WHERE p.pARId = :pARId"),
    @NamedQuery(name = "Particula.findByPARDescr", query = "SELECT p FROM Particula p WHERE TRIM(p.pARDescr) = TRIM(:pARDescr)"),
    @NamedQuery(name = "Particula.findAllOrderById", query = "SELECT p FROM Particula p ORDER BY p.pARId")
})
public class Particula implements Serializable {
    private static final long serialVersionUID = -1L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "PARId")
    private Integer pARId;
    
    @Column(name = "PARDescr")
    private String pARDescr;
    
    public Particula() {
    }
    
    public Particula(Integer pARId) {
        this.pARId = pARId;
    }
    
    public Particula(Integer pARId, String pARDescr) {
        this.pARId = pARId;
        this.pARDescr = pARDescr;
    }
    
    public Integer getPARId() {
        return pARId;
    }
    
    public void setPARId(Integer pARId) {
        this.pARId = pARId;
    }
    
    public String getPARDescr() {
        return pARDescr;
    }
    
    public void setPARDescr(String pARDescr) {
        this.pARDescr = pARDescr;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (pARId != null ? pARId.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Particula)) {
            return false;
        }
        Particula other = (Particula) object;
        if ((this.pARId == null && other.pARId != null) || (this.pARId != null && !this.pARId.equals(other.pARId))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.ani.antitramites.model.ani.Particula[ pARId=" + pARId + " ]";
    }
}
