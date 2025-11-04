package co.gov.rnec.srcw.business.beans;

import co.gov.rnec.srcw.business.admin.AdministrarGrupos;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.AdministrarGruposDAO;
import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.SgrCatalogoDao;
import co.gov.rnec.srcw.dataaccess.dao.ClaseDocDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.dataaccess.dao.VigenciaDao;
import co.gov.rnec.srcw.dataaccess.dao.ani.ParticulaDAO;
import co.gov.rnec.srcw.firmahuelladigital.FirmaHuellaDigitalService;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.sgr.SgrGrupo;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrCatalogo;
import co.gov.rnec.srcw.model.sgr.SgrOpcionMenu;
import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;

/**
 * Clase Bean encargada de la administracion de usuarios desde las paginas
 * insertarUsuarios editarUsuarios consultarUsuarios detalleUsuarios
 * consultarUsuariosClave y reseteoClave
 *
 * <p>
 * Fecha de Creación: 23/11/2018</p>
 *
 * @author sergio portilla
 * 
 * <p>Modificado: 2019-08-26</p>
 * <p>Se agrega validación y actualización de firmaHuellaDigital cuando se crean y 
 * actualizan usuarios</p>
 * <p>Cesar Cañas</p>
 * 
 * <p>Modificado: 2022-12-26</p>
 * <p>Hu 58; se agregan los metodos para realizar reseteo masivo de contraseñas, ademas los
 * metodos para validar que el reseteo de clave se realice a usuarios activos</p>
 * <p>Cristhian Pinillos</p>
 */
@ViewScoped
@ManagedBean
public class AdministrarUsuariosBean extends AbstractCtrl {

    /** Usuarios obtenidos de la consulta Tipos de documentos activos */
    private List<SgrUsuario> usuarios;
    /** Tipos de documentos en el sistema */
    private List<ClaseDoc> tiposDocumentos;
    /** Grupos activos del sistema */
    private List<SgrGrupo> gruposActivos;
    /** Oficinas disponibles */
    private List<Oficina> oficinas;
    /** Filtro de oficinas para la tabla 'oficinas' */
    private List<Oficina> oficinasFiltro;
    /** Filtro de oficinas para la tabla 'oficinas' en formularios de edicion e insercion*/
    private List<Oficina> oficinasFiltroEdIn;
    /** Roles asignados al grupo, convierte de Set a List la lista de roles. */
    private List<SgrRolesSistema> listaRoles;
    /** Lista de los usuarios seleccionados en la tabla de usuarios encontrados. */
    private List<SgrUsuario> usuariosSeleccionados;

    /** Datos diligenciados en formulario de consulta usuarios/reseteoContraseña */
    private SgrUsuario datosUsuario = new SgrUsuario();
    /** Usuario Seleccionado de la lista */
    private SgrUsuario usuarioSelect = new SgrUsuario();
    /** Estados de los usuarios a consultar en usuarios/reseteoContraseña */
    private SgrCatalogo estadoUsuario = new SgrCatalogo();
    /** Datos diligenciados para la creacion de un nuevo usuario */
    private SgrUsuario nuevoUsuario;
    /** Atributo que permite conocer si un usuario esta o no en ANI */
    private Ani AniUser;
    /** Estado de usuario en la creación y edición. */
    private String estadoUsuarioStr;
    
    /** Permite obtener el numero de particula para el usuario a insertar*/
    private ParticulaDAO particulas = new ParticulaDAO();
    
    /** Atributo que permite obtener los grupos activos almacenados en BD */
    private AdministrarGruposDAO gruposDao = new AdministrarGruposDAO();
    /** Atributo que permite crear nuevas auditorias en BD */
    private AuditoriaDAO auditoriaDao = new AuditoriaDAO();
    /** Atributo que permite obtener los documentos activos almacenados en BD */
    private ClaseDocDao claseDocDao = new ClaseDocDao();
    /** Atributo que permite obtener todas las oficinas almacenadas en BD */
    private OficinaDao oficinasDao = new OficinaDao();
    /** Atributo que permite buscar los estados de objetos desde BD */
    private SgrCatalogoDao estadosDao = new SgrCatalogoDao();
    /** Atributo que permite buscar, editar y crear nuevos usuarios en BD */
    private SgrUsuarioDao usuariosDao = new SgrUsuarioDao();
    /** Atributo que permite verificar la vigencia del usuario en BD Federada */
    private VigenciaDao vigenciaDao = new VigenciaDao();

    /** Busqueda de literales desde languages.Mensajes */
    private static final ResourceBundle rb = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
    /** Busqueda de literales desde config.SrcwConfig */
    private static final ResourceBundle pb = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig");
    /** Atributo que permite obtener el numero de la vigencia de clave */
    private static final int VIGENCIA_CLAVE_PARAMETRO = Integer.parseInt(pb.getString("VIGENCIA_CLAVE_PARAMETRO"));
    /** Atributo que permite habilitar para cambio de clave */
    private static final char CAM_CLA = pb.getString("CAM_CLA").charAt(0);
    /** Atributo que obtiene el estado 0 para certificacion de oficinas*/
    private static final char ESTADO_CERO = pb.getString("ESTADO_CERO").charAt(0);
    /** Atributo que obtiene el tipo CC de documento para la insercion de usuario*/
    private static final String CEDULA_DE_CIUDADANIA = pb.getString("CEDULA_DE_CIUDADANIA");
    /**Atributo que obtiene el valor de alguno de elos parametros del sistema*/
    private JpaGenericController<Parametro> parametro = new JpaGenericController<>(Parametro.class);
    /**
     * Servicio para realizar operaciones sobre la huella digital
     */
    FirmaHuellaDigitalService firmaHuellaDigitalService;

    /**
     * Atributo que permite visualizar la pagina de insercion
     */
    private boolean insertarPage;
    /**
     * Atributo que permite visualizar la pagina de edicion
     */
    private boolean editarPage;
    /**
     * Atributo que permite visualizar la pagina de detalle
     */
    private boolean detallePage;
    /**
     * Atributo que permite visualizar la pagina principal
     */
    private boolean principalPage = true;
    /**
     * Atributo que permite o niega el diligenciamiento de 'Nombre Completo'
     */
    private boolean campoEditable;
    /**
     * Variable booleana para indicar si un botón está habilitado o no
     */
    private boolean disabled = true;
    /**
     *Atributo que indica si se señcciona resetar la contraseña al editar la 
     * informacion de un usuario
     */
    private boolean modificarContrasena = false;
    /**
     * Permite cambiar el campo "cedula" segun el tipo de documento
     */
    private String mask;
    /**
     * Fecha Actual
     */
    private Date fechaActual = new Date();
    
    /*
    Todos los roles asignados al usuario seleccionado.
     */
    private String rolesAsignados;
    
    /*
    Todos los roles del grupo.
     */
    private List<SgrRolesSistema> rolesGrup = new ArrayList<>();
    
    /**
    Lista de todos los roles existentes
     */
    private List<SgrRolesSistema> roles;
    
    /** 
     * Roles que no estan asignados en el grupo seleccionado.
     */
    private List<SgrRolesSistema> listaRolesDisponibles;
     
    /**
     * Lista que almacenara los roles seleccionados de un data table
     */
    private List<SgrRolesSistema> rolesSeleccionados = new ArrayList<>();
    
    /**
     * Lista de los roles previamente seleccionados a retirar de un data table
     */
    private List<SgrRolesSistema> rolesRetirados = new ArrayList<>();
    
    /**
     * Lista de los roles previamente seleccionados a retirar de un data table
     */
    private List<SgrRolesSistema> rolesGrupoActivos = new ArrayList<>();
    
    /**
     * Grupo seleccionado para consultar.
     */
    private SgrGrupo grupoSeleccionado;
    
    /**
     * Variable booleana para ver las tablas de editar roles
     */
    private Boolean verTablas = true;
    
    /**
     * Variable booleana para ver las tablas de editar roles
     */
    private Boolean seleccionGrupo = false;
    
    /**
     * Creates a new instance of AdministrarUsuariosBean
     */
    @PostConstruct
    public void init() {
        tiposDocumentos = claseDocDao.buscarClaseDocActivos();
        gruposActivos = gruposDao.buscarGruposActivos();
        oficinas = oficinasDao.buscarTodos();
        this.firmaHuellaDigitalService = new FirmaHuellaDigitalService();
    }

    /**
     * Metodo que realiza la busqueda de los usuarios segun los campos que se
     * encuentren rellenos
     */
    public void consultarUsuariosFiltro() {
        RequestContext context = RequestContext.getCurrentInstance();
        if ((datosUsuario.getLogin().isEmpty()||datosUsuario.getLogin() == null) && datosUsuario.getIdGrupo() == null && datosUsuario.getIdTipoDoc() == null &&
                (datosUsuario.getNumeroDocumento() == null ||  datosUsuario.getNumeroDocumento().isEmpty()) && datosUsuario.getIdOficina() == null &&
                (datosUsuario.getNombre() == null ||  datosUsuario.getNombre().isEmpty()) && datosUsuario.getIdEstado() == null &&
                (estadoUsuarioStr.isEmpty() || estadoUsuario == null) && datosUsuario.getIdTipoDoc() == null && datosUsuario.getIdOficina() == null) {
            FacesContext.getCurrentInstance().addMessage(datosUsuario.getNumeroDocumento(), new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.camposConsulta"), ""));
            usuarios = new ArrayList<SgrUsuario>();
        } else {
            if (estadoUsuarioStr != null) {
                if (estadoUsuarioStr.equals("A")) {
                    datosUsuario.setIdEstado(estadosDao.buscarPorCodigo(PropertyGetter.getConfigProperty("USUARIO_ACTIVO")));
                } else if (estadoUsuarioStr.equals("I")) {
                    datosUsuario.setIdEstado(estadosDao.buscarPorCodigo(PropertyGetter.getConfigProperty("USUARIO_INACTIVO")));
                } else if (estadoUsuarioStr.equals("T")) {
                    datosUsuario.setIdEstado(null);
                }
            }
            usuarios = usuariosDao.buscarFiltroUsuario(datosUsuario.getLogin(), datosUsuario.getIdTipoDoc(), datosUsuario.getNumeroDocumento(), datosUsuario.getNombre(), datosUsuario.getIdGrupo(), datosUsuario.getIdOficina(), datosUsuario.getIdEstado());
            context.execute("window.scrollBy(0,10000);");
            if (usuarios.size() == 0) {
                FacesContext.getCurrentInstance().addMessage(datosUsuario.getNumeroDocumento(), new FacesMessage(FacesMessage.SEVERITY_ERROR,rb.getString("adminUsuarios.msg.notFoudUsers"), ""));
            }
        }
    }

    /**
     * Metodo que guarda en base de datos la auditoria del usuario generado
     * segun los parametros asignados
     *
     * @param columna trae el tipo de dato que se modifico
     * @param anterior trae el valor que se encontraba almacenado previamente en
     * la base de datos
     * @param nuevo trae el nuevo valor que se asigno al dato en la base de
     * datos
     * @throws Exception
     */
    public void generarAudutoria(String columna, String anterior, String nuevo) throws Exception {
        Auditoria edicionUsuario = new Auditoria();
        edicionUsuario.setFechaCambio(fechaActual);
        edicionUsuario.setIdUsuario(usuariosDao.buscarUsuario(super.getUserLogin()));
        edicionUsuario.setIdTabla(new AudTabla(new Long(PropertyGetter.getConfigProperty("TABLA_SGR_USUARIO"))));
        edicionUsuario.setIdColumna(new AudColumna(new Long(PropertyGetter.getConfigProperty(columna))));
        edicionUsuario.setValorAnterior(anterior);
        edicionUsuario.setValorNuevo(nuevo);
        auditoriaDao.create(edicionUsuario);
    }

    /**
     * Metodo que valida que el campo de oficina no este vacio y que el grupo no
     * se encuentre en estado eliminado. Si se cumple prosigue con el proceso de
     * edicion de usuario
     * @throws java.lang.Exception
     */
    public void validarCamposEdicion() throws Exception {
        RequestContext context = RequestContext.getCurrentInstance();
        if (usuarioSelect.getIdGrupo() == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.faltaDiligenc") + " " + rb.getString("adminUsuarios.label.grupoI"), ""));
        } else {
            validarGrupo();
        }
        if (usuarioSelect.getIdOficina() == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.faltaDiligenc") + " " + rb.getString("adminUsuarios.label.oficinaAsigI"), ""));
        } else if (usuarioSelect.getIdGrupo() != null && usuarioSelect.getIdOficina() != null){
            if (gruposDao.buscarGrupoCompleto(usuarioSelect.getIdGrupo().getId()).getIdEstado().getCodigo().equals(pb.getString("SGR_CATALOGO_ESTADO_GRUPO_ELIMINADO"))) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.grupoEliminado"), ""));
                usuarioSelect.setIdGrupo(null);
            } else if (listaRoles == null || listaRoles.isEmpty() || listaRoles.size() == 0) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.listaRolesVacia"), ""));
                    context.execute("goToTop();");
                }else
                {
                context.execute("PF('actualizar').show();");
            }
        }
    }

    /**
     * Metodo que guarda los cambios realizados al usuario y guarda la auditoria
     * de las modificaciones segun el campo editado
     * @throws java.lang.Exception
     * 
     * <p>Modificado: 2019-08-26</p>
     * <p>Metodo agregado para verificar y modificar oficina de firma y huella digital de funcionario</p>
     * <p>Cesar Cañas</p>
     * 
     * <p>Modificado: 2022-12-26</p>
     * <p>Se modifica el metodo, se agrega la validacion de una bandera llamda modificarContrasena
     *    para identificar si se selecciono la opcion de resetear clave cuando se edita un usuario</p>
     * <p>Cristhian Pinillos</p>
     */
    public void editarUsuario() throws Exception {
        SgrUsuario compare = usuariosDao.buscarUsuario(usuarioSelect.getLogin());
        RequestContext context = RequestContext.getCurrentInstance();
        if (estadoUsuarioStr.equals("A")) {
            usuarioSelect.setIdEstado(estadosDao.buscarPorCodigo(PropertyGetter.getConfigProperty("USUARIO_ACTIVO")));
        } else if (estadoUsuarioStr.equals("I")) {
            usuarioSelect.setIdEstado(estadosDao.buscarPorCodigo(PropertyGetter.getConfigProperty("USUARIO_INACTIVO")));
        }
        
        if (usuarioSelect.getCorreo().equals(compare.getCorreo())
                && usuarioSelect.getTelefono().equals(compare.getTelefono())
                && usuarioSelect.getExtension().equals(compare.getExtension())
                && usuarioSelect.getIdGrupo().equals(compare.getIdGrupo())
                && usuarioSelect.getIdOficina().equals(compare.getIdOficina())
                && usuarioSelect.getFechaInicio().equals(compare.getFechaInicio())
                && usuarioSelect.getFechaExpiracion().equals(compare.getFechaExpiracion())
                && usuarioSelect.getIdEstado().getId().equals(compare.getIdEstado().getId())
                && usuarioSelect.getSgrRolesSistemaList().equals(listaRoles) 
                && modificarContrasena==false){
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.noCambiosEdit")+" "+ usuarioSelect.getLogin(), ""));
        } else if (usuarioSelect.getCorreo().equals(compare.getCorreo())
                && usuarioSelect.getTelefono().equals(compare.getTelefono())
                && usuarioSelect.getExtension().equals(compare.getExtension())
                && usuarioSelect.getIdGrupo().equals(compare.getIdGrupo())
                && usuarioSelect.getIdOficina().equals(compare.getIdOficina())
                && usuarioSelect.getFechaInicio().equals(compare.getFechaInicio())
                && usuarioSelect.getFechaExpiracion().equals(compare.getFechaExpiracion())
                && usuarioSelect.getIdEstado().getId().equals(compare.getIdEstado().getId())
                && modificarContrasena==true){
            
            resetearClaveAlUser();
            context.execute("PF('actualizado').show();");
            
        }else {
            fechaActual = new Date();
            estadoUsuarioStr = null;
            usuarioSelect.setFechaCreacion(usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getFechaCreacion());
            usuarioSelect.setFechaModificacion(fechaActual);
            usuarioSelect.setIdUsuarioModificacion(usuariosDao.buscarUsuario(super.getUserLogin()));
            usuarioSelect.setNumeroModificaciones(usuarioSelect.getNumeroModificaciones() + 1);
            usuarioSelect.setIdGrupo(gruposDao.buscarGrupoCompleto(usuarioSelect.getIdGrupo().getId()));
            usuarioSelect.setSgrRolesSistemaList(listaRoles);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            if (!usuarioSelect.getCorreo().equals(compare.getCorreo())) {
                generarAudutoria("AUD_COLUMNA_USER_CORREO",
                        usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getCorreo(),
                        usuarioSelect.getCorreo());
            }
            if (!usuarioSelect.getTelefono().equals(compare.getTelefono())) {
                generarAudutoria("AUD_COLUMNA_USER_TELEFONO",
                        usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getTelefono(),
                        usuarioSelect.getTelefono());
            }
            if (!usuarioSelect.getExtension().equals(compare.getExtension())) {
                generarAudutoria("AUD_COLUMNA_USER_EXTENSION",
                        usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getExtension(),
                        usuarioSelect.getExtension());
            }
            if (!usuarioSelect.getIdGrupo().equals(compare.getIdGrupo())) {
                generarAudutoria("AUD_COLUMNA_USER_ID_GRUPO",
                        usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getIdGrupo() == null ? ""
                        : usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getIdGrupo().getNombre(),
                        usuarioSelect.getIdGrupo().getNombre());
            }
            if (!usuarioSelect.getIdOficina().equals(compare.getIdOficina())) {
                generarAudutoria("AUD_COLUMNA_USER_ID_OFICINA",
                        usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getIdOficina() == null ? ""
                        : usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getIdOficina().getDescripcion(),
                        usuarioSelect.getIdOficina().getDescripcion());

                //Metodo agregado para verificar y modificar oficina de firma y huella digital de funcionario
                this.modificarOficinaFirmaActivaFuncionario(usuarioSelect);
            }
            if (!usuarioSelect.getFechaInicio().equals(compare.getFechaInicio())) {
                generarAudutoria("AUD_COLUMNA_USER_FCH_INICIO",
                        sdf.format(usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getFechaInicio()),
                        sdf.format(usuarioSelect.getFechaInicio()));
            }
            if (!usuarioSelect.getFechaExpiracion().equals(compare.getFechaExpiracion())) {
                generarAudutoria("AUD_COLUMNA_USER_FCH_EXPIRA",
                        sdf.format(usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getFechaExpiracion()),
                        sdf.format(usuarioSelect.getFechaExpiracion()));
            }
            if (!usuarioSelect.getIdEstado().getId().equals(compare.getIdEstado().getId())) {
                generarAudutoria("AUD_COLUMNA_USER_ID_ESTADO",
                        usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getIdEstado().getDescripcion(),
                        usuarioSelect.getIdEstado().getDescripcion());
            }
            usuariosDao.edit(usuarioSelect, usuarioSelect.getId());
            
            if (modificarContrasena==true){
                resetearClaveAlUser();
                this.setModificarContrasena(false);
            }
            
            context.execute("PF('actualizado').show();");
        }
    }

    /**
     * Metodo que realiza la edicion de contraseña del usuario consultado Guarda
     * en base de datos la auditoria de cambio (AUDITORIA) Guarda en base de
     * datos el tipo de cambio (SGR_CAMBIO_CLAVE)
     */
    public void resetearClaveAlUser() {
        RequestContext context = RequestContext.getCurrentInstance();
            usuarioSelect.setCambioClave(CAM_CLA);
            usuarioSelect.setPassword(usuariosDao.asignarClavePorDefecto().getValor());

            SgrCatalogoDao catalogoDao = new SgrCatalogoDao();
            SgrCatalogo tipoCambio = catalogoDao.buscarPorCodigo(PropertyGetter.getConfigProperty("RESETEO_CLAVE"));

            try {
                usuariosDao.cambiarClave(usuarioSelect, usuariosDao.buscarUsuario(super.getUserLogin()).getId(), tipoCambio);
                context.execute("PF('cambioExitoso').show();");
            } catch (Exception ex) {
                Logger.getLogger(AdministrarUsuariosBean.class.getName()).log(Level.SEVERE, null, ex);
                super.addMessageDetails(
                        null, 
                        AbstractCtrl.MENSAJES_GLOBALES, 
                        "adminUsuarios.msg.reset.clave.error", 
                        FacesMessage.SEVERITY_ERROR, 
                        ex != null && ex.getMessage() != null ? ex.getMessage().replaceAll("'", "") : ""
                );
            }
    }
    
    /**
     * Metodo que realiza la edicion de contraseñas de varios usuarios seleccionados en la 
     * en la consulta de usuarios.
     * Guarda en base de datos la auditoria de cambio (AUDITORIA) 
     * Guarda en base de datos el tipo de cambio (SGR_CAMBIO_CLAVE)
     */
    public void resetearClaveVariosUsuarios() {
        RequestContext context = RequestContext.getCurrentInstance();

        for (SgrUsuario usuarioSel : usuariosSeleccionados) {
            usuarioSel.setCambioClave(CAM_CLA);
            usuarioSel.setPassword(usuariosDao.asignarClavePorDefecto().getValor());
        }
        
        SgrCatalogoDao catalogoDao = new SgrCatalogoDao();
        SgrCatalogo tipoCambio = catalogoDao.buscarPorCodigo(PropertyGetter.getConfigProperty("RESETEO_CLAVE"));

        try {
            usuariosDao.cambiarClaveVariosUsuarios(usuariosSeleccionados, usuariosDao.buscarUsuario(super.getUserLogin()).getId(), tipoCambio);
            context.execute("PF('cambioExitoso').show();");
        } catch (Exception ex) {
            Logger.getLogger(AdministrarUsuariosBean.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessageDetails(
                    null,
                    AbstractCtrl.MENSAJES_GLOBALES,
                    "adminUsuarios.msg.reset.clave.error",
                    FacesMessage.SEVERITY_ERROR,
                    ex != null && ex.getMessage() != null ? ex.getMessage().replaceAll("'", "") : ""
            );
        }
        
        
    }

    /**
     * Metodo que devuelve el nombre completo del usuario desde ANI en
     * inserarUsuarios
     *
     * @param cedulaCiudadania Recibe la cedula para buscar mediante esta el
     * nombre del usuario
     * @return Nombre completo del usuario
     */
    public String consultarUsuarioAni(Long cedulaCiudadania) {
        JpaGenericController<Ani> aniDao = new JpaGenericController<>(Ani.class);
        setAniUser(aniDao.find(cedulaCiudadania));
        String nombreCompleto;
        
        if (getAniUser() != null) {
            String particula = "";

            if (getAniUser().getPARId() != null && getAniUser().getPARId() != 0) {
                Particula p = particulas.buscarParticula(getAniUser().getPARId());
                
                if (p != null)  {
                    particula = p.getPARDescr();
                }
            }
            
            nombreCompleto = getAniUser().getANINombre1()
                    + (getAniUser().getANINombre2() != null && !getAniUser().getANINombre2().isEmpty() ? " " + getAniUser().getANINombre2() : "")
                    + " " + getAniUser().getANIApellido1()
                    + (getAniUser().getPARId() != null && getAniUser().getPARId() != 0 ? " " + particula : "")
                    + (getAniUser().getANIApellido2() != null && !getAniUser().getANIApellido2().isEmpty() ? " " + getAniUser().getANIApellido2() : "");
            return nombreCompleto;
        } else {
            return null;
        }
    }

    /**
     * Metodo que permite segun el String obtenido, visualizar las paginas
     * especificadas y ocultar las paginas que se dejan de utilizar
     * 
     * @param page Pagina donde se redirige
     */
    public void navegar(String page) {
        RequestContext context = RequestContext.getCurrentInstance();
        if (page.equals("insertar")) {
            context.execute("PF('oficinaInsert').clearFilters(); oficinaInsert.unselectAllRows()");
            insertarUsuarioPage();
            principalPage = false;
            insertarPage = true;
        }
        else if (page.equals("regresar")) {
            principalPage = true;
            insertarPage = false;
            editarPage = false;
            detallePage = false;
        }
        else if (page.equals("cancelar")) {
            try {
                FacesContext.getCurrentInstance().getExternalContext().redirect("main.jsp");
            } catch (IOException ex) {
                Logger.getLogger(AdministrarGrupos.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        else if (page.equals("detalle")) {
            setUsuarioSelect(usuariosDao.buscarUsuario(usuarioSelect.getLogin()));
            principalPage = false;
            detallePage = true;
            insertarPage = false;
            editarPage = false;
        }
        else if (page.equals("editar")) {
            if(datosUsuario.getIdOficina() == null){ 
            }
            setUsuarioSelect(usuariosDao.buscarUsuario(usuarioSelect.getLogin()));
            usuarioSelect.setIdEstado(estadosDao.buscarPorCodigo(usuarioSelect.getIdEstado().getCodigo()));
            estadoUsuarioStr = 
                    usuarioSelect.getIdEstado().getCodigo().equals(PropertyGetter.getConfigProperty("USUARIO_ACTIVO")) ? "A" : 
                    (usuarioSelect.getIdEstado().getCodigo().equals(PropertyGetter.getConfigProperty("USUARIO_INACTIVO")) ?  "I" : "T");
            if (usuarioSelect.getIdGrupo() != null) {
                this.seleccionGrupo = false ;
                validarRolesEditar();
                setInactivo(gruposDao.buscarGrupoCompleto(usuariosDao.buscarUsuario(usuarioSelect.getLogin()).getIdGrupo().getId()).getIdEstado().getCodigo().equals(pb.getString("SGR_CATALOGO_ESTADO_GRUPO_ELIMINADO")));
            }
            detallePage = false;
            editarPage = true;
        }
    }

    /**
     * Post Ccnstructor que inicializa los valores en insertar usuario
     */
    public void insertarUsuarioPage() {
        nuevoUsuario = new SgrUsuario();
        nuevoUsuario.setIdTipoDoc(claseDocDao.buscarClaseDoc(CEDULA_DE_CIUDADANIA));
        setGruposActivos(gruposDao.buscarGruposActivos());
        validarDocumentoUsuario();
        estadoUsuarioStr = "A";
        limpiarListas();
        this.seleccionGrupo = false;
    }

    /**
     * Metodo que valida el campo nombre para ser habilitado cuando se realiza
     * cambio en tipo doc para CC Realiza la validacion del campo numero de
     * documento, asignando solamente valores numericos cuando tipo doc es CC
     * Diligencia el nombre de usuario segun la cedula indicada Valida que la
     * cedula este en estado activo
     */
    public void validarDocumentoUsuario() {
        if (nuevoUsuario.getIdTipoDoc().equals(new ClaseDoc(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA")))) {
            setCampoEditable(true);
            setMask("value = value.replace(/[^0-9]/i , '')");
            if (nuevoUsuario.getNumeroDocumento() != null) {
                if (consultarUsuarioAni(Long.parseLong(nuevoUsuario.getNumeroDocumento())) == null) {
                    erroresInsercion(false);
                    nuevoUsuario.setNombre("");
                    nuevoUsuario.setNumeroDocumento(null);
                } else {
                    if (getAniUser().getVIGId() == 1 || getAniUser().getVIGId() == 0) {
                        nuevoUsuario.setNombre(consultarUsuarioAni(Long.parseLong(nuevoUsuario.getNumeroDocumento())));
                    } else {
                        erroresInsercion(false);
                        nuevoUsuario.setNombre("");
                        nuevoUsuario.setNumeroDocumento(null);
                    }
                }
            } else {
                nuevoUsuario.setNombre(null);
            }
        } else {
            setCampoEditable(false);
            setMask("");
            nuevoUsuario.setNombre(null);
        }
    }
    
    /**
     * Metodo que realiza la validacion de que el login del nuevo usuario no sea
     * igual a uno ya existente
     * Pre validacion del usuario que rectifica que los campos esten
     * diligenciados y realiza la revision de la cedula que no sea existente con
     * otro usuario de Srcw
     */  
    public void erroresInsercion(boolean insertar){
        boolean camposDiligenciados = true;
        RequestContext c = RequestContext.getCurrentInstance();
         
        if(nuevoUsuario.getNumeroDocumento() != null && !nuevoUsuario.getNumeroDocumento().equals("") && nuevoUsuario.getIdTipoDoc().equals(new ClaseDoc(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA")))){
            if (consultarUsuarioAni(Long.parseLong(nuevoUsuario.getNumeroDocumento())) == null) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.noExisteANI") + " NUIP diligenciada: " + nuevoUsuario.getNumeroDocumento(), ""));
                camposDiligenciados = false;
            } else {
                if (!(getAniUser().getVIGId() == 1 || getAniUser().getVIGId() == 0)) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,rb.getString("adminUsuarios.msg.noInsertVig") + " " + vigenciaDao.buscarTipoVigencia(getAniUser().getVIGId()).getVIGDescr() + ". NUIP diligenciada: " + nuevoUsuario.getNumeroDocumento(),""));
                    camposDiligenciados = false;
                }
            }
        }
        if(nuevoUsuario.getLogin() != null && !nuevoUsuario.getLogin().equals("")){
            if (!usuariosDao.buscarFiltroUsuario(nuevoUsuario.getLogin(), null, null, null, null, null, null).isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,rb.getString("adminUsuarios.msg.usrExistente"), ""));
                camposDiligenciados = false;
            }
        }
        
        for(int i=0; i < usuariosDao.buscarUsuarioCedula(nuevoUsuario.getNumeroDocumento()).size(); i++){
            if (usuariosDao.buscarUsuarioCedula(nuevoUsuario.getNumeroDocumento()).get(i).getNumeroDocumento().equals(nuevoUsuario.getNumeroDocumento())) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,rb.getString("adminUsuarios.msg.grupoExistente"), ""));
                camposDiligenciados = false;
                break;
            }
        }
        
        if(nuevoUsuario.getCorreo() != null && !nuevoUsuario.getCorreo().equals("")){
            String regex = obtenerExpresionCorreo(true);
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(nuevoUsuario.getCorreo());
            if (!matcher.matches()){
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,rb.getString("adminUsuarios.msg.noExistcorreo"),""));
                camposDiligenciados = false;
            }
        }
        if(insertar){
            try {
                if (nuevoUsuario.getNumeroDocumento().equals("")) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.faltaDiligenc") + " " + rb.getString("adminUsuarios.label.numeroDocI"), ""));
                    camposDiligenciados = false;
                }
                if (nuevoUsuario.getNombre() == null || nuevoUsuario.getNombre().equals("")) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.faltaDiligenc") + " " + rb.getString("adminUsuarios.label.nombreCompI"), ""));
                    camposDiligenciados = false;
                }
                if (nuevoUsuario.getLogin().equals("")) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.faltaDiligenc") + " " + rb.getString("adminUsuarios.label.usuarioI"), ""));
                    camposDiligenciados = false;
                }
                if (nuevoUsuario.getCorreo().equals("")) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.faltaDiligenc") + " " + rb.getString("adminUsuarios.label.correoI"), ""));
                    camposDiligenciados = false;
                }
                if (nuevoUsuario.getIdGrupo() == null) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.faltaDiligenc") + " " + rb.getString("adminUsuarios.label.grupoI"), ""));
                    camposDiligenciados = false;
                }
                if (nuevoUsuario.getIdOficina() == null) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.faltaDiligenc") + " " + rb.getString("adminUsuarios.label.oficinaAsigI"), ""));
                    camposDiligenciados = false;
                }
                if (nuevoUsuario.getFechaInicio()== null) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.faltaDiligenc") + " " + rb.getString("adminUsuarios.label.fechaInicioI"), ""));
                    camposDiligenciados = false;
                }
                if (nuevoUsuario.getFechaExpiracion()== null) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.faltaDiligenc") + " " + rb.getString("adminUsuarios.label.fechaExpiraI"), ""));
                    camposDiligenciados = false;
                }
                if (listaRoles == null || listaRoles.isEmpty() || listaRoles.size() == 0) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.listaRolesVacia"), ""));
                    camposDiligenciados = false;
                    c.execute("goToTop();");
                }
                
                if (camposDiligenciados) {
                    RequestContext context = RequestContext.getCurrentInstance();
                    List<SgrUsuario> repetido = usuariosDao.buscarUsuarioCedula(nuevoUsuario.getNumeroDocumento());
                    if (repetido.size() != 0 ){
                        int cantidadRepeat = 0;
                        for (SgrUsuario x : repetido) {
                            if( x.getIdTipoDoc().equals(nuevoUsuario.getIdTipoDoc())) {
                                cantidadRepeat ++;
                                setUsuarioSelect(x);
                            }
                        }
                        if (cantidadRepeat >= 1) {
                            context.execute("PF('existe').show();");
                        } else {
                            guardarUsuario();
                        }
                    } else {
                        guardarUsuario();
                    }
                }  
            } catch (Exception ex) {
                Logger.getLogger(AdministrarUsuariosBean.class.getName()).log(Level.SEVERE, null, ex);
                super.addMessage(
                        null, 
                        AbstractCtrl.MENSAJES_GLOBALES, 
                        "adminUsuarios.msg.error.creacion", 
                        FacesMessage.SEVERITY_ERROR, 
                        ex != null ? ex.getMessage().replaceAll("'", "") : ""
                );
            }
            
        }
    }

    /**
     * Metodo que permite validar si el grupo es inactivo
     */
    public void validarGrupo() {
        RequestContext context = RequestContext.getCurrentInstance();
        if (usuarioSelect.getFechaExpiracion().before(fechaActual) && estadoUsuarioStr.equals("A")){
            context.execute("PF('cambiarFecha').show();");
        }
        boolean activo = gruposDao.buscarGrupoCompleto(usuarioSelect.getIdGrupo().getId()).getIdEstado().getCodigo().equals(pb.getString("SGR_CATALOGO_ESTADO_GRUPO_ELIMINADO"));
        if (activo) {
            FacesContext.getCurrentInstance().addMessage(usuarioSelect.getNumeroDocumento(), new FacesMessage(FacesMessage.SEVERITY_ERROR, rb.getString("adminUsuarios.msg.grupoEliminado"), ""));
            usuarioSelect.getIdGrupo().setNombre("Seleccione...");
            usuarioSelect.setIdGrupo(null);
        }
    }
    
    private boolean inactivo;
    
    /**
     * Metodo que limpia las listas a mostrar en los data table.
     */
    private void limpiarListas(){
        seleccionGrupo = false;
        RequestContext c = RequestContext.getCurrentInstance();
        if (roles != null) {
            this.roles.clear();
        }
        if (listaRoles != null) {
            this.listaRoles.clear();
        }
        if (listaRolesDisponibles != null) {
            this.listaRolesDisponibles.clear();
        }
        c.execute("PF('tablaRolesLista').clearFilters()");
        c.execute("PF('tablaRolesDisp').clearFilters()");
        updateDatatable(FacesContext.getCurrentInstance().getViewRoot());
    }

    /**
     * Atributo que indica la vista desde la que es llamado
     * si es true es llamado desde la vista editar 
     * si es false es llamado desde la vista insertar 
     * @param editar 
     */
    public void validarSeleccion(boolean editar){
        RequestContext context = RequestContext.getCurrentInstance();
        if(editar == true){
            if(seleccionGrupo == false){
                validarRolesEditar();
            }else{
                context.execute("PF('confirmEdit').show();");
            }
        }else{ 
            if(seleccionGrupo == false){
                validarRoles();
            }else{
                context.execute("PF('confirm').show();");
            }
        }
    }
    
    /**
     * Metodo que realiza la validacion de los roles asignados a un grupo
     * seleccionado en la pagina insertar usuario
     */
    public void validarRoles() {
        setInactivo(false);
        obtenerRoles();
        this.listaRolesDisponibles = this.roles;
        
        List<SgrRolesSistema> rolesAsig = new ArrayList<>();
        SgrUsuario rolesUser = nuevoUsuario == null ? usuarioSelect : nuevoUsuario;
        
        if (rolesUser.getIdGrupo() != null) {
            grupoSeleccionado = gruposDao.buscarGrupoCompleto(rolesUser.getIdGrupo().getId());
            // Se eliminan los roles inactivos del listado de roles asociados al grupo.
            List<SgrRolesSistema> rolesGrupo = new ArrayList<>(grupoSeleccionado.getSgrRolesSistemaList());
            
            for (int i = 0; i < rolesGrupo.size(); i++) {
                if (!rolesGrupo.get(i).getIdEstado().getCodigo().equals(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_ROL_ACTIVO"))) {
                    grupoSeleccionado.getSgrRolesSistemaList().remove(rolesGrupo.get(i));
                }
            }
            //roles para mostrar en el modal de ver roles
            this.rolesGrup = new ArrayList<>(grupoSeleccionado.getSgrRolesSistemaList());
            
            rolesUser.setIdGrupo(gruposDao.buscarGrupoCompleto(rolesUser.getIdGrupo().getId()));
            // Se llena la lista de roles disponibles para asignar al usuario
            for (int i = 0; i < grupoSeleccionado.getSgrRolesSistemaList().size(); i++) {
                if (rolesGrupo.get(i).getIdEstado().getCodigo().equals(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_ROL_ACTIVO"))) {
                    rolesAsig.add(rolesGrupo.get(i));
                }
            }
            // De la lista de los roles, se eliminan los roles que ya estan asociados al grupo
            listaRolesDisponibles.removeAll(rolesAsig);
            listaRoles = new ArrayList<>(grupoSeleccionado.getSgrRolesSistemaList());
            Collections.sort(listaRoles, new Comparator<SgrRolesSistema>() {
                @Override
                public int compare(SgrRolesSistema o1, SgrRolesSistema o2) {
                    return o1.getNombre().compareTo(o2.getNombre());
                }
            });
        }
        this.seleccionGrupo = true ;  
    }
    
    /**
     * Metodo que realiza la validacion de los roles asignados a un usuario y 
     * los roles quedan disponibles
     * 
     * seleccionado en la pagina de editar usuario
    */
    public void validarRolesEditar() {       
        setInactivo(false);
        obtenerRoles();
        List<SgrRolesSistema> rolesAsignados = null;
        if(this.seleccionGrupo == false ){
            rolesAsignados = new ArrayList<>(usuarioSelect.getSgrRolesSistemaList());
            grupoSeleccionado = gruposDao.buscarGrupoCompleto(usuarioSelect.getIdGrupo().getId());
        }else{
            grupoSeleccionado = gruposDao.buscarGrupoCompleto(usuarioSelect.getIdGrupo().getId());
            rolesAsignados = new ArrayList<>(grupoSeleccionado.getSgrRolesSistemaList());
            
        }
        this.listaRolesDisponibles = this.roles;
        // Se eliminan los roles inactivos del listado de roles asociados al usuario.
        List<SgrRolesSistema> listAux = new ArrayList<>(rolesAsignados) ;
        
        for (int i = 0; i < listAux.size(); i++) {
            if (!listAux.get(i).getIdEstado().getCodigo().equals(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_ROL_ACTIVO"))) {
                rolesAsignados.remove(listAux.get(i));
            }
        }
        //roles para mostrar en el modal de ver roles
        this.rolesGrup = new ArrayList<>(rolesAsignados);
        // De la lista de los roles, se eliminan los roles que ya estan asociados al usuario
        listaRolesDisponibles.removeAll(rolesAsignados);
        //lista de todos los roles asignados al usuario
        listaRoles = new ArrayList<>(rolesAsignados);
        Collections.sort(listaRoles, new Comparator<SgrRolesSistema>() {
            @Override
            public int compare(SgrRolesSistema o1, SgrRolesSistema o2) {
                return o1.getNombre().compareTo(o2.getNombre());
            }
        });
        this.seleccionGrupo = true ;  
    }
    
    /**
     * Metodo que guarda el usuario y completa los campos faltantes, muestra
     * mensaje si el usuario fue creado exitosamente y guarda la informacion del
     * usuario creado para mostrar el detalle
     * 
     * @throws java.lang.Exception
     * 
     * <p>Modificado: 2019-08-26</p>
     * <p>Se agrega método para verificar y modificar oficina de firma y huella digital de funcionario</p>
     * <p>Cesar Cañas</p>
     * 
     * <p>Modificado: 2022-12-01</p>
     * <p>Se modifica la variable de lista de roles, con los roles seleccionados en las data table</p>
     * <p>Cristhian Pinillos</p>
     */
public void guardarUsuario() throws Exception {
    RequestContext context = RequestContext.getCurrentInstance();

    if (estadoUsuarioStr.equals("A")) {
        estadoUsuario = estadosDao.buscarPorCodigo(PropertyGetter.getConfigProperty("USUARIO_ACTIVO"));
    } else if (estadoUsuarioStr.equals("I")) {
        estadoUsuario = estadosDao.buscarPorCodigo(PropertyGetter.getConfigProperty("USUARIO_INACTIVO"));
    }
    fechaActual = new Date();
    nuevoUsuario.setIdEstado(estadoUsuario);
    nuevoUsuario.setPassword(getUsuariosDao().asignarClavePorDefecto().getValor());
    nuevoUsuario.setCertificacionOficina(ESTADO_CERO);
    nuevoUsuario.setCertificacionOtrasOficinas(ESTADO_CERO);
    JpaGenericController<Parametro> jpaParametro = new JpaGenericController<>(Parametro.class);
    Calendar calendario = Calendar.getInstance();
    calendario.setTime(fechaActual);
    //la variable listaRoles esta definida globalmente
    nuevoUsuario.setSgrRolesSistemaList(listaRoles);
    Parametro vigenciapass = jpaParametro.find(VIGENCIA_CLAVE_PARAMETRO);
    calendario.add(Calendar.DATE, Integer.parseInt(vigenciapass.getValor()));
    nuevoUsuario.setFechaExpiracionClave(calendario.getTime());
    nuevoUsuario.setFechaCreacion(fechaActual);
    nuevoUsuario.setIdUsuarioCreacion(getUsuariosDao().buscarUsuario(getUserLogin()));
    nuevoUsuario.setCambioClave(CAM_CLA);

    getUsuariosDao().create(nuevoUsuario);

    context.execute("PF('exitoso').show();");
    estadoUsuario = null;
    estadoUsuarioStr = null;

    //Metodo agregado para verificar y modificar oficina de firma y huella digital de funcionario
    this.modificarOficinaFirmaActivaFuncionario(nuevoUsuario);
    setUsuarioSelect(nuevoUsuario);

    //Limpiar las listas de las tablas de los roles
    this.roles.clear();
    this.listaRolesDisponibles.clear();
    this.listaRoles.clear();        
}
    
    /**
     * Método que obtiene la lista de roles activos en la base de datos.
     * @return Lista de Roles existentes en el sistema.
     */
    public List<SgrRolesSistema> obtenerRoles() {
        roles = new ArrayList<>();
        roles = gruposDao.buscarRoles();
        return roles;
    }

   /**
     * Método para actualizar las tablas.
     *
     * @param root
     */
    public void updateDatatable(UIComponent root) {
        if (root != null) {
            if (root instanceof DataTable) {
                RequestContext.getCurrentInstance().update(root.getClientId());
            } else {
                for (UIComponent c : root.getChildren()) {
                    this.updateDatatable(c);
                }
            }
        }
    }
    
    
    /**
     * Método que se encarga de validar los roles seleccionados de la lista de dispoibles para
     * trasladarlos a la tabla Roles a asignar al usuario.
     *
     * @param rSeleccionados lista de los roles seleccionados
     */
    public void seleccionarRoles(List<SgrRolesSistema> rSeleccionados) {
        if (rSeleccionados == null || rSeleccionados.isEmpty()) {
            rSeleccionados = this.rolesSeleccionados;
        }

        RequestContext c = RequestContext.getCurrentInstance();
        Set<SgrOpcionMenu> opcMenuValida = new HashSet<>();
        Set<SgrRolesSistema> opcMenuInvalida = new HashSet<>();
        List<SgrOpcionMenu> opcMenuRolesMostrados = new ArrayList<>();
        /**
         * Si hay roles previamente seleccionados valido que las opciones de
         * menú no se repitan con los nuevos a asignar.
         */
        if (this.listaRoles.size() > 0) {
            /**
             * Obtengo las opciones de menú asociadas.
             */
            for (SgrRolesSistema rol : this.listaRoles) {
                opcMenuRolesMostrados.add(rol.getIdOpcionMenu());
            }

            /**
             * Hago la validación.
             */
            for (int i = 0; i < rSeleccionados.size(); i++) {
                if (opcMenuRolesMostrados.contains(rSeleccionados.get(i).getIdOpcionMenu())) {
                    opcMenuInvalida.add(rSeleccionados.get(i));
                } 
            }
            rSeleccionados.removeAll(opcMenuInvalida);
        }

        /**
         * Valido que los roles a asignar no contengan opciones de menú
         * repetidas.
         */
        for (SgrRolesSistema opcMenuR : rSeleccionados) {
            if (!opcMenuValida.add(opcMenuR.getIdOpcionMenu())) {
                opcMenuInvalida.add(opcMenuR);
            } else {
                if (!this.listaRoles.contains(opcMenuR) && !opcMenuInvalida.contains(opcMenuR)) {
                    this.listaRoles.add(opcMenuR);
                }
            }
        }
        rSeleccionados.removeAll(opcMenuInvalida);

        /**
         * Se informa los roles que no se pudieron agregar por opción de menú
         * duplicada.
         */
        for (SgrRolesSistema noValido : opcMenuInvalida) {
            /**
             * Si es exactamente el mismo rol, no se muestra el mensaje, ya que
             * no genera conflicto.
             */
            if (!this.listaRoles.contains(noValido)) {
                super.addMessage("botonSeleccionarRoles", AbstractCtrl.MENSAJES_GLOBALES,
                        "admingrupos.mensaje.noSePuedeAgregarRol", FacesMessage.SEVERITY_WARN, noValido.getNombre());
                c.execute("goToTop();");
            }
        }
        roles.removeAll(this.listaRoles);
        this.rolesSeleccionados.clear();
        this.rolesRetirados.clear();
        c.execute("PF('tablaRolesDisp').clearFilters()");
        c.execute("PF('tablaRolesLista').clearFilters()");
        updateDatatable(FacesContext.getCurrentInstance().getViewRoot());
    }
    
   /**
     * Método que se encarga de retirar los roles seleccionados previamente y
     * devolverlos a la tabla de roles.
     * @param retirarRoles lista de roles a retirar.
     */
    public void retirarRoles(List<SgrRolesSistema> retirarRoles) {
        RequestContext c = RequestContext.getCurrentInstance();
        Set<SgrRolesSistema> rolesMostrar = new HashSet<>();

        if (retirarRoles == null || retirarRoles.isEmpty()) {
            retirarRoles = this.rolesRetirados;
        }
        roles.addAll(retirarRoles);
        rolesMostrar.addAll(roles);
        roles.clear();
        roles.addAll(rolesMostrar);
        this.listaRoles.removeAll(retirarRoles);
        this.rolesRetirados.clear();
        this.rolesSeleccionados.clear();
        c.execute("PF('tablaRolesLista').clearFilters()");
        c.execute("PF('tablaRolesDisp').clearFilters()");
        updateDatatable(FacesContext.getCurrentInstance().getViewRoot());
    }
    
    /**
     * Método que obtiene los nombres de los roles asignados a un grupo.
     * @return Concatenación de los roles asignados.
     */
        public String detalleRoles() {
        rolesAsignados = "";
        List<SgrRolesSistema> lista = new ArrayList<>(usuarioSelect.getSgrRolesSistemaList());
        TreeSet<String> set = new TreeSet<>();

        for (int i = 0; i < usuarioSelect.getSgrRolesSistemaList().size(); i++) {
            if (lista.get(i).getIdEstado().getCodigo().equals(PropertyGetter.getConfigProperty("SGR_CATALOGO_ESTADO_ROL_ACTIVO"))) {
                set.add(lista.get(i).getNombre());
            }
        }

        for (String rol : set) {
            rolesAsignados = rolesAsignados + rol + "\n";
        }
        return rolesAsignados;
    }
    
    /**
     * Método para el evento de selección de una fila en la tabla de consulta de usuarios.
     *
     * @param event
     */
    public void onRowSelect(SelectEvent event) {
        disabled = false;
    }

    /**
     * Método para el evento de deselección de una fila en la tabla de consulta de usuarios.
     *
     * @param event
     */
    public void onRowUnselect(UnselectEvent event) {
        disabled = true;
    }
    
    /**
     * Método que valida que hayan seleccionado algun usuario en la tabla de consultas de usurio
     */
    public void validarSeleccion(){
         RequestContext context = RequestContext.getCurrentInstance();
        if(usuariosSeleccionados == null || usuariosSeleccionados.isEmpty()){
            FacesContext.getCurrentInstance().addMessage("mensajeSeleccion",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, (rb.getString("adminUsuarios.msg.seleccionarUsuarios")),""));
        }else{
            context.execute("PF('resetear').show();");
        }  
    }
    
    /**
     * Método que valida que el usuario este activo para reserear la clave
     * 
     * @param detalle
     */
    public void validarUsuarioActivo(boolean detalle){
        RequestContext context = RequestContext.getCurrentInstance();
        if (detalle) {
            //entra aca si el metodo se llama desde la vista detalleUsuario
            if (!usuarioSelect.getIdEstado().getDescripcion().equals("Inactivo")) {
                context.execute("PF('resetear').show();");
            } else {
                FacesContext.getCurrentInstance().addMessage("mensajeDetalle", new FacesMessage(FacesMessage.SEVERITY_ERROR, (rb.getString("adminUsuarios.msg.seleccionUsuarioInactivo")), ""));
            }
        } else {
            //entra aca si el metodo se llama desde la vista editarUsuario
            if (!usuarioSelect.getIdEstado().getDescripcion().equals("Inactivo")) {
                context.execute("PF('resetear').show();");
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, (rb.getString("adminUsuarios.msg.seleccionUsuarioInactivo")), ""));
            }
        }
    }
    
    /**
     * Método que se encarga de almacenar en una lista los usuarios seleccionados en la tabla de consultas
     * realizar el reseteo de claves de manera masiva.
     *
     * @param uSeleccionados lista de los usuarios seleccionados
     */
    public void seleccionarUsuarios(List<SgrUsuario> uSeleccionados) {
        if (uSeleccionados == null || uSeleccionados.isEmpty()) {
            uSeleccionados = this.usuariosSeleccionados;
        }
    }
    
    public List<SgrUsuario> getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(List<SgrUsuario> usuarios) {
        this.usuarios = usuarios;
    }

    public List<ClaseDoc> getTiposDocumentos() {
        return tiposDocumentos;
    }

    public void setTiposDocumentos(List<ClaseDoc> tiposDocumentos) {
        this.tiposDocumentos = tiposDocumentos;
    }

    public List<SgrGrupo> getGruposActivos() {
        return gruposActivos;
    }

    public void setGruposActivos(List<SgrGrupo> gruposActivos) {
        this.gruposActivos = gruposActivos;
    }

    public List<Oficina> getOficinas() {
        return oficinas;
    }

    public void setOficinas(List<Oficina> oficinas) {
        this.oficinas = oficinas;
    }
    
    public List<Oficina> getOficinasFiltroEdIn() {
        return oficinasFiltroEdIn;
    }

    public void setOficinasFiltroEdIn(List<Oficina> oficinasFiltroEdIn) {
        this.oficinasFiltroEdIn = oficinasFiltroEdIn;
    }

    public List<Oficina> getOficinasFiltro() {
        return oficinasFiltro;
    }

    public void setOficinasFiltro(List<Oficina> oficinasFiltro) {
        this.oficinasFiltro = oficinasFiltro;
    }

    public SgrCatalogo getEstadoUsuario() {
        return estadoUsuario;
    }

    public void setEstadoUsuario(SgrCatalogo estadoUsuario) {
        this.estadoUsuario = estadoUsuario;
    }

    public SgrUsuario getDatosUsuario() {
        return datosUsuario;
    }

    public void setDatosUsuario(SgrUsuario datosUsuario) {
        this.datosUsuario = datosUsuario;
    }

    public SgrUsuario getUsuarioSelect() {
        return usuarioSelect;
    }

    public void setUsuarioSelect(SgrUsuario usuarioSelect) {
        this.usuarioSelect = usuarioSelect;
    }

    public SgrCatalogoDao getEstadosDao() {
        return estadosDao;
    }

    public void setEstadosDao(SgrCatalogoDao estadosDao) {
        this.estadosDao = estadosDao;
    }

    public boolean isInsertarPage() {
        return insertarPage;
    }

    public void setInsertarPage(boolean insertarPage) {
        this.insertarPage = insertarPage;
    }

    public boolean isEditarPage() {
        return editarPage;
    }

    public void setEditarPage(boolean editarPage) {
        this.editarPage = editarPage;
    }

    public boolean isPrincipalPage() {
        return principalPage;
    }

    public void setPrincipalPage(boolean principalPage) {
        this.principalPage = principalPage;
    }

    public boolean isDetallePage() {
        return detallePage;
    }

    public void setDetallePage(boolean detallePage) {
        this.detallePage = detallePage;
    }

    public boolean isCampoEditable() {
        return campoEditable;
    }

    public void setCampoEditable(boolean campoEditable) {
        this.campoEditable = campoEditable;
    }

    public String getMask() {
        return mask;
    }

    public void setMask(String mask) {
        this.mask = mask;
    }

    public Ani getAniUser() {
        return AniUser;
    }

    public void setAniUser(Ani AniUser) {
        this.AniUser = AniUser;
    }

    public List<SgrRolesSistema> getListaRoles() {
        return listaRoles;
    }

    public void setListaRoles(List<SgrRolesSistema> listaRoles) {
        this.listaRoles = listaRoles;
    }

    public List<SgrUsuario> getUsuariosSeleccionados() {
        return usuariosSeleccionados;
    }

    public void setUsuariosSeleccionados(List<SgrUsuario> usuariosSeleccionados) {
        this.usuariosSeleccionados = usuariosSeleccionados;
    }

    public boolean isModificarContrasena() {
        return modificarContrasena;
    }

    public void setModificarContrasena(boolean modificarContrasena) {
        this.modificarContrasena = modificarContrasena;
    }
    
    public SgrUsuario getNuevoUsuario() {
        return nuevoUsuario;
    }

    public void setNuevoUsuario(SgrUsuario nuevoUsuario) {
        this.nuevoUsuario = nuevoUsuario;
    }

    public SgrUsuarioDao getUsuariosDao() {
        return usuariosDao;
    }

    public void setUsuariosDao(SgrUsuarioDao usuariosDao) {
        this.usuariosDao = usuariosDao;
    }

    public Date getFechaActual() {
        return fechaActual;
    }

    public void setFechaActual(Date fechaActual) {
        this.fechaActual = fechaActual;
    }

    public String getEstadoUsuarioStr() {
        return estadoUsuarioStr;
    }

    public void setEstadoUsuarioStr(String estadoUsuarioStr) {
        this.estadoUsuarioStr = estadoUsuarioStr;
    }

    public boolean isInactivo() {
        return inactivo;
    }

    public void setInactivo(boolean inactivo) {
        this.inactivo = inactivo;
    }
    
    public boolean getDisabled() {
        return disabled;
    }

    public void setDisabled(Boolean disabled) {
        this.disabled = disabled;
    }

    public List<SgrRolesSistema> getRoles() {
        return roles;
    }

    public void setRoles(List<SgrRolesSistema> roles) {
        this.roles = roles;
    }

    public Boolean getVerTablas() {
        return verTablas;
    }

    public void setVerTablas(Boolean verTablas) {
        this.verTablas = verTablas;
    }

    public List<SgrRolesSistema> getListaRolesDisponibles() {
        return listaRolesDisponibles;
    }

    public void setListaRolesDisponibles(List<SgrRolesSistema> listaRolesDisponibles) {
        this.listaRolesDisponibles = listaRolesDisponibles;
    }    

    public List<SgrRolesSistema> getRolesSeleccionados() {
        return rolesSeleccionados;
    }

    public void setRolesSeleccionados(List<SgrRolesSistema> rolesSeleccionados) {
        this.rolesSeleccionados = rolesSeleccionados;
    }

    public List<SgrRolesSistema> getRolesRetirados() {
        return rolesRetirados;
    }

    public void setRolesRetirados(List<SgrRolesSistema> rolesRetirados) {
        this.rolesRetirados = rolesRetirados;
    }

    public List<SgrRolesSistema> getRolesGrupoActivos() {
        return rolesGrupoActivos;
    }

    public void setRolesGrupoActivos(List<SgrRolesSistema> rolesGrupoActivos) {
        this.rolesGrupoActivos = rolesGrupoActivos;
    }

    public SgrGrupo getGrupoSeleccionado() {
        return grupoSeleccionado;
    }

    public void setGrupoSeleccionado(SgrGrupo grupoSeleccionado) {
        this.grupoSeleccionado = grupoSeleccionado;
    }

    public String getRolesAsignados() {
        return rolesAsignados;
    }

    public void setRolesAsignados(String rolesAsignados) {
        this.rolesAsignados = rolesAsignados;
    }

    public List<SgrRolesSistema> getRolesGrup() {
        return rolesGrup;
    }

    public void setRolesGrup(List<SgrRolesSistema> rolesGrup) {
        this.rolesGrup = rolesGrup;
    }

    public Boolean getSeleccionGrupo() {
        return seleccionGrupo;
    }

    public void setSeleccionGrupo(Boolean seleccionGrupo) {
        this.seleccionGrupo = seleccionGrupo;
    }

    /**
     * Método que modifica la oficina de firma y huella digital en el usuario
     * @param usuarioSelect Usuario a verificar
     * @return Verdarero si ejecuta la operación del método
     */
    private Boolean modificarOficinaFirmaActivaFuncionario(SgrUsuario funcionario) {
        Boolean modificado = this.firmaHuellaDigitalService.cambiarOficina(funcionario.getNumeroDocumento(), funcionario.getIdOficina());
        return modificado;
   }
    
    public String obtenerExpresionCorreo(boolean  op) {
        Integer id = Integer.valueOf(PropertyGetter.getConfigProperty("ParametroExpresionCorreo"));
        Parametro param=parametro.find("Parametro.findById",new String[]{"listId"},id);
        return param.getValor();
    }
    
    public void erroresEdicion(boolean insertar){
        if(usuarioSelect.getCorreo() != null && !usuarioSelect.getCorreo().equals("")){
            String regex = obtenerExpresionCorreo(true);
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(usuarioSelect.getCorreo());
            if (!matcher.matches()){
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,rb.getString("adminUsuarios.msg.noExistcorreo"),""));
            }
        }
    }
}
