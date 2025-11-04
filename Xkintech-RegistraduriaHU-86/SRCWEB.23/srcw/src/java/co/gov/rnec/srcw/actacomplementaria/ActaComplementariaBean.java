/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.actacomplementaria;

import co.gov.rnec.srcw.business.ani.CtrlAni;
import co.gov.rnec.srcw.business.cucomunes.JasperBean;
import co.gov.rnec.srcw.business.cucomunes.RegistrosImpresosBean;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.Actacomplementaria;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Boletacitacion;
import co.gov.rnec.srcw.model.Boletacitacionnumero;
import co.gov.rnec.srcw.model.Capturafirmahuelladigital;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.Firmahuellaimplicados;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import java.io.IOException;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.servlet.http.HttpSession;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se corrige la definicion de las constantes correspondientes a las
 * propiedades.</li>
 * <li>Se reemplaza la expresión PropertyGetter.getConfigProperty("PROPERTY")
 * por la constante correspondiente a la propiedad</li>
 * <li>Se marca el metodo {@link #buscarRCN} como deprecated ya que no se usa en
 * ninguna parte.</li>
 * </ul>
 * <p>José Polo - 2017-09-08.</p>
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se crean los metodos {@link #checkDatosVacios}, {@link #setApellidosNombresMayusculas},
 * {@link #generaConsultaBusqueda}, {@link #setQueryParameters}</li>
 * <li>Se edita el metodo {@link #buscarRegistros} para disminuir su complejidad
 * ciclomatica y facilitar su lectura</li>
 * </ul>
 * <p>José Polo - 2017-09-11.</p>
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se eliminaron las llamadas a System.out.println() y se reemplazaron por Loggers
 * </li>
 * <li>Se eliminaron lineas de código comentadas.</li>
 * </ul>
 * <p>José Polo - 2017-12-04.</p>
 * 
 * <p>Modificación:</p>
 * <ul>
 * <li>Se cambia el tipo de objeto del atributo {@link #usuarioLogueado usuarioLogueado} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se elimino el metodo {@code obtenerOficinaUsuarioLogueado}</li>
 * <li>Se renombro la constante {@code TIPO_GRUPO_FUNCIONARIOS_RCX} a {@link #TIPO_ROL_FUNCIONARIOS_RCX TIPO_ROL_FUNCIONARIOS_RCX}</li>
 * <li>Se renombro la constante {@code TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES } a {@link #TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES}</li>
 * </ul>
 * <p>José Polo - 24/10/2018</p>
 * 
 * @author Camilo
 */
@ManagedBean
@ViewScoped
public class ActaComplementariaBean implements Serializable {

    // <editor-fold desc="Declarar Variables" defaultstate="collapsed">
    //Estados Proceso
    private static final String ESTADO_SERIAL_IMPRESO = PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO");
    private static final String ESTADO_AUTORIZADO = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
    private static final String ESTADO_INTERFACE_IRG = PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG");

    /**
     * Global para tipo de registro RCN
     */
    private final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    
     /**
     * Global para tipo de iamgen firma
     */
    private final String TIPO_IMAGEN_FIRMA = PropertyGetter.getConfigProperty("TIPO_IMAGEN_FIRMA");

    /**
     * Global para tipo de iamgen huella
     */
    private final String TIPO_IMAGEN_HUELLA = PropertyGetter.getConfigProperty("TIPO_IMAGEN_HUELLA");
    
    /**
     * Global para tipo de implicado denunciante
     */
    private final String IMPLICADO_DENUNCIANTE = PropertyGetter.getConfigProperty("IMPLICADO_DENUNCIANTE");
    
    /**
     * Global para tipo de iamgen huella
     */
    private final String TIPO_DEDO = PropertyGetter.getConfigProperty("TIPO_DEDO");

    //Tipos Evento
    private static final String TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");

    /** Tipo declarante de acta complementaria para el declarante. */
    private static final String DECLARANTE_ACTA_DECLARANTE = PropertyGetter.getConfigProperty("ACTA_COMPLEMENTARIA_TIPO_DECLARANTE_DECLARANTE");
    /** Tipo declarante de acta complementaria para la madre. */
    private final String DECLARANTE_ACTA_MADRE = PropertyGetter.getConfigProperty("ACTA_COMPLEMENTARIA_TIPO_DECLARANTE_MADRE");

    //Grupos Usuario
    /**
     * Constante con el id del tipo de perfil funcionarios rcx en la tabla {@code SIRCANI.SGR_PERFIL}
     */
    private static final String TIPO_ROL_FUNCIONARIOS_RCX = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_RCX");
    /**
     * Constante con el id del tipo de perfil funcionarios clinicas hospitales
     * en la tabla {@code SIRCANI.SGR_PERFIL}
     */
    private static final String TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");

    //Tipo Documento Padre
    private static final String TIPO_DOC_PADRE_CC = PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA");
    private static final String TIPO_DOC_PADRE_TI = PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD");
    private static final String TIPO_DOC_PADRE_CE = PropertyGetter.getConfigProperty("CEDULA_EXTRANJERA");
    private static final String TIPO_DOC_PADRE_DE = PropertyGetter.getConfigProperty("DOCUMENTO_EXTRANJERO");
    private static final String TIPO_DOC_PADRE_OT = PropertyGetter.getConfigProperty("OTRO");
    private final String TIPO_DOC_PADRE_PP = PropertyGetter.getConfigProperty("PASAPORTE");
    private final String TIPO_DOC_PADRE_SI = PropertyGetter.getConfigProperty("SIN_INFORMACION");

    //Aceptacion paternidad
    private static final Character ACEPTACION_PATERNIDAD_SI = 'S';
    private static final Character ACEPTACION_PATERNIDAD_NO = 'N';

    private JpaGenericController<Oficina> facadeOficina;
    private JpaGenericController<Rcn> facadeRcn;
    private JpaGenericController<Actacomplementaria> facadeActaComplementaria;
    private JpaGenericController<Boletacitacion> facadeBoletaCitacion;
    private JpaGenericController<Boletacitacionnumero> facadeBoletaCitacionNumero;
    /**
     * Facade que realiza consultas sobre la tabla ANI
     */
    private JpaGenericController<Ani> facadeAni;

    /**
     * Facade que realiza consultas sobre la tabla VTI
     */
    private SircGenericController<SircTI> facadeSircTI;

    private boolean renderedActaComplementariaBuscar;
    private boolean renderedActaComplementaria;
    private boolean renderedActaBoletaComparendo;
    private boolean renderedPresentacionCitacion;

    private boolean editarActaComplementaria;
    private boolean editarBoletaComparendo;
    private boolean editarPresentacionCitacion;

    private boolean disabledBtGuardar;
    private boolean disabledBtImprimir;
    private boolean disabledBtImprimirPresentacionCitacion;
    private boolean disabledBtConfirmarFirmaActa;
    private boolean disabledBtBoletaComparendo;
    private boolean disabledBtPresentacionCitacion;

    private boolean disabledBtGuardarBoleta;
    private boolean disabledBtConfirmarCitacionBoleta;
    private boolean disabledBtImprimirBoleta;

    private boolean disabledBtGuardarPresentacionCitacion;
    private boolean disabledBtConfirmarPresentacionCitacion;

    private boolean renderedBtVolverActaComplementaria;

    private boolean banderaFuncionarioRCX;
    private boolean banderaFuncionarioCliHos;

    private Oficina oficinaUsuarioLogueado;
    private SgrUsuario usuarioLogueado;
    private String itSerial;
    private FechaInvalidaDataModel calFechaInscripcion;
    private Rcn rcn;
    private Actacomplementaria actacomplementaria;
    private Boletacitacion boletacitacion;
    private List<Boletacitacion> boletacitacionList;

    private Date fechaCitacion;
    private Date horaCitacion;

    private Date fechaComparecioPadre;
    private Date horaComparecioPadre;

    @ManagedProperty(value = "#{jasperBean}")
    private JasperBean jasperBean;

    //Opciones de buscar
    private boolean buscaPorSerial = true;
    private boolean paramBuscar = true;
    private String nombre1;
    private String nombre2;
    private String apellido1;
    private String apellido2;
    private List<Sexo> listaSexo;
    private Sexo sexo;
    private Date fechaActo;
    private List<Rcn> listaRcn;
    private List<String> oficinasUsuario;

    private static final Logger LOG = Logger.getLogger(ActaComplementariaBean.class.getName());
    /**
     * Bean para manejar en sesion los registros impresos
     */
    @ManagedProperty(value = "#{registrosImpresosBean}")
    private RegistrosImpresosBean registrosImpresosBean;
    // </editor-fold>

    /**
     * Creates a new instance of ActaComplementariaBean
     */
    public ActaComplementariaBean() {
    }

    /**
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora la Informacion del usuario se obtiene desde la sesion</li>
     * </ul>
     * 
     * <p>Jose Polo - 24/10/2018</p>
     */
    @PostConstruct
    public void init() {
        rcn = new Rcn();
        actacomplementaria = new Actacomplementaria();
        boletacitacion = new Boletacitacion();
        boletacitacionList = new ArrayList<Boletacitacion>();
        renderedActaComplementariaBuscar = true;
        renderedBtVolverActaComplementaria = true;
        facadeOficina = new JpaGenericController<Oficina>(Oficina.class);
        facadeRcn = new JpaGenericController<Rcn>(Rcn.class);
        facadeActaComplementaria = new JpaGenericController<Actacomplementaria>(Actacomplementaria.class);
        facadeBoletaCitacion = new JpaGenericController<Boletacitacion>(Boletacitacion.class);
        facadeBoletaCitacionNumero = new JpaGenericController<Boletacitacionnumero>(Boletacitacionnumero.class);
        facadeAni = new JpaGenericController<Ani>(Ani.class);
        facadeSircTI = new SircGenericController<SircTI>(SircTI.class, null, null);
        usuarioLogueado = (SgrUsuario)FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario");
        oficinaUsuarioLogueado = usuarioLogueado.getIdOficina();

        //Lista completa de oficinas 
        //oficinas del usuario
        EntityManager em = facadeOficina.getEntityManager();
        oficinasUsuario = new ArrayList<String>();
        String consulta = "SELECT DISTINCT o.codOficina  FROM Oficina o WHERE o.codOficinaAutoriza = :oficina";
        Query query = em.createQuery(consulta);
        query.setParameter("oficina", oficinaUsuarioLogueado.getCodOficina());
        oficinasUsuario = (List<String>) query.getResultList();
        oficinasUsuario.add(oficinaUsuarioLogueado.getCodOficina());

        disabledBtPresentacionCitacion = desactivarBotonPresentacionCitacion();
        if (oficinaUsuarioLogueado != null) {
            LOG.log(Level.INFO, "Oficina encontrada {0}", oficinaUsuarioLogueado.getCodOficina());
        }

        JpaGenericController<Sexo> jpaSexo = new JpaGenericController<Sexo>(Sexo.class);
        listaSexo = jpaSexo.findQuery("Sexo.findAll", null);

        //Si viene de la impresion de RCX...
        if (registrosImpresosBean.getRegistroRcnImpreso() != null) {
            verificarCargoUsuarioLogueado();
            rcn = registrosImpresosBean.getRegistroRcnImpreso();
            listenerBtContinuarActaCompBuscar();
            registrosImpresosBean.setRegistroRcnImpreso(null);
            /*noExisteActaComplementaria();
            disabledBtImprimir = true;
            renderedBtVolverActaComplementaria = false;
             */
        }

        //Si viene de la expedicion RCN
        Integer idRC = (Integer) getFromSession("grabarActaComplementaria");
        if (idRC != null) {
            verificarCargoUsuarioLogueado();
            rcn = facadeRcn.find("Rcn.findByIdRCN", new String[]{"idRCN"}, idRC);
            listenerBtContinuarActaCompBuscar();
            HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
            sesion.removeAttribute("grabarActaComplementaria");
        }
    }

    public void listenerBtContinuarActaCompBuscar() {

        if (rcn == null) {
            lanzarMensajeAdvetencia("Seleccione un registro para continuar");
            return;
        }

        verificarCargoUsuarioLogueado();
        if (banderaFuncionarioRCX || banderaFuncionarioCliHos) {
            boolean oficinaVerificada = verificarOficinaRCN(rcn, oficinaUsuarioLogueado);
            if (oficinaVerificada) {
                boolean tipoFiliacionExtramatrimonial = verificarTipoFiliacionExtramatrimonial(rcn);
                if (tipoFiliacionExtramatrimonial) {
                    if (banderaFuncionarioCliHos) {
                        disabledBtPresentacionCitacion = true;
                    } else {
                        disabledBtPresentacionCitacion = desactivarBotonPresentacionCitacion();
                    }
                    Actacomplementaria actaComplementaria = obtenerActaComplementaria(rcn);
                    //Si existe acta complementaria
                    if (actaComplementaria != null) {
                        siExisteActaComplementaria(actaComplementaria);
                    } else {
                        noExisteActaComplementaria();
                    }
                }
            }
        }

    }

    /**
     * Revisa si alguno de los campos obligatorios apellido1, nombre1, fechaActo
     * o sexo estan vacios.
     *
     * @return true si algun campo obligatorio esta vacio false si los campos
     * estan completos
     *
     */
    private boolean checkDatosVacios() {
        if (apellido1.isEmpty()) {
            lanzarMensajeAdvetencia("Debe ingresar el primer apellido del inscrito");
            return true;
        }

        if (nombre1.isEmpty()) {
            lanzarMensajeAdvetencia("Debe ingresar el primer nombre del inscrito");
            return true;
        }

        if (fechaActo == null) {
            lanzarMensajeAdvetencia("Debe ingresarla fecha de nacimiento del inscrito");
            return true;
        }

        if (sexo == null) {
            lanzarMensajeAdvetencia("Debe seleccionar el sexo del inscrito");
            return true;
        }

        return false;
    }

    /**
     * Metodo encargado de colocar los nombres y apellidos en mayusculas
     */
    private void setApellidosNombresMayusculas() {
        apellido1 = apellido1.toUpperCase();
        nombre1 = nombre1.toUpperCase();

        apellido2 = apellido2.isEmpty() ? apellido2.toUpperCase() : apellido2;
        nombre2 = nombre2.isEmpty() ? nombre2.toUpperCase() : nombre2;
    }

    /**
     * genera la consulta usada en {@link #buscarRegistros}
     *
     * @return
     */
    private String generaConsultaBusqueda() {
        String consulta = "SELECT r FROM Rcn r WHERE r.tipoFiliacion.codTipoFiliacion = 'E'"
                + " AND r.estadoProceso.codEstados IN (:estadoProceso)"
                + " AND r.tipoEventoRCx.codTipoEventoRCx = 'IN'"
                + " AND r.codOficina.codOficina IN (:oficina) ";

        if (buscaPorSerial) {
            if (!itSerial.isEmpty()) {
                consulta += " AND r.serial = :serial";
            }

            if (calFechaInscripcion != null) {
                consulta += " AND (r.fechaInscripcion = :fechaInscripcionDate "
                        + " OR r.fechaInscripcionINV = :fechaInscripcionString) ";
            }
        } else {
            consulta += " AND r.primerApellidoInscrito = :apellido1"
                    + " AND r.primerNombreInscrito = :nombre1"
                    + " AND r.fechaNacimientoInscrito = :fechaActo"
                    + " AND r.sexo.codSexo = :sexo";

            if (!nombre2.isEmpty()) {
                consulta += " AND r.segundoNombreInscrito = :nombre2";
            }

            if (!apellido2.isEmpty()) {
                consulta += " AND r.segundoApellidoInscrito  = :apellido2";
            }
        }

        return consulta;
    }

    /**
     * Agrega los parametros al objeto query usado en {@link #buscarRegistros}
     *
     * @param query
     */
    private void setQueryParameters(Query query) {
        query.setParameter("oficina", oficinasUsuario);
        query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_GRABADO"),
                PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"),
                ESTADO_AUTORIZADO,
                ESTADO_INTERFACE_IRG,
                ESTADO_SERIAL_IMPRESO));

        if (buscaPorSerial) {
            if (!itSerial.isEmpty()) {
                query.setParameter("serial", itSerial);
            }

            if (calFechaInscripcion != null) {
                query.setParameter("fechaInscripcionDate", calFechaInscripcion.getFechaDate());
                query.setParameter("fechaInscripcionString", calFechaInscripcion.getFechaString());
            }
        } else {
            query.setParameter("apellido1", apellido1);
            query.setParameter("nombre1", nombre1);
            query.setParameter("fechaActo", fechaActo);
            query.setParameter("sexo", sexo.getCodSexo());
            if (!nombre2.isEmpty()) {
                query.setParameter("nombre2", nombre2);
            }

            if (!apellido2.isEmpty()) {
                query.setParameter("apellido2", apellido2);
            }
        }
    }

    /**
     * <p>Permite obtener la lista de los registros civiles coincidentes con los
     * datos ingresados por el usuario
     * <br>
     * Leonardo Herrera Rojas - 24-01-2017</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se modifica el metodo para que use metodos mas pequeños disminuyendo
     * su compeljidad ciclomatica haciendo mas facil su lectura y mantenimiento.
     * </li>
     * </ul>
     * <p>José Polo - 2017-09-11.</p>
     */
    public void buscarRegistros() {
        if (buscaPorSerial) {
            if (itSerial.isEmpty() || calFechaInscripcion.getFechaString() == null || calFechaInscripcion.getFechaString().isEmpty()) {
                lanzarMensajeAdvetencia("Debe ingresar serial y fecha de inscripción");
                return;
            }

        } else {
            if (checkDatosVacios()) {
                return;
            }
            setApellidosNombresMayusculas();
        }

        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
        EntityManager em = jpaRcn.getEntityManager();

        Query query = em.createQuery(generaConsultaBusqueda());

        setQueryParameters(query);

        listaRcn = (List<Rcn>) query.getResultList();

        if (listaRcn.isEmpty()) {
            lanzarMensajeAdvetencia("No se encontraron registros con los parámetros dados.");
        } else {
            paramBuscar = false;
        }
    }

    public void listenerSomDeclaranteActa() {
//        lanzarMensajeInformacion("Se eligio declarante acta " + actacomplementaria.getTipoDeclarante());
    }

    public void listenerBtGuardarActaComplementaria() {
        guardarActaComplementaria();
        disabledBtImprimir = false;
        disabledBtConfirmarFirmaActa = false;
        lanzarMensajeInformacion("El acta complementaria se guardó exitosamente");
    }

    public void listenerBtConfirmarFirmaActa() {
        if (rcn.getEstadoProceso().getCodEstados().equals(ESTADO_SERIAL_IMPRESO)
                || rcn.getEstadoProceso().getCodEstados().equals(ESTADO_AUTORIZADO)
                || rcn.getEstadoProceso().getCodEstados().equals(ESTADO_INTERFACE_IRG)) {
            LOG.log(Level.INFO,"Se oprimio el boton CONFIRMAR ACTA!!!");
            //Setear la fecha de la firma del acta
            actacomplementaria.setFechaFirmaActa(Calendar.getInstance().getTime());
            //Guardar los cambios
            guardarActaComplementaria();
            lanzarMensajeInformacion("El acta complementaria se confirmó exitosamente");
            //Deshabilitar el boton de guardar
            disabledBtGuardar = true;
            //Deshabilitar el boton de confirmar firma acta
            disabledBtConfirmarFirmaActa = true;
            //Evitar que el registro se pueda editar
            editarActaComplementaria = false;
            LOG.log(Level.INFO, "banderaFuncionarioRCX {0}", banderaFuncionarioRCX);
            //Si es funcionario RCX
            //if (banderaFuncionarioRCX) {
            LOG.log(Level.INFO,"Activar la opcion de boleta comparendo");
            //Activar la opcion de boleta comparendo
            disabledBtBoletaComparendo = false;
            //}
            LOG.log(Level.INFO, "disabledBtBoletaComparendo {0}", disabledBtBoletaComparendo);
        } else {
            lanzarMensajeAdvetencia("Debe efectuarse la impresión definitiva o la firma digital del Registro, para efectuar la confirmación del Acta Complementaria");
        }
    }

    /**
     * Modificado: la oficina en la cual se graba el comparendo de citación sea
     * la oficina principal en el caso de las clínicas y hospitales
     *
     * Leonardo Herrera Rojas 27-01-2017
     *
     */
    public void listenerBtBoletaComparendo() {
        //Buscar las boletas de citacion que han sido asignadas
        //en la oficina a la cual corresponde el Registro Civil,
        //que la citacion ya haya sido confirmada y que
        //la fecha y hora de citacion es mayor a la fecha actual
        String namedQuery = "Boletacitacion.findByCodOficina_FechaHoraCitacion";
        String[] parametros = {"codOficina", "fechaActual"};
        if (rcn.getCodOficina().getCodOficinaAutoriza() != null) {
            Object[] valores = {rcn.getCodOficina().getCodOficinaAutoriza(), Calendar.getInstance().getTime()};
            boletacitacionList = facadeBoletaCitacion.findQuery(namedQuery, parametros, valores);
        } else {
            Object[] valores = {rcn.getCodOficina().getCodOficina(), Calendar.getInstance().getTime()};
            boletacitacionList = facadeBoletaCitacion.findQuery(namedQuery, parametros, valores);
        }
        //Obtener la boleta citacion asociada al registro civil de nacimiento
        Boletacitacion boletacitacionEncontrada = obtenerBoletaCitacion(rcn);

        //Si existe un registro asociado en la tabla BOLETA_CITACION
        if (boletacitacionEncontrada != null) {
            boletacitacion = boletacitacionEncontrada;
            //Si no se ha confirmado la cita
            if (boletacitacion.getFechaConfirmacionCita() == null) {
                editarBoletaComparendo = true;
                disabledBtGuardarBoleta = false;
                disabledBtConfirmarCitacionBoleta = false;
                disabledBtImprimirBoleta = true;
            } else { //Si ya se confirmo la cita
                editarBoletaComparendo = false;
                disabledBtGuardarBoleta = true;
                disabledBtConfirmarCitacionBoleta = true;
                disabledBtImprimirBoleta = false;
                fechaCitacion = boletacitacion.getFechaHoraCitacion();
                horaCitacion = boletacitacion.getFechaHoraCitacion();
            }
        } else { //Si no existe registro en la tabla BOLETA_CITACION
            if (rcn.getCodOficina().getCodOficinaAutoriza() != null) {
                boletacitacion.setCodOficina(rcn.getCodOficina().getCodOficinaAutoriza());
            } else {
                boletacitacion.setCodOficina(rcn.getCodOficina().getCodOficina());
            }
            boletacitacion.setSerial(rcn.getSerial());
            boletacitacion.setFechaInscripcion(rcn.getFechaInscripcion());
            boletacitacion.setFechaBoleta(Calendar.getInstance().getTime());
            editarBoletaComparendo = true;
            disabledBtGuardarBoleta = false;
            disabledBtImprimirBoleta = true;
            disabledBtConfirmarCitacionBoleta = true;
        }
        irABoletaComparendo();
    }

    public void listenerBtGuardarBoleta() {
        boolean boletaAlmacenada = guardarBoleta();
        //Si la boleta se almaceno corectamente, 
        //habilitar el boton de confirmar citacion boleta
        disabledBtConfirmarCitacionBoleta = !boletaAlmacenada;
    }

    public void listenerBtConfirmarCitacionBoleta() {
        Integer boletaCitacionConsecutivo = obtenerNumeroBoleta(boletacitacion);
        boletacitacion.setNumeroBoleta(boletaCitacionConsecutivo);
        boletacitacion.setFechaConfirmacionCita(Calendar.getInstance().getTime());
        lanzarMensajeInformacion("La cita se confirmó exitosamente");
        listenerBtGuardarBoleta();
        //fechaCitacion = null;
        //horaCitacion = null;
        disabledBtImprimirBoleta = false;
        disabledBtConfirmarCitacionBoleta = true;
        disabledBtGuardarBoleta = true;
        editarBoletaComparendo = false;
        disabledBtPresentacionCitacion = desactivarBotonPresentacionCitacion();
    }

    public boolean desactivarBotonPresentacionCitacion() {
        if (banderaFuncionarioCliHos) {
            return true;
        }
        //Obtener la boleta citacion asociada al registro civil de nacimiento
        Boletacitacion boletacitacionEncontrada = obtenerBoletaCitacion(rcn);
        //Si existe un registro asociado en la tabla BOLETA_CITACION
        if (boletacitacionEncontrada != null) {
            //Si la boleta de comparendo ya tiene fecha de citacion confirmada
            if (boletacitacionEncontrada.getFechaConfirmacionCita() != null) {
                return false;
            }
        }
        return true;
    }

    public void listenerBtPresentacionCitacion() {
        //Obtener la boleta citacion asociada al registro civil de nacimiento
        Boletacitacion boletacitacionEncontrada = obtenerBoletaCitacion(rcn);
        //Si existe un registro asociado en la tabla BOLETA_CITACION
        if (boletacitacionEncontrada != null) {
            //Si la boleta de comparendo ya tiene fecha de citacion confirmada
            if (boletacitacionEncontrada.getFechaConfirmacionCita() != null) {
                //Verificar si ya se firmo el acta de presentacion de citacion
                editarPresentacionCitacion = actacomplementaria.getFechaFirmaActaComparecio() == null;
                disabledBtGuardarPresentacionCitacion = !editarPresentacionCitacion;
                //Si ya se guardo la presentacion de la citacion
                if (actacomplementaria.getFechaHoraComparecio() != null) {
                    disabledBtConfirmarPresentacionCitacion = !editarPresentacionCitacion;
                    disabledBtImprimirPresentacionCitacion = false;
                } else {
                    disabledBtConfirmarPresentacionCitacion = true;
                    disabledBtImprimirPresentacionCitacion = true;
                }
                fechaComparecioPadre = actacomplementaria.getFechaHoraComparecio();
                horaComparecioPadre = actacomplementaria.getFechaHoraComparecio();
                irAPresentacionCitacion();
            } else {
                lanzarMensajeAdvetencia("La boleta de citación no ha sido confirmada");
            }
        } else {
            lanzarMensajeAdvetencia("No se encontró una boleta de citación para este registro");
        }
    }

    public void listenerBtValidarClaseNumDocPadre() {
        if (!claseNumDocPadreExisteEnAni()) {
            lanzarMensajeAdvetencia("El sistema no encontró el documento en el sistema ANI");
        }
    }

    public void listenerBtGuardarPresentacionCitacion() {
        if (claseNumDocPadreExisteEnAni()) {
            if (actacomplementaria != null) {

                fechaComparecioPadre.setHours(horaComparecioPadre.getHours());
                fechaComparecioPadre.setMinutes(horaComparecioPadre.getMinutes());
                actacomplementaria.setFechaHoraComparecio(fechaComparecioPadre);

                //Si la fecha en que comparecio el padre es posterior a la fecha actual...
                if (actacomplementaria.getFechaHoraComparecio().after(Calendar.getInstance().getTime())) {

                    guardarActaComplementaria();
                    lanzarMensajeInformacion("La presentación de la citación se guardó exitosamente");

                    //Verificar si ya se firmo el acta de presentacion de citacion
                    editarPresentacionCitacion = actacomplementaria.getFechaFirmaActaComparecio() == null;
                    disabledBtGuardarPresentacionCitacion = !editarPresentacionCitacion;
                    //Si ya se guardo la presentacion de la citacion
                    if (actacomplementaria.getFechaHoraComparecio() != null) {
                        disabledBtConfirmarPresentacionCitacion = !editarPresentacionCitacion;
                        disabledBtImprimirPresentacionCitacion = false;
                    } else {
                        disabledBtConfirmarPresentacionCitacion = true;
                        disabledBtImprimirPresentacionCitacion = true;
                    }

                } else {
                    lanzarMensajeAdvetencia("La fecha y hora en que compareció el padre deben ser mayor o igual a la fecha y hora actual");
                    fechaComparecioPadre = null;
                    horaComparecioPadre = null;
                }

            }
        } else {
            lanzarMensajeAdvetencia("El sistema no encontró el documento en el sistema ANI");
        }
    }

    public void listenerBtConfirmarActaPresentacion() {
        if (actacomplementaria != null) {
            actacomplementaria.setFechaFirmaActaComparecio(Calendar.getInstance().getTime());
            guardarActaComplementaria();
            lanzarMensajeInformacion("El acta de presentación se confirmó exitosamente");
            fechaComparecioPadre = null;
            horaComparecioPadre = null;
            editarPresentacionCitacion = actacomplementaria.getFechaFirmaActaComparecio() == null;
            disabledBtConfirmarPresentacionCitacion = !editarPresentacionCitacion;
            disabledBtGuardarPresentacionCitacion = !editarPresentacionCitacion;
            disabledBtBoletaComparendo = true;
        }
    }

    /**
     * Generar la impresión del acta complementaria 
     * 
     * Modificado: consultar y enviar al reporte del acta complementaria las imágenes de
     * firma y huella del declarante, información adicional del declarante, y la
     * firma del funcionario que autoriza para ser presentadas como parte del
     * formato del documento
     * 
     * Leonardo Herrera Rojas - 01-09-2019
     */
    public void listenerBtImprimirActaComplemantaria() {
        if (rcn.getEstadoProceso().getCodEstados().equals(ESTADO_SERIAL_IMPRESO)
                || rcn.getEstadoProceso().getCodEstados().equals(ESTADO_AUTORIZADO)
                || rcn.getEstadoProceso().getCodEstados().equals(ESTADO_INTERFACE_IRG)) {
            Map parametros = new HashMap();
            parametros.put("idActa", actacomplementaria.getId());
            
            InputStream imagenFirmaDeclarante = null;
            InputStream imagenHuella = null;
            String tipoDedo = "";
            String nuipDeclarante = null;
            String descripcionDeptoMpioDeclarante = " - ";
            
            if (rcn.getTipoDeclarante().toString().equals("N")) {
                if (actacomplementaria.getTipoDeclarante().equals(DECLARANTE_ACTA_DECLARANTE)
                            || (actacomplementaria.getTipoDeclarante().equals(DECLARANTE_ACTA_MADRE) 
                            && rcn.getNumDocIdentidadDeclarante().equals(rcn.getNumDocIdentidadMadre()))) {
                    imagenFirmaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO,
                            rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(),
                            rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                    imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO,
                            rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(),
                            rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                    tipoDedo = obtenertipoDedoImplicado(TIPO_REGISTRO_NACIMIENTO,
                            rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(),
                            rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                }
                
                if (actacomplementaria.getTipoDeclarante().equals(DECLARANTE_ACTA_DECLARANTE)) {
                    nuipDeclarante = rcn.getNumDocIdentidadDeclarante();
                } else if (actacomplementaria.getTipoDeclarante().equals(DECLARANTE_ACTA_MADRE)) {
                    nuipDeclarante = rcn.getNumDocIdentidadMadre();
                }
                
                if (nuipDeclarante != null && nuipDeclarante.matches("\\d+")) {
                    CtrlAni aniCtrl = new CtrlAni();
                    descripcionDeptoMpioDeclarante = aniCtrl.descripcionMpioDptoExpedicion(Long.parseLong(nuipDeclarante));
                    aniCtrl = null;
                }
            }

            InputStream imagenFirmaFuncionario = obtenerFirmaFuncionario();
            String nombreFuncionario = obtenerNombreFuncionario();
            //HU-84 Inicio Cambio
            if(imagenFirmaFuncionario == null){
                parametros.put("FIRMA_RESPONSABLE", null);
            }else{
                parametros.put("FIRMA_RESPONSABLE", imagenFirmaFuncionario);
            }
            
            parametros.put("FIRMA_DECLARANTE", imagenFirmaDeclarante);
            parametros.put("HUELLA_DECLARANTE", imagenHuella);
            parametros.put("DEDO_DECLARANTE", tipoDedo);
            parametros.put("RESPONSABLE", nombreFuncionario);
            parametros.put("MPIO_DECLARANTE", descripcionDeptoMpioDeclarante);
            
            //HU-84 fin cambio.
            String rutaJasper = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/actaComplementaria.jasper");
            String nombrePDF = "ActaComplementaria";
            jasperBean.imprimirJasper(parametros, rutaJasper, nombrePDF);
        } else {
            lanzarMensajeAdvetencia("Debe efectuarse la impresión definitiva o la firma digital del Registro, para efectuar la impresión del Acta Complementaria");
        }
    }
    
    /**
     * Obtener la cadena de bytes de la firma, huella digital o huella plantar
     * de los implicados en el registro civil
     *
     * @param tipoRcx Tipo de registro RCD, RCM o RCN
     * @param idRcx Id del registro
     * @param claseDoc Clase de doucmento de identidad
     * @param numDoc Número de documento
     * @param tipoImagen Tipo de imagen firma o huella
     * @param tipoImplicado Tipo de impplicado
     * @param huellaIzquierda Obtener huella izquierda
     *
     * @return Imagen con firma o huella del implicado
     */
    public InputStream obtenerImagenImplicado(String tipoRcx, Integer idRcx, String claseDoc, String numDoc, String tipoImagen, String tipoImplicado, Boolean huellaIzquierda) {
        numDoc = numDoc == null ? "" : numDoc;
        JpaGenericController<Firmahuellaimplicados> jpaImplicado = new JpaGenericController<Firmahuellaimplicados>(Firmahuellaimplicados.class);
        Firmahuellaimplicados implicado = jpaImplicado.find("Firmahuellaimplicados.findByTipoImplicadoRcx",
                new String[]{"claseDoc", "numDoc", "tipoRcx", "idRcx", "implicado"},
                claseDoc, numDoc, tipoRcx, idRcx, tipoImplicado);

        if (implicado == null) {
            return null;
        }

        if (tipoImagen.equals(TIPO_IMAGEN_FIRMA)) {
            return obtenerImagen(implicado.getFirmaImagen());
        }


        if (tipoImagen.equals(TIPO_IMAGEN_HUELLA)) {
            if (huellaIzquierda) {
                return obtenerImagen(implicado.getHuellaImagenIzq());
            } else {
                return obtenerImagen(implicado.getHuellaImagen());
            }
        }

        return null;
    }
    
    public String obtenertipoDedoImplicado(String tipoRcx, Integer idRcx, String claseDoc, String numDoc, String tipoImagen, String tipoImplicado, Boolean huellaIzquierda) {
        numDoc = numDoc == null ? "" : numDoc;
        JpaGenericController<Firmahuellaimplicados> jpaImplicado = new JpaGenericController<Firmahuellaimplicados>(Firmahuellaimplicados.class);
        Firmahuellaimplicados implicado = jpaImplicado.find("Firmahuellaimplicados.findByTipoImplicadoRcx",
                new String[]{"claseDoc", "numDoc", "tipoRcx", "idRcx", "implicado"},
                claseDoc, numDoc, tipoRcx, idRcx, tipoImplicado);

        if (implicado == null) {
            return "";
        }

        if (tipoImagen.equals(TIPO_IMAGEN_HUELLA)) {
            if (huellaIzquierda) {
                return obtenerTipoDedo(implicado.getHuellaImagenIzq());
            } else {
                return obtenerTipoDedo(implicado.getHuellaImagen());
            }
        }

        return null;
    }
    
     /**
     * Obteter el tipo de dedo de ina imagen de huella
     * 
     * @param idImagen
     * @return Descripción del tipo de dedo
     * 
     * Leonardo Herrera Rojas - 01-09-2019
     */
    private String obtenerTipoDedo(Integer idImagen) {

        String[] dedoLista = TIPO_DEDO.split(";");
        JpaGenericController<Capturafirmahuelladigital> jpaCaptura = new JpaGenericController<Capturafirmahuelladigital>(Capturafirmahuelladigital.class);
        Capturafirmahuelladigital captura = jpaCaptura.find("Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital",
                new String[]{"idImagenFirmaHuellaDigital"}, idImagen);

        if (captura == null) {
            return "";
        }
        
        if (captura.getImagen() != null) {
            if (captura.getDedo() != null) {
                return dedoLista[captura.getDedo()];
            } else {
                return "";
            }
        } else {
            return "";
        }

    }
    
    /**
     * Extraer del archivo por lotes la representación de una firma o huella
     *
     * @param idImagen c´pdigo de la imágen
     * @return Cadena de la imágen
     *
     * Modificado: obtener las imágenes de los implicados directamente de la
     * columna imagen en la tabla capturaFirmaHuellaDigital.
     *
     * Leonardo Herrera Rojas - 01-09-2017
     */
    private InputStream obtenerImagen(Integer idImagen) {

        JpaGenericController<Capturafirmahuelladigital> jpaCaptura = new JpaGenericController<Capturafirmahuelladigital>(Capturafirmahuelladigital.class);
        Capturafirmahuelladigital captura = jpaCaptura.find("Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital",
                new String[]{"idImagenFirmaHuellaDigital"}, idImagen);

        if (captura == null) {
            return null;
        }

        byte[] fileBytes = captura.getImagen();
        InputStream inputStreamImagen = new ByteArrayInputStream(fileBytes);
        return inputStreamImagen;

    }
    
    
    /**
     * Obttener la cadena de bytes para representar la firma del funcionario en
     * el registro
     *
     * <p>
     * Modificacion</p>
     *
     * <p>
     * Ahora se valida el perfil asociado al rol y no el grupo</p>
     *
     * <p>
     * Jose Polo - 24/10/2018</p>
     *
     * @return Imagen de firma
     */
    public InputStream obtenerFirmaFuncionario() {
        
        Firmahuelladigital firmaFuncionario;
        
        JpaGenericController<Firmahuelladigital> jpaFirmahuelladigital = new JpaGenericController<Firmahuelladigital>(Firmahuelladigital.class);
        String CodOficina;
        if (rcn.getCodOficina().getCodOficinaAutoriza() != null && !rcn.getCodOficina().getCodOficinaAutoriza().isEmpty()) {
            CodOficina = rcn.getCodOficina().getCodOficinaAutoriza();
        } else {
            CodOficina = rcn.getCodOficina().getCodOficina();
        }

        firmaFuncionario = jpaFirmahuelladigital.find("Firmahuelladigital.findByCodOficinaAndFirmaActAndFechaFinVacia",
                new String[]{"codOficina", "firmaActiva"}, CodOficina, "SI");
        if (firmaFuncionario == null) {
            return null;
        }

        return obtenerImagen(firmaFuncionario.getIdCapturaFirma());
        
    }
    

    /**
     * Obtener el nombre del funcionario funcionario en
     * el registro
     * 
     * <p>
     * Leonardo Herrera Rojas  - 12/09/2019</p>
     *
     * MODIFICACION HU-84: 
     * -Si tiene oficiona autoriza y la firma activa del funcionario esta en "SI"
     *  retorna el nombre del funcionario
     * -Si tiene oficiona autoriza y la firma activa del funcionario esta en "NO"
     *  retorna el nombre del funcionarioAutoriza de la tabla Oficina
     * @return INombre del funcionario
     */
    public String obtenerNombreFuncionario() {
        //INICIO HU-84
        boolean firmaActiva=true;
        String nombre;
        Firmahuelladigital firmaFuncionario=null;
        JpaGenericController<Firmahuelladigital> jpaFirmahuelladigital = new JpaGenericController<Firmahuelladigital>(Firmahuelladigital.class);
        String CodOficina="";
        if (rcn.getCodOficina().getCodOficinaAutoriza() != null && !rcn.getCodOficina().getCodOficinaAutoriza().isEmpty()) {
            CodOficina = rcn.getCodOficina().getCodOficinaAutoriza();
        } else {
            CodOficina = rcn.getCodOficina().getCodOficina();
        }
        firmaFuncionario = jpaFirmahuelladigital.find("Firmahuelladigital.findByCodOficinaAndFirmaActAndFechaFinVacia",
                new String[]{"codOficina", "firmaActiva"}, CodOficina, "SI");
        if (firmaFuncionario == null) {
            CodOficina = rcn.getCodOficina().getCodOficina();
            Oficina oficina;
            JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
            oficina=jpaOficina.find("Oficina.findByCodOficina",new String[]{"codOficina"}, CodOficina);
            nombre=oficina.getFuncionarioResponsable();
        }else{
            nombre = firmaFuncionario.getPrimerNombre() != null ? firmaFuncionario.getPrimerNombre() + " " : "";
            nombre += firmaFuncionario.getSegundoNombre() != null ? firmaFuncionario.getSegundoNombre() + " " : "";
            nombre += firmaFuncionario.getPrimerApellido() != null ? firmaFuncionario.getPrimerApellido() + " " : "";
            nombre += firmaFuncionario.getSegundoApellido() != null ? firmaFuncionario.getSegundoApellido() + " " : "";
        }
        return nombre;
        //FIN HU-84
    }
    
    public void listenerBtImprimirPresentacionCitacion() {
        Map parametros = new HashMap();
        parametros.put("idActa", actacomplementaria.getId());
        String rutaJasper = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/presentacionCitacion.jasper");
        String nombrePDF = "ActaCompPresCitacion";
        jasperBean.imprimirJasper(parametros, rutaJasper, nombrePDF);
    }

    public void listenerBtImprimirBoletaComparendo() {
        Map parametros = new HashMap();
        parametros.put("idActa", actacomplementaria.getId());
        String rutaJasper = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/boletaComparendo.jasper");
        String nombrePDF = "BoletaComparendo";
        jasperBean.imprimirJasper(parametros, rutaJasper, nombrePDF);
    }
    // </editor-fold>

    // <editor-fold desc="Persistir en Base de Datos" defaultstate="collapsed">
    /**
     * Modificado: incluir el id registro de nacimiento en los datos a escribir
     * en la tabla actaComplementaria
     *
     * Leonardo Herrera Rojas - 27-01-2017
     *
     */
    public void guardarActaComplementaria() {
        actacomplementaria.setIdRCN(rcn.getIdRCN());
        actacomplementaria.setSerial(rcn.getSerial());
        actacomplementaria.setFechaInsc(rcn.getFechaInscripcion());
        actacomplementaria.setFechaHoraGrabacion(Calendar.getInstance().getTime());
        actacomplementaria.setUsuario(getUserLogin());
        try {
            if (actacomplementaria.getId() == null) {
                actacomplementaria.setFechaHoraDenuncia(Calendar.getInstance().getTime());
                facadeActaComplementaria.create(actacomplementaria);
            } else {
                facadeActaComplementaria.edit(actacomplementaria);
            }
        } catch (Exception ex) {
            lanzarMensajeAdvetencia("No se pudo guardar el acta complementaria");
        }
    }

    private Integer obtenerNumeroBoleta(Boletacitacion boletacitacion) {
        //Buscar boletaCitacionNumero por oficina de la boleta y anio en curso
        String namedQuery = "Boletacitacionnumero.findByCodOficinaANDAnio";
        String[] parametros = {"codOficina", "anio"};
        int anioActual = Calendar.getInstance().get(Calendar.YEAR);
        Object[] valores = {boletacitacion.getCodOficina(), anioActual};
        List<Boletacitacionnumero> boletaCitacionNumeroList = facadeBoletaCitacionNumero.findQuery(namedQuery, parametros, valores);
        //Si encuentra una boletaCitacionNumero...
        if (boletaCitacionNumeroList != null && !boletaCitacionNumeroList.isEmpty()) {
            Boletacitacionnumero boletacitacionnumeroEncontrado = boletaCitacionNumeroList.get(0);
            if (boletacitacionnumeroEncontrado.getConsecutivo() == 99999) {
                boletacitacionnumeroEncontrado.setConsecutivo(1);
            } else {
                Integer consecutivoActual = boletacitacionnumeroEncontrado.getConsecutivo();
                Integer consecutivoMasUno = consecutivoActual + 1;
                boletacitacionnumeroEncontrado.setConsecutivo(consecutivoMasUno);
            }
            try {
                facadeBoletaCitacionNumero.edit(boletacitacionnumeroEncontrado);
                lanzarMensajeInformacion("Se actualizó el consecutivo para la citación de boletas");
            } catch (Exception ex) {
                lanzarMensajeInformacion("No se pudo actualizar el consecutivo para la citación de boletas");
            }
            return boletacitacionnumeroEncontrado.getConsecutivo();
        } else { //Si no encuentra una boletaCitacionNumero...
            Boletacitacionnumero boletacitacionnumeroNuevo = new Boletacitacionnumero();
            boletacitacionnumeroNuevo.setAnio(anioActual);
            boletacitacionnumeroNuevo.setCodOficina(boletacitacion.getCodOficina());
            boletacitacionnumeroNuevo.setConsecutivo(1);
            try {
                facadeBoletaCitacionNumero.create(boletacitacionnumeroNuevo);
                lanzarMensajeInformacion("Se creó un nuevo consecutivo para la citación de boletas");
            } catch (Exception e) {
                lanzarMensajeAdvetencia("No se pudo crear un nuevo consecutivo para la citación de boletas");
            }
            return boletacitacionnumeroNuevo.getConsecutivo();
        }
    }

    public boolean guardarBoleta() {
        //Unir la fecha y la hora en el campo "fechaHoraCitacion"
        fechaCitacion.setHours(horaCitacion.getHours());
        fechaCitacion.setMinutes(horaCitacion.getMinutes());
        boletacitacion.setFechaHoraCitacion(fechaCitacion);
        //Si la fecha de citacion es posterior a la fecha actual...
        if (boletacitacion.getFechaHoraCitacion().after(Calendar.getInstance().getTime())) {
            boletacitacion.setFechaHoraGrabacion(Calendar.getInstance().getTime());
            boletacitacion.setUsuario(getUserLogin());
            try {
                if (boletacitacion.getId() == null) {
                    facadeBoletaCitacion.create(boletacitacion);
                } else {
                    facadeBoletaCitacion.edit(boletacitacion);
                }
                lanzarMensajeInformacion("La Boleta de Citación se guardó exitosamente");

                return true;
            } catch (Exception ex) {
                lanzarMensajeAdvetencia("No se pudo guardar la boleta de citación");
            }
        } else {
            lanzarMensajeAdvetencia("La fecha y hora de citación deben ser mayor o igual a la fecha y hora actual");
            fechaCitacion = null;
            horaCitacion = null;
        }

        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Consultas a Base de Datos" defaultstate="collapsed">
    /**
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se marca el metodo como deprecated ya que no se usa en ninguna
     * parte.</li>
     * </ul>
     * 2017-09-08<br>
     * José Polo.
     * </p>
     *
     * @param serial
     * @param fechaIns
     * @return
     * @deprecated
     */
    private Rcn buscarRCN(String serial, FechaInvalidaDataModel fechaIns) {
        if (serial != null && fechaIns != null && fechaIns.getFechaDate() != null) {
            List<String> estadosProceso = new ArrayList<String>();
            estadosProceso.add(ESTADO_SERIAL_IMPRESO);
            estadosProceso.add(ESTADO_AUTORIZADO);
            estadosProceso.add(ESTADO_INTERFACE_IRG);
            List<String> tiposEventoRcx = new ArrayList<String>();
            tiposEventoRcx.add(TIPO_EVENTO_INSCRIPCION);
            List<Rcn> registrosRCNEncontrados = buscarRegistrosRCN(serial, fechaIns, estadosProceso, tiposEventoRcx);
            if (registrosRCNEncontrados != null && !registrosRCNEncontrados.isEmpty()) {
                Rcn rcnEncontrado = registrosRCNEncontrados.get(0);
                return rcnEncontrado;
            } else {
                lanzarMensajeAdvetencia("El regisro no existe para esa oficina o no"
                        + " se ha efectuado la impresión definitiva");
            }
        }
        return null;
    }

    /**
     * Modificado: la consulta de la boleta de citación se efectúe solamente por
     * serial y fecha de inscripción sin tener en cuenta la oficina del registro
     *
     * @param rcnL Registro civil de nacimiento asoociado a la boleta
     *
     * Leonardo Herrera Rojas - 28-01-2017
     *
     */
    private Boletacitacion obtenerBoletaCitacion(Rcn rcnL) {
        if (rcnL != null && rcnL.getCodOficina() != null) {
            String serial = rcnL.getSerial();
            Date fechaIns = rcnL.getFechaInscripcion();
            String namedQuery = "Boletacitacion.findBy_Serial_FechaIns";
            String[] parametros = {"serial", "fechaInscripcion"};
            Object[] valores = {serial, fechaIns};
            List<Boletacitacion> boletaCitacionList = facadeBoletaCitacion.findQuery(namedQuery, parametros, valores);
            if (boletaCitacionList != null && !boletaCitacionList.isEmpty()) {
                return boletaCitacionList.get(0);
            }
        }
        return null;
    }

    /**
     * Modificado: las consultas de acta se han por medio del id del registro de
     * nacimiento
     *
     * @param rcnL Registro civil de nacimiento asoociado al acta
     *
     * Leonardo Herrera Rojas - 27-01-2017
     *
     */
    private Actacomplementaria obtenerActaComplementaria(Rcn rcnL) {
        String namedQuery = "Actacomplementaria.findByIdRCN";
        String[] parametros = {"idRCN"};
        Object[] valores = {rcnL.getIdRCN()};
        List<Actacomplementaria> actaComplementariaList = facadeActaComplementaria.findQuery(namedQuery, parametros, valores);
        if (actaComplementariaList != null && !actaComplementariaList.isEmpty()) {
            
            return actaComplementariaList.get(0);
        } else {
            lanzarMensajeInformacion("No existe un registro de Acta Complementaria para este registro");
        }
        return null;
    }

    /**
     * Buscar registros en la tabla ANI por numero de documento (nuip) que
     * coincidan con unos codigos de vigencia
     *
     * @param nuip El numero de documento a comparar
     * @param codigosVigencia Una lista con los codigos de vigencia (vIGId) a
     * comparar
     * @return El registro ANI encontrado
     */
    public Ani obtenerAniPorNuipYCodigosVigencia(Long nuip, List<Integer> codigosVigencia) {
        String namedQuery = "Ani.findByNuip_CodigosVIGId";
        String[] parametros = {"aNINuip", "vIGIdCodigos"};
        Object[] valores = {nuip, codigosVigencia};
        List<Ani> aniEncontrados = facadeAni.findQuery(namedQuery, parametros, valores);
        if (aniEncontrados != null && !aniEncontrados.isEmpty()) {
            Ani aniEncontrado = aniEncontrados.get(0);
            return aniEncontrado;
        }
        return null;
    }

    /**
     * Busca registros en la tabla VTI por numero de documento
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     * 
     * @param numeroDocumento El numero de documento a comparar
     * @return El registro SircTI encontrado
     */
    public SircTI obtenerSircTiPorNumeroDocumento(String numeroDocumento) {
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            String namedQuery = "SircTI.findByNumDocIdentidad";
            String[] parametros = {"numDocIdentidad"};
            Object[] valores = {numeroDocumento};
            List<SircTI> sircTiEncontrados = facadeSircTI.findQuery(namedQuery, parametros, valores);
            if (sircTiEncontrados != null && !sircTiEncontrados.isEmpty()) {
                SircTI sircTIEncontrado = sircTiEncontrados.get(0);
                return sircTIEncontrado;
            }
        } else {
            try {
                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numeroDocumento);
                if (sircTIList != null && !sircTIList.isEmpty()) {
                    if (sircTIList.size() > 1) {
                        Object[] messageArguments = {"ActaComplementariaBean.obtenerSircTiPorNumeroDocumento", numeroDocumento};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    return sircTIList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return null;
    }

    public boolean claseNumDocPadreExisteEnAni() {
        //Si se eligio un tipo de documento y se digito el numero de documento del padre
        if (actacomplementaria.getClaseDocComparecio() != null && actacomplementaria.getNumeroDocComparecio() != null) {
            //Si el tipo de documento elegido es cedula
            if (actacomplementaria.getClaseDocComparecio().equals(TIPO_DOC_PADRE_CC)) {
                Long nuip = new Long(actacomplementaria.getNumeroDocComparecio());
                List<Integer> codigosVigencia = new ArrayList<Integer>();
                codigosVigencia.add(0);
                codigosVigencia.add(12);
                Ani aniEncontrado = obtenerAniPorNuipYCodigosVigencia(nuip, codigosVigencia);
                //Si se encontro un registro ANI asociado
                if (aniEncontrado != null) {

                    StringBuilder sbLugarDoc = new StringBuilder();
                    if (aniEncontrado.getPaisExp() != null) {
                        Pais pais = buscarPaisAni(Integer.valueOf(aniEncontrado.getPaisExp().toString()));
                        if (aniEncontrado.getDeptoExp() != null) {
                            Depto depto = obtenerDepartamento(aniEncontrado.getDeptoExp());
                            if (aniEncontrado.getMpioExp() != null) {
                                Mpio mpio = buscarMpioAni(pais.getCodPais(), aniEncontrado.getMpioExp().intValue(), depto.getCodDepto());
                                sbLugarDoc.append(mpio.getDescripcion()).append(" ").append(depto.getDescripcion());
                            }
                        }
                    }

                    actacomplementaria.setLugarDocComparecio(sbLugarDoc.toString());

                    //Cargar los nombres y apellidos
                    actacomplementaria.setPrimerNombreComparecio(aniEncontrado.getANINombre1());
                    actacomplementaria.setSegundoNombreComparecio(aniEncontrado.getANINombre2());
                    actacomplementaria.setPrimerApellidoComparecio(aniEncontrado.getANIApellido1());
                    actacomplementaria.setSegundoApellidoComparecio(aniEncontrado.getANIApellido2());
                    return true;
                }
            }
            //Si el tipo de documento elegido es tarjeta de identidad
            if (actacomplementaria.getClaseDocComparecio().equals(TIPO_DOC_PADRE_TI)) {
                SircTI sircTIEncontrado = obtenerSircTiPorNumeroDocumento(actacomplementaria.getNumeroDocComparecio());
                //Si se encontro un registro SircTI asociado
                if (sircTIEncontrado != null) {
                    //Cargar los nombres y apellidos
                    actacomplementaria.setPrimerNombreComparecio(sircTIEncontrado.getNombre1());
                    actacomplementaria.setSegundoNombreComparecio(sircTIEncontrado.getNombre2());
                    actacomplementaria.setPrimerApellidoComparecio(sircTIEncontrado.getApellido1());
                    actacomplementaria.setSegundoApellidoComparecio(sircTIEncontrado.getApellido2());
                    return true;
                }
            }
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Verificaciones" defaultstate="collapsed">
    private boolean verificarOficinaRCN(Rcn rcnL, Oficina oficinaUsuario) {
        if (oficinaUsuario != null) {
            LOG.log(Level.INFO, "Oficina Usuario Logueado = {0}", oficinaUsuario.getCodOficina());

            boolean rcnPerteneceAOficinaUsuario = false;
            boolean rcnPerteneceAOficinaUsuarioAutoriza = false;

            if (oficinaUsuario.getCodOficina() != null && rcnL.getCodOficina() != null) {
                LOG.log(Level.INFO, "Oficina RCN Encontrado = {0}", rcnL.getCodOficina().getCodOficina());
                rcnPerteneceAOficinaUsuario = oficinaUsuario.getCodOficina().equals(rcnL.getCodOficina().getCodOficina());
            }

            if (oficinaUsuario.getCodOficina() != null && rcnL.getCodOficinaAutoriza() != null) {
                LOG.log(Level.INFO, "Oficina RCN Encontrado Autorizada = {0}", rcnL.getCodOficinaAutoriza().getCodOficina());
                rcnPerteneceAOficinaUsuarioAutoriza = oficinaUsuario.getCodOficina().equals(rcnL.getCodOficinaAutoriza().getCodOficina());
            }

            //Si la oficina del usuario logueado es igual a la oficina (de origen o autorizada) del RCN encontrado...
            if (rcnPerteneceAOficinaUsuario || rcnPerteneceAOficinaUsuarioAutoriza) {
//                lanzarMensajeInformacion("La oficina del Registro RCN encontrado es igual a la oficina del usuario logueado");
                return true;
            } else {
                lanzarMensajeAdvetencia("El registro no existe para esa oficina o no se ha efectuado la impresión definitiva");
            }
        } else {
            lanzarMensajeAdvetencia("No se pudo determinar la oficina del usuario logueado o del registro de nacimiento");
        }
        return false;
    }

    private boolean verificarTipoFiliacionExtramatrimonial(Rcn rcnL) {
        if (rcnL.getTipoFiliacion() != null && rcnL.getTipoFiliacion().getCodTipoFiliacion() != null
                && rcnL.getTipoFiliacion().getCodTipoFiliacion().equals('E')) {
//            lanzarMensajeInformacion("El tipo de filiacion es EXTRAMATRIMONIAL NO RECONIDO");
            return true;
        } else {
            lanzarMensajeAdvetencia("El tipo de filiacion del registro no corresponde "
                    + "a EXTRAMATRIMONIAL NO RECONOCIDO, por lo cual no se emite "
                    + "Acta Complementaria");
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Logica de Negocio" defaultstate="collapsed">
    /**
     * Modificado: validar que cuando el registro no pertenezca a la oficina del
     * actor no se permita la grabación del acta complementaria
     *
     * Leonardo Herrera Rojas 04-01-2017
     *
     * @param actaComplementariaL
     */
    private void siExisteActaComplementaria(Actacomplementaria actaComplementariaL) {
        if (oficinaUsuarioLogueado != null) {
            //Cargar los datos del acta complementaria encontrada a la interfaz
            actacomplementaria = actaComplementariaL;
            //Habilitar la opcion de imprimir el acta
            disabledBtImprimir = false;
            //Validar si registro corresponde a la oficina del actor 

            //Verificar si el tipo de oficina es CLI o HOS
            if (banderaFuncionarioCliHos) {
                //Si el acta complementaria no ha sido firmada...
                if (actaComplementariaL.getFechaFirmaActa() == null) {
                    //Presenta el formulario con la posibilidad de editar
                    editarActaComplementaria = true;
                    disabledBtConfirmarFirmaActa = false;
                    //Habilitar la opcion de guardar
                    disabledBtGuardar = false;
                } else {
                    //Presenta el formulario con sin la posibilidad de editar
                    editarActaComplementaria = false;
                    disabledBtConfirmarFirmaActa = true;
                    //Deshabilitar la opcion de guardar
                    disabledBtGuardar = true;
                }
                //Deshabilitar las opciones de imprimir, boleta comparendo
                //y presentacion citacion                
                disabledBtBoletaComparendo = true;
                disabledBtImprimirPresentacionCitacion = true;
                if (actaComplementariaL.getFechaHoraComparecio() != null || actaComplementariaL.getFechaFirmaActa() != null) {
                    //Presenta el formulario sin la posibilidad de editar
                    editarActaComplementaria = false;
                    //Habilita las opciones de Imprimir, boleta comparendo y presentacion citacion
                    disabledBtBoletaComparendo = false;
                    disabledBtImprimirPresentacionCitacion = false;
                    disabledBtPresentacionCitacion = true;
                    //disabledBtPresentacionCitacion = desactivarBotonPresentacionCitacion();
                    disabledBtGuardar = true;
                    disabledBtConfirmarFirmaActa = true;
                }
            } else //Si el acta de presentacion a la citacion ya fue firmada
            if (actaComplementariaL.getFechaFirmaActaComparecio() != null) {
                //Presenta el formulario sin la posibilidad de editar
                editarActaComplementaria = false;
                //Solo habilita la opcion de imprimir
                disabledBtGuardar = true;
                disabledBtConfirmarFirmaActa = true;
                disabledBtBoletaComparendo = true;
                disabledBtImprimirPresentacionCitacion = true;
            } else //Si no se ha firmado
            //Si el padre ya comparecio o el acta complementaria ya fue firmada
            if (actaComplementariaL.getFechaHoraComparecio() != null || actaComplementariaL.getFechaFirmaActa() != null) {
                //Presenta el formulario sin la posibilidad de editar
                editarActaComplementaria = false;
                //Habilita las opciones de Imprimir, boleta comparendo y presentacion citacion
                disabledBtBoletaComparendo = false;
                disabledBtImprimirPresentacionCitacion = false;
                disabledBtPresentacionCitacion = desactivarBotonPresentacionCitacion();
                disabledBtGuardar = true;
                disabledBtConfirmarFirmaActa = true;
            } else //Si el acata complementaria no ha sido firmada
            if (actaComplementariaL.getFechaFirmaActa() == null) {
                //Presenta el formulario con la posibilidad de editar
                editarActaComplementaria = true;
                //Permite todas las opciones independientemente de si es
                //CLI u HOS u otro tipo de oficina
                disabledBtGuardar = false;
                disabledBtConfirmarFirmaActa = false;
                disabledBtBoletaComparendo = true;
                disabledBtGuardarPresentacionCitacion = true;
            }
            if (!rcn.getCodOficina().getCodOficina().equals(oficinaUsuarioLogueado.getCodOficina())) {
                disabledBtGuardar = true;
                disabledBtImprimir = true;
                disabledBtConfirmarFirmaActa = true;
                editarActaComplementaria = false;
            }
            irAActaComplementaria();
        }
    }

    private void noExisteActaComplementaria() {
        actacomplementaria = new Actacomplementaria();
        editarActaComplementaria = true;
        disabledBtConfirmarFirmaActa = true;
        disabledBtBoletaComparendo = true;
        disabledBtImprimirPresentacionCitacion = true;
//        disabledBtPresentacionCitacion = true;
        disabledBtImprimir = true;
        disabledBtGuardar = false;
        if (!rcn.getCodOficina().getCodOficina().equals(oficinaUsuarioLogueado.getCodOficina())) {
            disabledBtGuardar = true;
            disabledBtImprimir = true;
            disabledBtConfirmarFirmaActa = true;
            editarActaComplementaria = false;
        }
        irAActaComplementaria();
    }
    // </editor-fold>

    // <editor-fold desc="Navegacion" defaultstate="collapsed">
    public void irAActaComplementaria() {
        renderedActaComplementaria = true;
        renderedActaComplementariaBuscar = false;
        renderedActaBoletaComparendo = false;
        renderedPresentacionCitacion = false;
    }

    public void irAActaColmplementariaBuscar() {
        renderedActaComplementariaBuscar = true;
        renderedActaComplementaria = false;
        renderedActaBoletaComparendo = false;
        renderedPresentacionCitacion = false;
    }

    public void irABoletaComparendo() {
        renderedActaComplementariaBuscar = false;
        renderedActaComplementaria = false;
        renderedActaBoletaComparendo = true;
        renderedPresentacionCitacion = false;
    }

    public void irAPresentacionCitacion() {
        renderedActaComplementariaBuscar = false;
        renderedActaComplementaria = false;
        renderedActaBoletaComparendo = false;
        renderedPresentacionCitacion = true;
    }

    /**
     * Metodo que se lanza cuando se oprime el boton "Cancelar"
     */
    public void listenerBtCancelar() {
        try {
            init();
            FacesContext.getCurrentInstance().getExternalContext().redirect("main.jsp");
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Tipo Declarante" defaultstate="collapsed">
    public boolean tipoDeclaranteDeclaranteElegido() {
        if (actacomplementaria.getTipoDeclarante() != null) {
            if (actacomplementaria.getTipoDeclarante().equals(DECLARANTE_ACTA_DECLARANTE)) {
                return true;
            }
        }
        return false;
    }

    public boolean tipoDeclaranteMadreElegido() {
        if (actacomplementaria.getTipoDeclarante() != null) {
            if (actacomplementaria.getTipoDeclarante().equals(DECLARANTE_ACTA_MADRE)) {
                return true;
            }
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Registros RCN" defaultstate="collapsed">
    /**
     * Buscar registros en la tabla RCN segun el serial, la fecha de
     * inscripcion, el estado del proceso y el tipo de evento
     *
     * @param serial Número de serial a buscar
     * @param fechaInscripcion Fecha de inscripciòn
     * @param listaEstadosProceso Lista de los estados de proceso a comparar
     * @param listaTipoEventoRcx
     * @return La lista RCN con los datos encontrados
     */
    public List<Rcn> buscarRegistrosRCN(
            String serial,
            FechaInvalidaDataModel fechaInscripcion,
            List<String> listaEstadosProceso,
            List<String> listaTipoEventoRcx) {

        List<Rcn> registrosRCNEncontrados = new ArrayList<Rcn>();
        List<Rcn> registrosRCNEncontradosINV = new ArrayList<Rcn>();

        //Buscar por serial y fecha de inscripcion
        if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaDate() != null) {
            String namedQuery = "Rcn.findBySerial_FechaInscripcion_ListaEstadoProcesos_ListaTipoEventoRcx";
            String[] parametros = {"serial", "fechaInscripcion", "listaEstadosProceso", "listaTipoEventoRcx"};
            Object[] valores = {serial, fechaInscripcion.getFechaDate(), listaEstadosProceso, listaTipoEventoRcx};
            LOG.log(Level.INFO,"++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
            LOG.log(Level.INFO,"BUSCAR EN RCN POR SERIAL Y FECHA INSCRIPCION");
            LOG.log(Level.INFO, "serial {0}", serial);
            LOG.log(Level.INFO, "fechaInscripcion {0}", fechaInscripcion.getFechaDate());
            registrosRCNEncontrados = facadeRcn.findQuery(namedQuery, parametros, valores);
        }

        //Si no encontro nada...
        if (registrosRCNEncontrados.isEmpty()) {
            //Buscar por serial y fecha de inscripcion invalida
            if (serial != null && fechaInscripcion != null && fechaInscripcion.getFechaString() != null) {
                String namedQuery = "Rcn.findBySerial_FechaInscripcionINV_ListaEstadoProcesos_ListaTipoEventoRcx";
                String[] parametros = {"serial", "fechaInscripcionINV", "listaEstadosProceso", "listaTipoEventoRcx"};
                Object[] valores = {serial, fechaInscripcion.getFechaString(), listaEstadosProceso, listaTipoEventoRcx};
                LOG.log(Level.INFO,"++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
                LOG.log(Level.INFO,"BUSCAR EN RCN POR SERIAL Y FECHA INSCRIPCION INV");
                LOG.log(Level.INFO, "serial {0}", serial);
                LOG.log(Level.INFO, "fechaInscripcion {0}", fechaInscripcion.getFechaString());
                registrosRCNEncontradosINV = facadeRcn.findQuery(namedQuery, parametros, valores);
            }
        }

        List<Rcn> totalRegistrosRCNEncontrados = new ArrayList<Rcn>();
        totalRegistrosRCNEncontrados.addAll(registrosRCNEncontrados);
        totalRegistrosRCNEncontrados.addAll(registrosRCNEncontradosINV);

        return totalRegistrosRCNEncontrados;
    }
    // </editor-fold>

    // <editor-fold desc="Recursos" defaultstate="collapsed">
    // <editor-fold desc="Obtener FechaInvalidaDataModel" defaultstate="collapsed">
    public FechaInvalidaDataModel obtenerFechaInvalidaDataModel(Date fecha) {
        FechaInvalidaDataModel fechaInvalidaDataModel = new FechaInvalidaDataModel();
        fechaInvalidaDataModel.setFechaDate(fecha);
        fechaInvalidaDataModel.setFechaString(obtenerFechaFormateada(fecha));
        return fechaInvalidaDataModel;
    }
    // </editor-fold> 

    
    // <editor-fold desc="Verificar Cargo Usuario Logueado" defaultstate="collapsed">
    /**
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora se valida el perfil asociado al rol y no el grupo</li>
     * </ul>
     * 
     * <p>Jose Polo - 24/10/2018</p>
     */
    public void verificarCargoUsuarioLogueado() {
        banderaFuncionarioCliHos = false;
        banderaFuncionarioRCX = false;
        String perfil = Utilidades.getPerfil(usuarioLogueado, 
                (String) FacesContext.getCurrentInstance()
                .getExternalContext().getRequestParameterMap().get("item"));
        if (perfil.equals(TIPO_ROL_FUNCIONARIOS_RCX)) {
            banderaFuncionarioRCX = true;
        } else if (perfil.equals(TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES)) {
            banderaFuncionarioCliHos = true;
        } else {
            lanzarMensajeAdvetencia("El usuario no tiene permisos."
                    + "Debe pertenecer a el grupo de FUNCIONARIOS RCX "
                    + "o al grupo de CLINICAS HOSPITALES ");
        }

    }
    // </editor-fold>

    // <editor-fold desc="Obtener Usuario Logueado" defaultstate="collapsed">
    /**
     * Obtiene el userLogin en sesión
     *
     * @return El usuario
     */
    protected String getUserLogin() {
        String ret;
        ret = (String) this.getFromSession("login");
        return ret;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Objeto de Sesion" defaultstate="collapsed">
    /**
     * Obtiene un objeto en sesión
     *
     * @param nameOnSession Objeto en sesión a retornar
     * @return Objeto de sesión
     */
    private Object getFromSession(String nameOnSession) {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        return sessionMap.get(nameOnSession);
    }

    /**
     * Retorna la fecha actual
     *
     * @return La fecha de hoy
     */
    public Date getToday() {
        return new Date();
    }

    // </editor-fold>
    // <editor-fold desc="Obtener Fecha Formateada" defaultstate="collapsed">
    /**
     * Formatea la fecha a String para que se visualize de forma entendible
     *
     * @param fecha La fecha a formateaar
     * @return La fecha formateada
     */
    public String obtenerFechaFormateada(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }

    public String obtenerFechaFormateadaHora(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Pais ANI" defaultstate="collapsed">
    /**
     * Obtener la información del pais de acuerdo al código de Ani
     *
     * @param codPais
     * @return Pais de consulta
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Pais buscarPaisAni(Integer codPais) {
        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        Pais pais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, codPais);
        return pais;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Departamento" defaultstate="collapsed">
    /**
     * Obtener objeto de departamento a partir de cadena de texto
     *
     * @param strDepto
     * @return Depto
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Depto obtenerDepartamento(Short strDepto) {
        JpaGenericController<Depto> daoPais = new JpaGenericController<Depto>(Depto.class);
        Depto depto = daoPais.find("Depto.findByCodDepto", new String[]{"codDepto"}, strDepto);
        return depto;
    }
    // </editor-fold>

    // <editor-fold desc="Buscar Mpio ANI" defaultstate="collapsed">
    /**
     * Método encargado de buscar el nombre del municipio mediante su código.
     *
     * @param pais
     * @param codMunicipio Código del municipio del lugar a consultar.
     * @param codDepto
     * @return String con el nombre del municipio
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Mpio buscarMpioAni(Integer pais, Integer codMunicipio, Short codDepto) {
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio datosMpio = daoMpio.find("Mpio.findByPaisMpioDepto", new String[]{"pais", "mpio", "depto"}, pais, codMunicipio, codDepto);
        return datosMpio;
    }
    // </editor-fold>

    // <editor-fold desc="Lanzar Mensajes" defaultstate="collapsed">
    public void lanzarMensajeInformacion(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(
                null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Información", mensaje));
    }

    public void lanzarMensajeAdvetencia(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(
                null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Advertencia", mensaje));
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Getters y Setters" defaultstate="collapsed">
    public boolean isRenderedActaComplementariaBuscar() {
        return renderedActaComplementariaBuscar;
    }

    public void setRenderedActaComplementariaBuscar(boolean renderedActaComplementariaBuscar) {
        this.renderedActaComplementariaBuscar = renderedActaComplementariaBuscar;
    }

    public Date getFechaActual() {
        return Calendar.getInstance().getTime();
    }

    public boolean isRenderedActaComplementaria() {
        return renderedActaComplementaria;
    }

    public void setRenderedActaComplementaria(boolean renderedActaComplementaria) {
        this.renderedActaComplementaria = renderedActaComplementaria;
    }

    public boolean isRenderedActaBoletaComparendo() {
        return renderedActaBoletaComparendo;
    }

    public void setRenderedActaBoletaComparendo(boolean renderedActaBoletaComparendo) {
        this.renderedActaBoletaComparendo = renderedActaBoletaComparendo;
    }

    public boolean isRenderedPresentacionCitacion() {
        return renderedPresentacionCitacion;
    }

    public void setRenderedPresentacionCitacion(boolean renderedPresentacionCitacion) {
        this.renderedPresentacionCitacion = renderedPresentacionCitacion;
    }

    public boolean isDisabledBtGuardar() {
        return disabledBtGuardar;
    }

    public void setDisabledBtGuardar(boolean disabledBtGuardar) {
        this.disabledBtGuardar = disabledBtGuardar;
    }

    public boolean isDisabledBtImprimir() {
        return disabledBtImprimir;
    }

    public void setDisabledBtImprimir(boolean disabledBtImprimir) {
        this.disabledBtImprimir = disabledBtImprimir;
    }

    public boolean isDisabledBtImprimirPresentacionCitacion() {
        return disabledBtImprimirPresentacionCitacion;
    }

    public void setDisabledBtImprimirPresentacionCitacion(boolean disabledBtImprimirPresentacionCitacion) {
        this.disabledBtImprimirPresentacionCitacion = disabledBtImprimirPresentacionCitacion;
    }

    public boolean isDisabledBtConfirmarFirmaActa() {
        return disabledBtConfirmarFirmaActa;
    }

    public void setDisabledBtConfirmarFirmaActa(boolean disabledBtConfirmarFirmaActa) {
        this.disabledBtConfirmarFirmaActa = disabledBtConfirmarFirmaActa;
    }

    public boolean isDisabledBtBoletaComparendo() {
        return disabledBtBoletaComparendo;
    }

    public void setDisabledBtBoletaComparendo(boolean disabledBtBoletaComparendo) {
        this.disabledBtBoletaComparendo = disabledBtBoletaComparendo;
    }

    public boolean isDisabledBtPresentacionCitacion() {
        return disabledBtPresentacionCitacion;
    }

    public void setDisabledBtPresentacionCitacion(boolean disabledBtPresentacionCitacion) {
        this.disabledBtPresentacionCitacion = disabledBtPresentacionCitacion;
    }

    public boolean isDisabledBtGuardarBoleta() {
        return disabledBtGuardarBoleta;
    }

    public void setDisabledBtGuardarBoleta(boolean disabledBtGuardarBoleta) {
        this.disabledBtGuardarBoleta = disabledBtGuardarBoleta;
    }

    public boolean isDisabledBtConfirmarCitacionBoleta() {
        return disabledBtConfirmarCitacionBoleta;
    }

    public void setDisabledBtConfirmarCitacionBoleta(boolean disabledBtConfirmarCitacionBoleta) {
        this.disabledBtConfirmarCitacionBoleta = disabledBtConfirmarCitacionBoleta;
    }

    public boolean isEditarBoletaComparendo() {
        return editarBoletaComparendo;
    }

    public void setEditarBoletaComparendo(boolean editarBoletaComparendo) {
        this.editarBoletaComparendo = editarBoletaComparendo;
    }

    public boolean isEditarPresentacionCitacion() {
        return editarPresentacionCitacion;
    }

    public void setEditarPresentacionCitacion(boolean editarPresentacionCitacion) {
        this.editarPresentacionCitacion = editarPresentacionCitacion;
    }

    public boolean isDisabledBtImprimirBoleta() {
        return disabledBtImprimirBoleta;
    }

    public void setDisabledBtImprimirBoleta(boolean disabledBtImprimirBoleta) {
        this.disabledBtImprimirBoleta = disabledBtImprimirBoleta;
    }

    public boolean isDisabledBtGuardarPresentacionCitacion() {
        return disabledBtGuardarPresentacionCitacion;
    }

    public void setDisabledBtGuardarPresentacionCitacion(boolean disabledBtGuardarPresentacionCitacion) {
        this.disabledBtGuardarPresentacionCitacion = disabledBtGuardarPresentacionCitacion;
    }

    public boolean isDisabledBtConfirmarPresentacionCitacion() {
        return disabledBtConfirmarPresentacionCitacion;
    }

    public void setDisabledBtConfirmarPresentacionCitacion(boolean disabledBtConfirmarPresentacionCitacion) {
        this.disabledBtConfirmarPresentacionCitacion = disabledBtConfirmarPresentacionCitacion;
    }

    public boolean isEditarActaComplementaria() {
        return editarActaComplementaria;
    }

    public void setEditarActaComplementaria(boolean editarActaComplementaria) {
        this.editarActaComplementaria = editarActaComplementaria;
    }

    public String getDECLARANTE_ACTA_DECLARANTE() {
        return DECLARANTE_ACTA_DECLARANTE;
    }

    public String getDECLARANTE_ACTA_MADRE() {
        return DECLARANTE_ACTA_MADRE;
    }

    public Rcn getRcn() {
        return rcn;
    }

    public void setRcn(Rcn rcn) {
        this.rcn = rcn;
    }

    public Actacomplementaria getActacomplementaria() {
        return actacomplementaria;
    }

    public void setActacomplementaria(Actacomplementaria actacomplementaria) {
        this.actacomplementaria = actacomplementaria;
    }

    public Boletacitacion getBoletacitacion() {
        return boletacitacion;
    }

    public void setBoletacitacion(Boletacitacion boletacitacion) {
        this.boletacitacion = boletacitacion;
    }

    public Oficina getOficinaUsuarioLogueado() {
        return oficinaUsuarioLogueado;
    }

    public void setOficinaUsuarioLogueado(Oficina oficinaUsuarioLogueado) {
        this.oficinaUsuarioLogueado = oficinaUsuarioLogueado;
    }

    public List<Boletacitacion> getBoletacitacionList() {
        return boletacitacionList;
    }

    public void setBoletacitacionList(List<Boletacitacion> boletacitacionList) {
        this.boletacitacionList = boletacitacionList;
    }

    public String getItSerial() {
        return itSerial;
    }

    public void setItSerial(String itSerial) {
        this.itSerial = itSerial;
    }

    public FechaInvalidaDataModel getCalFechaInscripcion() {
        return calFechaInscripcion;
    }

    public void setCalFechaInscripcion(FechaInvalidaDataModel calFechaInscripcion) {
        this.calFechaInscripcion = calFechaInscripcion;
    }

    public String getTIPO_DOC_PADRE_CC() {
        return TIPO_DOC_PADRE_CC;
    }

    public String getTIPO_DOC_PADRE_TI() {
        return TIPO_DOC_PADRE_TI;
    }

    public String getTIPO_DOC_PADRE_CE() {
        return TIPO_DOC_PADRE_CE;
    }

    public String getTIPO_DOC_PADRE_DE() {
        return TIPO_DOC_PADRE_DE;
    }

    public String getTIPO_DOC_PADRE_OT() {
        return TIPO_DOC_PADRE_OT;
    }

    public String getTIPO_DOC_PADRE_PP() {
        return TIPO_DOC_PADRE_PP;
    }

    public String getTIPO_DOC_PADRE_SI() {
        return TIPO_DOC_PADRE_SI;
    }

    public Character getACEPTACION_PATERNIDAD_SI() {
        return ACEPTACION_PATERNIDAD_SI;
    }

    public Character getACEPTACION_PATERNIDAD_NO() {
        return ACEPTACION_PATERNIDAD_NO;
    }

    public JasperBean getJasperBean() {
        return jasperBean;
    }

    public void setJasperBean(JasperBean jasperBean) {
        this.jasperBean = jasperBean;
    }

    public boolean isRenderedBtVolverActaComplementaria() {
        return renderedBtVolverActaComplementaria;
    }

    public void setRenderedBtVolverActaComplementaria(boolean renderedBtVolverActaComplementaria) {
        this.renderedBtVolverActaComplementaria = renderedBtVolverActaComplementaria;
    }

    public RegistrosImpresosBean getRegistrosImpresosBean() {
        return registrosImpresosBean;
    }

    public void setRegistrosImpresosBean(RegistrosImpresosBean registrosImpresosBean) {
        this.registrosImpresosBean = registrosImpresosBean;
    }

    public Date getFechaCitacion() {
        return fechaCitacion;
    }

    public void setFechaCitacion(Date fechaCitacion) {
        this.fechaCitacion = fechaCitacion;
    }

    public Date getHoraCitacion() {
        return horaCitacion;
    }

    public void setHoraCitacion(Date horaCitacion) {
        this.horaCitacion = horaCitacion;
    }

    public Date getFechaComparecioPadre() {
        return fechaComparecioPadre;
    }

    public void setFechaComparecioPadre(Date fechaComparecioPadre) {
        this.fechaComparecioPadre = fechaComparecioPadre;
    }

    public Date getHoraComparecioPadre() {
        return horaComparecioPadre;
    }

    public void setHoraComparecioPadre(Date horaComparecioPadre) {
        this.horaComparecioPadre = horaComparecioPadre;
    }

    public String getNombre1() {
        return nombre1;
    }

    public void setNombre1(String nombre1) {
        this.nombre1 = nombre1;
    }

    public String getNombre2() {
        return nombre2;
    }

    public void setNombre2(String nombre2) {
        this.nombre2 = nombre2;
    }

    public String getApellido1() {
        return apellido1;
    }

    public void setApellido1(String apellido1) {
        this.apellido1 = apellido1;
    }

    public String getApellido2() {
        return apellido2;
    }

    public void setApellido2(String apellido2) {
        this.apellido2 = apellido2;
    }

    public List<Sexo> getListaSexo() {
        return listaSexo;
    }

    public void setListaSexo(List<Sexo> listaSexo) {
        this.listaSexo = listaSexo;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public Date getFechaActo() {
        return fechaActo;
    }

    public void setFechaActo(Date fechaActo) {
        this.fechaActo = fechaActo;
    }

    public boolean isParamBuscar() {
        return paramBuscar;
    }

    public void setParamBuscar(boolean paramBuscar) {
        this.paramBuscar = paramBuscar;
    }

    public List<Rcn> getListaRcn() {
        return listaRcn;
    }

    public void setListaRcn(List<Rcn> listaRcn) {
        this.listaRcn = listaRcn;
    }

    public boolean isBuscaPorSerial() {
        return buscaPorSerial;
    }

    public void setBuscaPorSerial(boolean buscaPorSerial) {
        this.buscaPorSerial = buscaPorSerial;
    }

    // </editor-fold>
}
