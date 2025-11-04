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
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author user
 */
@Entity
@Table(name = "banco")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Banco.findAll", query = "SELECT b FROM Banco b"),
    @NamedQuery(name = "Banco.findById", query = "SELECT b FROM Banco b WHERE b.id = :id"),
    @NamedQuery(name = "Banco.findByNombre", query = "SELECT b FROM Banco b WHERE b.nombre = :nombre"),
    @NamedQuery(name = "Banco.findByDigPINMin", query = "SELECT b FROM Banco b WHERE b.digPINMin = :digPINMin"),
    @NamedQuery(name = "Banco.findByDigPINMax", query = "SELECT b FROM Banco b WHERE b.digPINMax = :digPINMax")
})
public class Banco implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Long id;
    
    @Basic(optional = false)
    @Column(name = "nombre")
    private String nombre;
    
    @Basic(optional = false)
    @Column(name = "digPINMin")
    private int digPINMin;
    
    @Basic(optional = false)
    @Column(name = "digPINMax")
    private int digPINMax;
    
    public Banco() {
    }
    
    public Banco(Long id) {
        this.id = id;
    }
    
    public Banco(Long id, String nombre, int digPINMin, int digPINMax) {
        this.id = id;
        this.nombre = nombre;
        this.digPINMin = digPINMin;
        this.digPINMax = digPINMax;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public int getDigPINMin() {
        return digPINMin;
    }
    
    public void setDigPINMin(int digPINMin) {
        this.digPINMin = digPINMin;
    }
    
    public int getDigPINMax() {
        return digPINMax;
    }
    
    public void setDigPINMax(int digPINMax) {
        this.digPINMax = digPINMax;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Banco)) {
            return false;
        }
        Banco other = (Banco) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.Banco[ id=" + id + " ]";
    }
}
