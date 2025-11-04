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
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * <p>
 *
 * <br>
 * Fecha de Creación: 19/04/2013
 * </p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "tipoOficina")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "TipoOficina.findAll", query = "SELECT t FROM TipoOficina t"),
    @NamedQuery(name = "TipoOficina.findByTipoOficina", query = "SELECT t FROM TipoOficina t WHERE t.tipoOficina = :tipoOficina"),
    @NamedQuery(name = "TipoOficina.findByMultipleTipoOficina", query = "SELECT t FROM TipoOficina t WHERE t.tipoOficina IN (:tiposOficina)"),
    @NamedQuery(name = "TipoOficina.findByDescripcion", query = "SELECT t FROM TipoOficina t WHERE t.descripcion = :descripcion")
})
public class TipoOficina implements Serializable {
    private static final long serialVersionUID = 11000013L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "tipoOficina")
    private String tipoOficina;
    
    @Basic(optional = false)
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "tipoOficina", fetch = FetchType.LAZY)
    private List<Oficina> oficinaList;
    
    @OneToMany(mappedBy = "tipoOficina", fetch = FetchType.LAZY)
    private List<RDDiligenciaAntecedente> oficinaList2;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tipoOficina1", fetch = FetchType.LAZY)
    private List<ConsecutivoIRG> consecutivoIRGList;
    
    public List<RDDiligenciaAntecedente> getOficinaList2() {
        return oficinaList2;
    }
    
    public void setOficinaList2(List<RDDiligenciaAntecedente> oficinaList2) {
        this.oficinaList2 = oficinaList2;
    }

    public TipoOficina() {
    }

    public TipoOficina(String tipoOficina) {
        this.tipoOficina = tipoOficina;
    }

    public TipoOficina(String tipoOficina, String descripcion) {
        this.tipoOficina = tipoOficina;
        this.descripcion = descripcion;
    }

    public String getTipoOficina() {
        return tipoOficina;
    }

    public void setTipoOficina(String tipoOficina) {
        this.tipoOficina = tipoOficina;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @XmlTransient
    public List<Oficina> getOficinaList() {
        return oficinaList;
    }

    public void setOficinaList(List<Oficina> oficinaList) {
        this.oficinaList = oficinaList;
    }
    
    @XmlTransient
    public List<ConsecutivoIRG> getConsecutivoIRGList() {
        return consecutivoIRGList;
    }

    public void setConsecutivoIRGList(List<ConsecutivoIRG> consecutivoIRGList) {
        this.consecutivoIRGList = consecutivoIRGList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (tipoOficina != null ? tipoOficina.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof TipoOficina)) {
            return false;
        }
        TipoOficina other = (TipoOficina) object;
        if ((this.tipoOficina == null && other.tipoOficina != null) || (this.tipoOficina != null && !this.tipoOficina.equals(other.tipoOficina))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.TipoOficina[ tipoOficina=" + tipoOficina + " ]";
    }
}
