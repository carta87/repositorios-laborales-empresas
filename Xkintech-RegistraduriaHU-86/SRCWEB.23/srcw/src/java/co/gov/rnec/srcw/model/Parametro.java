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
import javax.persistence.Lob;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Clase modelo de la tabla parametro.
 * <p>Fecha de Creación: 2015-12-02.</p>
 * 
 * <p>Modificacion</p>
 * 
 * <p>
 * Se cambia la clase para que mapee la tabla SIRCANI_PARAMETRO
 * </p>
 * <p>Jose Polo - 17/10/2018</p>
 * 
 * @author Leonardo Reyes.
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "SIRCANI_PARAMETRO")
@NamedQueries({
    @NamedQuery(name = "Parametro.findById", query = "SELECT p FROM Parametro p WHERE p.id IN (:listId) ")
})
public class Parametro implements Serializable {

    @Basic(optional = false)
    @Column(name = "editable")
    private boolean editable;
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "ID")
    private Integer id;
    
    @Lob
    @Column(name = "descripcion")
    private String descripcion;
    
    @Lob
    @Column(name = "valor")
    private String valor;
    
    public Parametro() {
    }
    
    public Parametro(Integer id) {
        this.id = id;
    }
    
    public Parametro(Integer id, String valor, String descripcion) {
        this.id = id;
        this.valor = valor;
        this.descripcion = descripcion;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getValor() {
        return valor;
    }
    
    public void setValor(String valor) {
        this.valor = valor;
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
        if (!(object instanceof Parametro)) {
            return false;
        }
        Parametro other = (Parametro) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.ani.Parametro[ id=" + id + " ]";
    }

    public Parametro(Integer id, boolean editable) {
        this.id = id;
        this.editable = editable;
    }

    public boolean getEditable() {
        return editable;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
    }
}
