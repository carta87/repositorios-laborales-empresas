/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.sgr;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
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
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 * Clase modelo de la tabla SGR_CATALOGO.
 * 
 * <p>Fecha de creación: 2018-09-19.</p>
 * 
 * @author Leonardo Reyes.
 */
@Entity
@Table(name = "SGR_CATALOGO")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SgrCatalogo.findAll", query = "SELECT s FROM SgrCatalogo s")
    , @NamedQuery(name = "SgrCatalogo.findById", query = "SELECT s FROM SgrCatalogo s WHERE s.id = :id")
    , @NamedQuery(name = "SgrCatalogo.findByCodigo", query = "SELECT s FROM SgrCatalogo s WHERE s.codigo = :codigo")
    , @NamedQuery(name = "SgrCatalogo.findByCodigosPadre", query = "SELECT s FROM SgrCatalogo s JOIN s.idPadre padre WHERE padre.codigo IN (:codigosPadre)")
    , @NamedQuery(name = "SgrCatalogo.findByDescripcion", query = "SELECT s FROM SgrCatalogo s WHERE s.descripcion = :descripcion")
    , @NamedQuery(name = "SgrCatalogo.findByActivo", query = "SELECT s FROM SgrCatalogo s WHERE s.activo = :activo")
    , @NamedQuery(name = "SgrCatalogo.findByFchCreacion", query = "SELECT s FROM SgrCatalogo s WHERE s.fechaCreacion = :fechaCreacion")
    , @NamedQuery(name = "SgrCatalogo.findByFchModificacion", query = "SELECT s FROM SgrCatalogo s WHERE s.fechaModificacion = :fechaModificacion")
    , @NamedQuery(name = "SgrCatalogo.findByNroModificaciones", query = "SELECT s FROM SgrCatalogo s WHERE s.numeroModificaciones = :numeroModificaciones")})
public class SgrCatalogo implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** Identificador del registro Catálogo. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Id")
    private Long id;
    
    /** Código del Negocio. */
    @Basic(optional = false)
    @Column(name = "Codigo")
    private String codigo;
    
    /** Descripcion de la variable. */
    @Basic(optional = false)
    @Column(name = "Descripcion")
    private String descripcion;
    
    /** Estado del registro (0 = inactivo; 1 = activo). */
    @Basic(optional = false)
    @Column(name = "Activo")
    private String activo;
    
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
    
    /** Auditoría: Identificador de usuario que crea el registro. */
    @JoinColumn(name = "IdUsuarioCreacion", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuarioCreacion;
    
    /** Auditoría: Identificador de usuario que modifica el registro. */
    @JoinColumn(name = "IdUsuarioModificacion", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuarioModificacion;
    
    /** Identificador del registro catalogo que agrupa este registro. */
    @JoinColumn(name = "IdPadre", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrCatalogo idPadre;
    
    /** Listado de opciones de menu asociadas. */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idEstado", fetch = FetchType.LAZY)
    private List<SgrOpcionMenu> sgrOpcionMenuList;
    
    /** Listado de grupos asociados. */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idEstado", fetch = FetchType.LAZY)
    private List<SgrGrupo> sgrGrupoList;
    
    /** Listado de usuarios asociados. */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idEstado", fetch = FetchType.LAZY)
    private List<SgrUsuario> sgrUsuarioList;
    
    /** Listado de tipos de cambio asociados. */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idTipoCambio", fetch = FetchType.LAZY)
    private List<SgrCambioClave> sgrCambioClaveList;
    
    /** Listado de roles asociados. */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idEstado", fetch = FetchType.LAZY)
    private List<SgrRolesSistema> sgrRolesSistemaList;
    
    /** Listado de padres asociados. */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idPadre", fetch = FetchType.LAZY)
    private List<SgrCatalogo> sgrCatalogoList;

    /** Listado de las auditorias de roles. */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "operacion", fetch = FetchType.LAZY)
    private List<AuditoriaRoles> auditoriaRolesCollection;
    
    /** Método constructor vacío. */
    public SgrCatalogo() {
    }

    /** 
     * Método constructor que recibe el identificador de un SgrCatalogo
     * @param id: Identificador del registro Catálogo.
     */
    public SgrCatalogo(Long id) {
        this.id = id;
    }
    
    /**
     * Método constructor que recibe el código de un SgrCatalogo
     * @param codigo: Código del Negocio.
     */

    public SgrCatalogo(String codigo) {
        this.codigo = codigo;
    }
    
    /**
     * Método constructor que recibe los atributos de la clase.
     * @param id: Identificador del registro Catálogo.
     * @param codigo: Código del Negocio.
     * @param descripcion: Descripcion de la variable.
     * @param activo: Estado del registro (0 = inactivo; 1 = activo).
     * @param fchCreacion: Auditoría: Fecha de creación del registro.
     * @param fchModificacion: Auditoría: Fecha de Modificación del registro.
     * @param nroModificaciones: Auditoría: Cantidad de modificaciones realizadas al registro.
     */

    public SgrCatalogo(Long id, String codigo, String descripcion, String activo, Date fchCreacion, Date fchModificacion, long nroModificaciones) {
        this.id = id;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.activo = activo;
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

    public String getActivo() {
        return activo;
    }

    public void setActivo(String activo) {
        this.activo = activo;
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
    public List<SgrOpcionMenu> getSgrOpcionMenuList() {
        return sgrOpcionMenuList;
    }

    public void setSgrOpcionMenuList(List<SgrOpcionMenu> sgrOpcionMenuList) {
        this.sgrOpcionMenuList = sgrOpcionMenuList;
    }

    @XmlTransient
    public List<SgrGrupo> getSgrGrupoList() {
        return sgrGrupoList;
    }

    public void setSgrGrupoList(List<SgrGrupo> sgrGrupoList) {
        this.sgrGrupoList = sgrGrupoList;
    }

    @XmlTransient
    public List<SgrUsuario> getSgrUsuarioList() {
        return sgrUsuarioList;
    }

    public void setSgrUsuarioList(List<SgrUsuario> sgrUsuarioList) {
        this.sgrUsuarioList = sgrUsuarioList;
    }

    @XmlTransient
    public List<SgrCambioClave> getSgrCambioClaveList() {
        return sgrCambioClaveList;
    }

    public void setSgrCambioClaveList(List<SgrCambioClave> sgrCambioClaveList) {
        this.sgrCambioClaveList = sgrCambioClaveList;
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
    public List<SgrCatalogo> getSgrCatalogoList() {
        return sgrCatalogoList;
    }

    public void setSgrCatalogoList(List<SgrCatalogo> sgrCatalogoList) {
        this.sgrCatalogoList = sgrCatalogoList;
    }

    public SgrCatalogo getIdPadre() {
        return idPadre;
    }

    public void setIdPadre(SgrCatalogo idPadre) {
        this.idPadre = idPadre;
    }

    @XmlTransient
    public List<SgrRolesSistema> getSgrRolesSistemaList() {
        return sgrRolesSistemaList;
    }

    public void setSgrRolesSistemaList(List<SgrRolesSistema> sgrRolesSistemaList) {
        this.sgrRolesSistemaList = sgrRolesSistemaList;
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
        if (!(object instanceof SgrCatalogo)) {
            return false;
        }
        SgrCatalogo other = (SgrCatalogo) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.SgrCatalogo[ id=" + id + " ]";
    }
}
