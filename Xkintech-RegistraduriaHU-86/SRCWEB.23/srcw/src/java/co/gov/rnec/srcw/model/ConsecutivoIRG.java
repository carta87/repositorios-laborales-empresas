/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author IDSYSTEM
 */
@Entity
@Table(name = "consecutivoIRG")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ConsecutivoIRG.findAll", query = "SELECT c FROM ConsecutivoIRG c"),
    @NamedQuery(name = "ConsecutivoIRG.findByTipoOficina", query = "SELECT c FROM ConsecutivoIRG c WHERE c.consecutivoIRGPK.tipoOficina = :tipoOficina"),
    @NamedQuery(name = "ConsecutivoIRG.findByTipoRegistro", query = "SELECT c FROM ConsecutivoIRG c WHERE c.consecutivoIRGPK.tipoRegistro = :tipoRegistro"),
    @NamedQuery(name = "ConsecutivoIRG.findByTipoRegistroOficina", query = "SELECT c FROM ConsecutivoIRG c WHERE c.consecutivoIRGPK.tipoRegistro = :tipoRegistro AND c.consecutivoIRGPK.tipoOficina = :tipoOficina"),
    @NamedQuery(name = "ConsecutivoIRG.findByConsecutivoCreacion", query = "SELECT c FROM ConsecutivoIRG c WHERE c.consecutivoCreacion = :consecutivoCreacion"),
    @NamedQuery(name = "ConsecutivoIRG.findByConsecutivoModificacion", query = "SELECT c FROM ConsecutivoIRG c WHERE c.consecutivoModificacion = :consecutivoModificacion")})
public class ConsecutivoIRG implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @EmbeddedId
    protected ConsecutivoIRGPK consecutivoIRGPK;
    
    @Column(name = "consecutivoCreacion")
    private Integer consecutivoCreacion;
    
    @Column(name = "consecutivoModificacion")
    private Integer consecutivoModificacion;
    
    @JoinColumn(name = "tipoOficina", referencedColumnName = "tipoOficina", insertable = false, updatable = false)
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private TipoOficina tipoOficina1;

    public ConsecutivoIRG() {
    }

    public ConsecutivoIRG(ConsecutivoIRGPK consecutivoIRGPK) {
        this.consecutivoIRGPK = consecutivoIRGPK;
    }

    public ConsecutivoIRG(String tipoOficina, String tipoRegistro) {
        this.consecutivoIRGPK = new ConsecutivoIRGPK(tipoOficina, tipoRegistro);
    }

    public ConsecutivoIRGPK getConsecutivoIRGPK() {
        return consecutivoIRGPK;
    }

    public void setConsecutivoIRGPK(ConsecutivoIRGPK consecutivoIRGPK) {
        this.consecutivoIRGPK = consecutivoIRGPK;
    }

    public Integer getConsecutivoCreacion() {
        return consecutivoCreacion;
    }

    public void setConsecutivoCreacion(Integer consecutivoCreacion) {
        this.consecutivoCreacion = consecutivoCreacion;
    }

    public Integer getConsecutivoModificacion() {
        return consecutivoModificacion;
    }

    public void setConsecutivoModificacion(Integer consecutivoModificacion) {
        this.consecutivoModificacion = consecutivoModificacion;
    }

    public TipoOficina getTipoOficina1() {
        return tipoOficina1;
    }

    public void setTipoOficina1(TipoOficina tipoOficina1) {
        this.tipoOficina1 = tipoOficina1;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (consecutivoIRGPK != null ? consecutivoIRGPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ConsecutivoIRG)) {
            return false;
        }
        ConsecutivoIRG other = (ConsecutivoIRG) object;
        if ((this.consecutivoIRGPK == null && other.consecutivoIRGPK != null) || (this.consecutivoIRGPK != null && !this.consecutivoIRGPK.equals(other.consecutivoIRGPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ConsecutivoIRG[ consecutivoIRGPK=" + consecutivoIRGPK + " ]";
    }
    
}
