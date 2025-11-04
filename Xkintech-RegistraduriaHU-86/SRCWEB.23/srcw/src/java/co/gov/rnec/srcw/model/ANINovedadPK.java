/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 *
 * @author IDSYSTEM
 */
@Embeddable
public class ANINovedadPK implements Serializable {
    @Basic(optional = false)
    @Column(name = "lote")
    private long lote;
    
    @Basic(optional = false)
    @Column(name = "ANINuip")
    private long aNINuip;
    
    public ANINovedadPK() {
    }
    
    public ANINovedadPK(long lote, long aNINuip) {
        this.lote = lote;
        this.aNINuip = aNINuip;
    }
    
    public long getLote() {
        return lote;
    }
    
    public void setLote(long lote) {
        this.lote = lote;
    }
    
    public long getANINuip() {
        return aNINuip;
    }
    
    public void setANINuip(long aNINuip) {
        this.aNINuip = aNINuip;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) lote;
        hash += (int) aNINuip;
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ANINovedadPK)) {
            return false;
        }
        ANINovedadPK other = (ANINovedadPK) object;
        if (this.lote != other.lote) {
            return false;
        }
        if (this.aNINuip != other.aNINuip) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ANINovedadPK[ lote=" + lote + ", aNINuip=" + aNINuip + " ]";
    }
}
