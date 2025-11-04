/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 *
 * Clase que mapea la llave primaria de la tabla SGR_USUARIO_HASH_ACTUALIZADO.
 * 
 * @author Jose Polo - 01-10-2018
 */
@Embeddable
public class SgrUsuarioHashActualizadoPK implements Serializable {

    @Basic(optional = false)
    @Column(name = "login_usuario")
    private String loginUsuario;
    @Basic(optional = false)
    @Column(name = "fecha_actualizacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaActualizacion;

    public SgrUsuarioHashActualizadoPK() {
    }

    public SgrUsuarioHashActualizadoPK(String loginUsuario, Date fechaActualizacion) {
        this.loginUsuario = loginUsuario;
        this.fechaActualizacion = fechaActualizacion;
    }

    public String getLoginUsuario() {
        return loginUsuario;
    }

    public void setLoginUsuario(String loginUsuario) {
        this.loginUsuario = loginUsuario;
    }

    public Date getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Date fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (loginUsuario != null ? loginUsuario.hashCode() : 0);
        hash += (fechaActualizacion != null ? fechaActualizacion.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof SgrUsuarioHashActualizadoPK)) {
            return false;
        }
        SgrUsuarioHashActualizadoPK other = (SgrUsuarioHashActualizadoPK) object;
        if ((this.loginUsuario == null && other.loginUsuario != null) || (this.loginUsuario != null && !this.loginUsuario.equals(other.loginUsuario))) {
            return false;
        }
        if ((this.fechaActualizacion == null && other.fechaActualizacion != null) || (this.fechaActualizacion != null && !this.fechaActualizacion.equals(other.fechaActualizacion))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.SgrUsuarioHashActualizadoPK[ loginUsuario=" + loginUsuario + ", fechaActualizacion=" + fechaActualizacion + " ]";
    }
    
}
