/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.sgr;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Set;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 * Clase modelo de la tabla SGR_ROLES_SISTEMA.
 * 
 * <p>Fecha de creación: 2018-09-19.</p>
 * 
 * @author Leonardo Reyes.
 */
@Entity
@Table(name = "SGR_ROLES_SISTEMA")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SgrRolesSistema.findAll", query = "SELECT s FROM SgrRolesSistema s")
    , @NamedQuery(name = "SgrRolesSistema.findById", query = "SELECT s FROM SgrRolesSistema s WHERE s.id = :id")
    , @NamedQuery(name = "SgrRolesSistema.findByDescripcion", query = "SELECT s FROM SgrRolesSistema s WHERE s.descripcion = :descripcion")
    , @NamedQuery(name = "SgrRolesSistema.findByNombre", query = "SELECT s FROM SgrRolesSistema s WHERE s.nombre = :nombre")
    , @NamedQuery(name = "SgrRolesSistema.findByFchCreacion", query = "SELECT s FROM SgrRolesSistema s WHERE s.fechaCreacion = :fechaCreacion")
    , @NamedQuery(name = "SgrRolesSistema.findByFchModificacion", query = "SELECT s FROM SgrRolesSistema s WHERE s.fechaModificacion = :fechaModificacion")
    , @NamedQuery(name = "SgrRolesSistema.findByNroModificaciones", query = "SELECT s FROM SgrRolesSistema s WHERE s.numeroModificaciones = :numeroModificaciones")})
public class SgrRolesSistema implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** Identificador del rol de Sistema. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Id")
    private Long id;
    
    /** Codigo del grupo. */
    @Column(name = "Codigo")
    private String codigo;
    
    /** Descripción del rol del sistema. */
    @Basic(optional = false)
    @Column(name = "Descripcion")
    private String descripcion;
    
    /** Nombre del rol de sistema. */
    @Basic(optional = false)
    @Column(name = "Nombre")
    private String nombre;
    
    /** Auditoría: Fecha de creación del registro. */
    @Basic(optional = false)
    @Column(name = "FchCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCreacion;
    
    /** Auditoría: Fecha de Modificación del registro. */
    @Basic(optional = false)
    @Column(name = "FchModificacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaModificacion;
    
    /** Auditoría: Cantidad de modificaciones realizadas al registro. */
    @Basic(optional = false)
    @Column(name = "NroModificaciones")
    private long numeroModificaciones;
    
    /** Identificador de Estado. */
    @JoinColumn(name = "IdEstado", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrCatalogo idEstado;
    
    /** Identificador de la opcion de menu. */
    @JoinColumn(name = "IdOpcionMenu", referencedColumnName = "Id")
    @ManyToOne(fetch = FetchType.LAZY)
    private SgrOpcionMenu idOpcionMenu;
    
    /** Identificador del perfil. */
    @JoinColumn(name = "IdPerfil", referencedColumnName = "Id")
    @ManyToOne(fetch = FetchType.LAZY)
    private SgrPerfil idPerfil1;
    
    /** Auditoría: Identificador de usuario que crea el registro. */
    @JoinColumn(name = "IdUsuarioCreacion", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuarioCreacion;
    
    /** Auditoría: Identificacdor de usuario que modifica el registro. */
    @JoinColumn(name = "IdUsuarioModificacion", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuarioModificacion;
    
    /** Listado de grupos asociados. */
    @ManyToMany(mappedBy = "sgrRolesSistemaList", fetch = FetchType.LAZY)
    private Set<SgrGrupo> sgrGrupoList;
    
    /** Listado de usuarios asociados. */
    @ManyToMany(mappedBy = "sgrRolesSistemaList", fetch = FetchType.LAZY)
    private Set<SgrUsuario> sgrUsuarioRoles;
    
    /**
     * Listado de las auditorias de roles.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idRol", fetch = FetchType.LAZY)
    private List<AuditoriaRoles> auditoriaRolesCollection;
    
    /**
     * Método constructor vacío.
     */
    public SgrRolesSistema() {
    }

    /**
     * Método constructor que recibe el identificador del rol de sistema.
     * @param id: Auditoría: Identificacdor de usuario que modifica el registro.
     */
    public SgrRolesSistema(Long id) {
        this.id = id;
    }

    /**
     * Método constructor que recibe los atributos de la clase.
     * @param id: Auditoría: Identificacdor de usuario que modifica el registro.
     * @param descripcion: Descripción del rol del sistema.
     * @param nombre: Nombre del rol de sistema.
     * @param fchCreacion: Auditoría: Fecha de creación del registro.
     * @param fchModificacion: Auditoría: Fecha de Modificación del registro.
     * @param nroModificaciones: Auditoría: Cantidad de modificaciones realizadas al registro.
     */
    public SgrRolesSistema(Long id, String descripcion, String nombre, Date fchCreacion, Date fchModificacion, long nroModificaciones) {
        this.id = id;
        this.descripcion = descripcion;
        this.nombre = nombre;
        this.fechaCreacion = fchCreacion;
        this.fechaModificacion = fchModificacion;
        this.numeroModificaciones = nroModificaciones;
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Date getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(Date fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public long getNumeroModificaciones() {
        return numeroModificaciones;
    }

    public void setNumeroModificaciones(long numeroModificaciones) {
        this.numeroModificaciones = numeroModificaciones;
    }

    @XmlTransient
    public Set<SgrGrupo> getSgrGrupoList() {
        return sgrGrupoList;
    }

    public void setSgrGrupoList(Set<SgrGrupo> sgrGrupoList) {
        this.sgrGrupoList = sgrGrupoList;
    }

    @XmlTransient
    public Set<SgrUsuario> getSgrUsuarioRoles() {
        return sgrUsuarioRoles;
    }

    public void setSgrUsuarioRoles(Set<SgrUsuario> sgrUsuarioRoles) {
        this.sgrUsuarioRoles = sgrUsuarioRoles;
    }

    public SgrCatalogo getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(SgrCatalogo idEstado) {
        this.idEstado = idEstado;
    }
    
    public SgrOpcionMenu getIdOpcionMenu() {
        return idOpcionMenu;
    }

    public void setIdOpcionMenu(SgrOpcionMenu idOpcionMenu) {
        this.idOpcionMenu = idOpcionMenu;
    }

    public SgrPerfil getIdPerfil1() {
        return idPerfil1;
    }

    public void setIdPerfil1(SgrPerfil idPerfil1) {
        this.idPerfil1 = idPerfil1;
    }

    public SgrUsuario getIdUsuarioCreacion() {
        return idUsuarioCreacion;
    }

    public void setIdUsuarioCreacion(SgrUsuario idUsuarioCreacion) {
        this.idUsuarioCreacion = idUsuarioCreacion;
    }

    public SgrUsuario getIdUsuarioModificacion() {
        return idUsuarioModificacion;
    }

    public void setIdUsuarioModificacion(SgrUsuario idUsuarioModificacion) {
        this.idUsuarioModificacion = idUsuarioModificacion;
    }

    @XmlTransient
    public List<AuditoriaRoles> getAuditoriaRolesCollection() {
        return auditoriaRolesCollection;
    }

    public void setAuditoriaRolesCollection(List<AuditoriaRoles> auditoriaRolesCollection) {
        this.auditoriaRolesCollection = auditoriaRolesCollection;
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
        if (!(object instanceof SgrRolesSistema)) {
            return false;
        }
        SgrRolesSistema other = (SgrRolesSistema) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.SgrRolesSistema[ id=" + id + " ]";
    }
    
}
