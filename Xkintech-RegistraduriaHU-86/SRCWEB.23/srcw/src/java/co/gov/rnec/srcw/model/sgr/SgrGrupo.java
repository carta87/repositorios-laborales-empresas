/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.sgr;

import co.gov.rnec.srcw.model.HorarioIngreso;
import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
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
import javax.persistence.JoinTable;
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
 * Clase modelo de la tabla SGR_GRUPO.
 * 
 * <p>Fecha de creación: 2018-09-19.</p>
 * 
 * @author Leonardo Reyes.
 */
@Entity
@Table(name = "SGR_GRUPO")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SgrGrupo.findAll", query = "SELECT s FROM SgrGrupo s")
    , @NamedQuery(name = "SgrGrupo.findById", query = "SELECT s FROM SgrGrupo s WHERE s.id = :id")
    , @NamedQuery(name = "SgrGrupo.findByNombre", query = "SELECT s FROM SgrGrupo s WHERE s.nombre = :nombre")
    , @NamedQuery(name = "SgrGrupo.findByDescripcion", query = "SELECT s FROM SgrGrupo s WHERE s.descripcion = :descripcion")
    , @NamedQuery(name = "SgrGrupo.findByFchCreacion", query = "SELECT s FROM SgrGrupo s WHERE s.fechaCreacion = :fechaCreacion")
    , @NamedQuery(name = "SgrGrupo.findByFchModificacion", query = "SELECT s FROM SgrGrupo s WHERE s.fechaModificacion = :fechaModificacion")
    , @NamedQuery(name = "SgrGrupo.findByNroModificaciones", query = "SELECT s FROM SgrGrupo s WHERE s.numeroModificaciones = :numeroModificaciones")})
public class SgrGrupo implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** Identificador del grupo. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Id")
    private Long id;
    
    /** Codigo del grupo. */
    @Column(name = "Codigo")
    private String codigo;
    
    /** Nombre del grupo. */
    @Basic(optional = false)
    @Column(name = "Nombre")
    private String nombre;
    
    /** Descripcion del grupo. */
    @Basic(optional = false)
    @Column(name = "Descripcion")
    private String descripcion;
    
    /** Auditoría: Fecha de creación del registro. */
    @Basic(optional = false)
    @Column(name = "FchCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCreacion;
    
    /** Auditoría: Fecha de Modificación del registro. */
    @Basic(optional = true)
    @Column(name = "FchModificacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaModificacion;
    
    /** Auditoría: Cantidad de modificaciones realizadas al registro. */
    @Basic(optional = false)
    @Column(name = "NroModificaciones")
    private long numeroModificaciones;
    
    /** Identificador del estado del grupo. */
    @JoinColumn(name = "IdEstado", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrCatalogo idEstado;
    
    /** Auditoría: Identificador de usuario que crea el registro. */
    @JoinColumn(name = "IdUsuarioCreacion", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuarioCreacion;
    
    /** Auditoría: Identificador de usuario que modifica el registro. */
    @JoinColumn(name = "IdUsuarioModificacion", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuarioModificacion;
    
    /** Identificador del horario de acceso a la aplicacion. */
    @JoinColumn(name = "IdHorario", referencedColumnName = "HOICodigo")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private HorarioIngreso idHorario;
    
    /** Listado de roles asociados. */
    @JoinTable(name = "SGR_GRUPO_ROLSISTEMA", joinColumns = {
        @JoinColumn(name = "IdGrupo", referencedColumnName = "Id")}, inverseJoinColumns = {
        @JoinColumn(name = "IdRolSistema", referencedColumnName = "Id")})
    @ManyToMany(fetch = FetchType.LAZY)
    private Set<SgrRolesSistema> sgrRolesSistemaList;
    
    /** Listado de usuarios asociados. */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idGrupo", fetch = FetchType.LAZY)
    private Set<SgrUsuario> sgrUsuarioList;
    
    /** Listado de auditoria de roles. */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idGrupo", fetch = FetchType.LAZY)
    private Collection<AuditoriaRoles> auditoriaRolesCollection;
    
    /**
     * Método constructor vacío
     */
    public SgrGrupo() {
    }
    
    /**
     * Método constructor que recibe el identificador del grupo
     * @param id: Identificador del grupo.
     */

    public SgrGrupo(Long id) {
        this.id = id;
    }
    
    /**
     * Método constructor que recibe los atributos de la clase.
     * @param id: Identificador del grupo.
     * @param nombre: Nombre del grupo.
     * @param descripcion: Descripcion del grupo.
     * @param fchCreacion: Auditoría: Fecha de creación del registro.
     * @param fchModificacion: Auditoría: Fecha de Modificación del registro.
     * @param nroModificaciones: Auditoría: Cantidad de modificaciones realizadas al registro.
     */

    public SgrGrupo(Long id, String nombre, String descripcion, Date fchCreacion, Date fchModificacion, long nroModificaciones) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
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
    
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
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
    public Set<SgrRolesSistema> getSgrRolesSistemaList() {
        return sgrRolesSistemaList;
    }

    public void setSgrRolesSistemaList(Set<SgrRolesSistema> sgrRolesSistemaList) {
        this.sgrRolesSistemaList = sgrRolesSistemaList;
    }

    @XmlTransient
    public Set<SgrUsuario> getSgrUsuarioList() {
        return sgrUsuarioList;
    }

    public void setSgrUsuarioList(Set<SgrUsuario> sgrUsuarioList) {
        this.sgrUsuarioList = sgrUsuarioList;
    }

    public SgrCatalogo getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(SgrCatalogo idEstado) {
        this.idEstado = idEstado;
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

    public HorarioIngreso getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(HorarioIngreso idHorario) {
        this.idHorario = idHorario;
    }
    
    @XmlTransient
    public Collection<AuditoriaRoles> getAuditoriaRolesCollection() {
        return auditoriaRolesCollection;
    }
    
    public void setAuditoriaRolesCollection(Collection<AuditoriaRoles> auditoriaRolesCollection) {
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
        if (!(object instanceof SgrGrupo)) {
            return false;
        }
        SgrGrupo other = (SgrGrupo) object;
        if ((this.id == null && other.getId() != null) || (this.id != null && !this.id.equals(other.getId()))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.SgrGrupo[ id=" + id + " ]";
    }
}
