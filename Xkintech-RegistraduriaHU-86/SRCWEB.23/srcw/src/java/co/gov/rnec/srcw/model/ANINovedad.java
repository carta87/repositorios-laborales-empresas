/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "ANINovedad")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ANINovedad.findAll", query = "SELECT a FROM ANINovedad a"),
    @NamedQuery(name = "ANINovedad.findByLote", query = "SELECT a FROM ANINovedad a WHERE a.aNINovedadPK.lote = :lote"),
    @NamedQuery(name = "ANINovedad.findByANINuip", query = "SELECT a FROM ANINovedad a WHERE a.aNINovedadPK.aNINuip = :aNINuip"),
    @NamedQuery(name = "ANINovedad.findByNumResolucion", query = "SELECT a FROM ANINovedad a WHERE a.numResolucion = :numResolucion"),
    @NamedQuery(name = "ANINovedad.findByFechaResolucion", query = "SELECT a FROM ANINovedad a WHERE a.fechaResolucion = :fechaResolucion"),
    @NamedQuery(name = "ANINovedad.findByVigid", query = "SELECT a FROM ANINovedad a WHERE a.vigid = :vigid")
})
public class ANINovedad implements Serializable {
    private static final long serialVersionUID = 4L;
    
    @EmbeddedId
    protected ANINovedadPK aNINovedadPK;
    
    @Column(name = "numResolucion")
    private BigInteger numResolucion;
    
    @Column(name = "fechaResolucion")
    @Temporal(TemporalType.DATE)
    private Date fechaResolucion;
    
    @Column(name = "vigid")
    private Integer vigid;
    
    @JoinColumn(name = "ANINuip", referencedColumnName = "ANINuip", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Ani ani;
    
    public ANINovedad() {
    }
    
    public ANINovedad(ANINovedadPK aNINovedadPK) {
        this.aNINovedadPK = aNINovedadPK;
    }
    
    public ANINovedad(long lote, long aNINuip) {
        this.aNINovedadPK = new ANINovedadPK(lote, aNINuip);
    }
    
    public ANINovedadPK getANINovedadPK() {
        return aNINovedadPK;
    }
    
    public void setANINovedadPK(ANINovedadPK aNINovedadPK) {
        this.aNINovedadPK = aNINovedadPK;
    }
    
    public BigInteger getNumResolucion() {
        return numResolucion;
    }
    
    public void setNumResolucion(BigInteger numResolucion) {
        this.numResolucion = numResolucion;
    }
    
    public Date getFechaResolucion() {
        return fechaResolucion;
    }
    
    public void setFechaResolucion(Date fechaResolucion) {
        this.fechaResolucion = fechaResolucion;
    }
    
    public Integer getVigid() {
        return vigid;
    }
    
    public void setVigid(Integer vigid) {
        this.vigid = vigid;
    }
    
    public Ani getAni() {
        return ani;
    }
    
    public void setAni(Ani ani) {
        this.ani = ani;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (aNINovedadPK != null ? aNINovedadPK.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ANINovedad)) {
            return false;
        }
        ANINovedad other = (ANINovedad) object;
        if ((this.aNINovedadPK == null && other.aNINovedadPK != null) || (this.aNINovedadPK != null && !this.aNINovedadPK.equals(other.aNINovedadPK))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ANINovedad[ aNINovedadPK=" + aNINovedadPK + " ]";
    }
}
