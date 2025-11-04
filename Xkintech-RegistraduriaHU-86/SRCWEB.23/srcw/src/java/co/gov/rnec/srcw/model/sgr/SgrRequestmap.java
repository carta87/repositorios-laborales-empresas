/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.sgr;

import java.io.Serializable;
import javax.persistence.Basic;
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
import javax.persistence.Table;

/**
 * Clase modelo de la tabla {@code SGR_REQUESTMAP}
 * @author José Polo - 16/10/2018
 */
@Entity
@Table(name = "SGR_REQUESTMAP")
@NamedQueries({
    @NamedQuery(name = "SgrRequestmap.findAll", query = "SELECT s FROM SgrRequestmap s")})
public class SgrRequestmap implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Id")
    private Integer id;
    
    @Basic(optional = false)
    @Column(name = "Url")
    private String url;

    @JoinColumn(name = "IdRol", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrRolesSistema idRol;
    
    public SgrRequestmap() {
    }

    public SgrRequestmap(Integer id) {
        this.id = id;
    }

    public SgrRequestmap(Integer id, String url) {
        this.id = id;
        this.url = url;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
    
    public SgrRolesSistema getIdRol() {
        return idRol;
    }

    public void setIdRol(SgrRolesSistema idRol) {
        this.idRol = idRol;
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
        if (!(object instanceof SgrRequestmap)) {
            return false;
        }
        SgrRequestmap other = (SgrRequestmap) object;
        if ((this.id == null && other.getId() != null) || (this.id != null && !this.id.equals(other.getId()))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.SgrRequestmap[ id=" + id + " ]";
    }
    
}
