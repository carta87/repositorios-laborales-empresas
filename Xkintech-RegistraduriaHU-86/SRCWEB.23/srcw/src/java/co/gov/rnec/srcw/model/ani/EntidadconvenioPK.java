/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 *
 * @author root
 */
@Embeddable
public class EntidadconvenioPK implements Serializable {
    @Basic(optional = false)
    @Column(name = "ENTCId")
    private int eNTCId;
    @Basic(optional = false)
    @Column(name = "ENTCTipoEntidad")
    private String eNTCTipoEntidad;

    public EntidadconvenioPK() {
    }

    public EntidadconvenioPK(int eNTCId, String eNTCTipoEntidad) {
        this.eNTCId = eNTCId;
        this.eNTCTipoEntidad = eNTCTipoEntidad;
    }

    public int getENTCId() {
        return eNTCId;
    }

    public void setENTCId(int eNTCId) {
        this.eNTCId = eNTCId;
    }

    public String getENTCTipoEntidad() {
        return eNTCTipoEntidad;
    }

    public void setENTCTipoEntidad(String eNTCTipoEntidad) {
        this.eNTCTipoEntidad = eNTCTipoEntidad;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) eNTCId;
        hash += (eNTCTipoEntidad != null ? eNTCTipoEntidad.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof EntidadconvenioPK)) {
            return false;
        }
        EntidadconvenioPK other = (EntidadconvenioPK) object;
        if (this.eNTCId != other.eNTCId) {
            return false;
        }
        if ((this.eNTCTipoEntidad == null && other.eNTCTipoEntidad != null) || (this.eNTCTipoEntidad != null && !this.eNTCTipoEntidad.equals(other.eNTCTipoEntidad))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ani.EntidadconvenioPK[ eNTCId=" + eNTCId + ", eNTCTipoEntidad=" + eNTCTipoEntidad + " ]";
    }
    
}
