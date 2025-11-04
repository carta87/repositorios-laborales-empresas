/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 *
 * @author LEONARDO HERRERA
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "actoLibroVarios")
@NamedQueries({
    @NamedQuery(name = "ActoLibroVarios.findAll", query = "SELECT a FROM ActoLibroVarios a order by a.codActo"),
    @NamedQuery(name = "ActoLibroVarios.findByCodActo", query = "SELECT a FROM ActoLibroVarios a WHERE a.codActo = :codActo"),
    @NamedQuery(name = "ActoLibroVarios.findByDescripcion", query = "SELECT a FROM ActoLibroVarios a WHERE a.descripcion = :descripcion")})
public class ActoLibroVarios implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "codActo")
    private Integer codActo;
    @Basic(optional = false)
    @Column(name = "descripcion")
    private String descripcion;

    public ActoLibroVarios() {
    }

    public ActoLibroVarios(Integer codActo) {
        this.codActo = codActo;
    }

    public ActoLibroVarios(Integer codActo, String descripcion) {
        this.codActo = codActo;
        this.descripcion = descripcion;
    }

    public Integer getCodActo() {
        return codActo;
    }

    public void setCodActo(Integer codActo) {
        this.codActo = codActo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codActo != null ? codActo.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ActoLibroVarios)) {
            return false;
        }
        ActoLibroVarios other = (ActoLibroVarios) object;
        if ((this.codActo == null && other.codActo != null) || (this.codActo != null && !this.codActo.equals(other.codActo))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Actolibrovarios[ codActo=" + codActo + " ]";
    }
    
}
