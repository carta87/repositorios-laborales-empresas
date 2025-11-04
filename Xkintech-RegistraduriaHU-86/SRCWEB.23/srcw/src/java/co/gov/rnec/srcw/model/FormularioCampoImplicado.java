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
 * <p></p>
 * <p>Fecha de Creación: 26/04/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "formularioCampoImplicado")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "FormularioCampoImplicado.findAll", query = "SELECT f FROM FormularioCampoImplicado f"),
    @NamedQuery(name = "FormularioCampoImplicado.findByIdFormularioEvento", query = "SELECT f FROM FormularioCampoImplicado f WHERE f.formularioCampoImplicadoPK.idFormularioEvento = :idFormularioEvento"),
    @NamedQuery(name = "FormularioCampoImplicado.findByCampo", query = "SELECT f FROM FormularioCampoImplicado f WHERE f.formularioCampoImplicadoPK.campo = :campo"),
    @NamedQuery(name = "FormularioCampoImplicado.findByImplicado", query = "SELECT f FROM FormularioCampoImplicado f WHERE f.implicado = :implicado"),
    @NamedQuery(name = "FormularioCampoImplicado.findByFormulario", query = "SELECT f FROM FormularioCampoImplicado f INNER JOIN f.formularioEvento fe WHERE fe.idItem = :idItem"),
    @NamedQuery(name = "FormularioCampoImplicado.findByEvento", query = "SELECT f FROM FormularioCampoImplicado f INNER JOIN f.formularioEvento fe WHERE fe.tipoRC = :tipoRC AND fe.tipoEventoRCx.codTipoEventoRCx = :tipoEventoRCx")
})
public class FormularioCampoImplicado implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @EmbeddedId
    protected FormularioCampoImplicadoPK formularioCampoImplicadoPK;
    
    @Column(name = "implicado")
    private String implicado;
    
    @JoinColumn(name = "idFormularioEvento", referencedColumnName = "idFormularioEvento", insertable = false, updatable = false)
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private FormularioEvento formularioEvento;

    public FormularioCampoImplicado() {
    }

    public FormularioCampoImplicado(FormularioCampoImplicadoPK formularioCampoImplicadoPK) {
        this.formularioCampoImplicadoPK = formularioCampoImplicadoPK;
    }

    public FormularioCampoImplicado(int idFormularioEvento, String campo) {
        this.formularioCampoImplicadoPK = new FormularioCampoImplicadoPK(idFormularioEvento, campo);
    }

    public FormularioCampoImplicadoPK getFormularioCampoImplicadoPK() {
        return formularioCampoImplicadoPK;
    }

    public void setFormularioCampoImplicadoPK(FormularioCampoImplicadoPK formularioCampoImplicadoPK) {
        this.formularioCampoImplicadoPK = formularioCampoImplicadoPK;
    }

    public String getImplicado() {
        return implicado;
    }

    public void setImplicado(String implicado) {
        this.implicado = implicado;
    }

    public FormularioEvento getFormularioEvento() {
        return formularioEvento;
    }

    public void setFormularioEvento(FormularioEvento formularioEvento) {
        this.formularioEvento = formularioEvento;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (formularioCampoImplicadoPK != null ? formularioCampoImplicadoPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof FormularioCampoImplicado)) {
            return false;
        }
        FormularioCampoImplicado other = (FormularioCampoImplicado) object;
        if ((this.formularioCampoImplicadoPK == null && other.formularioCampoImplicadoPK != null) || (this.formularioCampoImplicadoPK != null && !this.formularioCampoImplicadoPK.equals(other.formularioCampoImplicadoPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.FormularioCampoImplicado[ formularioCampoImplicadoPK=" + formularioCampoImplicadoPK + " ]";
    }

}
