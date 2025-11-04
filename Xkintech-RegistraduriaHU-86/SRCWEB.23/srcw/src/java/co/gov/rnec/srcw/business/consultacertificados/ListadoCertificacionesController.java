/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.consultacertificados;

import co.gov.rnec.srcw.business.reporte.Exporter;
import co.gov.rnec.srcw.business.reporte.UtilidadesFecha;
import co.gov.rnec.srcw.business.reporterd.EstadisticoCotejoController;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Certificacion;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.AdminValidator;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.persistence.EntityManager;
import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.engine.SessionFactoryImplementor;

import co.gov.rnec.srcw.utilities.NumDocValidations;
import java.math.BigInteger;
import java.text.ParseException;
import java.util.Locale;
import co.gov.rnec.srcw.util.WebServiceInvocationException;

/**
 * 
 * Controlador de las funciones para la vista que se encarga de generar la lista
 * de certificaciones expedidas.
 * 
 * <p>Modificacion</p>
 * <ul>
 * <li>Se cambia el tipo de objeto del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se elimina el metodo {@code asociarOficinaUsuario}</li>
 * </ul>
 * <p>Jose Polo 25/10/2018</p>
 *
 * @author Cristian Camilo Chaparro
 */
@ManagedBean
@ViewScoped
public class ListadoCertificacionesController extends AbstractCtrl implements Serializable {

    /**
     * Boundle para obtener los mensajes predeterminados.
     */
    private ResourceBundle mensajes;
    /**
     * Variable booleana que permite verificar si el usuario del sistema es un
     * administrador de nivel central o no.
     */
    private boolean administradorCentral = Boolean.FALSE;
    /**
     * Datos del usuario que se encuentra actualemente en el sistema.
     */
    private SgrUsuario usuario;
    /**
     * Oficina a la cual esta asociado el usuario en el sistema.
     */
    private Oficina oficina;

    /**
     * Fecha actual del sistema;
     */
    private final Date fechaActual = new Date();
    /**
     * Mes inicial seleccionado por el usuario para conformar la fecha inicial
     * de consulta de certificaciones.
     */
    private String mesInicial;
    /**
     * Año inicial para conformar la fecha inicial del periodo de consulta de
     * certificaciones.
     */
    private int anualInicial;
    /**
     * Mes final seleccionado por el usuario para conformar la fecha final de
     * consulta de certificaciones.
     */
    private String mesFinal;
    /**
     * Año final para conformar la fecha final del periodo de consulta de
     * certificaciones.
     */
    private int anualFinal;
    /**
     * Lista de meses que aparecen en la lista de meses inciales.
     */
    private List<String> mesesInicio;
    /**
     * Lista de años iniciales.
     */
    private List<Integer> anosInicio;
    /**
     * Lisita de meses finales.
     */
    private List<String> mesesFin;
    /**
     * Lista de años finales.
     */
    private List<Integer> anosFin;
    /**
     * Meses del año.
     */
    private final String[] mesesArray
            = {"Enero", "Febrero", "Marzo", "Abril", "Mayo",
                "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
    /**
     * Variable que permite mostrar las fechas si existen registros validos en
     * la base de datos.
     */
    private boolean mostrarFechas = Boolean.TRUE;

    /**
     * Variable que indica al sistema en que fase se encuentra.
     */
    private int fase;
    /**
     * Variable que le permite identificar al sistema que se encuentra en la
     * fase de filtros por fecha.
     */
    private final int FASE_FECHA = 0;
    /**
     * Variable que le permite identificar al sistema que se encuentra en la
     * fase de filtros por fecha.
     */
    private final int FASE_SELECCION_OFICINAS = 1;
    /**
     * Variable booleana que indica al sistema que el usuario se encuentra
     * seleccionado filtros por fechas para realizar la búsqueda de
     * certificaciones.
     */
    private boolean faseFechas = Boolean.TRUE;

    /**
     * Variable booleana que identificar que el usuario se encuentra en la fase
     * de seleccion de oficinas.
     */
    private boolean faseSeleccionarOficinas = Boolean.FALSE;
    /**
     * Variable booleana que identificar que el usuario se encuentra en la que
     * el sistema presenta el listado de certificaciones.
     */
    private boolean faseListado = Boolean.FALSE;
    /**
     * Variable booleana que identificar que el usuario se encuentra en la que
     * el sistema presenta el detalle de una certificación expedida.
     */
    private boolean faseDetalle = Boolean.FALSE;
    /**
     * Fecha incial seleccionada por el seleccionada por el usuario.
     */
    private Date fechaInicioSeleccionada;
    /**
     * Fecha final seleccionada por el seleccionada por el usuario.
     */
    private Date fechaFinalSeleccionada;
    /**
     * Oficinas que se se muestran al usuario en la fase mostrar oficinas para
     * su posterior filtro.
     */
    private List<Oficina> oficinas;
    /**
     * Oficinas seleccionada por el usuario para obtener el estadístico.
     */
    private Oficina oficinaSeleccionada;
    /**
     * Oficinas seleccionada por el usuario para obtener el estadístico.
     */
    private Oficina seleccionada;
    /**
     * Lista de oficinas filtadas por los requeriminetos especificados por el
     * usuario.
     */
    private List<Certificacion> certificaciones;
    /**
     * Número de filas por tabla a mostrar para configurar el paginador de la
     * tabla a mostrar.
     */
    private int NUMERO_REGISTROS_PAGINADOR;
    /**
     * Certificación que el usuario selecciona para ver una consulta de tallada
     * de esta.
     */
    private Certificacion certificacionDetallada;

    /**
     * Query que será ejecutado en el reporte para genearar el informe adecuado
     * en formato pdf o excel.
     */
    //private String queryParameter;
    /**
     * Formato seleccionado por el usuario cuando va a exportar el listado.
     */
    private String formatoSeleccionado;
    /**
     * Lista de documentos en el sistema.
     */
    private Map<String, String> documentos;

    /**
     * Lista de las oficinas filtradas por nombre.
     */
    private List<Oficina> oficinasFiltradas;
    /**
     * Lista de oficinas que van en la clausula IN del query a ejecutar en el
     * reporte.
     */
    private String listaOficinas;

    /**
     * Label a mostrar en reporte referente a una persona natural.
     */
    private String PERSONA_NATURAL;
    /**
     * Label a mostrar en reporte referente a una persona jurídica.
     */
    private String PERSONA_JURIDICA;
    /**
     * Código que identifica a una persona natural .
     */
    private String CODIGO_PERSONA_NATURAL;
    /**
     * Código que identifica a una persona natural.
     */
    private String CODIGO_PERSONA_JURIDICA;
    /**
     * Clase de documento por cedula de ciudadania.
     */
    private String DOCUMENTO_CC;
    /**
     * Clase de documento por tarjeta de identidad.
     */
    private String DOCUMENTO_TI;
    /**
     * Tipo de registro civil para matrimonio.
     */
    private String TIPO_REGISTRO_RCM;
    /**
     * Tipo de registro civil para defunción.
     */
    private String TIPO_REGISTRO_RCD;
    /**
     * Variable que contendra el contenido de no aplica para registros civiles
     * de defunción y matrimonio segun el valor del tipo de certificación.
     */
    private String NO_APLICA;
    /**
     * Tipo de registro civil para de nacimiento.
     */
    private String TIPO_REGISTRO_RCN;
    /**
     * Identificador de un certificado con costo.
     */
    private String CERTIFICACION_CON_COSTO;
    /**
     * Label que muestra si.
     */
    private String LABEL_SI;
    /**
     * Label que muestra no.
     */
    private String LABEL_NO;

    private static final Logger LOG = Logger.getLogger(ListadoCertificacionesController.class.getName());

    /**
     * Post constructor del controlador en el cual se verifica el tipo de
     * administrador en el sistema.
     * 
     * <p>Modificacion</p>
     * <ul>
     * <li>Ahora la oficina se obtiene usando el objeto {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
     * </ul>
     * <p>Jose Polo - 25/10/2018</p>
     * 
     */
    @PostConstruct
    public void init() {
        AdminValidator validador = new AdminValidator();
        this.usuario = validador.getUsuario();
        this.setOficina(usuario.getIdOficina());
        this.administradorCentral = validador.isAdministradorCentral();
        iniciar();
    }

    /**
     * Método que se encarga de generar los datos necesarios para mostrar al
     * usuario e iniciar la selección de filtro por el usuario para generar el
     * listado de certificados expedidos.
     */
    private void iniciar() {
        this.cargarMensajes();
        this.inicializarFechas();
        this.documentos = new HashMap<String, String>();

        JpaGenericController<ClaseDoc> daoDoc
                = new JpaGenericController<ClaseDoc>(ClaseDoc.class);

        List<ClaseDoc> listaDocumentos = daoDoc.findEntities();

        if (listaDocumentos != null && !listaDocumentos.isEmpty()) {
            for (ClaseDoc c : listaDocumentos) {
                this.documentos.put(c.getClaseDoc(), c.getDescripcion());
            }

        }
    }

    /**
     * Método que se encarga de cargar los mensajes predeterminados del sistema.
     */
    private void cargarMensajes() {
        Locale currentLocale = new Locale("ES");

        this.mensajes = ResourceBundle.getBundle(
                "co.gov.rnec.srcw.languages.Mensajes", currentLocale);

        ResourceBundle configuracion = ResourceBundle.getBundle(
                "co.gov.rnec.srcw.config.SrcwConfig", currentLocale);

        this.PERSONA_JURIDICA = this.mensajes.getString("PERSONA_JURIDICA");
        this.PERSONA_NATURAL = this.mensajes.getString("PERSONA_NATURAL");
        this.NO_APLICA = this.mensajes.getString("certificaciones.noAplica");
        this.LABEL_SI = this.mensajes.getString("label.si");
        this.LABEL_NO = this.mensajes.getString("label.no");

        this.CODIGO_PERSONA_NATURAL = configuracion.getString("CODIGO_PERSONA_NATURAL");
        this.CODIGO_PERSONA_JURIDICA = configuracion.getString("CODIGO_PERSONA_JURIDICA");
        this.DOCUMENTO_CC = configuracion.getString("TIPO_DOCUMENTO_CEDULA");
        this.DOCUMENTO_TI = configuracion.getString("TIPO_DOCUMENTO_TARJETA_IDENTIDAD");

        this.TIPO_REGISTRO_RCD = configuracion.getString("TIPO_REGISTRO_DEFUNCION");
        this.TIPO_REGISTRO_RCM = configuracion.getString("TIPO_REGISTRO_MATRIMONIO");
        this.TIPO_REGISTRO_RCN = configuracion.getString("TIPO_REGISTRO_NACIMIENTO");
        this.CERTIFICACION_CON_COSTO = configuracion.getString("certificaciones.concosto");

        String numeroRegistros = configuracion.getString("tabla.filas");
        numeroRegistros = numeroRegistros.replaceAll(" ", "");
        this.setNUMERO_REGISTROS_PAGINADOR(Integer.parseInt(numeroRegistros));
    }

    /**
     * Método que se encarga de formar las fehcas a mostrar al usuario para que
     * seleccione valores validos.
     */
    private void inicializarFechas() {
        Calendar calendar = Calendar.getInstance();
        int anoDefault = calendar.get(Calendar.YEAR);
        this.mesesInicio = this.getListaMeses(anoDefault);
        this.mesesFin = this.getListaMeses(anoDefault);

        this.anosInicio = new ArrayList<Integer>();
        this.anosFin = new ArrayList<Integer>();

        int anoInicial = this.getPrimerAno();
        int anoActual = Calendar.getInstance().get(Calendar.YEAR);

        if (anoInicial != -1) {
            for (int a = anoInicial; a <= anoActual; a++) {
                this.anosInicio.add(a);
                this.anosFin.add(a);
            }
            /**
             * Se ordena de mayor a menor
             */
            Collections.reverse(this.anosFin);
            Collections.reverse(this.anosInicio);
            this.mostrarFechas = Boolean.TRUE;
        } else {

            /*Por alguna razón el campo  en la base de datos en la
             *tabla EstadisticoRD el campo anual esta vacío. 
             */
            super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                    "certificacionese.error.informacion", FacesMessage.SEVERITY_ERROR);
            this.mostrarFechas = Boolean.FALSE;
        }
    }

    /**
     * Obtiene los meses del año de tal manera que genera una lista hasta el mes
     * actual iniciando por el primer mes que se encuentra en la tabla
     * Certificaciones haciendo referencia al campo fecha de expedición y
     * termina en el mes actual asociado al año de búsqueda.
     *
     * @return Lista con los meses hasta el actual.
     */
    private List getListaMeses(int ano) {

        Calendar calendario = Calendar.getInstance();
        int mesActual = calendario.get(Calendar.MONTH);
        ArrayList<String> meses = new ArrayList<String>();

        Date currentDate = new Date();
        Calendar calendar = Calendar.getInstance();
        int anoActual = calendar.get(Calendar.YEAR);

        if (ano < anoActual) {
            meses.addAll(Arrays.asList(this.mesesArray));
        } else {
            for (int mes = 0; mes < this.mesesArray.length; mes++) {
                if (mes <= mesActual) {
                    meses.add(this.mesesArray[mes]);
                }
            }
        }
        Collections.reverse(meses);
        return meses;
    }

    /**
     * Retorna el primer año que se encuentra en Archivos convenio para mostrar
     * una lista de años valida.
     *
     * @return primer año en la tabla achivosConvenio.
     */
    private int getPrimerAno() {
        JpaGenericController<Certificacion> daoArchivoConvenio
                = new JpaGenericController<Certificacion>(Certificacion.class);

        Date fecha = (Date) (daoArchivoConvenio.findAttribute("Certificacion.findByFechaExpedicionMinima", null));
        if (fecha != null) {
            Calendar c = Calendar.getInstance();
            c.setTime(fecha);
            return c.get(Calendar.YEAR);
        }
        return -1;

    }

    /**
     * Controlador del evento que se genera cuando se selecciona un año
     * diferente en la lista de años para el período inicial.
     *
     * @param event Evento generado por la lista de años inicial.
     */
    public void cambiarAnoInicial(ValueChangeEvent event) {
        this.anualInicial = (Integer) (event.getNewValue());
        this.mesesInicio = this.getListaMeses(this.anualInicial);
    }

    /**
     * Controlador del evento que se genera cuando se selecciona un año
     * diferente en la lista de años para el período Final.
     *
     * @param event Evento generado por la lista de años Final.
     */
    public void cambiarAnoFinal(ValueChangeEvent event) {
        this.anualFinal = (Integer) (event.getNewValue());
        this.mesesFin = this.getListaMeses(this.anualFinal);
    }

    /**
     * Método que se encarga de ejecutar todas la etapas para obtener el listado
     * de certificados expedidos.
     */
    public void ejecutar() {
        if (this.faseFechas && !this.faseSeleccionarOficinas) {
            this.fase = FASE_FECHA;
        }
        if (this.faseSeleccionarOficinas && !this.faseFechas) {
            this.fase = FASE_SELECCION_OFICINAS;
        }
        switch (this.fase) {
            case FASE_FECHA:
                this.etapaFecha();
                break;
            case FASE_SELECCION_OFICINAS:
                this.etapaSeleccionarOficinas();
                break;
        }
    }

    /**
     * Método que se encarga de ejecutar toda la lógica después que el usuario
     * ha aplicado filtros por fecha.
     */
    public void etapaFecha() {
        this.formarFecha();
        int validator = UtilidadesFecha.getInstacia().validarFecha(
                this.fechaInicioSeleccionada, this.fechaFinalSeleccionada, 6);
        switch (validator) {
            case UtilidadesFecha.FECHA_VALIDA:
                if (this.administradorCentral) {
                    if (this.generarOficinas()) {
                        this.faseFechas = Boolean.FALSE;
                        this.faseSeleccionarOficinas = Boolean.TRUE;
                    } else {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "certificacionese.error.noRegistros", FacesMessage.SEVERITY_INFO);
                    }
                } /**
                 * Si no es administrador central.
                 */
                else {
                    if (this.oficina != null) {
                        this.oficinaSeleccionada = this.oficina;
                        this.seleccionada = this.oficinaSeleccionada;
                        if (this.generarListado()) {
                            this.faseFechas = Boolean.FALSE;
                            this.faseListado = Boolean.TRUE;
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "certificacionese.error.noRegistros", FacesMessage.SEVERITY_INFO);
                        }
                    } else {
                        /**
                         * Inconsistencia en el sistema no se pudo asociar el
                         * usuario a ninguna oficina.
                         */
                    }
                }
                break;
            case (UtilidadesFecha.FECHA_POSTERIOR): {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporterd.error.posterior", FacesMessage.SEVERITY_ERROR);
                break;
            }
            case (UtilidadesFecha.FECHA_PERIDO_INVALIDO): {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporte.error.seismeses", FacesMessage.SEVERITY_ERROR);
                break;
            }
        }

    }

    /**
     * Método que se encarga de buscar las oficinas, de acuerdo al filtro por
     * periodo selecionado por el usuario.
     *
     * @return Variable booleana que indica si se generaron oficinas o no.
     */
    private boolean generarOficinas() {
        JpaGenericController<Certificacion> daoCertificacion
                = new JpaGenericController<Certificacion>(Certificacion.class);
        List<Certificacion> certifiactions
                = daoCertificacion.findQuery("Certificacion.findByPeriodo",
                        new String[]{"INICIO", "FIN"}, this.fechaInicioSeleccionada,
                        this.fechaFinalSeleccionada);
        if (certifiactions != null && !certifiactions.isEmpty()) {
            JpaGenericController<Oficina> daoOficina
                    = new JpaGenericController<Oficina>(Oficina.class);

            Map<String, Oficina> oficinasSinRepeticion = new HashMap<String, Oficina>();
            for (Certificacion c : certifiactions) {
                Oficina officina = c.getOficinaExpide();
                String codigoOficina = officina.getCodOficina();
                List<Oficina> temporal = daoOficina.findQuery(
                        "Oficina.findByCodOficina", new String[]{"codOficina"}, codigoOficina);
                if (temporal != null && !temporal.isEmpty()) {
                    Oficina office = temporal.get(0);
                    oficinasSinRepeticion.put(office.getCodOficina(), office);
                }
            }
            if (!oficinasSinRepeticion.isEmpty()) {
                this.oficinas = new ArrayList<Oficina>();
                for (String clave : oficinasSinRepeticion.keySet()) {
                    Oficina office = (Oficina) oficinasSinRepeticion.get(clave);
                    this.oficinas.add(office);
                }
                Collections.sort(this.oficinas);
            }
        }
        return this.oficinas != null && !this.oficinas.isEmpty();
    }

    /**
     * Método que se encarga convertir las opciones de mes y año en fechas en
     * formato apropiado para el sistema.
     */
    public void formarFecha() {
        Calendar calendarInicio = Calendar.getInstance();
        Calendar calendarFin = Calendar.getInstance();

        calendarInicio.set(Calendar.MONTH, this.getMes(this.mesInicial));
        calendarInicio.set(Calendar.YEAR, this.anualInicial);

        calendarFin.set(Calendar.MONTH, this.getMes(this.mesFinal));
        calendarFin.set(Calendar.YEAR, this.anualFinal);
        int lastDay = UtilidadesFecha.getInstacia().getUltimoDiaMes(this.getMes(this.mesFinal));
        calendarFin.set(Calendar.DAY_OF_MONTH, lastDay);

        this.fechaInicioSeleccionada = DateOperations.getFechaFormateada(
                DateOperations.DATE_FORMAT_MMYYYY, calendarInicio.getTime());
        this.fechaFinalSeleccionada = DateOperations.getFechaFormateada(
                DateOperations.DATE_FORMAT_YYYYMMDD, calendarFin.getTime());
    }

    /**
     * Convierte el nombre del mes a número para trabajar de manera adecuada con
     * esté. Se considera que los meses van de cero a once.
     *
     * @param mes a convertir
     * @return Mes en número.
     */
    public int getMes(String mes) {
        for (int i = 0; i < this.mesesArray.length; i++) {
            String month = mesesArray[i];
            if (mes.equalsIgnoreCase(month)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Método que se encarga de desarrollar toda la lógica después que el
     * usuario ha seleecionado filtros por oficina.
     */
    private void etapaSeleccionarOficinas() {
        if (this.oficinaSeleccionada != null) {
            this.seleccionada = this.oficinaSeleccionada;
            if (this.generarListado()) {
                this.faseSeleccionarOficinas = Boolean.FALSE;
                this.faseListado = Boolean.TRUE;
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporterd.error.seleccioneOficina", FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Método que se encarga de generar el listado de certificaciones aplicando
     * los filtros seleccionados por el usuario.
     *
     * @return Estado booleano que permite identificar al sistema si se
     * presentaron registros a partir de los filtros especificados por el
     * usuario.
     */
    public boolean generarListado() {
        try {

            NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));
            JpaGenericController<Certificacion> dao
                    = new JpaGenericController<Certificacion>(Certificacion.class);
            this.certificaciones = new ArrayList<Certificacion>();

            String queryLocal = "SELECT * FROM certificacion c "
                    + " WHERE c.fechaExpedicion BETWEEN :fechaInicio AND :fechaFinal "
                    + " AND c.oficinaExpide =:oficina "
                    + " ORDER BY c.fechaSolicitud ASC ";

            Map<String, Object> map = new HashMap<String, Object>();
            map.put("fechaInicio", this.fechaInicioSeleccionada);
            map.put("fechaFinal", this.fechaFinalSeleccionada);
            map.put("oficina", this.oficinaSeleccionada.getCodOficina());

            List<Certificacion> listaCertificaciones
                    = dao.executeNativeQuery(queryLocal, true, map);

            if (listaCertificaciones != null && !listaCertificaciones.isEmpty()) {
                this.certificaciones.addAll(listaCertificaciones);
                if (!this.certificaciones.isEmpty()) {
                    for (Certificacion c : this.certificaciones) {
                        c.setNumDocSolicitante(valNumDoc.restaurarNumDoc(c.getClaseDocSolicitante(), c.getNumDocSolicitante()));
                        String nombreSolicitante = this.getNombreSolicitante(c);
                        c.setNombreSolicitante(nombreSolicitante);
                        String claseDocumento = this.getDocumento(c.getClaseDocSolicitante());
                        c.setClaseDocSolicitante(claseDocumento);

                    }
                }
            }
            return !this.certificaciones.isEmpty();
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return false;
        }
    }

    /**
     * Método que se encarga de obtener el nombre de un tipo de documento.
     *
     * @param code Tipo de documento
     * @return Nombre completo del tipo de documento
     */
    private String getDocumento(String code) {
        if (this.documentos.containsKey(code)) {
            return this.documentos.get(code);
        } else {
            return "";
        }
    }

    /**
     * Obtiene el nombre de una oficina.
     *
     * @param codigo Código de la entidad a la cual se le obtiene el nombre.
     * @return Nombre del la oficina.
     */
    public String getNombreOficina(String codigo) {
        JpaGenericController<Oficina> dao
                = new JpaGenericController<Oficina>(Oficina.class);
        List<Oficina> officina = dao.findQuery("Oficina.findByCodOficina",
                new String[]{"codOficina"}, codigo);
        if (officina != null && !officina.isEmpty()) {
            return officina.get(0).getDescripcion();
        } else {
            return "";
        }
    }

    /**
     * Método que se encarga de elaborar el reporte detallado de la
     * certificación seleccionada por el usuario.
     */
    public void consultar() {
        if (this.certificacionDetallada != null) {
            this.faseListado = Boolean.FALSE;
            this.faseDetalle = Boolean.TRUE;
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "certificacionese.error.seleccioneCertificacionConsultar", FacesMessage.SEVERITY_ERROR);
        }

    }

    /**
     * Método que se encarga de retornar de el detalle de una certificación al
     * listado de certificaciones.
     */
    public void retornar() {
        this.faseListado = Boolean.TRUE;
        this.faseDetalle = Boolean.FALSE;
        this.certificacionDetallada = null;
        this.oficinaSeleccionada = this.seleccionada;
    }

    /**
     * Método que permite controla el evento cuando un usuario selecciona la
     * opción de exportar el estadístico para generarlo en formato pdf o excel.
     */
    public void etapaExportar() {
        if (this.getFormatoSeleccionado().equals("")) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporte.informe.error.seleccione", FacesMessage.SEVERITY_ERROR);
        } else {
            if (this.getFormatoSeleccionado().equals(Exporter.PDF)) {
                this.exportarAPDF();
            }
            if (this.getFormatoSeleccionado().equals(Exporter.EXCEL)) {
                this.exportarAExcel();
            }
        }
    }

    /**
     * Método encargado de generar el estadístico en formato pdf.
     */
    public void exportarAPDF() {
        this.exportar("ListadoCertificaciones.jasper", Exporter.TYPEEXPORT_PDF);
    }

    /**
     * Método encargado de generar el estadístico en a Excel.
     */
    public void exportarAExcel() {
        this.exportar("ListadoCertificaciones.jasper", Exporter.TYPEEXPORT_EXCEL);
    }

    /**
     * Método que se encarga de exportar el reporte
     *
     * @param report Ruta de reporte .jasper
     * @param typeExport Formato a exportar, pdf o excel.
     *
     */
    public void exportar(String report, String typeExport) {
        Map parametros = new HashMap();
        try {

            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();

            Session session = em.unwrap(Session.class);
            SessionFactoryImplementor sessionFactoryImplementation = (SessionFactoryImplementor) session.getSessionFactory();
            org.hibernate.connection.ConnectionProvider connectionProvider = sessionFactoryImplementation.getConnectionProvider();

            Connection c = connectionProvider.getConnection();

            if (c != null) {
                parametros.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                parametros.put("REPORT_CONNECTION", c);
                parametros.put("anualInicial", this.anualInicial);
                parametros.put("anualFinal", this.anualFinal);
                parametros.put("mesInicial", this.mesInicial);
                parametros.put("mesFinal", this.mesFinal);
                parametros.put("fechaInicial", this.fechaInicioSeleccionada);
                parametros.put("fechaInicialStr", DateOperations.getFechaFormateada(
                        this.fechaInicioSeleccionada, DateOperations.DATE_FORMAT_YYYY_MM_DD));
                parametros.put("fechaFinalStr", DateOperations.getFechaFormateada(
                        this.fechaFinalSeleccionada, DateOperations.DATE_FORMAT_YYYY_MM_DD));
                parametros.put("fechaFinal", this.fechaFinalSeleccionada);
                parametros.put("listaOficinas", this.seleccionada.getCodOficina());

                Exporter exporter = new Exporter(report, parametros,
                        null, "ListadoCertificaciones");

                if (typeExport.equals(Exporter.TYPEEXPORT_PDF)) {
                    exporter.exportarAPDF(c);
                }
                if (typeExport.equals(Exporter.TYPEEXPORT_EXCEL)) {
                    exporter.exportarAExcel(c);
                }
                FacesContext.getCurrentInstance().responseComplete();
            }

        } catch (HibernateException ex) {
            Logger.getLogger(EstadisticoCotejoController.class.getName()).log(Level.SEVERE,
                    "Error al obtener la conexión de hibernate", ex);
        } catch (SQLException ex) {
            Logger.getLogger(EstadisticoCotejoController.class.getName() + "Error al obtener la conexión de Hibernate").
                    log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Retorna el tipo de solictante de un certificado.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     *
     * @param c Certificación en la cual buscar el nombre del solicitante
     * @return Nombre del solicitante.
     */
    public String getNombreSolicitante(Certificacion c) {
        if (c.getTipoSolicitante() == this.CODIGO_PERSONA_JURIDICA.charAt(0)) {
            return c.getNombreEmpresa();
        }
        if (c.getTipoSolicitante() == this.CODIGO_PERSONA_NATURAL.charAt(0)) {
            String tipoDocumento = c.getClaseDocSolicitante();
            if (tipoDocumento.equals(this.DOCUMENTO_CC)) {
                //tabla ANI
                JpaGenericController<Ani> dao
                        = new JpaGenericController<Ani>(Ani.class);
                List<Ani> lista = dao.findQuery("Ani.findByANINuip",
                        new String[]{"aNINuip"}, Long.parseLong(c.getNumDocSolicitante()));
                if (lista != null && !lista.isEmpty()) {
                    Ani persona = lista.get(0);
                    return persona.getANINombre1() + " " + persona.getANINombre2() + " "
                            + persona.getANIApellido1() + " " + persona.getANIApellido2();
                }
            }
            if (tipoDocumento.equals(this.DOCUMENTO_TI)) {
                List<SircTI> lista = null;
                //tabla sircTI
                if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                    SircGenericController<SircTI> dao
                            = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario.getLogin());
                    lista = dao.findQuery("SircTI.findByNumDocIdentidad",
                            new String[]{"numDocIdentidad"}, c.getNumDocSolicitante());
                } else {
                    try {
                        lista = ConsultarWebServiceTI.buscarNumDocTI(c.getNumDocSolicitante());
                    } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    }
                }
                if (lista != null & !lista.isEmpty()) {
                    SircTI persona = lista.get(0);
                    return persona.getNombre1() + " " + persona.getNombre2() + " "
                            + persona.getApellido1() + " " + persona.getApellido2();
                }
            }
        }

        return "";

    }

    /**
     * Obtiene el nombre completo de un usuario de la registraduría de acuerdo
     * al login de este.
     *
     * <p>Modificacion</p>
     * <p>Se modifica la consulta del usuario para que se haga en la tabla SGR_USUARIO
     * de la base de datos SIRCANI</p>
     * <p>Jose Polo - 25/10/2018</p>
     * 
     * @param code Login del usuario
     * @return Nombre completo del usuario.
     */
    public String getUsuarioRegistraduria(String code) {
        SgrUsuarioDao dao = new SgrUsuarioDao();
        SgrUsuario u = dao.buscarUsuario(code);
        return u != null ? u.getNombre() : code;
    }

    /**
     * Método que se encarga de aplicar el formato dd/mm/yyyy en las fechas que
     * se muestran en el listado.
     *
     * @param fecha
     * @return Fecha en formato adecuado
     */
    public String getFormatoFecha(Date fecha) {
        if (fecha != null) {
            return DateOperations.getFechaFormateada(fecha, DateOperations.DATE_FORMAT_DD_MM_YYYY);
        } else {
            return "";
        }

    }

    /**
     * Método que se encarga de transformar el tipo de solicitante en el
     * adecuado.
     *
     * @param code del tipo de solicitante.
     * @return Tipo de solicitante
     */
    public String getTipoSolicitante(String code) {
        return code.equals(this.CODIGO_PERSONA_JURIDICA) ? this.PERSONA_JURIDICA
                : (code.equals(this.CODIGO_PERSONA_NATURAL) ? this.PERSONA_NATURAL : code);
    }

    /**
     * Método que se encarga de verificar que tipo de certificación es.
     *
     * @param c Certificación
     * @return Tipo de certificación validado
     */
    public String getTipoCertificacion(Certificacion c) {
        return c.getTipoRegistro().equals(this.TIPO_REGISTRO_RCD)
                || c.getTipoRegistro().equals(this.TIPO_REGISTRO_RCM) ? this.NO_APLICA
                : (c.getTipoRegistro().equals(this.TIPO_REGISTRO_RCN) ? c.getTipoCertificacion() : "");
    }

    /**
     * Método que se encarga de validar si un certificado tiene costo o no.
     *
     * @param c Identificador que se válida para conocer si el certificado tiene
     * costo o no.
     * @return Si en caso de tener costo, no en caso de no tener costo.
     */
    public String getCosto(Character c) {
        return c.toString().equalsIgnoreCase(this.CERTIFICACION_CON_COSTO)
                ? this.LABEL_SI : this.LABEL_NO;
    }

    /**
     * Retorna si el usuario en el sistema posee permisos como administrador de
     * nivel central.
     *
     * @return {@link #administradorCentral}.
     */
    public boolean isAdministradorCentral() {
        return administradorCentral;
    }

    /**
     * @param administradorCentral Variable booleana que establece el nuevo
     * estado para administrador central.
     */
    public void setAdministradorCentral(boolean administradorCentral) {
        this.administradorCentral = administradorCentral;
    }

    /**
     * Retorna la fecha actual del sistema.
     *
     * @return {@link #administradorCentral}
     */
    public Date getFechaActual() {
        return fechaActual;
    }

    /**
     * Retorna el nombre del mes inicial seleccionado por el usuario para
     * conformar la fecha de inicio del periodo de consulta.
     *
     * @return {@link #mesInicial}.
     */
    public String getMesInicial() {
        return mesInicial;
    }

    /**
     * Establece el nombre del mes inicial seleccionado por el usuario para
     * conformar la fecha de inicio del periodo de consulta.
     *
     * @param mesInicial Mes seleccionado por el usuario.
     */
    public void setMesInicial(String mesInicial) {
        this.mesInicial = mesInicial;
    }

    /**
     * Retorna el año inicial seleccionado por el usuario para conformar la
     * fecha de inicio del periodo de consulta.
     *
     * @return {@link #anualInicial}.
     */
    public int getAnualInicial() {
        return anualInicial;
    }

    /**
     * Establece el año inicial seleccionado por el usuario para conformar la
     * fecha de inicio del periodo de consulta.
     *
     * @param anualInicial Año seleccionado por el usuario.
     */
    public void setAnualInicial(int anualInicial) {
        this.anualInicial = anualInicial;
    }

    /**
     * Retorna el nombre del mes final seleccionado por el usuario para
     * conformar la fecha de final del periodo de consulta.
     *
     * @return {@link #mesFinal}.
     */
    public String getMesFinal() {
        return mesFinal;
    }

    /**
     * Establece el nombre del mes final seleccionado por el usuario para
     * conformar la fecha de final del periodo de consulta.
     *
     * @param mesFinal Mes seleccionado por el usuario.
     */
    public void setMesFinal(String mesFinal) {
        this.mesFinal = mesFinal;
    }

    /**
     * Retorna el año final seleccionado por el usuario para conformar la fecha
     * de final del periodo de consulta.
     *
     * @return {@link #anualFinal}.
     */
    public int getAnualFinal() {
        return anualFinal;
    }

    /**
     * Establece el año final seleccionado por el usuario para conformar la
     * fecha de final del periodo de consulta.
     *
     * @param anualFinal Año seleccionado por el usuario.
     */
    public void setAnualFinal(int anualFinal) {
        this.anualFinal = anualFinal;
    }

    /**
     * Retorna el estado actual de la fase fechas. Si le usuario se encuentra en
     * filtrado la consulta de certificados por fechas entonces el valor de esta
     * variable será verdadero de lo contrario será falso.
     *
     * @return {@link #faseFechas}.
     */
    public boolean isFaseFechas() {
        return faseFechas;
    }

    /**
     * Establece el estado actual de la fase fechas. Si le usuario se encuentra
     * en filtrado la consulta de certificados por fechas entonces el valor de
     * esta variable será verdadero de lo contrario será falso.
     *
     * @param faseFechas Variable booleana para indicar el cambio de fase.
     */
    public void setFaseFechas(boolean faseFechas) {
        this.faseFechas = faseFechas;
    }

    /**
     * Retorna la lista de meses que se muestran al usuario en la fase de
     * selección de fechas {@link #faseFechas} en los meses para conformar la
     * fecha inicial del período a consultar.
     *
     * @return {@link #mesesInicio}
     */
    public List<String> getMesesInicio() {
        return mesesInicio;
    }

    /**
     * Establece la lista de meses que se muestran al usuario en la fase de
     * selección de fechas {@link #faseFechas} en los meses para conformar la
     * fecha inicial del período a consultar.
     *
     * @param mesesInicio Nueva lista de meses para la fecha inicial
     * {@link #fechaInicioSeleccionada}.
     */
    public void setMesesInicio(List<String> mesesInicio) {
        this.mesesInicio = mesesInicio;
    }

    /**
     * Retorna los años que conforma la fecha inicial de acuerdo el estado en la
     * base de datos.
     *
     * @return {@link #anosInicio}
     */
    public List<Integer> getAnosInicio() {
        return anosInicio;
    }

    /**
     * Establece los años {@link #anosInicio} que conforma la fecha inicial de
     * acuerdo el estado en la base de datos.
     *
     * @param anosInicio Nuevo lista de años a mostrar al usuario para realizar
     * el filtro por fechas.
     */
    public void setAnosInicio(List<Integer> anosInicio) {
        this.anosInicio = anosInicio;
    }

    /**
     * Retorna la lista {@link #mesesFin} que deben mostrarse al usuario para
     * formar la fecha final del período de consulta de estadístico.
     *
     * @return Retorna la lista con los meses que puede seleccionar el usuario
     * para fecha final.
     */
    public List<String> getMesesFin() {
        return mesesFin;
    }

    /**
     * Establece la lista de meses que deben conformar la fecha final que debe
     * seleccionar el usuario.
     *
     * @param mesesFin Nueva lista de meses a para conformar el período de
     * producción del estadístico.
     */
    public void setMesesFin(List<String> mesesFin) {
        this.mesesFin = mesesFin;
    }

    /**
     * Retorna la lista de años {@link #anosFin} para conformar la fecha final
     * del período de producción del estadístico.
     *
     * @return {@link #anosFin}
     */
    public List<Integer> getAnosFin() {
        return anosFin;
    }

    /**
     * Establece la lista de años que se va a mostrar al usuario para conformar
     * la fecha final.
     *
     * @param anosFin Nueva lista de años que conforman la fecha final del
     * período de producción del estadístico.
     */
    public void setAnosFin(List<Integer> anosFin) {
        this.anosFin = anosFin;
    }

    /**
     * Retorna si se deben mostrar las fechas ya que se pueden presentar
     * inconsistencias en la base de datos.
     *
     * @return {@link #mostrarFechas}
     */
    public boolean isMostrarFechas() {
        return mostrarFechas;
    }

    /**
     * Establece el estado booleano para mostrar las fechas.
     *
     * @param mostrarFechas Nuevo estado booleano para establecer si se deben
     * mostrar las fechas al usuario.
     */
    public void setMostrarFechas(boolean mostrarFechas) {
        this.mostrarFechas = mostrarFechas;
    }

    /**
     * Obtiene las oficinas que están asociadas a los reportes de defunción.
     *
     * @return {@link #oficinas}
     */
    public List<Oficina> getOficinas() {
        return oficinas;
    }

    /**
     * Establece las oficinas que están asociadas a los reportes de defunción.
     *
     * @param oficinas nueva lista de oficinas.
     */
    public void setOficinas(List<Oficina> oficinas) {
        this.oficinas = oficinas;

    }

    /**
     * Retorna el estado actual booleano de la fase de selección de oficinas
     * para conocer si el usuario se encuentra en esta etapa.
     *
     * @return {@link #faseSeleccionarOficinas}
     */
    public boolean isFaseSeleccionarOficinas() {
        return faseSeleccionarOficinas;
    }

    /**
     * Establece el estado actual de la etapa en la que el usuario selecciona
     * oficinas para aplicar filtro y generar el estadístico de reportes de
     * defunción.
     *
     * @param faseSeleccionarOficinas Valor booleano para cambiar de fase. Si el
     * valor es true significa que se pasa a esta fase si es false significa que
     * aún no se encuentra en esta fase o que se está abandonando.
     */
    public void setFaseSeleccionarOficinas(boolean faseSeleccionarOficinas) {
        this.faseSeleccionarOficinas = faseSeleccionarOficinas;
    }

    /**
     * Retorna el estado actual de la fase listado . Si el sistema muestra el
     * listado de certificaciones esta variable será true de lo contrario será
     * false.
     *
     * @return {@link #faseListado}
     */
    public boolean isFaseListado() {
        return faseListado;
    }

    /**
     * Establece el estado actual de la fase listado.
     *
     * @param faseListado Nuevo estado booleano que permite cambiar a la fase o
     * salir de ella.
     */
    public void setFaseListado(boolean faseListado) {
        this.faseListado = faseListado;
    }

    /**
     * Obtiene la lista de certificaciones generadas por el sistema a partir de
     * los filtros seleccionados por el usuario.
     *
     * @return {@link #faseListado}
     */
    public List<Certificacion> getCertificaciones() {
        return certificaciones;
    }

    /**
     * Establece la lista de certificaciones que se van a mostrar al usuario.
     *
     * @param certificaciones Lista de certificaciones generada por los filtros
     * seleccionados por el usuario.
     */
    public void setCertificaciones(List<Certificacion> certificaciones) {
        this.certificaciones = certificaciones;
    }

    /**
     * Retorna la cantidad de registros por página que se muestra al usuario.
     *
     * @return {@link #NUMERO_REGISTROS_PAGINADOR}
     */
    public int getNUMERO_REGISTROS_PAGINADOR() {
        return NUMERO_REGISTROS_PAGINADOR;
    }

    /**
     * Establece la cantidad de registros por página que debe observar el
     * usuario.
     *
     * @param NUMERO_REGISTROS_PAGINADOR Número de registros que observa el
     * usuario por página.
     */
    public void setNUMERO_REGISTROS_PAGINADOR(int NUMERO_REGISTROS_PAGINADOR) {
        this.NUMERO_REGISTROS_PAGINADOR = NUMERO_REGISTROS_PAGINADOR;
    }

    /**
     * Retorna la certificación seleccionada por el usuario en la etapa en que
     * se muestran los listados de certificaciones expedidas.
     *
     * @return {@link #certificacionDetallada}
     */
    public Certificacion getCertificacionDetallada() {
        return certificacionDetallada;
    }

    /**
     * Establece la certificación que selecciona el usuario en la etapa en que
     * se muestran los listados de certificaciones expedidas.
     *
     * @param certificacionDetallada Certificación seleccionada por el usuario.
     */
    public void setCertificacionDetallada(Certificacion certificacionDetallada) {
        this.certificacionDetallada = certificacionDetallada;
    }

    /**
     * Retorna el estado actual de la fase detalle, si el usuario selecciono un
     * registro en la fase de listado entonces esta variable tendrá un valor
     * true de lo contrario será false.
     *
     * @return {@link #certificacionDetallada}
     */
    public boolean isFaseDetalle() {
        return faseDetalle;
    }

    /**
     * Estable si el usuario se encuentra en la fase de presentar el detalle de
     * una certificación .
     *
     * @param faseDetalle Nuevo estado booleano que se le asigna a la fase.
     */
    public void setFaseDetalle(boolean faseDetalle) {
        this.faseDetalle = faseDetalle;
    }

    /**
     * Retorna la oficina asociada al usuario en el sistema.
     *
     * @return {@link #oficina}
     */
    public Oficina getOficina() {
        return oficina;
    }

    /**
     * Establece la oficia a la que pertenece el usuario que se encuentra en el
     * sistema.
     *
     * @param oficina Datos de la oficina a la cual pertenece el usuario en el
     * sistema.
     */
    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    /**
     * Retorna el nombre del formato seleccionado para exportar el estadístico.
     *
     * @return {@link #formatoSeleccionado}
     */
    public String getFormatoSeleccionado() {
        return formatoSeleccionado;
    }

    /**
     * Establece el formato que el usuario selecciono para exportar el
     * estadístico.
     *
     * @param formatoSeleccionado Nombre del formato seleccionado por el
     * usuario.
     */
    public void setFormatoSeleccionado(String formatoSeleccionado) {
        this.formatoSeleccionado = formatoSeleccionado;
    }

    /**
     * Retorna la lista de nombres de oficinas de acuerdo al filtro aplicado por
     * el usuario.
     *
     * @return {@link #oficinasFiltradas}
     */
    public List<Oficina> getOficinasFiltradas() {
        return oficinasFiltradas;
    }

    /**
     * Establece la lista de nombres de oficinas de acuerdo al filtro aplicado
     * por el usuario.
     *
     * @param oficinasFiltradas Lista de nombres de oficinas.
     */
    public void setOficinasFiltradas(List<Oficina> oficinasFiltradas) {
        this.oficinasFiltradas = oficinasFiltradas;
    }

    /**
     * Retorna la oficina seleccionadas por el usuario para generar el
     * estadístico.
     *
     * @return {@link #oficinaSeleccionada}
     */
    public Oficina getOficinaSeleccionada() {
        return oficinaSeleccionada;
    }

    /**
     * Establece la oficina seleccionada por el usuario.
     *
     * @param oficinaSeleccionada Oficina seleccionada por el usuario.
     */
    public void setOficinaSeleccionada(Oficina oficinaSeleccionada) {
        this.oficinaSeleccionada = oficinaSeleccionada;
    }

    /**
     * Quita los ceros a la izquierda de un número de documento.
     *
     * @param valor número a procesar.
     *
     * @return el número procesado
     */
    public String convertirANumero(String valor) {
        String str = valor;

        if (valor != null && valor.matches("\\d+")) {
            str = new BigInteger(valor).toString();
        }

        return str;
    }
}
