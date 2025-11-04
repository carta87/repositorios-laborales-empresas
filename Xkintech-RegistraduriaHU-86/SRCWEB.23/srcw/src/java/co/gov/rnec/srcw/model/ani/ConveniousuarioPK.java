/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 *
 * @author IDSYSTEM
 */
@Embeddable
public class ConveniousuarioPK implements Serializable {
    @Basic(optional = false)
    @Column(name = "CONVId")
    private int cONVId;
    @Basic(optional = false)
    @Column(name = "USRId")
    private String uSRId;

    public ConveniousuarioPK() {
    }

    public ConveniousuarioPK(int cONVId, String uSRId) {
        this.cONVId = cONVId;
        this.uSRId = uSRId;
    }

    public int getCONVId() {
        return cONVId;
    }

    public void setCONVId(int cONVId) {
        this.cONVId = cONVId;
    }

    public String getUSRId() {
        return uSRId;
    }

    public void setUSRId(String uSRId) {
        this.uSRId = uSRId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) cONVId;
        hash += (uSRId != null ? uSRId.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ConveniousuarioPK)) {
            return false;
        }
        ConveniousuarioPK other = (ConveniousuarioPK) object;
        if (this.cONVId != other.cONVId) {
            return false;
        }
        if ((this.uSRId == null && other.uSRId != null) || (this.uSRId != null && !this.uSRId.equals(other.uSRId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ani.ConveniousuarioPK[ cONVId=" + cONVId + ", uSRId=" + uSRId + " ]";
    }
    
}
