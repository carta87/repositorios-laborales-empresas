/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.List;

import javax.persistence.Basic;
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
 * Fecha de Creación: 18/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "implicados")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Implicados.findAll", query = "SELECT i FROM Implicados i"),
    @NamedQuery(name = "Implicados.findByCodImplicados", query = "SELECT i FROM Implicados i WHERE i.codImplicados = :codImplicados"),
    @NamedQuery(name = "Implicados.findByDescripcion", query = "SELECT i FROM Implicados i WHERE i.descripcion = :descripcion")})
public class Implicados implements Serializable, Comparable<Implicados>{
    private static final long serialVersionUID = 11000009L;
    
    @Id
    @Basic(optional = false)
    @Column(name = "codImplicados")
    private String codImplicados;
    
    @Column(name = "descripcion")
    private String descripcion;
    
    @OneToMany(mappedBy = "implicado", fetch = FetchType.LAZY)
    private List<TipoDocRCx> tipoDocRCxList;

    public Implicados() {
    }

    public Implicados(String codImplicados) {
        this.codImplicados = codImplicados;
    }

    public String getCodImplicados() {
        return codImplicados;
    }

    public void setCodImplicados(String codImplicados) {
        this.codImplicados = codImplicados;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @XmlTransient
    public List<TipoDocRCx> getTipoDocRCxList() {
        return tipoDocRCxList;
    }

    public void setTipoDocRCxList(List<TipoDocRCx> tipoDocRCxList) {
        this.tipoDocRCxList = tipoDocRCxList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codImplicados != null ? codImplicados.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Implicados)) {
            return false;
        }
        Implicados other = (Implicados) object;
        if ((this.codImplicados == null && other.codImplicados != null) || (this.codImplicados != null && !this.codImplicados.equals(other.codImplicados))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model..Implicados[ codImplicados=" + codImplicados + " ]";
    }

	@Override
	public int compareTo(Implicados o) {
		// TODO Auto-generated method stub
		return 0;
	}

}
