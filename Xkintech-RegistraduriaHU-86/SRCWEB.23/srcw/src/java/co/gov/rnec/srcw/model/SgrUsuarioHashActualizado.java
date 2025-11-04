/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * Clase modelo de la tabla SGR_USUARIO_HASH_ACTUALIZADO
 * 
 * @author Jose Polo - 01-10-2018
 */
@Entity
@Table(name = "SGR_USUARIO_HASH_ACTUALIZADO")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SgrUsuarioHashActualizado.findAll", query = "SELECT s FROM SgrUsuarioHashActualizado s")
    , @NamedQuery(name = "SgrUsuarioHashActualizado.findByLoginUsuario", query = "SELECT s FROM SgrUsuarioHashActualizado s WHERE s.sgrUsuarioHashActualizadoPK.loginUsuario = :loginUsuario")
    , @NamedQuery(name = "SgrUsuarioHashActualizado.findByFechaActualizacion", query = "SELECT s FROM SgrUsuarioHashActualizado s WHERE s.sgrUsuarioHashActualizadoPK.fechaActualizacion = :fechaActualizacion")})
public class SgrUsuarioHashActualizado implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected SgrUsuarioHashActualizadoPK sgrUsuarioHashActualizadoPK;

    public SgrUsuarioHashActualizado() {
    }

    public SgrUsuarioHashActualizado(SgrUsuarioHashActualizadoPK sgrUsuarioHashActualizadoPK) {
        this.sgrUsuarioHashActualizadoPK = sgrUsuarioHashActualizadoPK;
    }

    public SgrUsuarioHashActualizado(String loginUsuario, Date fechaActualizacion) {
        this.sgrUsuarioHashActualizadoPK = new SgrUsuarioHashActualizadoPK(loginUsuario, fechaActualizacion);
    }

    public SgrUsuarioHashActualizadoPK getSgrUsuarioHashActualizadoPK() {
        return sgrUsuarioHashActualizadoPK;
    }

    public void setSgrUsuarioHashActualizadoPK(SgrUsuarioHashActualizadoPK sgrUsuarioHashActualizadoPK) {
        this.sgrUsuarioHashActualizadoPK = sgrUsuarioHashActualizadoPK;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (sgrUsuarioHashActualizadoPK != null ? sgrUsuarioHashActualizadoPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SgrUsuarioHashActualizado)) {
            return false;
        }
        SgrUsuarioHashActualizado other = (SgrUsuarioHashActualizado) object;
        if ((this.sgrUsuarioHashActualizadoPK == null && other.sgrUsuarioHashActualizadoPK != null) || (this.sgrUsuarioHashActualizadoPK != null && !this.sgrUsuarioHashActualizadoPK.equals(other.sgrUsuarioHashActualizadoPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.SgrUsuarioHashActualizado[ sgrUsuarioHashActualizadoPK=" + sgrUsuarioHashActualizadoPK + " ]";
    }
    
}
