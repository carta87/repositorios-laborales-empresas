/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.sgr;

import java.io.Serializable;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 * Clase modelo de la tabla SGR_PERFIL.
 * 
 * <p>Fecha de creación: 2018-09-19.</p>
 * 
 * @author Leonardo Reyes.
 */
@Entity
@Table(name = "SGR_PERFIL")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SgrPerfil.findAll", query = "SELECT s FROM SgrPerfil s")
    , @NamedQuery(name = "SgrPerfil.findById", query = "SELECT s FROM SgrPerfil s WHERE s.id = :id")
    , @NamedQuery(name = "SgrPerfil.findByNombre", query = "SELECT s FROM SgrPerfil s WHERE s.nombre = :nombre")})
public class SgrPerfil implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** Identificador de los perfiles del sistema. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Id")
    private Long id;
    
    /** Codigo del grupo. */
    @Column(name = "Codigo")
    private String codigo;
    
    /** Descripcion del tipo de Perfil. */
    @Basic(optional = false)
    @Column(name = "Nombre")
    private String nombre;
    
    /** Listado de roles asociados. */
    @OneToMany(mappedBy = "idPerfil1", fetch = FetchType.LAZY)
    private List<SgrRolesSistema> sgrRolesSistemaList;

    public SgrPerfil() {
    }

    public SgrPerfil(Long id) {
        this.id = id;
    }

    public SgrPerfil(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
    
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @XmlTransient
    public List<SgrRolesSistema> getSgrRolesSistemaList() {
        return sgrRolesSistemaList;
    }

    public void setSgrRolesSistemaList(List<SgrRolesSistema> sgrRolesSistemaList) {
        this.sgrRolesSistemaList = sgrRolesSistemaList;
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
        if (!(object instanceof SgrPerfil)) {
            return false;
        }
        SgrPerfil other = (SgrPerfil) object;
        if ((this.id == null && other.getId() != null) || (this.id != null && !this.id.equals(other.getId()))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.SgrPerfil[ id=" + id + " ]";
    }
    
}
