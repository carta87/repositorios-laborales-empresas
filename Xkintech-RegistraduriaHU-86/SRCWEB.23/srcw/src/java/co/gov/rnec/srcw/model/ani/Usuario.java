/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 * <p>
 * JavaBean que permite mapear la tabla usuario de la base de datos.
 * <br>
 * Fecha de Creación: 15/12/2012
 * </p>
 * 
 * <p>Modificacion</p>
 * <p>Se depreca la clase y se reemplaza por {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</p>
 * <p>Jose Polo - 19/10/2018</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 * @deprecated 
 */
@Entity
@Table(name = "usuario")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Usuario.findUsuario", query = "SELECT u FROM Usuario u WHERE u.cLogin = :cLogin"), 
    @NamedQuery(name = "Usuario.findUsuarioLogin", query = "SELECT u FROM Usuario u WHERE u.cLogin = :cLogin AND u.cClave = :cClave"), 
    @NamedQuery(name = "Usuario.updateBycertificacion", query = "UPDATE Usuario u set u.certificacionOficina = :certificacionOficina, u.certificacionOtrasOficinas = :certificacionOtrasOficinas where u.idUsuario = :idUsuario")
})
public class Usuario implements Serializable {
    private static final long serialVersionUID = -1L;
    
    /** Identificación interna del usuario en el sistema. */
    @Id
    @Basic(optional = false)
    @Column(name = "idusuario")
    private Long idUsuario;
    
    /** Nombres del usuario. */
    @Column(name = "c_nombre")
    private String cNombre;
    
    /** Apellidos del usuario. */
    @Column(name = "c_apellido")
    private String cApellido;
    
    /** Número del documento de identidad del usuario. */
    @Column(name = "c_identificacion")
    private String cIdentificacion;
    
    /** Nombre de usuario del sistema. Usado para acceder al sistema. */
    @Column(name = "c_login")
    private String cLogin;
    
    /** Clave del usuario para el ingreso a la aplicación. */
    @Column(name = "c_clave")
    private String cClave;
    
    /** Nueva clave de acceso al sistema. Usada al realizar un cambio de clave. */
    @Transient
    private String nuevaClave;
    
    /** Clave anterior. Usada para ser verificada en caso de querer realizar un cambio de clave. */
    @Transient
    private String sClaveAnterior;
    
    /** Cargo del usuario del sistema. */
    @JoinColumn(name = "idcargo", referencedColumnName = "CARGOId")
    @ManyToOne(fetch = FetchType.EAGER)
    private Cargo cargo;
    
    /** Grupo al cual el usuario pertenece en el sistema. */
    @JoinColumn(name = "idgrupo", referencedColumnName = "idgrupo")
    @ManyToOne(fetch = FetchType.EAGER)
    private Grupo grupo;
    
    /** Fecha de creación del usuario en el sistema. */
    @Column(name = "f_fechacrea")
    private String fFechaCreacion;
    
    /** Fecha de modificación del usuario en el sistema. */
    @Column(name = "f_fechamodifica")
    private String fFechaModificacion;
    
    /** Identificador del estado del usuario. Los estados permitidos son 1 (activo) o 0 (inactivo). */
    @Column(name = "idestado")
    private Integer idEstado;
    
    /** Identificación del usuario que creó el usuario en el sistema. */
    @Column(name = "idusuariocrea")
    private Long idUsuarioCrea;
    
    /** Identificación del usuario que modifico el usuario en el sistema. */
    @Column(name = "idusuariomodifica")
    private Long idUsuarioModifica;
    
    /** Fecha de inicio de actividades del usuario en el sistema. */
    @Column(name = "f_fechainicio")
    private String fFechaInicio;
    
    /** Fecha de expiración de actividades del usuario en el sistema. */
    @Column(name = "f_fechaexpira")
    private String fFechaExpira;
    
    /**
     * Identificador de primera vez de cambio de clave en el sistema, inicia en 0
     * cuando se realiza el cambio queda como 1.
     */
    @Column(name = "i_cambiaclave")
    private Integer iCambiaClave;
    
    /** Iniciales para del nombre de usuario en el sistema. */
    @Column(name = "c_iniciales")
    private String cIniciales;
    
    /** Oficina de certificación a la cual pertenece el usuario. */
    @JoinColumn(name = "ofcid", referencedColumnName = "OFCId")
    @ManyToOne
    private OficinaCertificacionANI oficinaCertificacion;
    
    /** HorarioIngreso asignado al usuario del sistema para el ingreso a la aplicación. */
    @Column(name = "hoicodigo")
    private Long hoicodigo;
    
    /** Identificación del usuario que realizo el cambio de la clave. */
    @Column(name = "idusuariocambioclave")
    private Long idUsuarioCambioClave;
    
    /** Fecha en la se realizo el cambio de clave. */
    @Column(name = "f_fechacambioclave")
    private String fFechaCambioClave;
    
    /** Fecha de expiración de la clave en el sistema. */
    @Column(name = "f_fechaexpclave")
    private String fFechaExpclave;
    
    /** Relación entre el usuario y la entidad a la cual está asociado el usuario. */
    @JoinColumn(name = "c_login", referencedColumnName = "login", insertable = false, updatable= false)
    @OneToOne(fetch = FetchType.EAGER)
    private UsuarioEntidad usuarioEntidad;
    
    /** Nombre de la entidad a la cual está asociado un usuario. */
    @Transient
    private String nombreEntidad;
    
    /** Correo electrónico del usuario. */
    @Column(name="c_correo")
    private String cCorreo;
    
    /** Indica si el usuario está autorizado para emitir certificados de la oficina a la cual pertenece. */
    @Column(name="certificacionOficina")
    private Boolean certificacionOficina;
    
    /** Indica si el usuario está autorizado para emitir certificados de otras oficinas. */
    @Column(name="certificacionOtrasOficinas")
    private Boolean certificacionOtrasOficinas;
    
    @Column(name = "usuario_sistema")
    private Integer usuarioSistema;
    
    /**
     * Crea un objeto {@code Usuario} vacio.
     */
    public Usuario() {
        super();
        
        this.idUsuario = -1L;
        this.cNombre = "";
        this.cApellido = "";
        this.cIdentificacion = "";
        this.cLogin = "";
        this.cClave = "";
        this.fFechaCreacion = "";
        this.fFechaModificacion = "";
        this.idEstado = -1;
        this.idUsuarioCrea = -1L;
        this.idUsuarioModifica = -1L;
        this.fFechaInicio = "";
        this.fFechaExpira = "";
        this.iCambiaClave = -1;
        this.cIniciales = "";
        this.cargo = null;
        this.grupo = null;
        this.hoicodigo = null;
        this.idUsuarioCambioClave = -1L;
        this.fFechaCambioClave = "";
        this.fFechaExpclave = "";
        this.usuarioEntidad = null;
    }

    /**
     * <p>
     * Crea un objeto {@code Usuario} con identificador de usuario, nombres, 
     * apellidos y la identificación del usuario (número de documento de identidad).
     * </p>
     * 
     * @param idUsuario número de identificación del usuario en el sistema.
     * @param cNombre nombres del usuario en el sistema.
     * @param cApellido apellidos del usuario en el sistema.
     * @param cIdentificacion número del documento de identidad del usuario.
     * @param cLogin nombre de usuario del sistema.
     */
    public Usuario(Long idUsuario, String cNombre, String cApellido, 
            String cIdentificacion, String cLogin) {
        this.idUsuario = idUsuario;
        this.cNombre = cNombre;
        this.cApellido = cApellido;
        this.cIdentificacion = cIdentificacion;
        this.cLogin = cLogin;
        
        this.cClave = "";
        this.fFechaCreacion = "";
        this.fFechaModificacion = "";
        this.idEstado = -1;
        this.idUsuarioCrea = -1L;
        this.idUsuarioModifica = -1L;
        this.fFechaInicio = "";
        this.fFechaExpira = "";
        this.iCambiaClave = -1;
        this.cIniciales = "";
        this.cargo = null;
        this.grupo = null;
        this.hoicodigo = null;
        this.idUsuarioCambioClave = -1L;
        this.fFechaCambioClave = "";
        this.fFechaExpclave = "";
        this.usuarioEntidad = null;
    }
    
    /**
     * <p>Crea un objeto {@code Usuario} inicializando los atributos de la clase.</p>
     * @param idUsuario identificación interna del usuario en el sistema.
     * @param cNombre nombres del usuario.
     * @param cApellido apellidos del usuario.
     * @param cIdentificacion número del documento de identidad del usuario.
     * @param cLogin nombre de usuario del sistema.
     * @param cClave clave de acceso al sistema.
     * @param fFechaCreacion fecha de creación del usuario en el sistema.
     * @param fFechaModificacion fecha de modificación del usuario.
     * @param idEstado estado del usuario 1 (activo), 0 (inactivo).
     * @param idUsuarioCrea identificador del usuario que creó el usuario en el sistema.
     * @param idUsuarioModifica identificador del usuario que modificó el usuario en el sistema.
     * @param fFechaInicio fecha de inicio de actividades en el sistema.
     * @param fFechaExpira fecha de terminación de actividades en el sistema.
     * @param iCambiaClave identificador de primera vez de cambio de clave.
     * @param cIniciales iniciales del usuario.
     * @param cargo cargo del usuario en el sistema.
     * @param grupo grupo al cual el usuario está asignado en el sistema.
     * @param horarioIngreso horario de ingreso al sistema.
     * @param idUsuarioCambioClave identificador del usuario que cambio la clave.
     * @param fFechacambioclave fecha de cambio de clave.
     * @param fFechaExpclave fecha de expiración de la clave.
     * @param oficinaCertificacion oficina de certificación a la cual pertenece el usuario.
     */
    public Usuario(Long idUsuario, String cNombre, String cApellido, String cIdentificacion, 
            String cLogin, String cClave, String fFechaCreacion, String fFechaModificacion, 
            Integer idEstado, Long idUsuarioCrea, Long idUsuarioModifica, String fFechaInicio, 
            String fFechaExpira, Integer iCambiaClave, String cIniciales, Cargo cargo, 
            Grupo grupo, Long horarioIngreso, Long idUsuarioCambioClave, String fFechacambioclave, 
            String fFechaExpclave, OficinaCertificacionANI oficinaCertificacion) {
        this.idUsuario = idUsuario;
        this.cNombre = cNombre;
        this.cApellido = cApellido;
        this.cIdentificacion = cIdentificacion;
        this.cLogin = cLogin;
        this.cClave = cClave;
        this.fFechaCreacion = fFechaCreacion;
        this.fFechaModificacion = fFechaModificacion;
        this.idEstado = idEstado;
        this.idUsuarioCrea = idUsuarioCrea;
        this.idUsuarioModifica = idUsuarioModifica;
        this.fFechaInicio = fFechaInicio;
        this.fFechaExpira = fFechaExpira;
        this.iCambiaClave = iCambiaClave;
        this.cIniciales = cIniciales;
        this.cargo = cargo;
        this.grupo = grupo;
        this.hoicodigo = horarioIngreso;
        this.idUsuarioCambioClave = idUsuarioCambioClave;
        this.fFechaCambioClave = fFechacambioclave;
        this.fFechaExpclave = fFechaExpclave;
        this.oficinaCertificacion = oficinaCertificacion;
        this.usuarioEntidad = null;
    }
    
    /**
     * Retorna la fecha en la que se cambió la clave de un usuario en el sistema.
     * @return {@link #fFechaCambioClave}.
     */
    @XmlTransient
    public String getFechaCambioClave() {
        return fFechaCambioClave;
    }
    
    /**
     * Guarda en el objeto la fecha en la que se cambió la clave de un usuario en el sistema.
     * @param fFechaCambioClave fecha de cambio de clave.
     */
    public void setFechaCambioClave(String fFechaCambioClave) {
        this.fFechaCambioClave = fFechaCambioClave;
    }
    
    /**
     * Retorna el id del usuario que cambio la clave en el sistema.
     * @return {@link #idUsuarioCambioClave}
     */
    @XmlTransient
    public Long getIdUsuarioCambioClave() {
        return idUsuarioCambioClave;
    }
    
    /**
     * Guarda en el objeto el id del usuario que cambió la clave en el sistema.
     * @param idUsuarioCambioClave identificador del usuario que cambió la clave.
     */
    public void setIdUsuarioCambioClave(Long idUsuarioCambioClave) {
        this.idUsuarioCambioClave = idUsuarioCambioClave;
    }
    
    /**
     * Retorna el id del usuario del sistema. 
     * @return {@link #idUsuario} 
     */
    @XmlTransient
    public Long getIdUsuario() {
        return idUsuario;
    }
    
    /**
     * Guarda en el objeto el id del usuario del sistema.
     * @param idUsuario identificación interna del usuario en el sistema.
     */
    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }
    
    /**
     * Retorna el nombre del usuario del sistema.
     * @return {@link #cNombre}
     */
    @XmlTransient
    public String getNombre() {
        return cNombre;
    }
    
    /**
     * Guarda en el objeto el nombre del usuario del sistema.
     * @param nombre nombres del usuario.
     */
    public void setNombre(String nombre) {
        this.cNombre = nombre;
    }
    
    /**
     * Retorna el Apellido del Usuario del sistema.
     * @return {@link #cApellido}
     */
    @XmlTransient
    public String getApellido() {
        return cApellido;
    }
    
    /**
     * Guarda en el objeto el apellido del usuario del sistema.
     * @param apellido apellidos del usuario.
     */
    public void setApellido(String apellido) {
        this.cApellido = apellido;
    }
    
    /**
     * Retorna el número de cédula o de identificación del usuario del sistema. 
     * @return {@link #cIdentificacion}
     */
    @XmlTransient
    public String getIdentificacion() {
        return cIdentificacion;
    }
    
    /**
     * Guarda en el objeto el número de cédula o de identificación del usuario 
     * del sistema.
     * @param identificacion número del documento de identidad del usuario.
     */
    public void setIdentificacion(String identificacion) {
        this.cIdentificacion = identificacion;
    }
    
    /**
     * Retorna el Login del usuario para ingresa a la aplicación Ani.
     * @return {@link #cLogin}
     */
    @XmlTransient
    public String getLogin() {
        return cLogin;
    }
    
    /**
     * Guarda en el Objeto Usuario el Login de el usuario para ingresar a la 
     * aplicación Ani.
     * @param cLogin nombre de usuario del sistema.
     */
    public void setLogin(String cLogin) {
        this.cLogin = cLogin;
    }
    
    /**
     * Retorna la clave del usuario para ingresar a la aplicación.
     * @return {@link #cClave}
     */
    @XmlTransient
    public String getClave() {
        return cClave;
    }
    
    /**
     * Guarda en el objeto la clave del usuario para ingresar a la 
     * aplicación, esta clave es personal y privada para esto encriptada.
     * 
     * <p>
     * Modificación:</p>
     * <p>Se remueve el cifrado de la contraseña, para que el metodo solo
     * realice labores de set</p>
     * 
     * <p>
     * José Polo - 2018-09-28.</p>
     * 
     * @param cClave clave de acceso al sistema.
     */
    public void setClave(String cClave) {
        this.cClave = cClave;
        sClaveAnterior = cClave;
    }
    
    /**
     * Retorna la nueva clave, esto ocurre cuando el usuario cambia la clave de 
     * acceso al sistema.
     * @return {@link #nuevaClave}
     */
    @XmlTransient
    public String getNuevaClave() {
        return nuevaClave;
    }
    
    /**
     * Guarda en el objeto la nueva clave, esto solo ocurre cuando el usuario 
     * cambia la clave de acceso al sistema.
     * Esta clave es encriptada por motivos de seguridad.
     * 
     * <p>
     * Modificación:</p>
     * <p>Se remueve el cifrado de la contraseña, para que el metodo solo
     * realice labores de set</p>
     * 
     * <p>
     * José Polo - 2018-10-01.</p>
     * 
     * @param nuevaClave nueva clave de usuario.
     */
    public void setNuevaClave(String nuevaClave) {
        this.nuevaClave = nuevaClave;
    }
    
    /**
     * Retorna el Objeto Cargo que tiene el usuario en la aplicación.
     * @return {@link #cargo}
     */
    @XmlTransient
    public Cargo getCargo() {
        return cargo;
    }
    
    /**
     * Guarda en el objeto el cargo de el usuario .
     * @param cargo cargo del usuario en el sistema.
     */
    public void setCargo(Cargo cargo) {
        this.cargo = cargo;
    }
    
    /**
     * Retorna el grupo al cual está vinculado el usuario en el sistema.
     * @return {@link #grupo}
     */
    @XmlTransient
    public Grupo getGrupo() {
        return grupo;
    }
    
    /**
     * Guarda en el objeto el grupo al cual está vinculado el usuario en el sistema.
     * @param grupo grupo al cual el usuario está asignado en el sistema.
     */
    public void setGrupo(Grupo grupo) {
        this.grupo = grupo;
    }
    
    /**
     * Retorna el horario que se le asigna a cada usuario en el sistema.
     * @return {@link #hoicodigo}
     */
    @XmlTransient
    public Long getHorarioIngreso() {
        return hoicodigo;
    }
    
    /**
     * Guarda en el objeto el horario que se le asigna a cada usuario en el sistema
     * @param horarioIngreso horario de ingreso al sistema.
     */
    public void setHorarioIngreso(Long horarioIngreso) {
        this.hoicodigo = horarioIngreso;
    }
    
    /**
     * Retorna la fecha de creación de un nuevo usuario en el sistema.
     * @return {@link #fFechaCreacion}
     */
    @XmlTransient
    public String getFechaCreacion() {
        return fFechaCreacion;
    }
    
    /**
     * Guarda en el objeto la fecha de creación de un nuevo usuario en el sistema.
     * @param fFechaCreacion fecha de creación del usuario en el sistema.
     */
    public void setFechaCreacion(String fFechaCreacion) {
        this.fFechaCreacion = fFechaCreacion;
    }
    
    /**
     * Retorna la fecha de modificación que se realiza sobre un usuario del sistema.
     * @return {@link #fFechaModificacion}
     */
    @XmlTransient
    public String getFechaModificacion() {
        return fFechaModificacion;
    }
    
    /**
     * Guarda en el objeto la fecha de modificación que se realiza sobre un usuario 
     * del sistema Ani.
     * @param fFechaModificacion fecha de modificación del usuario.
     */
    public void setFechaModificacion(String fFechaModificacion) {
        this.fFechaModificacion = fFechaModificacion;
    }
    
    /**
     * Retorna el id del estado del usuario en la aplicación Ani, existen dos 
     * estados 1=Activo o 0=Inactivo.
     * @return {@link #idEstado}
     */
    @XmlTransient
    public Integer getIdEstado() {
        return idEstado;
    }
    
    /**
     * Indica si el usuario esta activo o no en el sistema.
     * @return true si el usuario esta activo en el sistema.
     */
    public boolean estadoActivo() {
        return (idEstado == 1 ? true : false);
    }
    
    /**
     * Guarda en el objeto el id del estado del usuario en la aplicación Ani, 
     * existen dos estados 1=Activo o 0=Inactivo.
     * @param idEstado estado del usuario 1 (activo), 0 (inactivo).
     */
    public void setIdEstado(Integer idEstado) {
        this.idEstado = idEstado;
    }
    
    /**
     * Retorna el id del usuario que creó un nuevo usuario en el sistema.
     * @return {@link #idUsuarioCrea}
     */
    @XmlTransient
    public Long getIdUsuarioCrea() {
        return idUsuarioCrea;
    }
    
    /**
     * Guarda en el objeto el id del usuario que creó uno nuevo en el sistema.
     * @param idUsuarioCrea identificador del usuario que creó el usuario en el 
     *        sistema.
     */
    public void setIdUsuarioCrea(Long idUsuarioCrea) {
        this.idUsuarioCrea = idUsuarioCrea;
    }
    
    /**
     * Retorna el id del usuario que realizó una modificación sobre un usuario 
     * del sistema.
     * @return {@link #idUsuarioModifica}
     */
    @XmlTransient
    public Long getIdUsuarioModifica() {
        return idUsuarioModifica;
    }
    
    /**
     * Guarda en el objeto el id del usuario que realizó una modificación sobre 
     * otro en el sistema.
     * @param idUsuarioModifica identificador del usuario que modificó el usuario 
     *        en el sistema.
     */
    public void setIdUsuarioModifica(Long idUsuarioModifica) {
        this.idUsuarioModifica = idUsuarioModifica;
    }
    
    /**
     * Retorna la fecha en la que el usuario creado comenzó actividades sobre 
     * el sistema.
     * @return {@link #fFechaInicio}
     */
    @XmlTransient
    public String getFechaInicio() {
        return fFechaInicio;
    }
    
    /**
     * Guarda en el objeto la fecha de inicio de actividades el usuario creado 
     * en el sistema.
     * @param fFechaInicio fecha de inicio de actividades en el sistema.
     */
    public void setFechaInicio(String fFechaInicio) {
        this.fFechaInicio = fFechaInicio;
    }

    /**
     * Retorna la fecha en la que expiran las actividades de un usuario sobre el 
     * sistema.
     * @return {@link #fFechaExpira}
     */
    @XmlTransient
    public String getFechaExpira() {
        return fFechaExpira;
    }
    
    /**
     * Guarda en el objeto la fecha en la que expiran las actividades de un 
     * usuario sobre el sistema.
     * @param fFechaExpira fecha de terminación de actividades en el sistema.
     */
    public void setFechaExpira(String fFechaExpira) {
        this.fFechaExpira = fFechaExpira;
    }
    
    /**
     * Retorna el identificador para determinar si la clave se cambio por primera vez.
     * @return {@link #iCambiaClave}
     */
    @XmlTransient
    public Integer getCambiaClave() {
        return iCambiaClave;
    }
    
    /**
     * Guarda en el objeto el identificador del cambio de clave por primera vez 
     * que realiza un usuario.
     * @param iCambiaClave identificador de primera vez de cambio de clave
     */
    public void setCambiaClave(Integer iCambiaClave) {
        this.iCambiaClave = iCambiaClave;
    }
    
    /**
     * Retorna las iniciales del nombre de usuario para el ingreso al sistema.
     * @return {@link #cIniciales}
     */
    @XmlTransient
    public String getIniciales() {
        return cIniciales;
    }
    
    /**
     * Guarda en el objeto las iniciales del nombre de usuario para el ingreso 
     * al sistema.
     * @param iniciales iniciales del usuario.
     */
    public void setIniciales(String iniciales) {
        this.cIniciales = iniciales;
    }
    
    /**
     * Retorna la fecha en que expira la clave.
     * @return {@link #fFechaExpclave}
     */
    @XmlTransient
    public String getFechaExpclave() {
        return fFechaExpclave;
    }
    
    /**
     * Guarda en el objeto la fecha en que expira la clave.
     * @param fFechaExpclave fecha en que expira la clave.
     */
    public void setFechaExpclave(String fFechaExpclave) {
        this.fFechaExpclave = fFechaExpclave;
    }
    
    /**
     * Retorna la oficina de certificación a la cual pertenece el usuario.
     * @return {@link #oficinaCertificacion};
     */
    @XmlTransient
    public OficinaCertificacionANI getOficinaCertificacion() {
        return oficinaCertificacion;
    }
    
    /**
     * Guarda en el objeto la oficina de certificación a la cual pertenece el usuario.
     * @param oficinaCertificacion oficina de certificación a la cual pertenece el usuario.
     */
    public void setOficinaCertificacion(OficinaCertificacionANI oficinaCertificacion) {
        this.oficinaCertificacion = oficinaCertificacion;
    }
    
    /**
     * Retorna la relación entre el usuario y la entidad a la cual está asociado el usuario.
     * @return {@link #usuarioEntidad}. 
     */
    @XmlTransient
    public UsuarioEntidad getUsuarioEntidad() {
        return usuarioEntidad;
    }

    /**
     * Guarda en el objeto la relación entre el usuario y la entidad a la cual está asociado el usuario.
     * @param entidad objeto de la clase {@link co.gov.rnec.srcw.model.ani.UsuarioEntidad UsuarioEntidad}
     *                con la relación.
     */
    public void setUsuarioEntidad(UsuarioEntidad entidad) {
        this.usuarioEntidad = entidad;
    }
    
    /**
     * Retorna el nombre de la entidad a la cual está asociado el usuario.
     * @return {@link #nombreEntidad}.
     */
    @XmlTransient
    public String getNombreEntidad() {
        return nombreEntidad;
    }

    /**
     * Guarda en el objeto el nombre de la entidad a la cual está asociado el usuario.
     * @param nombreEntidad nombre de la entidad.
     */
    public void setNombreEntidad(String nombreEntidad) {
        this.nombreEntidad = nombreEntidad;
    }
    
    /**
     * <p>Retorna el correo electrónico del usuario.</p>
     * 
     * @return {@link #cCorreo}.
     */
    @XmlTransient
    public String getcCorreo() {
        return cCorreo;
    }
    
    /**
     * <p>Establece el correo electronico del usuario.</p>
     * 
     * @param cCorreo
     *        correo electrónico a asignar.
     */
    public void setcCorreo(String cCorreo) {
        this.cCorreo = cCorreo;
    }
    
    /**
     * <p>Retorna si el usuario puede o no generar certificados para la oficina a la cual pertenece.</p>
     * 
     * @return {@link #certificacionOficina}.
     */
    @XmlTransient
    public Boolean getCertificacionOficina() {
        return certificacionOficina;
    }
    
    /**
     * <p>Establece si el usuario puede o no generar certificados para la oficina a la cual pertenece.</p>
     * 
     * @param certificacionOficina
     *        {@code true} si el usuario puede generar certificaciones, {@code false} en caso contrario.
     */
    public void setCertificacionOficina(Boolean certificacionOficina) {
        this.certificacionOficina = certificacionOficina;
    }
    
    /**
     * <p>Retorna si el usuario puede o no generar certificados para otras oficinas.</p>
     * 
     * @return {@link #certificacionOtrasOficinas}.
     */
    @XmlTransient
    public Boolean getCertificacionOtrasOficinas() {
        return certificacionOtrasOficinas;
    }
    
    /**
     * <p>Establece si el usuario puede o no generar certificados para otras oficinas.</p>
     * 
     * @param certificacionOtrasOficinas
     *        {@code true} si el usuario puede generar certificaciones, {@code false} en caso contrario.
     */
    public void setCertificacionOtrasOficinas(Boolean certificacionOtrasOficinas) {
        this.certificacionOtrasOficinas = certificacionOtrasOficinas;
    }
    
    public Integer getUsuarioSistema() {
        return usuarioSistema;
    }
    
    public void setUsuarioSistema(Integer usuarioSistema) {
        this.usuarioSistema = usuarioSistema;
    }
    
    public void actualizaClave() {
        this.cClave = this.nuevaClave;
    }
}
