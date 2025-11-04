/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 * <p></p>
 * <p>Fecha de Creación: 26/04/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Table(name = "formularioEvento")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "FormularioEvento.findAll", query = "SELECT f FROM FormularioEvento f"),
    @NamedQuery(name = "FormularioEvento.findByIdFormularioEvento", query = "SELECT f FROM FormularioEvento f WHERE f.idFormularioEvento = :idFormularioEvento"),
    @NamedQuery(name = "FormularioEvento.findByIdItem", query = "SELECT f FROM FormularioEvento f WHERE f.idItem = :idItem"),
    @NamedQuery(name = "FormularioEvento.findByTipoRC", query = "SELECT f FROM FormularioEvento f WHERE f.tipoRC = :tipoRC"),
    @NamedQuery(name = "FormularioEvento.findTipoRCEnvento", query = "SELECT f FROM FormularioEvento f WHERE f.tipoRC = :tipoRC AND f.tipoEventoRCx.codTipoEventoRCx = :codTipoEventoRCx")
})
public class FormularioEvento implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idFormularioEvento")
    private Integer idFormularioEvento;
    
    @Column(name = "idItem")
    private Integer idItem;
    
    @Column(name = "tipoRC")
    private String tipoRC;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "formularioEvento", fetch = FetchType.LAZY)
    private List<FormularioBloquesPresentados> formularioBloquesPresentadosList;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "formularioEvento", fetch = FetchType.LAZY)
    private List<FormularioCampoImplicado> formularioCampoImplicadoList;
    
    @JoinColumn(name = "tipoEventoRCx", referencedColumnName = "codTipoEventoRCx")
    @ManyToOne(fetch = FetchType.EAGER)
    private TipoEventoRCx tipoEventoRCx;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idFormularioEvento", fetch = FetchType.LAZY)
    private List<FormularioValidaciones> formularioValidacionesList;
    
    public FormularioEvento() {
    }

    public FormularioEvento(Integer idFormularioEvento) {
        this.idFormularioEvento = idFormularioEvento;
    }

    public Integer getIdFormularioEvento() {
        return idFormularioEvento;
    }

    public void setIdFormularioEvento(Integer idFormularioEvento) {
        this.idFormularioEvento = idFormularioEvento;
    }

    public Integer getIdItem() {
        return idItem;
    }

    public void setIdItem(Integer idItem) {
        this.idItem = idItem;
    }

    public String getTipoRC() {
        return tipoRC;
    }

    public void setTipoRC(String tipoRC) {
        this.tipoRC = tipoRC;
    }

    @XmlTransient
    public List<FormularioBloquesPresentados> getFormularioBloquesPresentadosList() {
        return formularioBloquesPresentadosList;
    }

    public void setFormularioBloquesPresentadosList(List<FormularioBloquesPresentados> formularioBloquesPresentadosList) {
        this.formularioBloquesPresentadosList = formularioBloquesPresentadosList;
    }

    @XmlTransient
    public List<FormularioCampoImplicado> getFormularioCampoImplicadoList() {
        return formularioCampoImplicadoList;
    }

    public void setFormularioCampoImplicadoList(List<FormularioCampoImplicado> formularioCampoImplicadoList) {
        this.formularioCampoImplicadoList = formularioCampoImplicadoList;
    }

    public TipoEventoRCx getTipoEventoRCx() {
        return tipoEventoRCx;
    }

    public void setTipoEventoRCx(TipoEventoRCx tipoEventoRCx) {
        this.tipoEventoRCx = tipoEventoRCx;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idFormularioEvento != null ? idFormularioEvento.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof FormularioEvento)) {
            return false;
        }
        FormularioEvento other = (FormularioEvento) object;
        if ((this.idFormularioEvento == null && other.idFormularioEvento != null) || (this.idFormularioEvento != null && !this.idFormularioEvento.equals(other.idFormularioEvento))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.FormularioEvento[ idFormularioEvento=" + idFormularioEvento + " ]";
    }

    @XmlTransient
    public List<FormularioValidaciones> getFormularioValidacionesList() {
        return formularioValidacionesList;
    }

    public void setFormularioValidacionesList(List<FormularioValidaciones> formularioValidacionesList) {
        this.formularioValidacionesList = formularioValidacionesList;
    }

}
