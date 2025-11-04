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
 * <p>Fecha de Creación: 29/04/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Embeddable
public class FormularioBloquesPresentadosPK implements Serializable {
    @Basic(optional = false)
    @Column(name = "idFormularioEvento")
    private int idFormularioEvento;
    
    @Basic(optional = false)
    @Column(name = "dato")
    private String dato;
    
    @Basic(optional = false)
    @Column(name = "bloque")
    private String bloque;
    
    @Basic(optional = false)
    @Column(name = "formulario")
    private int formulario;

    public FormularioBloquesPresentadosPK() {
    }

    public FormularioBloquesPresentadosPK(int idFormularioEvento, String dato, String bloque, int formulario) {
        this.idFormularioEvento = idFormularioEvento;
        this.dato = dato;
        this.bloque = bloque;
        this.formulario = formulario;
    }

    public int getIdFormularioEvento() {
        return idFormularioEvento;
    }

    public void setIdFormularioEvento(int idFormularioEvento) {
        this.idFormularioEvento = idFormularioEvento;
    }

    public String getDato() {
        return dato;
    }

    public void setDato(String dato) {
        this.dato = dato;
    }

    public String getBloque() {
        return bloque;
    }

    public void setBloque(String bloque) {
        this.bloque = bloque;
    }

    public int getFormulario() {
        return formulario;
    }

    public void setFormulario(int formulario) {
        this.formulario = formulario;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) idFormularioEvento;
        hash += (dato != null ? dato.hashCode() : 0);
        hash += (bloque != null ? bloque.hashCode() : 0);
        hash += (int) formulario;
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof FormularioBloquesPresentadosPK)) {
            return false;
        }
        FormularioBloquesPresentadosPK other = (FormularioBloquesPresentadosPK) object;
        if (this.idFormularioEvento != other.idFormularioEvento) {
            return false;
        }
        if ((this.dato == null && other.dato != null) || (this.dato != null && !this.dato.equals(other.dato))) {
            return false;
        }
        if ((this.bloque == null && other.bloque != null) || (this.bloque != null && !this.bloque.equals(other.bloque))) {
            return false;
        }
        if (this.formulario != other.formulario) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.FormularioBloquesPresentadosPK[ idFormularioEvento=" + idFormularioEvento + ", dato=" + dato + ", bloque=" + bloque + ", formulario=" + formulario + " ]";
    }

}
