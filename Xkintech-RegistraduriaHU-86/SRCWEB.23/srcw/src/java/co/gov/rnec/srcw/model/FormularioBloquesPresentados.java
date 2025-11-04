/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * <p></p>
 * <p>Fecha de Creación: 29/04/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "formularioBloquesPresentados")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "FormularioBloquesPresentados.findAll", query = "SELECT f FROM FormularioBloquesPresentados f"),
    @NamedQuery(name = "FormularioBloquesPresentados.findByIdFormularioEvento", query = "SELECT f FROM FormularioBloquesPresentados f WHERE f.formularioBloquesPresentadosPK.idFormularioEvento = :idFormularioEvento"),
    @NamedQuery(name = "FormularioBloquesPresentados.findByDato", query = "SELECT f FROM FormularioBloquesPresentados f WHERE f.formularioBloquesPresentadosPK.dato = :dato"),
    @NamedQuery(name = "FormularioBloquesPresentados.findByBloque", query = "SELECT f FROM FormularioBloquesPresentados f WHERE f.formularioBloquesPresentadosPK.bloque = :bloque"),
    @NamedQuery(name = "FormularioBloquesPresentados.findByMostrar", query = "SELECT f FROM FormularioBloquesPresentados f WHERE f.mostrar = :mostrar"),
    @NamedQuery(name = "FormularioBloquesPresentados.findByFormulario", query = "SELECT f FROM FormularioBloquesPresentados f WHERE f.formularioBloquesPresentadosPK.formulario = :formulario AND f.formularioEvento.idItem = :idItem ORDER BY f.mostrar ASC")})
public class FormularioBloquesPresentados implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @EmbeddedId
    protected FormularioBloquesPresentadosPK formularioBloquesPresentadosPK;
    
    @Column(name = "mostrar")
    private Boolean mostrar;
    
    @Lob
    @Column(name = "camposEditables")
    private String camposEditables;
    
    @JoinColumn(name = "idFormularioEvento", referencedColumnName = "idFormularioEvento", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private FormularioEvento formularioEvento;

    public FormularioBloquesPresentados() {
    }

    public FormularioBloquesPresentados(FormularioBloquesPresentadosPK formularioBloquesPresentadosPK) {
        this.formularioBloquesPresentadosPK = formularioBloquesPresentadosPK;
    }

    public FormularioBloquesPresentados(int idFormularioEvento, String dato, String bloque, int formulario) {
        this.formularioBloquesPresentadosPK = new FormularioBloquesPresentadosPK(idFormularioEvento, dato, bloque, formulario);
    }

    public FormularioBloquesPresentadosPK getFormularioBloquesPresentadosPK() {
        return formularioBloquesPresentadosPK;
    }

    public void setFormularioBloquesPresentadosPK(FormularioBloquesPresentadosPK formularioBloquesPresentadosPK) {
        this.formularioBloquesPresentadosPK = formularioBloquesPresentadosPK;
    }

    public Boolean getMostrar() {
        return mostrar;
    }

    public void setMostrar(Boolean mostrar) {
        this.mostrar = mostrar;
    }

    public String getCamposEditables() {
        return camposEditables;
    }

    public void setCamposEditables(String camposEditables) {
        this.camposEditables = camposEditables;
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
        hash += (formularioBloquesPresentadosPK != null ? formularioBloquesPresentadosPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof FormularioBloquesPresentados)) {
            return false;
        }
        FormularioBloquesPresentados other = (FormularioBloquesPresentados) object;
        if ((this.formularioBloquesPresentadosPK == null && other.formularioBloquesPresentadosPK != null) || (this.formularioBloquesPresentadosPK != null && !this.formularioBloquesPresentadosPK.equals(other.formularioBloquesPresentadosPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.FormularioBloquesPresentados[ formularioBloquesPresentadosPK=" + formularioBloquesPresentadosPK + " ]";
    }

}
