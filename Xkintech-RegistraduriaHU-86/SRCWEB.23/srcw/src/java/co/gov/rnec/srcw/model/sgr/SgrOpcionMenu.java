/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.sgr;

import java.io.Serializable;
import java.util.Date;
import java.util.Set;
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
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Clase modelo de la tabla SGR_OPCION_MENU.
 * 
 * <p>Fecha de creación: 2018-09-19.</p>
 * 
 * @author Leonardo Reyes.
 */
@Entity
@Cache(usage=CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Table(name = "SGR_OPCION_MENU")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SgrOpcionMenu.findAll", query = "SELECT s FROM SgrOpcionMenu s")
    , @NamedQuery(name = "SgrOpcionMenu.findById", query = "SELECT s FROM SgrOpcionMenu s WHERE s.id = :id")
    , @NamedQuery(name = "SgrOpcionMenu.findByNombre", query = "SELECT s FROM SgrOpcionMenu s WHERE s.nombre = :nombre")
    , @NamedQuery(name = "SgrOpcionMenu.findByUrl", query = "SELECT s FROM SgrOpcionMenu s WHERE s.url = :url")
    , @NamedQuery(name = "SgrOpcionMenu.findByOrden", query = "SELECT s FROM SgrOpcionMenu s WHERE s.orden = :orden")
    , @NamedQuery(name = "SgrOpcionMenu.findByFchCreacion", query = "SELECT s FROM SgrOpcionMenu s WHERE s.fechaCreacion = :fechaCreacion")
    , @NamedQuery(name = "SgrOpcionMenu.findByFchModificacion", query = "SELECT s FROM SgrOpcionMenu s WHERE s.fechaModificacion = :fechaModificacion")
    , @NamedQuery(name = "SgrOpcionMenu.findByNroModificaciones", query = "SELECT s FROM SgrOpcionMenu s WHERE s.numeroModificaciones = :numeroModificaciones")})
public class SgrOpcionMenu implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** Identificador de la opcion de menu. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Id")
    private Long id;
    
    /** Codigo del grupo. */
    @Column(name = "Codigo")
    private String codigo;
    
    /** Nombre de la opcion del menu. */
    @Basic(optional = false)
    @Column(name = "Nombre")
    private String nombre;
    
    /** URL de acceso a la opcion del sistema. */
    @Column(name = "URL")
    private String url;
    
    /** Posicion de la opcion, como se muestra en el menu. */
    @Basic(optional = false)
    @Column(name = "Orden")
    private Long orden;
    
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
    
    /** Identificador de estado de la opcion menu. */
    @JoinColumn(name = "IdEstado", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrCatalogo idEstado;
    
    /** Auditoría: Identificador de usuario que crea el registro. */
    @JoinColumn(name = "IdUsuarioCreacion", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuarioCreacion;
    
    /** Auditoría: Identificacdor de usuario que modifica el registro. */
    @JoinColumn(name = "IdUsuarioModificacion", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuarioModificacion;
    
    /** Identificador de la opcion menu padre. */
    @JoinColumn(name = "IdPadre", referencedColumnName = "Id")
    @ManyToOne(fetch = FetchType.LAZY)
    private SgrOpcionMenu idPadre;
    
    /** Listado de opciones de menu asociadas. */
    @OneToMany(mappedBy = "idPadre", fetch = FetchType.LAZY)
    private Set<SgrOpcionMenu> sgrOpcionMenuList;
    
    /** Listado de roles asociados. */
    @OneToMany(mappedBy = "idOpcionMenu", fetch = FetchType.LAZY)
    private Set<SgrRolesSistema> sgrRolesSistemaList;

    /**
     * Método constructor vacío.
     */
    public SgrOpcionMenu() {
    }

    /**
     * Método constructor que recibe el identificador de la opción de menú.
     * @param id: Identificador de la opcion de menu.
     */
    public SgrOpcionMenu(Long id) {
        this.id = id;
    }
    
    /**
     * Método constructor que recibe los atributos de la clase.
     * @param id: Identificador de la opcion de menu.
     * @param nombre: Nombre de la opcion del menu.
     * @param orden: Posicion de la opcion, como se muestra en el menu.
     * @param fchCreacion: Auditoría: Fecha de creación del registro.
     * @param fchModificacion: Auditoría: Fecha de Modificación del registro.
     * @param nroModificaciones: Auditoría: Cantidad de modificaciones realizadas al registro.
     */

    public SgrOpcionMenu(Long id, String nombre, long orden, Date fchCreacion, Date fchModificacion, long nroModificaciones) {
        this.id = id;
        this.nombre = nombre;
        this.orden = orden;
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

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Long getOrden() {
        return orden;
    }

    public void setOrden(Long orden) {
        this.orden = orden;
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

    @XmlTransient
    public Set<SgrOpcionMenu> getSgrOpcionMenuList() {
        return sgrOpcionMenuList;
    }

    public void setSgrOpcionMenuList(Set<SgrOpcionMenu> sgrOpcionMenuList) {
        this.sgrOpcionMenuList = sgrOpcionMenuList;
    }

    public SgrOpcionMenu getIdPadre() {
        return idPadre;
    }

    public void setIdPadre(SgrOpcionMenu idPadre) {
        this.idPadre = idPadre;
    }

    @XmlTransient
    public Set<SgrRolesSistema> getSgrRolesSistemaList() {
        return sgrRolesSistemaList;
    }

    public void setSgrRolesSistemaList(Set<SgrRolesSistema> sgrRolesSistemaList) {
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
        if (!(object instanceof SgrOpcionMenu)) {
            return false;
        }
        SgrOpcionMenu other = (SgrOpcionMenu) object;
        if ((this.id == null && other.getId() != null) || (this.id != null && !this.id.equals(other.getId()))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.SgrOpcionMenu[ id=" + id + " ]";
    }
}
