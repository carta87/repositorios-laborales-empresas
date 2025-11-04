/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "conveniousuario")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Conveniousuario.findAll", query = "SELECT c FROM Conveniousuario c"),
    @NamedQuery(name = "Conveniousuario.findByCONVId", query = "SELECT c FROM Conveniousuario c WHERE c.conveniousuarioPK.cONVId = :cONVId"),
    @NamedQuery(name = "Conveniousuario.findByUSRId", query = "SELECT c FROM Conveniousuario c WHERE c.conveniousuarioPK.uSRId = :uSRId")})
public class Conveniousuario implements Serializable {
    private static final long serialVersionUID = -1L;
    @EmbeddedId
    protected ConveniousuarioPK conveniousuarioPK;

    public Conveniousuario() {
    }

    public Conveniousuario(ConveniousuarioPK conveniousuarioPK) {
        this.conveniousuarioPK = conveniousuarioPK;
    }

    public Conveniousuario(int cONVId, String uSRId) {
        this.conveniousuarioPK = new ConveniousuarioPK(cONVId, uSRId);
    }

    public ConveniousuarioPK getConveniousuarioPK() {
        return conveniousuarioPK;
    }

    public void setConveniousuarioPK(ConveniousuarioPK conveniousuarioPK) {
        this.conveniousuarioPK = conveniousuarioPK;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (conveniousuarioPK != null ? conveniousuarioPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Conveniousuario)) {
            return false;
        }
        Conveniousuario other = (Conveniousuario) object;
        if ((this.conveniousuarioPK == null && other.conveniousuarioPK != null) || (this.conveniousuarioPK != null && !this.conveniousuarioPK.equals(other.conveniousuarioPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ani.Conveniousuario[ conveniousuarioPK=" + conveniousuarioPK + " ]";
    }
    
}
