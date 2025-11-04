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
 * <p></p>
 * <p>Fecha de Creación: 26/04/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Embeddable
public class FormularioCampoImplicadoPK implements Serializable {
    @Basic(optional = false)
    @Column(name = "idFormularioEvento")
    private int idFormularioEvento;
    
    @Basic(optional = false)
    @Column(name = "campo")
    private String campo;

    public FormularioCampoImplicadoPK() {
    }

    public FormularioCampoImplicadoPK(int idFormularioEvento, String campo) {
        this.idFormularioEvento = idFormularioEvento;
        this.campo = campo;
    }

    public int getIdFormularioEvento() {
        return idFormularioEvento;
    }

    public void setIdFormularioEvento(int idFormularioEvento) {
        this.idFormularioEvento = idFormularioEvento;
    }

    public String getCampo() {
        return campo;
    }

    public void setCampo(String campo) {
        this.campo = campo;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) idFormularioEvento;
        hash += (campo != null ? campo.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof FormularioCampoImplicadoPK)) {
            return false;
        }
        FormularioCampoImplicadoPK other = (FormularioCampoImplicadoPK) object;
        if (this.idFormularioEvento != other.idFormularioEvento) {
            return false;
        }
        if ((this.campo == null && other.campo != null) || (this.campo != null && !this.campo.equals(other.campo))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.FormularioCampoImplicadoPK[ idFormularioEvento=" + idFormularioEvento + ", campo=" + campo + " ]";
    }

}
