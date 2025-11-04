/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model.sgr;

import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Oficina;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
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
 * Clase modelo de la tabla SGR_USUARIO.
 *
 * <p>Modificacion:</p> 
 * <ul>
 *   <li>Se elimina el atributo idTipoVinculacion</li>
 *   <li>Se cambia el tipo de dato del atributo CertificacionOficina
 *   y CertificacionOtrasOficinas a char</li>
 * </ul>
 * 
 * <p><b>Sergio Portilla</b> - 2018-12-26</p>
 * 
 * <p>
 * Fecha de creación: 2018-09-19.</p>
 *
 * @author Leonardo Reyes.
 */
@Entity
@Table(name = "SGR_USUARIO")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "SgrUsuario.findAll", query = "SELECT s FROM SgrUsuario s")
    , @NamedQuery(name = "SgrUsuario.findById", query = "SELECT s FROM SgrUsuario s WHERE s.id = :id")
    , @NamedQuery(name = "SgrUsuario.findByNumeroDocumento", query = "SELECT s FROM SgrUsuario s WHERE s.numeroDocumento = :numeroDocumento")
    , @NamedQuery(name = "SgrUsuario.findByNombre", query = "SELECT s FROM SgrUsuario s WHERE s.nombre = :nombre")
    , @NamedQuery(name = "SgrUsuario.findByLogin", query = "SELECT s FROM SgrUsuario s WHERE s.login = :login")
    , @NamedQuery(name = "SgrUsuario.findByPassword", query = "SELECT s FROM SgrUsuario s WHERE s.password = :password")
    , @NamedQuery(name = "SgrUsuario.findByFechaInicio", query = "SELECT s FROM SgrUsuario s WHERE s.fechaInicio = :fechaInicio")
    , @NamedQuery(name = "SgrUsuario.findByFechaExpiracion", query = "SELECT s FROM SgrUsuario s WHERE s.fechaExpiracion = :fechaExpiracion")
    , @NamedQuery(name = "SgrUsuario.findByCambioClave", query = "SELECT s FROM SgrUsuario s WHERE s.cambioClave = :cambioClave")
    , @NamedQuery(name = "SgrUsuario.findByFechaExpiracionClave", query = "SELECT s FROM SgrUsuario s WHERE s.fechaExpiracionClave = :fechaExpiracionClave")
    , @NamedQuery(name = "SgrUsuario.findByCorreo", query = "SELECT s FROM SgrUsuario s WHERE s.correo = :correo")
    , @NamedQuery(name = "SgrUsuario.findByCertificacionOficina", query = "SELECT s FROM SgrUsuario s WHERE s.certificacionOficina = :certificacionOficina")
    , @NamedQuery(name = "SgrUsuario.findByCertificacionOtrasOficinas", query = "SELECT s FROM SgrUsuario s WHERE s.certificacionOtrasOficinas = :certificacionOtrasOficinas")
    , @NamedQuery(name = "SgrUsuario.findByTelefono", query = "SELECT s FROM SgrUsuario s WHERE s.telefono = :telefono")
    , @NamedQuery(name = "SgrUsuario.findByExtension", query = "SELECT s FROM SgrUsuario s WHERE s.extension = :extension")
    , @NamedQuery(name = "SgrUsuario.findByFechaCreacion", query = "SELECT s FROM SgrUsuario s WHERE s.fechaCreacion = :fechaCreacion")
    , @NamedQuery(name = "SgrUsuario.findByFechaModificacion", query = "SELECT s FROM SgrUsuario s WHERE s.fechaModificacion = :fechaModificacion")
    , @NamedQuery(name = "SgrUsuario.findByNumeroModificaciones", query = "SELECT s FROM SgrUsuario s WHERE s.numeroModificaciones = :numeroModificaciones")})
public class SgrUsuario implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Identificador de usuario.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Id")
    private Long id;

    /**
     * Numero de Documento de Identificacion del usuario.
     */
    @Basic(optional = false)
    @Column(name = "NDoc")
    private String numeroDocumento;

    /**
     * Nombre completo del usuario.
     */
    @Column(name = "Nombre")
    private String nombre;

    /**
     * Nombre de usuario, nick name, para accesar a los sistemas permitidos.
     */
    @Basic(optional = false)
    @Column(name = "Login")
    private String login;

    /**
     * Clave de acceso al sistema. Campo cifrado..
     */
    @Basic(optional = false)
    @Column(name = "Password")
    private String password;

    /**
     * Fecha en que entra en vigencia el usuario.
     */
    @Basic(optional = false)
    @Column(name = "FchInicio")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaInicio;

    /**
     * Fecha en que expira el usuario.
     */
    @Basic(optional = false)
    @Column(name = "FchExpiracion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaExpiracion;

    /**
     * Para forsar al usuario a cambiar la clave (1) al iniciar sesión, o no
     * (0).
     */
    @Basic(optional = false)
    @Column(name = "CambioClave")
    private char cambioClave;

    /**
     * Fecha de caducidad de la clave del usuario.
     */
    @Basic(optional = false)
    @Column(name = "FchExpiracionClave")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaExpiracionClave;

    /**
     * Correo electrónico del usuario.
     */
    @Basic(optional = false)
    @Column(name = "Correo")
    private String correo;

    /**
     * Indica si el usuario esta autorizado (1) para generar certificados de la
     * oficina a la cual esta asociado o no (0).
     */
    @Basic(optional = false)
    @Column(name = "certificacionOficina")
    private char certificacionOficina;

    /**
     * Indica si el usuario esta autorizado (1) para generar certificados de
     * otras oficinas o no (0).
     */
    @Basic(optional = false)
    @Column(name = "certificacionOtrasOficinas")
    private char certificacionOtrasOficinas;

    /**
     * Número telefonico del usuario.
     */
    @Column(name = "Telefono")
    private String telefono;

    /**
     * Extensión del usuario.
     */
    @Column(name = "Extension")
    private String extension;

    /**
     * Auditoría: Fecha de creación del registro.
     */
    @Basic(optional = false)
    @Column(name = "FchCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCreacion;

    /**
     * Auditoría: Fecha de Modificación del registro.
     */
    @Basic(optional = true)
    @Column(name = "FchModificacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaModificacion;

    /**
     * Auditoría: Cantidad de modificaciones realizadas al registro.
     */
    @Basic(optional = false)
    @Column(name = "NroModificaciones")
    private long numeroModificaciones;

    /**
     * Identificador de estado del usuario.
     */
    @JoinColumn(name = "IdEstado", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrCatalogo idEstado;

    /**
     * Auditoría: Identificador de usuario que crea el registro.
     */
    @JoinColumn(name = "IdUsuarioCreacion", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SgrUsuario idUsuarioCreacion;

    /**
     * Auditoría: Identificacdor de usuario que modifica el registro.
     */
    @JoinColumn(name = "IdUsuarioModificacion", referencedColumnName = "Id")
    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    private SgrUsuario idUsuarioModificacion;

    /**
     * Identificador de tipo de documento de identificacion del usuario.
     */
    @JoinColumn(name = "IdTipoDoc", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private ClaseDoc idTipoDoc;

    /**
     * Identificador de la oficina.
     */
    @JoinColumn(name = "IdOficina", referencedColumnName = "Id")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Oficina idOficina;

    /**
     * Listado de usuario asociados.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioCreacion", fetch = FetchType.LAZY)
    private List<SgrUsuario> sgrUsuarioList;

    /**
     * Listado de roles asociados.
     */
    @JoinTable(name = "SGR_USU_ROL", joinColumns = {
        @JoinColumn(name = "Login", referencedColumnName = "Login")}, inverseJoinColumns = {
        @JoinColumn(name = "IdRol", referencedColumnName = "Id")})
    @ManyToMany(fetch = FetchType.LAZY)
    private List<SgrRolesSistema> sgrRolesSistemaList;

    /**
     * Grupo asociado.
     */
    @JoinColumn(name = "IdGrupo", referencedColumnName = "Id")
    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    private SgrGrupo idGrupo;

    /**
     * Listado de opciones de nenu asociadas.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioCreacion", fetch = FetchType.LAZY)
    private List<SgrOpcionMenu> sgrOpcionMenuList;

    /**
     * Listado de opciones de menu asociadas.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioModificacion", fetch = FetchType.LAZY)
    private List<SgrOpcionMenu> sgrOpcionMenuList1;

    /**
     * Listado de grupos asociados.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioCreacion", fetch = FetchType.LAZY)
    private List<SgrGrupo> sgrGrupoList1;

    /**
     * Listado de grupos asociados.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioModificacion", fetch = FetchType.LAZY)
    private List<SgrGrupo> sgrGrupoList2;

    /**
     * Listado de usuario asociados.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioModificacion", fetch = FetchType.LAZY)
    private List<SgrUsuario> sgrUsuarioList1;

    /**
     * Listado de auditoria de cambio de clave.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuario", fetch = FetchType.LAZY)
    private List<SgrCambioClave> sgrCambioClaveList;

    /**
     * Listado de auditoria de cambio de clave.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioCambioClave", fetch = FetchType.LAZY)
    private List<SgrCambioClave> sgrCambioClaveList1;

    /**
     * Listado de catalogo asociado.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioCreacion", fetch = FetchType.LAZY)
    private List<SgrCatalogo> sgrCatalogoList;

    /**
     * Listado de catalogo asociado.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioModificacion", fetch = FetchType.LAZY)
    private List<SgrCatalogo> sgrCatalogoList1;

    /**
     * Listado de roles asociados.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioCreacion", fetch = FetchType.LAZY)
    private List<SgrRolesSistema> sgrRolesSistemaList1;

    /**
     * Listado de roles asociados.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioModificacion", fetch = FetchType.LAZY)
    private List<SgrRolesSistema> sgrRolesSistemaList2;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuario", fetch = FetchType.LAZY)
    private List<AuditoriaRoles> auditoriaRolesCollection;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuario")
    private List<Auditoria> auditoriaList;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioCreacion")
    private List<AudColumna> audColumnaList;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioModificacion")
    private List<AudColumna> audColumnaList1;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioCreacion")
    private List<AudTabla> audTablaList;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idUsuarioModificacion")
    private List<AudTabla> audTablaList1;

    public SgrUsuario() {
    }

    public SgrUsuario(Long id) {
        this.id = id;
    }

    public SgrUsuario(Long id, String numeroDocumento, String login,
            String password, Date fchInicio, Date fchExpiracion, char cambioClave,
            Date fchExpiracionClave, String correo, char certificacionOficina,
            char certificacionOtrasOficinas, Date fchCreacion, Date fchModificacion,
            long nroModificaciones) {
        this.id = id;
        this.numeroDocumento = numeroDocumento;
        this.login = login;
        this.password = password;
        this.fechaInicio = fchInicio;
        this.fechaExpiracion = fchExpiracion;
        this.cambioClave = cambioClave;
        this.fechaExpiracionClave = fchExpiracionClave;
        this.correo = correo;
        this.certificacionOficina = certificacionOficina;
        this.certificacionOtrasOficinas = certificacionOtrasOficinas;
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

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(Date fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }

    public char getCambioClave() {
        return cambioClave;
    }

    public void setCambioClave(char cambioClave) {
        this.cambioClave = cambioClave;
    }

    public Date getFechaExpiracionClave() {
        return fechaExpiracionClave;
    }

    public void setFechaExpiracionClave(Date fechaExpiracionClave) {
        this.fechaExpiracionClave = fechaExpiracionClave;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public char getCertificacionOficina() {
        return certificacionOficina;
    }

    public void setCertificacionOficina(char certificacionOficina) {
        this.certificacionOficina = certificacionOficina;
    }
    
    public char getCertificacionOtrasOficinas() {
        return certificacionOtrasOficinas;
    }

    public void setCertificacionOtrasOficinas(char certificacionOtrasOficinas) {
        this.certificacionOtrasOficinas = certificacionOtrasOficinas;
    }
    
    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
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

    public List<SgrRolesSistema> getSgrRolesSistemaList() {
        return sgrRolesSistemaList;
    }

    public void setSgrRolesSistemaList(List<SgrRolesSistema> sgrRolesSistemaList) {
        this.sgrRolesSistemaList = sgrRolesSistemaList;
    }

    public SgrGrupo getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(SgrGrupo idGrupo) {
        this.idGrupo = idGrupo;
    }

    @XmlTransient
    public List<SgrOpcionMenu> getSgrOpcionMenuList() {
        return sgrOpcionMenuList;
    }

    public void setSgrOpcionMenuList(List<SgrOpcionMenu> sgrOpcionMenuList) {
        this.sgrOpcionMenuList = sgrOpcionMenuList;
    }

    @XmlTransient
    public List<SgrOpcionMenu> getSgrOpcionMenuList1() {
        return sgrOpcionMenuList1;
    }

    public void setSgrOpcionMenuList1(List<SgrOpcionMenu> sgrOpcionMenuList1) {
        this.sgrOpcionMenuList1 = sgrOpcionMenuList1;
    }

    @XmlTransient
    public List<SgrGrupo> getSgrGrupoList1() {
        return sgrGrupoList1;
    }

    public void setSgrGrupoList1(List<SgrGrupo> sgrGrupoList1) {
        this.sgrGrupoList1 = sgrGrupoList1;
    }

    @XmlTransient
    public List<SgrGrupo> getSgrGrupoList2() {
        return sgrGrupoList2;
    }

    public void setSgrGrupoList2(List<SgrGrupo> sgrGrupoList2) {
        this.sgrGrupoList2 = sgrGrupoList2;
    }

    public SgrCatalogo getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(SgrCatalogo idEstado) {
        this.idEstado = idEstado;
    }

    @XmlTransient
    public List<SgrUsuario> getSgrUsuarioList() {
        return sgrUsuarioList;
    }

    public void setSgrUsuarioList(List<SgrUsuario> sgrUsuarioList) {
        this.sgrUsuarioList = sgrUsuarioList;
    }

    public SgrUsuario getIdUsuarioCreacion() {
        return idUsuarioCreacion;
    }

    public void setIdUsuarioCreacion(SgrUsuario idUsuarioCreacion) {
        this.idUsuarioCreacion = idUsuarioCreacion;
    }

    @XmlTransient
    public List<SgrUsuario> getSgrUsuarioList1() {
        return sgrUsuarioList1;
    }

    public void setSgrUsuarioList1(List<SgrUsuario> sgrUsuarioList1) {
        this.sgrUsuarioList1 = sgrUsuarioList1;
    }

    public SgrUsuario getIdUsuarioModificacion() {
        return idUsuarioModificacion;
    }

    public void setIdUsuarioModificacion(SgrUsuario idUsuarioModificacion) {
        this.idUsuarioModificacion = idUsuarioModificacion;
    }

    public ClaseDoc getIdTipoDoc() {
        return idTipoDoc;
    }

    public void setIdTipoDoc(ClaseDoc idTipoDoc) {
        this.idTipoDoc = idTipoDoc;
    }

    public Oficina getIdOficina() {
        return idOficina;
    }

    public void setIdOficina(Oficina idOficina) {
        this.idOficina = idOficina;
    }

    @XmlTransient
    public List<SgrCambioClave> getSgrCambioClaveList() {
        return sgrCambioClaveList;
    }

    public void setSgrCambioClaveList(List<SgrCambioClave> sgrCambioClaveList) {
        this.sgrCambioClaveList = sgrCambioClaveList;
    }

    @XmlTransient
    public List<SgrCambioClave> getSgrCambioClaveList1() {
        return sgrCambioClaveList1;
    }

    public void setSgrCambioClaveList1(List<SgrCambioClave> sgrCambioClaveList1) {
        this.sgrCambioClaveList1 = sgrCambioClaveList1;
    }

    @XmlTransient
    public List<SgrCatalogo> getSgrCatalogoList() {
        return sgrCatalogoList;
    }

    public void setSgrCatalogoList(List<SgrCatalogo> sgrCatalogoList) {
        this.sgrCatalogoList = sgrCatalogoList;
    }

    @XmlTransient
    public List<SgrCatalogo> getSgrCatalogoList1() {
        return sgrCatalogoList1;
    }

    public void setSgrCatalogoList1(List<SgrCatalogo> sgrCatalogoList1) {
        this.sgrCatalogoList1 = sgrCatalogoList1;
    }

    @XmlTransient
    public List<SgrRolesSistema> getSgrRolesSistemaList1() {
        return sgrRolesSistemaList1;
    }

    public void setSgrRolesSistemaList1(List<SgrRolesSistema> sgrRolesSistemaList1) {
        this.sgrRolesSistemaList1 = sgrRolesSistemaList1;
    }

    @XmlTransient
    public List<SgrRolesSistema> getSgrRolesSistemaList2() {
        return sgrRolesSistemaList2;
    }

    public void setSgrRolesSistemaList2(List<SgrRolesSistema> sgrRolesSistemaList2) {
        this.sgrRolesSistemaList2 = sgrRolesSistemaList2;
    }

    @XmlTransient
    public List<AuditoriaRoles> getAuditoriaRolesCollection() {
        return auditoriaRolesCollection;
    }

    public void setAuditoriaRolesCollection(List<AuditoriaRoles> auditoriaRolesCollection) {
        this.auditoriaRolesCollection = auditoriaRolesCollection;
    }

    @XmlTransient
    public List<Auditoria> getAuditoriaList() {
        return auditoriaList;
    }

    public void setAuditoriaList(List<Auditoria> auditoriaList) {
        this.auditoriaList = auditoriaList;
    }

    @XmlTransient
    public List<AudColumna> getAudColumnaList() {
        return audColumnaList;
    }

    public void setAudColumnaList(List<AudColumna> audColumnaList) {
        this.audColumnaList = audColumnaList;
    }

    @XmlTransient
    public List<AudColumna> getAudColumnaList1() {
        return audColumnaList1;
    }

    public void setAudColumnaList1(List<AudColumna> audColumnaList1) {
        this.audColumnaList1 = audColumnaList1;
    }

    @XmlTransient
    public List<AudTabla> getAudTablaList() {
        return audTablaList;
    }

    public void setAudTablaList(List<AudTabla> audTablaList) {
        this.audTablaList = audTablaList;
    }

    @XmlTransient
    public List<AudTabla> getAudTablaList1() {
        return audTablaList1;
    }

    public void setAudTablaList1(List<AudTabla> audTablaList1) {
        this.audTablaList1 = audTablaList1;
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
        if (!(object instanceof SgrUsuario)) {
            return false;
        }
        SgrUsuario other = (SgrUsuario) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "co.gov.rnec.srcw.model.sgr.SgrUsuario[ id=" + id + " ]";
    }

    
    

}
