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
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Desarrollo
 */
@Entity
@Table(name = "oficinaAntiguo")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Oficinaantiguo.findAll", query = "SELECT o FROM Oficinaantiguo o"),
    @NamedQuery(name = "Oficinaantiguo.findByCodOficina", query = "SELECT o FROM Oficinaantiguo o WHERE o.codOficina = :codOficina"),
    @NamedQuery(name = "Oficinaantiguo.findByDescripcion", query = "SELECT o FROM Oficinaantiguo o WHERE o.descripcion = :descripcion"),
    @NamedQuery(name = "Oficinaantiguo.findByCodOficinaE", query = "SELECT o FROM Oficinaantiguo o WHERE o.codOficinaE = :codOficinaE")})
public class Oficinaantiguo implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "codOficina")
    private String codOficina;
    @Column(name = "descripcion")
    private String descripcion;
    @Basic(optional = false)
    @Column(name = "codOficinaE")
    private String codOficinaE;

    public Oficinaantiguo() {
    }

    public Oficinaantiguo(String codOficina) {
        this.codOficina = codOficina;
    }

    public Oficinaantiguo(String codOficina, String codOficinaE) {
        this.codOficina = codOficina;
        this.codOficinaE = codOficinaE;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCodOficinaE() {
        return codOficinaE;
    }

    public void setCodOficinaE(String codOficinaE) {
        this.codOficinaE = codOficinaE;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (codOficina != null ? codOficina.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Oficinaantiguo)) {
            return false;
        }
        Oficinaantiguo other = (Oficinaantiguo) object;
        if ((this.codOficina == null && other.codOficina != null) || (this.codOficina != null && !this.codOficina.equals(other.codOficina))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Oficinaantiguo[ codOficina=" + codOficina + " ]";
    }
    
}
