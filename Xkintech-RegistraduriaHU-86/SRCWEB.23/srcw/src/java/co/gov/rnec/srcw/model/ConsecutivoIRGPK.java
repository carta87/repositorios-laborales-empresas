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
public class ConsecutivoIRGPK implements Serializable {
    @Basic(optional = false)
    @Column(name = "tipoOficina")
    private String tipoOficina;
    @Basic(optional = false)
    @Column(name = "tipoRegistro")
    private String tipoRegistro;

    public ConsecutivoIRGPK() {
    }

    public ConsecutivoIRGPK(String tipoOficina, String tipoRegistro) {
        this.tipoOficina = tipoOficina;
        this.tipoRegistro = tipoRegistro;
    }

    public String getTipoOficina() {
        return tipoOficina;
    }

    public void setTipoOficina(String tipoOficina) {
        this.tipoOficina = tipoOficina;
    }

    public String getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (tipoOficina != null ? tipoOficina.hashCode() : 0);
        hash += (tipoRegistro != null ? tipoRegistro.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ConsecutivoIRGPK)) {
            return false;
        }
        ConsecutivoIRGPK other = (ConsecutivoIRGPK) object;
        if ((this.tipoOficina == null && other.tipoOficina != null) || (this.tipoOficina != null && !this.tipoOficina.equals(other.tipoOficina))) {
            return false;
        }
        if ((this.tipoRegistro == null && other.tipoRegistro != null) || (this.tipoRegistro != null && !this.tipoRegistro.equals(other.tipoRegistro))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ConsecutivoIRGPK[ tipoOficina=" + tipoOficina + ", tipoRegistro=" + tipoRegistro + " ]";
    }
    
}
