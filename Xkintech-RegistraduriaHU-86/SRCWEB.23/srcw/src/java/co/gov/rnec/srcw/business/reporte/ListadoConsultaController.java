/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporte;

import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ArchivoConvenio;
import co.gov.rnec.srcw.model.ConsultaEfectuada;
import co.gov.rnec.srcw.model.Entidad;
import co.gov.rnec.srcw.model.ani.Entidadconvenio;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;

/**
 * <p>
 * Clase control usada para realiza un listado de consultas efectuadas para
 * entidades con conveino.</p>
 *
 * <p>
 * Fecha Creación: 25/08/2013.</p>
 *
 * @author Cristian Chaparroa A.
 */
@ManagedBean
@ViewScoped
public class ListadoConsultaController extends AbstractCtrl implements Serializable {

    /**
     * Boundle para obtener los mensajes predeterminados.
     */
    private ResourceBundle mensajes;

    private List<Entidadconvenio> entidadesUsadas;
    /**
     * Objeto Listado de Entidades con Convenio a usar en el proceso.
     */

    private List<Entidadconvenio> entidades;
    /**
     * Registros de la tabla Archivos convenios que estan en el periodo
     * seleccionado*.
     */
    private List<ArchivoConvenio> archivosConvenio;

    /**
     * Perido de inicio en el cual se desea se encuentren las entidades.
     */
    private Date fechaInicioSeleccionada;

    /**
     * Perido final en el cual se desea se encuentren las entidades.
     */
    private Date fechaFinalSeleccionada;

    /**
     * Flag que permite saber que el usuario esta realizando el filtro de las
     * entidades por período.
     */
    private boolean faseFiltroPeriodo = Boolean.TRUE;

    /**
     * En esta Fase el usuario selecciona fecha en la cual desea encontrar las
     * entidades. Y además selecciona las entidades.
     */
    private boolean faseInicial = Boolean.FALSE;
    /**
     * En esta Fase al usuario se le muestran las entidades y el convenio que
     * tienen. El suario puede o no Filtrar por convenio.
     */
    private boolean faseFiltroConvenio = Boolean.FALSE;

    /**
     * Variable booleana para saber que el usuario se encuentra en la fase para
     * mostrar el informe final.
     */
    private boolean faseInforme = Boolean.FALSE;

    /**
     * Mapa encargado de guardar los registros de las entidades en la primera
     * fase que ha seleccionado el usuario.
     */
    private Map<Integer, Boolean> registrosSeleccionados;
    /**
     * Mapa encargado de guardar los registros que ha seleccionado el usuario de
     * las entidades con convenio en la segunda fase .
     */
    private Map<Integer, Boolean> seleccionadosConvenio;

    /**
     * Listado de todas las consultas para presentar el informe final.
     */
    private List<ConsultaEfectuada> consultas;

    /**
     * Lista de entidades a mostrar.
     */
    private List<Entidad> entities;

    /**
     * Variable para desactivar el calenadario cuando el usario esta en otra
     * etapa que nos es la inicial.
     */
    private boolean desactivarCalendario = Boolean.FALSE;

    /**
     * Etapa en la que se ecnuentra el usuario.
     */
    private int fase = -1;

    /**
     * Fase en la que el usuario selecciona la fechas para filtrar por período.
     */
    private final static int FASE_PERIODO = 0;

    /**
     * Fase en la que se puede encontrarl el usuario, en este caso seleccionado
     * fecha a filtrar y por entidades.
     */
    private final static int FASE_INICIAL = 1;

    /**
     * Fase en la que el usuario filtra por convenio según entidad.
     */
    private final static int FASE_FILTRO_CONVENIO = 2;

    /**
     * Fase En la que se presenta el informe al usuario.
     */
    private final static int FASE_INFORME = 3;

    /**
     * Diferencia máximo en meses entre periodos.
     */
    private static final int DIFERENCIA_FECHAS_MAXIMA = 6;

    /**
     * Mesaje de error con respecto al perid. o
     */
    private static String ERROR_PERIODO_SUPERIOR;

    /**
     * Mesaje de error con respecto al perido iválido.
     */
    private static String ERROR_PERIODO_INVALIDO;

    /**
     * Mesaje que informa al usuario que no hay registros.
     */
    private static String MENSAJE_SIN_REGISTROS;

    /**
     * Variable que controla si existen registros a mostrar.
     */
    private boolean existenRegistros = Boolean.FALSE;

    /**
     * Nombre del archivo* del reporte.
     */
    private static final String NOMBRE_ARCHIVO_REPORTE = "Listado";

    /**
     * Número de registros a mostrar por paágina al usuario para que pueda leer
     * fácilmente la información.
     */
    private static int NUMERO_REGISTROS_PAGINA;

    private List<List<ConsultaEfectuada>> gruposPaginas;

    /**
     * Lista que contiene las páginas con la información final.
     */
    private List< LinkedHashMap<  Map<String, Integer>, List<ConsultaEfectuada>>> gruposPaginasOrdenadas;
    /**
     * Map en el cuál se agruparan las consultasefectuadas por conveio y códgio
     * de la entidad.
     *
     */
    private LinkedHashMap<Map<String, Integer>, List<ConsultaEfectuada>> gruposConsultasEfectuadas;
    /**
     * Flag que se encarga de manipular la navegación de páginas hacia adelante.
     */
    private boolean activarSiguiente = Boolean.FALSE;
    /**
     * Flag que se encarga de manipular la navegación de páginas hacia adelante.
     */
    private boolean activarAtras = Boolean.FALSE;

    /**
     * Variable que permite manipular el estado del botón continuar para ser
     * mostrado o no dependiendo la situación lo requirea.
     */
    private boolean activarContinuar = Boolean.TRUE;
    /**
     * Lista de meses que hacen parte de la fecha inicial.
     */
    private List<String> mesesInicio;

    /**
     * Lista de meses que hacen parte de la fecha final.
     */
    private List<String> mesesFinal;

    /**
     * Lista de años que hacen parte de la fecha final.
     */
    private List<Integer> anosFinal;

    /**
     * Lista de años que hacen parte de la fecha incio.
     */
    private List<Integer> anosInicio;

    /**
     * Mes seleccionado que pertenece a la fecha inicial.
     */
    private String mesIncio;

    /**
     * Año seleccionado que pertenece a la fecha inicial.
     */
    private int anoInicio;

    /**
     * Mes seleccionado que pertenece a la fecha final.
     */
    private String mesFin;

    /**
     * Año seleccionado que pertenece a la fecha final.
     */
    private int anoFin;

    /**
     * Meses del año.
     */
    private final String[] mesesArray = {"Enero", "Febrero", "Marzo", "Abril", "Mayo",
        "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};

    /**
     * Página actual a mostrar.
     */
    private int paginaActual = 0;

    /**
     * Mapa que permite conocer qué página se encuentra visible al usuario, ya
     * que solo se le muestran una cantidad de registros preestablecidos, que
     * dependiendo si sobrepasa o no esta cantidad se crea una página
     *
     * Al crearse varias páginas se crea una navegación con los botones
     * siguiente y atrás que establece que página a mostrar de acuerdo a este
     * mapa.
     */
    private Map<Integer, Boolean> paginasActivas;

    /**
     * Variable empleada para alojar el formato seleecionado por el usuario para
     * exporar el reporte.
     */
    private String formatoSeleccionado;

    /**
     * Identificador para exportar en formato pdf.
     */
    private String ITEM_PDF;
    /**
     * Identificador para exportar en formato pdf.
     */
    private String ITEM_EXCEL;
    /**
     * Variable que se emplea para mostrar las fechas en la fase de selección
     * del período, si el sistema no logra encontrar fechas iniciales para
     * mostrar al sistema esta será FALSE.
     */
    private boolean mostrarFechas = Boolean.TRUE;
    /**
     * Identifica si en el período evaluado la fecha inicial supera la fecha 
     * final.
     */
    private static final int FECHA_SUPERIOR =0;
    /**
     * Identifica si que el período evaluado es valido. 
     */
    private static final int FECHA_VALIDA = 1;
    /**
     * Identifica que el período evaluado no es valido. 
     */
    private static final int FECHA_PERIDO_INVALIDO = 2;

    /**
     * Post constructor que se encarga de cargar la configuración incial del
     * controlador.
     */
    @PostConstruct
    private void init() {

        this.cargarMensajes();

        int primerDiaMes = UtilidadesFecha.getInstacia().getPrimerDiaMesActual();
        int ulitimoDiaMes = UtilidadesFecha.getInstacia().getUltimoDiaMesActual();
        int mes = UtilidadesFecha.getInstacia().getMesActual();
        int ano = UtilidadesFecha.getInstacia().getAnoActual();

        GregorianCalendar calendario = new GregorianCalendar(ano, mes, primerDiaMes);
        GregorianCalendar calendario2 = new GregorianCalendar(ano, mes, ulitimoDiaMes);

        /**
         * Se inicializan todos los arreglos.
         */
        this.entidades = new ArrayList<Entidadconvenio>();
        this.entities = new ArrayList<Entidad>();
        this.registrosSeleccionados = new HashMap<Integer, Boolean>();
        this.seleccionadosConvenio = new HashMap<Integer, Boolean>();
        this.entidadesUsadas = new ArrayList<Entidadconvenio>();
        this.archivosConvenio = new ArrayList<ArchivoConvenio>();

        this.entities = new ArrayList<Entidad>();
        this.gruposPaginasOrdenadas = new ArrayList< LinkedHashMap<  Map<String, Integer>, List<ConsultaEfectuada>>>();
        this.paginasActivas = new HashMap<Integer, Boolean>();

        Calendar calendar = Calendar.getInstance();

        /**
         * Se inicializa por default con el año inicial para que se muestren los
         * meses de acuerdo a ese año.
         */
        int anoDefault = calendar.get(Calendar.YEAR);
        this.mesesInicio = this.getListaMeses(anoDefault);
        this.mesesFinal = this.getListaMeses(anoDefault);

        this.anosInicio = new ArrayList<Integer>();
        this.anosFinal = new ArrayList<Integer>();

        int anoInicial = getPrimerAno();
        int anoActual = Calendar.getInstance().get(Calendar.YEAR);

        for (int a = anoInicial; a <= anoActual; a++) {
            this.anosInicio.add(a);
            this.anosFinal.add(a);
        }
        //ordeno los años de manera descendentes. 
        Collections.sort(this.anosInicio, Collections.reverseOrder());
        Collections.sort(this.anosFinal, Collections.reverseOrder());

        if (anoInicial == -1) {
            this.setMostrarFechas((boolean) Boolean.FALSE);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporte.error.sinFechasIniciales", FacesMessage.SEVERITY_ERROR);

        }
    }

    /**
     * Retorna el primer año que se encuentra en Archivos convenio para mostrar
     * una lista de años valida.
     *
     * @return primer año en la tabla achivosConvenio.
     */
    private int getPrimerAno() {
        JpaGenericController<ArchivoConvenio> daoArchivoConvenio = new JpaGenericController<ArchivoConvenio>(ArchivoConvenio.class);
        Date inicio = (Date) (daoArchivoConvenio.findAttribute("ArchivoConvenio.findByFechaYHoraFinProcesoMinimo", null));
        if (inicio != null) {
            Calendar c = Calendar.getInstance();
            c.setTime(inicio);
            return c.get(Calendar.YEAR);
        }
        return -1;

    }

    /**
     * Cargando los mensajes predeterminados del sistema.
     */
    public void cargarMensajes() {
        Locale currentLocale = new Locale("ES");
        this.mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        ListadoConsultaController.ERROR_PERIODO_INVALIDO = this.mensajes.getString("reporte.error.periodoInvalido");
        ListadoConsultaController.ERROR_PERIODO_SUPERIOR = this.mensajes.getString("reporte.error.periodoSuperior");
        ListadoConsultaController.MENSAJE_SIN_REGISTROS = this.mensajes.getString("reporte.mensaje.sinregistros");

        ITEM_PDF = this.mensajes.getString("reporte.item.pdf");
        ITEM_EXCEL = this.mensajes.getString("reporte.item.excel");
        ResourceBundle configuracion = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig", currentLocale);

        String numeroRegistros = configuracion.getString("tabla.filas");
        numeroRegistros = numeroRegistros.replaceAll(" ", "");
        ListadoConsultaController.NUMERO_REGISTROS_PAGINA = Integer.parseInt(numeroRegistros);
    }

    /**
     * Controlador del evento que se genera cuando se selecciona un año
     * diferente en la lista de años para el perído inicial.
     *
     * @param event Evento generado por la lista de años inicial.
     */
    public void cambiarAnoInicial(ValueChangeEvent event) {

        this.anoInicio = (Integer) (event.getNewValue());
        this.mesesInicio = this.getListaMeses(this.anoInicio);
    }

    /**
     * Controlador del evento que se genera cuando se selecciona un año
     * diferente en la lista de años para el perído Final.
     *
     * @param event Evento generado por la lista de años Final.
     */
    public void cambiarAnoFinal(ValueChangeEvent event) {

        this.anoFin = (Integer) (event.getNewValue());
        this.mesesFinal = this.getListaMeses(this.anoFin);
    }

    /**
     * Busca la entidades que se encuentran en un período especifico.
     *
     * @return Estado boleano que indica si se encontraron entidades o no .
     *
     */
    public boolean buscarEntidades() 
    {

        this.setDesactivarCalendario((boolean) Boolean.TRUE);
        /**
         * Se limpia los registros ya que se puede volver a llamar la función.
         */
        if (!this.archivosConvenio.isEmpty() && this.archivosConvenio != null) {
            this.archivosConvenio.clear();
        }
        if (!this.entities.isEmpty() && this.entities != null) {
            this.entities.clear();
        }

        JpaGenericController<ArchivoConvenio> daoArchivoConvenio = 
                new JpaGenericController<ArchivoConvenio>(ArchivoConvenio.class);

        /**
         * Obteniedo las entidades que estan en el periodo selecionado.
         */
        this.archivosConvenio = (daoArchivoConvenio.findQuery(
                "ArchivoConvenio.findByPeriodo", new String[]{"INICIO", "FIN"},
                this.fechaInicioSeleccionada, this.fechaFinalSeleccionada
                ));
        if (!this.archivosConvenio.isEmpty()) {
            this.existenRegistros = Boolean.TRUE;
            this.activarContinuar = Boolean.TRUE;
        }
        ANIGenericController<Entidadconvenio> daoEntidadConvenio = 
                new ANIGenericController<Entidadconvenio>(Entidadconvenio.class);
        /*Obteniendo Todas las entidades convenio*/
        List<Entidadconvenio> tmpEntidades = daoEntidadConvenio.findEntities();
        TreeMap<Integer, Entidadconvenio> entidadesSinRepeticion =
                new TreeMap<Integer, Entidadconvenio>();

        /*Obteniendo los nombres de las entidades que estan en el periodo seleccionado*/
        if (!this.archivosConvenio.isEmpty() && !tmpEntidades.isEmpty()) 
        {
            for (ArchivoConvenio archivo : this.archivosConvenio) 
            {
                for (Entidadconvenio entidad : tmpEntidades) 
                {
                    int codigoAC = archivo.getCodigoEntidad();
                    int codigoEC = entidad.getEntidadconvenioPK().getENTCId();
                    if (codigoAC == codigoEC) {
                        this.entidadesUsadas.add(entidad);
                        /*Eliminando las entidades de codigo repetidas  a mostrar*/
                        entidadesSinRepeticion.put(codigoEC, entidad);
                    }
                }
            }
        } else {
          

        }
        /**
         * Copiando las entidades que no estan repetidas.
         */
        if (!entidadesSinRepeticion.isEmpty() && this.existenRegistros) {

            for (Iterator it = entidadesSinRepeticion.keySet().iterator(); it.hasNext();) {
                int clave = (Integer) it.next();
                Entidadconvenio entidadConvenio = (Entidadconvenio) 
                        entidadesSinRepeticion.get(clave);
                this.entidades.add(entidadConvenio);
                this.entities.add(new Entidad(entidadConvenio.getENTCDescr(), clave));
            }
            this.activarContinuar = Boolean.TRUE;
            this.existenRegistros = Boolean.TRUE;
            //Ordenando por orden afabetico las entidades.
            Collections.sort(this.entities);
        }
        if( entidadesSinRepeticion.isEmpty() || this.entidades.isEmpty() )
        {
            this.activarContinuar = Boolean.FALSE;
            this.existenRegistros = Boolean.FALSE;
            //mostrar que no se encontraron registros.
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporte.mensaje.sinregistros", FacesMessage.SEVERITY_INFO);
            return false;
        }

        return true;

    }

    /**
     * Busca entidades filtrandoo por convenio seleccionado.
     * @return Verificación de que se efecutó correctamente.
     */
    public boolean buscarEntidadesConvenio() 
    {
        this.entities.clear();

        boolean hayRegistrosSeleccionados = Boolean.FALSE;
        this.setDesactivarCalendario((boolean) Boolean.TRUE);

        List<ArchivoConvenio> archivosConvenios = new ArrayList<ArchivoConvenio>();

        for (Entidadconvenio entidad : this.entidades) {

            if (this.registrosSeleccionados.get(entidad.getEntidadconvenioPK().getENTCId())) {
                hayRegistrosSeleccionados = Boolean.TRUE;
                //Si se selecciono registros obtenga el código
                int codigo = entidad.getEntidadconvenioPK().getENTCId();
                /**
                 * Con el código búsque todos los convenios que tiene la entidad
                 * En la tabla archivoConvenio(SIRCANI) (codigoEntidad,convenio
                 * ), enla tabla entidadConvenio(ANI)(nombre).
                 */
                JpaGenericController<ArchivoConvenio> daoArchivoConvenio
                        = new JpaGenericController<ArchivoConvenio>(ArchivoConvenio.class);
                String inicio = UtilidadesFecha.getInstacia().formatearFecha(this.fechaInicioSeleccionada);
                String fin = UtilidadesFecha.getInstacia().formatearFecha(this.fechaFinalSeleccionada);

                List<ArchivoConvenio> resultados
                        = daoArchivoConvenio.findQuery("ArchivoConvenio.findByPeriodoCodigo",
                        new String[]{"INICIO", "FIN", "CODIGO"},
                        stringToSQLDate(inicio), stringToSQLDate(fin), codigo);
                /**
                 * Se obtienen todos los conveions con el filtro aplicado.
                 */
                if (!resultados.isEmpty()) {
                    ArrayList<ArchivoConvenio> array = new ArrayList<ArchivoConvenio>(resultados);
                    archivosConvenios.addAll((ArrayList) (array.clone()));
                }

            }
        }
        if (!hayRegistrosSeleccionados) {
            try {
                //FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporte.informe.error.seleccioneEntidad", FacesMessage.SEVERITY_ERROR);
                this.activarContinuar = Boolean.FALSE;
                this.existenRegistros = Boolean.FALSE;
                //this.fase
                return false;
            } catch (Exception ex) {
                Logger.getLogger(ListadoConsultaController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        /*Si se agregan archivos convenio busque los nombre de estos */
        if (!archivosConvenios.isEmpty()) {
            Map<Integer, Entidad> mapEntidades = new TreeMap<Integer, Entidad>();

            for (ArchivoConvenio archivo : archivosConvenios) {
                Entidadconvenio entidadConvenio
                        = this.obtenerEntidadConvenioPorCodigo(archivo.getCodigoEntidad());
                /**
                 * Si econtro la entidad convenio.
                 */
                if (entidadConvenio != null) {
                    mapEntidades.put(archivo.getConvenio(),
                            new Entidad(entidadConvenio.getENTCDescr(),
                            archivo.getCodigoEntidad(),
                            archivo.getConvenio())
                            );
                }

            }  //end for 
            /**
             * Copiando las entdiades, eliminando los registros repetidos
             */
            for (Iterator it = mapEntidades.keySet().iterator(); it.hasNext();) {
                int clave = (Integer) it.next();
                Entidad entidad = (Entidad) mapEntidades.get(clave);
                this.entities.add((Entidad) (entidad.clone()));
            }
            /**
             * Ordenando lantidades a mostrar por nombre de entidad
             */
            Collections.sort(this.entities);
            if (this.entities.isEmpty()) {
                this.existenRegistros = Boolean.FALSE;
                this.activarContinuar = Boolean.FALSE;
            }
            return true;
        }
        return false;
    }

    /**
     * Si el usuario en el momento que muestra las entidades filtra por
     * entidades este método se encarga de traer los nuevos valores.
     */
    public void filtrarEntidadesConvenio() {
        this.consultas = new ArrayList<ConsultaEfectuada>();

        boolean hayRegistrosSeleccionados = Boolean.FALSE;

        List<ArchivoConvenio> archivoConvenio = new ArrayList<ArchivoConvenio>();
        for (Entidad entidad : this.entities) {
            if (this.seleccionadosConvenio.get(entidad.getConvenio())) {
                hayRegistrosSeleccionados = Boolean.TRUE;
                int codigo = entidad.getCodigo();
                int convenio = entidad.getConvenio();

                String inicio = UtilidadesFecha.getInstacia().formatearFecha(this.fechaInicioSeleccionada);
                String fin = UtilidadesFecha.getInstacia().formatearFecha(this.fechaFinalSeleccionada);

                JpaGenericController<ArchivoConvenio> daoArchivo
                        = new JpaGenericController<ArchivoConvenio>(ArchivoConvenio.class);
                /**
                 * Obtengo los archivos convenio aplicando los filtros.
                 */
                List<ArchivoConvenio> archivo = daoArchivo.findQuery(
                        "ArchivoConvenio.findByPeriodoCodigoConvenio",
                        new String[]{"INICIO", "FIN", "CODIGO", "CONVENIO"},
                        stringToSQLDate(inicio), stringToSQLDate(fin), codigo, convenio
                        );
                archivoConvenio.addAll(archivo);

            }
        }
        /**
         * Si no hay registros seleccionados no aplica el filtro y muestra el
         * informe.
         */
        if (!hayRegistrosSeleccionados) 
        {
            for (Entidad entidad : this.entities) {
                int codigo = entidad.getCodigo();
                int convenio = entidad.getConvenio();

                String inicio = UtilidadesFecha.getInstacia().formatearFecha(this.fechaInicioSeleccionada);
                String fin = UtilidadesFecha.getInstacia().formatearFecha(this.fechaFinalSeleccionada);

                JpaGenericController<ArchivoConvenio> daoArchivo
                        = new JpaGenericController<ArchivoConvenio>(ArchivoConvenio.class);
                /**
                 * Obtengo los archivos convenio aplicando los filtros.
                 */
                List<ArchivoConvenio> archivo = daoArchivo.findQuery(
                        "ArchivoConvenio.findByPeriodoCodigoConvenio",
                        new String[]{"INICIO", "FIN", "CODIGO", "CONVENIO"},
                        stringToSQLDate(inicio), stringToSQLDate(fin), codigo, convenio
                        );
                archivoConvenio.addAll(archivo);
            }

        }
        /**
         * Traigo los nombres de las entidades seleccionadas respectivas.
         */
        for (ArchivoConvenio archivo : archivoConvenio) {
            Entidadconvenio entidadConvenio
                    = this.obtenerEntidadConvenioPorCodigo(archivo.getCodigoEntidad());

            /**
             * Si econtro la entidad convenio.
             */
            if (entidadConvenio != null && archivo!=null) {

                ConsultaEfectuada consulta
                        = new ConsultaEfectuada(entidadConvenio.getEntidadconvenioPK().getENTCId(),
                        entidadConvenio.getENTCDescr(),
                        archivo.getConvenio());

                consulta.setNombreArchivo( archivo.getNombreArchivo()==null ? "" :  archivo.getNombreArchivo() );
                consulta.setUsuario( archivo.getUsuarioCargue()==null ?  "" : archivo.getUsuarioCargue() );
                consulta.setTipoConsulta(archivo.getTipoconsulta()==null ? "":archivo.getTipoconsulta() );
                consulta.setTablasConsulta(archivo.getTablasConsulta()==null ? "" : archivo.getTablasConsulta() );
                consulta.setClaseConsulta(archivo.getClaseConsulta() ==null ? "" : archivo.getClaseConsulta() );
                consulta.setNumeroRegistros(archivo.getNumeroRegistros()==null ? 0: archivo.getNumeroRegistros());
                consulta.setTotalRegistrosEncontrados( 
                        (archivo.getRegistrosEncontrados() == null ? 0 :archivo.getRegistrosEncontrados() ) ); 
                consulta.setTotalRegistrosNoEncontrados(
                        archivo.getRegistrosNoEncontrados() == null ? 0 : archivo.getRegistrosNoEncontrados() );
                String archivosEncontrados = archivo.getArchivoEncontrados();
                
                if( archivosEncontrados!=null)
                {
                    String lista[]= archivosEncontrados.split(";");
                    ArrayList listaArchivos= new ArrayList();
                    if( lista.length>0){          
                        listaArchivos.addAll(Arrays.asList(lista));
                    }
                    else
                    {
                        if( lista[0].length()>1){
                            listaArchivos.add(lista[0]);
                        }
                    }
                    consulta.setArchivosEncontrados(listaArchivos);
                }
                
                consulta.setArchivosNoEncontrados(archivo.getArchivoInexistentes()==null? "":archivo.getArchivoInexistentes());
                consulta.setPeriodo(archivo.getFechaYHoraFinProceso());
                this.consultas.add(consulta);
            }
        }
        /**
         * Ordenando las consultas por nombre de entidad
         */
        Collections.sort(this.consultas);
        this.gruposPaginas = this.agruparPaginas(this.consultas);
        this.agrupaconFinal();
        this.gruposConsultasEfectuadas = this.agruparConsultas(this.consultas);
        /**
         * Si hay páginas
         */
        int numeroPaginas = this.gruposPaginasOrdenadas.size();
        if (numeroPaginas > 0) {
            if (numeroPaginas > 1) {
                this.activarSiguiente = Boolean.TRUE;
            }
            this.paginaActual = 0;
            this.paginasActivas.put(this.paginaActual, Boolean.TRUE);
            for (int i = 1; i < this.gruposPaginasOrdenadas.size(); i++) {
                this.paginasActivas.put(i, Boolean.FALSE);
            }
        }
        this.activarAtras = Boolean.FALSE;
    }

    public void etapaExportar() {
        if (this.formatoSeleccionado.equals("")) {
            super.addMessage("mensaje-exportar", AbstractCtrl.MENSAJES_GLOBALES,
                    "reporte.informe.error.seleccione", FacesMessage.SEVERITY_ERROR);
        } else {
            if (this.formatoSeleccionado.equals(ITEM_PDF)) {
                this.exportarAPDF();
            }
            if (this.formatoSeleccionado.equals(ITEM_EXCEL)) {
                this.exportarAExcel();
            }
        }
    }

    /**
     * Método que permite al usuario cambiar de páginas a la siguiente cuando
     * hay más de una.
     */
    public void siguiente() {
        this.paginaActual++;
        int numeroPaginas = this.gruposPaginasOrdenadas.size() - 1;
        if (this.paginaActual <= numeroPaginas) {

            this.activarSiguiente = Boolean.TRUE;
            this.activarAtras = Boolean.TRUE;
            this.setPaginaVisible(this.paginaActual);
            if (this.paginaActual == numeroPaginas) {
                this.activarSiguiente = Boolean.FALSE;
            }
        }
    }

    /**
     * Método que permite al usuario cambiar de páginas retrocediendo, cuando
     * hay más de una.
     */
    public void atras() {
        this.paginaActual--;
        if (this.paginaActual >= 0) {

            this.activarAtras = Boolean.TRUE;
            this.activarSiguiente = Boolean.TRUE;
            this.setPaginaVisible(this.paginaActual);
            if (this.paginaActual == 0) {
                this.activarAtras = Boolean.FALSE;
            }
        }
    }

    /**
     * Se encarga de establecer que página será la qué se muestre al usuario.
     */
    private void setPaginaVisible(int numeroPagina) {
        Iterator<Map.Entry<Integer, Boolean>> iterador;
        iterador = this.paginasActivas.entrySet().iterator();
        while (iterador.hasNext()) {
            Map.Entry<Integer, Boolean> entry = iterador.next();
            if (entry.getKey() == numeroPagina) {
                entry.setValue(Boolean.TRUE);
            } else {
                entry.setValue(Boolean.FALSE);
            }
        }
    }

    /**
     * Agrupa todos los conjuntos por entidad,convenio formando páginas.
     */
    private void agrupaconFinal() {
        for (List<ConsultaEfectuada> queries : this.gruposPaginas) {
            boolean add = this.gruposPaginasOrdenadas.add(this.agruparConsultas(queries));
        }
    }

    /**
     * Se encarga de formar listas por la cantidad de registros máximos por
     * página.
     *
     * @param lista lista de consultas a agrupar
     * @return Resultado final de agrupaciones.
     */
    private List<List<ConsultaEfectuada>> agruparPaginas(List<ConsultaEfectuada> lista) {
        ArrayList<List<ConsultaEfectuada>> gPaginas = new ArrayList<List<ConsultaEfectuada>>();

        ArrayList<ConsultaEfectuada> grupo = new ArrayList<ConsultaEfectuada>();
        int registros = -1;

        if (lista.size() >= ListadoConsultaController.NUMERO_REGISTROS_PAGINA) {
            for (ConsultaEfectuada consulta : lista) {
                registros++;

                if (registros == ListadoConsultaController.NUMERO_REGISTROS_PAGINA) {
                    gPaginas.add(grupo);
                    grupo = new ArrayList<ConsultaEfectuada>();
                    registros = -1;
                } else {
                    grupo.add(consulta);
                }
            }
        } else {
            gPaginas.add(lista);
        }

        return gPaginas;

    }

    /**
     * Agrupa los resultados alojados en consultas de acuerdo al código y
     * convenio entidad.
     *
     * @param consultas lista de consultas a agrupar
     * @return Consultas agrupadas
     */
    private LinkedHashMap<  Map<String, Integer>, List<ConsultaEfectuada>> agruparConsultas(List<ConsultaEfectuada> consultas) {

        LinkedHashMap<  Map<String, Integer>, List<ConsultaEfectuada>> gConsultasEfectuadas = new LinkedHashMap<  Map<String, Integer>, List<ConsultaEfectuada>>();
        for (ConsultaEfectuada consulta : consultas) 
        {
            if (this.existeEntidadGrupo(gConsultasEfectuadas, consulta.getNombreEntidad(), consulta.getConvenioEntidad())) {
                List<ConsultaEfectuada> list
                        = this.obtenerEntidadGrupo(gConsultasEfectuadas, consulta.getNombreEntidad(), consulta.getConvenioEntidad());
                list.add(consulta);
            } else {
                //si no existe grupo de entidad crearlo.
                List<ConsultaEfectuada> list = new ArrayList<ConsultaEfectuada>();
                list.add(consulta);
                Map<String, Integer> map = new TreeMap<String, Integer>();
                map.put(consulta.getNombreEntidad(), consulta.getConvenioEntidad());

                gConsultasEfectuadas.put(map, list);
            }
        }
        return gConsultasEfectuadas;
    }

    /**
     * Use este método después de haber usado la función existeEntidadGrupo
     * Retorna la lista de agrupación por entidad y covenio.
     *
     * @param codigo - código de la entidad por la cual agrupar.
     * @param convenio -convenio de la entidad por la cual agrupar.
     * @return obtiene la listade agrupación.
     */
    private List<ConsultaEfectuada> obtenerEntidadGrupo(
            LinkedHashMap<  Map<String, Integer>, List<ConsultaEfectuada>> gruposConsultasEfectuadas,
            String nombre, int convenio
            ) {
        Map<String, Integer> map = new TreeMap<String, Integer>();
        map.put(nombre, convenio);

        return gruposConsultasEfectuadas.get(map);

    }

    /**
     * Verfica que la entidad por la cual se esta agrupando existe o no.
     *
     * @param gruposConsultasEfectuadas grupos de consutlas sobre la cual
     * verificar si existe un grupo de entidad,Convenio
     * @param codigo - código de la entidad por la cual agrupar.
     * @param convenio -convenio de la entidad por la cual agrupar.
     * @return validación de que existe un grupo entidad.
     */
    private boolean existeEntidadGrupo(
            LinkedHashMap<  Map<String, Integer>, List<ConsultaEfectuada>> gruposConsultasEfectuadas,
            String nombreEntidad,
            int convenio
            ) {
        for (Iterator it = gruposConsultasEfectuadas.keySet().iterator(); it.hasNext();) {
            //obtengo la dupa<NombreEntidad,convenio>
            Map<String, Integer> mapClave = (Map) it.next();
            for (String nombre : mapClave.keySet()) {
                int convenioEntidad = (Integer) mapClave.get(nombre);

                if (nombre.equals(nombreEntidad) && convenioEntidad == convenio) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Obtiene una entidad convenio de acuerdo al código obtenido en archivo
     * convenio.
     *
     * @param codigo código por el cual buscar una entidad.
     * @return Entiadadconvenio
     */
    private Entidadconvenio obtenerEntidadConvenioPorCodigo(int codigo) {
        ANIGenericController<Entidadconvenio> daoEntidadConvenio
                = new ANIGenericController<Entidadconvenio>(Entidadconvenio.class);
        //  @NamedQuery(name = "Entidadconvenio.findByENTCId", query = "SELECT e FROM Entidadconvenio e WHERE e.entidadconvenioPK.eNTCId = :eNTCId"),
        List<Entidadconvenio> entity
                = daoEntidadConvenio.findEntities("Entidadconvenio.findByENTCId",
                new String[]{"eNTCId"}, codigo);
        Entidadconvenio entidadConvenio = null;
        if (entity != null && !entity.isEmpty()) {
            entidadConvenio = entity.get(0);
        }
        return entidadConvenio;
    }

    /**
     * Método que se encarga convertir las opciones de mes y año en fechas en
     * formato apropiado para el sistema.
     */
    public void formarFecha() {
        Calendar calendarInicio = Calendar.getInstance();
        Calendar calendarFin = Calendar.getInstance();

        calendarInicio.set( Calendar.MONTH,this.getMes(this.mesIncio) );
        calendarInicio.set( Calendar.YEAR,this.anoInicio );

        calendarFin.set( Calendar.MONTH,this.getMes(this.mesFin) );
        calendarFin.set( Calendar.YEAR, this.anoFin );
        int lastDay = UtilidadesFecha.getInstacia().getUltimoDiaMes(this.getMes(this.mesFin));
        calendarFin.set(Calendar.DAY_OF_MONTH, lastDay );
        
        this.fechaInicioSeleccionada = DateOperations.getFechaFormateada(
                DateOperations.DATE_FORMAT_MMYYYY, calendarInicio.getTime());
        this.fechaFinalSeleccionada = DateOperations.getFechaFormateada(
                DateOperations.DATE_FORMAT_YYYYMMDD, calendarFin.getTime());
    }

    /**
     * Obtiene los meses del año de tal manera que genera una lista hasta el mes
     * actual.
     *
     * @return Lista con los meses hasta el actual.
     */
    private List getListaMeses(int ano) {

        Calendar calendario = Calendar.getInstance();
        int mesActual = calendario.get(Calendar.MONTH);
        ArrayList<String> meses = new ArrayList<String>();

        Date fechaActual = new Date();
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
     * Convierte el nombre del mes a número para trabajar de manera adecuada con
     * este.
     *
     * @param mes a convertir
     * @return mes en número.
     */
    public int getMes(String mes) 
    {
        for (int i = 0; i < this.mesesArray.length; i++) 
        {
            String month = mesesArray[i]; 
            if ( mes.equalsIgnoreCase( month ) ) { 
                return i;
            }
        }
        return -1;
    }
    /**
     * Controlador del evento que genera el boton continuar Este se encarga de
     * gestionar las fases del usuario.
     */
    public void ejecutar() {

        if (this.faseFiltroPeriodo && !this.faseInicial && !this.faseFiltroConvenio && !this.faseInforme) {
            this.fase = FASE_PERIODO;
        }
        if (this.faseInicial && !this.faseFiltroConvenio && !this.faseInforme && !this.faseFiltroPeriodo) {
            this.fase = FASE_INICIAL;
        }
        if (!this.faseInicial && this.faseFiltroConvenio && !this.faseInforme && !this.faseFiltroPeriodo) {
            this.fase = FASE_FILTRO_CONVENIO;
        }
        if (!this.faseInicial && !this.faseFiltroConvenio && this.faseInforme && !this.faseFiltroPeriodo) {
            this.fase = FASE_INFORME;
        }

        switch (this.fase) 
        {
            case FASE_PERIODO:
                this.formarFecha();
                /**
                 * Si encuentra entidades pase a la siguiente fase.
                 */
                int validacionFecha = this.validarFecha(
                        this.fechaInicioSeleccionada, this.fechaFinalSeleccionada);
                switch( validacionFecha ){
                    case FECHA_VALIDA:{
                        if (this.buscarEntidades()) 
                        {
                            this.faseInicial = Boolean.TRUE;
                            this.faseFiltroPeriodo = Boolean.FALSE;
                        } 
                        else {
                            this.desactivarCalendario = Boolean.FALSE;
                            this.existenRegistros = Boolean.FALSE;
                        }
                        break;
                    }
                    case FECHA_PERIDO_INVALIDO:{
                        this.existenRegistros = Boolean.FALSE;
                        //this.activarContinuar = Boolean.FALSE;
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "reporte.error.seismeses", FacesMessage.SEVERITY_ERROR);
                        break;
                    }
                    case FECHA_SUPERIOR:{
                        this.existenRegistros = Boolean.FALSE;
                        //this.activarContinuar = Boolean.FALSE;
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "reporte.error.fechaSuperior", FacesMessage.SEVERITY_ERROR);
                        break;
                        
                    }
                }
                

                break;

            case FASE_INICIAL:
                
                if(this.buscarEntidadesConvenio()){
                    this.faseFiltroPeriodo = Boolean.FALSE;
                    this.faseInicial = Boolean.FALSE;
                    this.faseInforme = Boolean.FALSE;
                    this.faseFiltroConvenio = Boolean.TRUE;
                }else{
                    if (this.buscarEntidades()) 
                    {
                        this.faseInicial = Boolean.TRUE;
                        this.faseFiltroPeriodo = Boolean.FALSE;
                    } 
                }
                break;

            case FASE_FILTRO_CONVENIO:
                this.faseInicial = Boolean.FALSE;
                this.faseInforme = Boolean.TRUE;
                this.faseFiltroConvenio = Boolean.FALSE;
                this.filtrarEntidadesConvenio();
                break;

            case FASE_INFORME:
                break;

        }

    }

    /**
     * Método encargado de controlar el evento del botón exportar a pdf.
     */
    public void exportarAPDF() 
    {
        this.exportar("ListadoConsulta.jasper", Exporter.TYPEEXPORT_PDF);
    }

    /**
     * Método encargado de controlar el vento del bóton exportar a Excel.
     */
    public void exportarAExcel() {
        this.exportar("ListadoConsulta.jasper", Exporter.TYPEEXPORT_EXCEL);
    }

    /**
     * Método que se encarga de exportar el reporte
     *
     * @param report Ruta de reporte .jasper
     * @param typeExport Formato a exportar, pdf o excel.
     *
     */
    public void exportar(String report, String typeExport) {
        try {
            Map parametros = new HashMap();
            parametros.put("fechaInicio", UtilidadesFecha.getInstacia().formatearFecha(this.fechaInicioSeleccionada));
            parametros.put("fechaFin", UtilidadesFecha.getInstacia().formatearFecha(this.fechaFinalSeleccionada));

            Exporter exporter = new Exporter(report, parametros, this.consultas, NOMBRE_ARCHIVO_REPORTE);

            if (typeExport.equals(Exporter.TYPEEXPORT_PDF)) {
                exporter.exportarAPDF();
            }
            if (typeExport.equals(Exporter.TYPEEXPORT_EXCEL)) {
                exporter.exportarAExcel();
            }

            FacesContext.getCurrentInstance().responseComplete();

        } catch (Exception ex) {

            Logger.getLogger(ListadoConsultaController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Método en convertir una fecha que proviene de una cadena de caracteres a
     * un objeto de fechas apropiado para realizar consultas.
     *
     * @param fechaString fecha en formato de string
     * @return fecha para consultar en base de datos.
     */
    private java.sql.Date stringToSQLDate(String fecString) {

        java.sql.Date fecFormatoDate = null;
        try {
            SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", new Locale("es", "ES"));
            return new java.sql.Date(sdf.parse(fecString).getTime());
        } catch (ParseException ex) {
        }
        return null;
    }

    /**
     * Este método se encarga de verificar que las fechas esten dentro de un
     * perido no mayor a seis meses.
     *
     * @param inicio fecha en la cual inicial el período a validar
     * @param final fecha en la cual termina el período a validar
     * @return validación del período.
     */
    private int validarFecha(Date inicio, Date fin) {
        return UtilidadesFecha.getInstacia().validarFecha(inicio, fin, 6);
    }

    /**
     * Obtiene las entidades que serán mostradas para filtrar por entidad y
     * conveni
     *
     * @return listada de entidades
     */
    public List<Entidadconvenio> getEntidades() {
        return entidades;
    }

    /**
     * Establece las entidades que serán mostradas para filtrar por entidad y
     * convenio
     *
     * @param entidades Lista a establecer
     */
    public void setEntidades(List<Entidadconvenio> entidades) {
        this.entidades = entidades;
    }

    /**
     * Fecha seleccionada por el usuario para filtrar las consultas con respecto
     * al período inicial.
     *
     * @return fecha de inicio seleccionada por el usuario.
     */
    public Date getFechaInicioSeleccionada() {
        return fechaInicioSeleccionada;
    }

    /**
     * Establece la fecha seleccionada por el usuario para filtrar las consultas
     * con respecto al período inicial.
     *
     * @param fechaInicioSeleccionada nueva fecha de inico seleccionada
     */
    public void setFechaInicioSeleccionada(Date fechaInicioSeleccionada) {
        this.fechaInicioSeleccionada = fechaInicioSeleccionada;
    }

    /**
     * Fecha seleccionada por el usuario para filtrar las consultas con respecto
     * al período final.
     *
     * @return fecha de final seleccionada por el usuario.
     */
    public Date getFechaFinalSeleccionada() {
        return fechaFinalSeleccionada;
    }

    /**
     * Establece la fecha seleccionada por el usuario para filtrar las consultas
     * con respecto al período final.
     *
     * @param fechaFinalSeleccionada fecha final seleccionada por el usuario.
     */
    public void setFechaFinalSeleccionada(Date fechaFinalSeleccionada) {
        this.fechaFinalSeleccionada = fechaFinalSeleccionada;
    }

    /**
     * Si la el usuario se encuentra en la fase inicial el estado será TRUE, de
     * lo contrario será FALSE.
     *
     * @return estado de la fase inicial
     */
    public boolean isFaseInicial() {
        return faseInicial;
    }

    /**
     * Establece el estado de la fase inicial.
     *
     * @param faseInicial nuevo estado de la fase final.
     */
    public void setFaseInicial(boolean faseInicial) {
        this.faseInicial = faseInicial;
    }

    /**
     * Si el usuario se encuentra en la fase filtro por convenio se obtiene
     * TRUE, de lo contrario será FALSE.
     *
     * @return estado de la fase filtro por convenio
     */
    public boolean isFaseFiltroConvenio() {
        return faseFiltroConvenio;
    }

    /**
     * Cambia el estado de la fase filtro convenio.
     *
     * @param faseFiltroConvenio nuevo estado de la fase filtro por convenio.
     */
    public void setFaseFiltroConvenio(boolean faseFiltroConvenio) {
        this.faseFiltroConvenio = faseFiltroConvenio;
    }

    /**
     * Obtiene el mapa de registros seleccionados por el usuario en la fase
     * filtro por convenio.
     *
     * @return mapa de los registros seleccionados.
     */
    public Map<Integer, Boolean> getRegistrosSeleccionados() {
        return registrosSeleccionados;
    }

    /**
     * Establece el mapa de registros seleccionados por el usuario en fase
     * filtro por convenio.
     *
     * @param registrosSeleccionados mapa nuevo de registros seleccionados
     */
    public void setRegistrosSeleccionados(Map<Integer, Boolean> registrosSeleccionados) {
        this.registrosSeleccionados = registrosSeleccionados;
    }

    /**
     * obtiene las Entidades a mostrar en la face filtro por convenio.
     *
     * @return Lista de entidades obtenidas.
     */
    public List<Entidad> getEntities() {
        return entities;
    }

    /**
     * Establece las entidades a mostrar en la face filtro por convenio.
     *
     * @param entities nueva lista de entidades.
     */
    public void setEntities(List<Entidad> entities) {
        this.entities = entities;
    }

    /**
     * Obtiene el estado en que se encuentra la propiedad para activar el
     * calendario
     *
     * @return estado actual de la propiedad para activar el calendario.
     */
    public boolean isDesactivarCalendario() {
        return desactivarCalendario;
    }

    /**
     * Establece la propiedad activado o desactivado del calendario
     *
     * @param desactivarCalendario nuevo estado boleano.
     */
    public void setDesactivarCalendario(boolean desactivarCalendario) {
        this.desactivarCalendario = desactivarCalendario;
    }

    /**
     * Obtiene el mapa de los registros seleccionados en la fase filtro por
     * convenio.
     *
     * @return mapa de registros seleccionados.
     */
    public Map<Integer, Boolean> getRegistrosConvenio() {
        return seleccionadosConvenio;
    }

    /**
     * Establece el mapa de los registros seleccionados en la fase filtro por
     * convenio por el usuario.
     *
     * @param registrosConvenio nuevo mapa de registros.
     */
    public void setRegistrosConvenio(Map<Integer, Boolean> registrosConvenio) {
        this.seleccionadosConvenio = registrosConvenio;
    }

    /**
     * Si el usuario se encuentra en la fase de informe el estado será TRUE de
     * lo contrario será FALSE.
     *
     * @return Estado de la fase informe
     */
    public boolean isFaseInforme() {
        return faseInforme;
    }

    /**
     * Establece el valor de la fase informe
     *
     * @param faseInforme nuevo estado de la fase informe.
     */
    public void setFaseInforme(boolean faseInforme) {
        this.faseInforme = faseInforme;
    }

    /**
     * Obtiene el estado de la existencia de registros en las diferentes fases.
     *
     * @return valor booleano.
     */
    public boolean isExistenRegistros() {
        return existenRegistros;
    }

    /**
     * Establece estado de la existencia de registros en las diferentes fases.
     *
     * @param existenRegistros nuevo estado.
     */
    public void setExistenRegistros(boolean existenRegistros) {
        this.existenRegistros = existenRegistros;
    }

    /**
     * Si el usuario se encuentra en la fase filtro período el estado será TRUE,
     * de lo contrario será FALSE.
     *
     * @return estado de la fase filtro por período.
     */
    public boolean isFaseFiltroPeriodo() {
        return faseFiltroPeriodo;
    }

    /**
     * Establece el estado de la fase filtro por período.
     *
     * @param faseFiltroPeriodo nuevo estado de la fase filtro período.
     */
    public void setFaseFiltroPeriodo(boolean faseFiltroPeriodo) {
        this.faseFiltroPeriodo = faseFiltroPeriodo;
    }

    /**
     * Obtiene el mapa de registros por convenio seleccionados por el usuario en
     * la fase filtro por convenio
     *
     * @return mapa de registros seleccionados.
     */
    public Map<Integer, Boolean> getSeleccionadosConvenio() {
        return seleccionadosConvenio;
    }

    /**
     * Establece el mapa de registros seleccionados por convenio por el usuario
     *
     * @param seleccionadosConvenio nuevo mapa de registros por convenio.
     */
    public void setSeleccionadosConvenio(Map<Integer, Boolean> seleccionadosConvenio) {
        this.seleccionadosConvenio = seleccionadosConvenio;
    }

    /**
     * Obtiene la fase actual en la que se encuentra el usuario.
     *
     * @return número representativo con respecto a la fase
     */
    public int getFase() {
        return fase;
    }

    /**
     * Establece la fase actual en la que se encuentra el usuario.
     *
     * @param fase nuevo valor de la fase actual.
     */
    public void setFase(int fase) {
        this.fase = fase;
    }

    /**
     * Obtiene las agrupaciones de consultas por registro máximos por página
     *
     * @return lista de lista con las consultas agrupadas.
     */
    public List<List<ConsultaEfectuada>> getGruposPaginas() {
        return gruposPaginas;
    }

    /**
     * Establece las agrupaciones de consultas por registro máximos por página
     *
     * @param gruposPaginas nueva lista de agrupaciones.
     */
    public void setGruposPaginas(List<List<ConsultaEfectuada>> gruposPaginas) {
        this.gruposPaginas = gruposPaginas;
    }

    /**
     * Obtiene las agrupaciones por páginas compuestas por un mapa
     * string,integer que representan la agrupación por archivo convenio y una
     * lista con las consultas efectuadas respectivas a cada grupo.
     *
     * @return Lista de agrupaciones de las consultas efectuadas.
     */
    public List< LinkedHashMap< Map<String, Integer>, List<ConsultaEfectuada>>> getGruposPaginasOrdenadas() {
        return gruposPaginasOrdenadas;
    }

    /**
     * Establece las agrupaciones por páginas.
     *
     * @param gruposPaginasOrdenadas nueva lista de grupos por páginas.
     */
    public void setGruposPaginasOrdenadas(List< LinkedHashMap<  Map<String, Integer>, List<ConsultaEfectuada>>> gruposPaginasOrdenadas) {
        this.gruposPaginasOrdenadas = gruposPaginasOrdenadas;
    }

    /**
     * Obtiene la lista de consultas efectuadas agrupadas por convenio y
     * entidad.
     *
     * @return lista de consultas efectuadas
     */
    public LinkedHashMap<Map<String, Integer>, List<ConsultaEfectuada>> getGruposConsultasEfectuadas() {
        return gruposConsultasEfectuadas;
    }

    /**
     * Establece el grupo de consultas efectuadas.
     *
     * @param gruposConsultasEfectuadas nuevo mapa de grupos de consultas
     * efectuadas.
     */
    public void setGruposConsultasEfectuadas(LinkedHashMap<Map<String, Integer>, List<ConsultaEfectuada>> gruposConsultasEfectuadas) {
        this.gruposConsultasEfectuadas = gruposConsultasEfectuadas;
    }

    /**
     * Obtiene el número de la página en la que esta el usuario observando el
     * informe de acuerdo a la cantidad de registros permitidos por página.
     *
     * @return número de la página actual.
     */
    public int getPaginaActual() {
        return paginaActual;
    }

    /**
     * Establece el número de la página que el usuario esta observando en el
     * informe final
     *
     * @param paginaActual nuevo número de página.
     */
    public void setPaginaActual(int paginaActual) {
        this.paginaActual = paginaActual;
    }

    /**
     * Estado en que se la posibilidad de volver atrás una página, este será
     * TRUE si hay páginas hacia atrás para visualizar, de lo contrario será
     * FALSE.
     *
     * @return valor boleano que representa la posibilidad de volver una página
     * hacia atrás.
     */
    public boolean isActivarAtras() {
        return activarAtras;
    }

    /**
     * Establece la posiblidad de volver atrás una página
     *
     * @param activarAtras nuevo valor boleano.
     */
    public void setActivarAtras(boolean activarAtras) {
        this.activarAtras = activarAtras;
    }

    /**
     * Estado en que se la posibilidad de ir adelante una página, este será TRUE
     * si hay páginas hacia adelante para visualizar, de lo contrario será
     * FALSE.
     *
     * @return valor boleano que representa la posibilidad de ir adelante una
     * página.
     */
    public boolean isActivarSiguiente() {
        return activarSiguiente;
    }

    /**
     * Establece la posiblidad de ir adelante una página.
     *
     * @param activarSiguiente nuevo valor booleando
     */
    public void setActivarSiguiente(boolean activarSiguiente) {
        this.activarSiguiente = activarSiguiente;
    }

    /**
     * Obtiene la lista de meses a mostrar al usuario en la fase filtro por
     * período correspondientes al período inicial.
     *
     * @return lista de meses a mostrar.
     */
    public List<String> getMesesInicio() {
        return mesesInicio;
    }

    /**
     * Establece la lista de meses a mostrar al usuario en la fase filtro por
     * período correspondientes al período inicial.
     *
     * @param mesesInicio nueva lista de meses
     */
    public void setMesesInicio(List<String> mesesInicio) {
        this.mesesInicio = mesesInicio;
    }

    /**
     * Obtiene la lista de años a mostrar al usuario en la fase filtro por
     * período correspondientes al período inicial.
     *
     * @return lista de años a mostrar.
     */
    public List<Integer> getAnosInicio() {
        return anosInicio;
    }

    /**
     * Establece la lista de años a mostrar al usuario en la fase filtro por
     * período correspondientes al período inicial.
     *
     * @param anosInicio nueva lista de años.
     */
    public void setAnosInicio(List<Integer> anosInicio) {
        this.anosInicio = anosInicio;
    }

    /**
     * Obtiene la lista de meses a mostrar al usuario en la fase filtro por
     * período correspondientes al período final.
     *
     * @return lista de meses a mostrar.
     */
    public List<String> getMesesFinal() {
        return mesesFinal;
    }

    /**
     * Establece la lista de meses a mostrar al usuario en la fase filtro por
     * período correspondientes al período final.
     *
     * @param mesesFinal nueva lista de meses.
     */
    public void setMesesFinal(List<String> mesesFinal) {
        this.mesesFinal = mesesFinal;
    }

    /**
     * Obtiene la lista de años a mostrar al usuario en la fase filtro por
     * período correspondientes al período final.
     *
     * @return lista de años a mostrar.
     */
    public List<Integer> getAnosFinal() {
        return anosFinal;
    }

    /**
     * Establece la lista de años a mostrar al usuario en la fase filtro por
     * período correspondientes al período final.
     *
     * @param anosFinal nueva lista de años.
     */
    public void setAnosFinal(List<Integer> anosFinal) {
        this.anosFinal = anosFinal;
    }

    /**
     * Obtiene el mes seleccionado por el usuario en la fase filtro por convenio
     * correspondiente al período inicial.
     *
     * @return Mes seleccionado.
     */
    public String getMesIncio() {
        return mesIncio;
    }

    /**
     * Establece el mes seleccionado por el usuario en la fase filtro por
     * convenio correspondiente al período inicial.
     *
     * @param mesIncio the mesIncio to set
     */
    public void setMesIncio(String mesIncio) {
        this.mesIncio = mesIncio;
    }

    /**
     * Obtiene el año seleccionado por el usuario en la fase filtro por convenio
     * correspondiente al período inicial.
     *
     * @return año seleccionado por el usuario
     */
    public int getAnoInicio() {
        return anoInicio;
    }

    /**
     * Establece el año seleccionado por el usuario en la fase filtro por
     * convenio correspondiente al período inicial.
     *
     * @param anoInicio nuevo año seleccionado por el usuario.
     */
    public void setAnoInicio(int anoInicio) {
        this.anoInicio = anoInicio;
    }

    /**
     * Obtiene el mes seleccionado por el usuario en la fase filtro por convenio
     * correspondiente al período final.
     *
     * @return mes seleccionado por el usuario.
     */
    public String getMesFin() {
        return mesFin;
    }

    /**
     * Establece el mes seleccionado por el usuario en la fase filtro por
     * convenio correspondiente al período final.
     *
     * @param mesFin nuevo mes seleccionado por el usuario.
     */
    public void setMesFin(String mesFin) {
        this.mesFin = mesFin;
    }

    /**
     * Obtiene el año seleccionado por el usuario en la fase filtro por convenio
     * correspondiente al período final.
     *
     * @return año seleccionado por el usuario.
     */
    public int getAnoFin() {
        return anoFin;
    }

    /**
     * Estable el mes seleccionado por el usuario en la fase filtro por convenio
     * correspondiente al período final.
     *
     * @param anoFin nuevo año seleccionado por el usuario.
     */
    public void setAnoFin(int anoFin) {
        this.anoFin = anoFin;
    }

    /**
     * Obtiene el mapa de registros de las páginas que se muestran en la fase
     * informe final, en la cual la clave es e identificador de la página y el
     * valor es un valor asociado a este que permite saber si la página se
     * moestará o se ocultará
     *
     * @return mapa de regisotros de páginas
     */
    public Map<Integer, Boolean> getPaginasActivas() {
        return paginasActivas;
    }

    /**
     * Establece el mapa de registros de las páginas que se muestran en la fase
     * informe final, en la cual la clave es e identificador de la página y el
     * valor es un valor asociado a este que permite saber si la página se
     * moestará o se ocultará
     *
     * @param paginasActivas nuevo mapa de registros de páginas.
     */
    public void setPaginasActivas(Map<Integer, Boolean> paginasActivas) {
        this.paginasActivas = paginasActivas;
    }

    /**
     * Establece el estado del botón continuar.
     *
     * @return Estado del botón continuar
     */
    public boolean isActivarContinuar() {
        return activarContinuar;
    }

    /**
     * Establece el estado del botón continuar.
     *
     * @param activarContinuar Nuevo estado del boton continuar
     */
    public void setActivarContinuar(boolean activarContinuar) {
        this.activarContinuar = activarContinuar;
    }

    /**
     * Obtiene la opción seleccionada por el usuario para epoxrtar el reporte ya
     * sea pdf o excel.
     *
     * @return opción seleccionada
     */
    public String getFormatoSeleccionado() {
        return formatoSeleccionado;
    }

    /**
     * Cambia la opción seleccionada por el usuario para el tipo de formato al
     * cuál exportar el reporte.
     *
     * @param formatoSeleccionado Opción seleccionada por el usuario.
     */
    public void setFormatoSeleccionado(String formatoSeleccionado) {
        this.formatoSeleccionado = formatoSeleccionado;
    }

    /**
     * @return the mostrarFechas
     */
    public boolean isMostrarFechas() {
        return mostrarFechas;
    }

    /**
     * @param mostrarFechas the mostrarFechas to set
     */
    public void setMostrarFechas(boolean mostrarFechas) {
        this.mostrarFechas = mostrarFechas;
    }

}
