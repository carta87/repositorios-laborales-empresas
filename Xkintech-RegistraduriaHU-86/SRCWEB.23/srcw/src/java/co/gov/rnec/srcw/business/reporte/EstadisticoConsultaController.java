/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporte;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Entidad;
import co.gov.rnec.srcw.model.Estadistico;
import co.gov.rnec.srcw.model.EstadisticoConsultaConvenio;
import co.gov.rnec.srcw.model.GrupoEstadistico;
import co.gov.rnec.srcw.model.ani.Entidadconvenio;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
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
 * Clase que se encarga de controlar los eventos que se generan
 * en la vista de EstadisticoConsulta.
 * @author Cristian Chaparro A.
 */
@ManagedBean
@ViewScoped
public class EstadisticoConsultaController extends AbstractCtrl implements Serializable {

    
    /**
     * Variable que se encarga de verificar que se encuentra en la etapa Inicial
     * del proceso el usuario para renderizar el panel asociado a esta.
     */
    private boolean faseInicial = Boolean.FALSE;

    /**
     * Variable que se encarga de verificar que se encuentra en la etapa Reporte
     * del proceso el usuario para renderizar el panel asociado a esta.
     */
    private boolean faseInforme = Boolean.FALSE ;
    
    /**
     * Flag que se emplea para saber que el usuario esta  seleccionando
     * un período para realizar un filtro y obtener los estadisticos. 
     */
    private boolean faseFiltroPeriodo = Boolean.TRUE;

    /**
     * Fase en la que se encuentra el usuario.
     */
    private int fase = -1 ;
    
    /**
     * Indicador de la fase período.
     */
    public static final int FASE_PERIODO= 0;
    
    /**
     * Indicador de la fase inicial.
     */
    public static final int FASE_INICIAL = 1;
    
    /**
     * Indicador de la fase de informe.
     */
    public static final int FASE_INFORME = 2;

    /**
     * Carga los tipos de sistemas: Registro de Defuncion o Sistemas ANI,TI,
     * Registro Civil.
     */
    private ArrayList<String> tipoSistemas;

    /**
     * Boundle para obtener los mensajes predeterminados.
     */
    private ResourceBundle mensajes;

    /**
     * Variable que se encarga de obtener que tipo de sistema selecciona el
     * usuario.
     */
    private String tipoSitema;


    /**
     * Fecha incial seleccionada por el usuario para realizar el filtro de
     * registros.
     */
    private Date fechaInicio;

    /**
     * Fecha Final seleccionada por el usuario para realizar el filtro de
     * registros.
     */
    private Date fechaFinal;

    /**
     * Lista de estadísticos. 
     */
    private List<EstadisticoConsultaConvenio> estadisticoConsulta;
    
    /**
     * Entidades a mostrar. 
    */
    private List<Entidad> entidades;

    /**
     * Registros seleccionados por el usuario para filtrar las entidades. 
     */
    private Map<Integer, Boolean> registrosSeleccionados;

    /**
     * Listado de estadisticos a mostrar en el reporte.
     */
    private List<Estadistico> estadisticos;

    /**
     * Variable que indica si existen registros generados por las consultas de
     * los usuarios.
     */
    private boolean existenRegistros = Boolean.FALSE;

    /**
     * Agrupación de estadisticos de acuerdo a la entidad y el convenio.
     */
    private List<GrupoEstadistico> gruposEstadisticos;
    
    /**
     * Totales en el período. 
    */
    private GrupoEstadistico sumatoria;

     /**
      * Tipo de información efectuada que se muestra al usuario  
      * consulta:SISTEMA ANI,TI,Registro Civil. 
     */
    private static String TIPOINFORMACION_SISTEMA;
    
    /**
      * Tipo de información efectuada que se muestra al usuario, 
      * consulta:Registro de Defunción. 
    */
    private static String TIPOINFORMACION_DEFUNCION;
    
    /**
     * Tipo de información efectuada que se muestra al usuario, 
     * consulta:SELECCIONE. 
    */
    private static String TIPOINFORMACION_SELECCIONE;

    /**
     * Tipo de información efectuada con el cuál se busca en el sistema 
     * consulta:ANI,TI,RCN, RCM,RCD.
    */
    private static String SISTEMA;
    
    /**
     * Tipo de información efectuada con el cuál se busca en el sistema , 
     * consulta:RD.
    */
    private static String SISTEMA_DEFUNCION;

    /**
     * Tipo de consulta(tablas consulta) a búscar en la base de datos:cc. 
    */
    private static String TIPO_CONSULTA_CC;
    
    /**
     * Tipo de consulta(tablas consulta)  a búscar en la base de datos:ti. 
    */
    private static String TIPO_CONSULTA_RC;
    
    /**
     * Tipo de consulta(tablas consulta)  a búscar en la base de datos:rc.
    */
    private static String TIPO_CONSULTA_TI;
    
    /**
     * Clase de consutla a buscar: DOCUMENTO. 
    */
    private static String CLASE_CONSULTA_DOCUMENTO;
    
    /**
     * Clase de consutla a buscar: DOCUMENTO. 
    */
    private static String CLASE_CONSULTA_NOMBRES;

    /**
     * Nombre del archivo* del reporte.
     */
    private static final String NOMBRE_ARCHIVO_REPORTE = "Estadistico";

    /**
     * Número de meses que puede haber de diferencia en el período seleccionado
     * por el usuario.
     */
    private static final int MAXIMO_PERIDO = 12;
    
    /**
     * Número de páginass que se pueden mostrar por página para no saturar lo
     * que el usuario puede ver. 
    */
    private int numeroFilasPorPagina;
    
    
    /**
     * Lista que contiene los meses de la fecha inicial
     * para conformar el período  a consultar.
     */
    private List<String> mesesInicio;
    
    /**
     * Lista que contiene los años en que se puede
     * realizar la consulta para conformar la fecha inicial. 
     */
    private List<Integer> anosInicio;
    
       /**
     * Lista que contiene los meses de la fecha final
     * para conformar el período  a consultar.
     */
    private List<String> mesesFin;
    
     /**
     * Lista que contiene los años en que se puede
     * realizar la consulta para conformar la fecha final. 
     */
    private List<Integer> anosFin;
    
    /**
     * Mes  seleccionado por el usuario que conforma la 
     * fecha inicial de consulta.
     */
    private String mesInicio;
    
     /**
     * Mes  seleccionado por el usuario que conforma la 
     * fecha final de consulta.
     */
    private String mesFin;
    
    /**
     * Año seleccionado por el usuario que conforma la fecha incial
     * de consulta. 
     */
    private int anoInicial;
    
      /**
     * Año seleccionado por el usuario que conforma la fecha final
     * de consulta. 
     */
    private int anoFinal;
    
    /**
     * Listado de los meses del año. 
     */
    private final   String[] mesesArray = { "Enero", "Febrero", "Marzo", "Abril", "Mayo", 
       "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre" };
    
    /**
     * Variable que guarda el tipo de formato seleccionado(pdf o excel)
     * por el usuario para luego exportarlo. 
     */
    private String formatoSeleccionado;
    /**
     * Identificadorpara exportar en formato pdf.
     */
    private String ITEM_PDF;
    /**
     * Identificadorpara exportar en formato pdf.
     */
    private String ITEM_EXCEL;
    /**
     * Variable que se emplea para mostrar las fechas en la fase de selección del
     * período, si el sistema no logra encontrar fechas iniciales para mostrar
     * al sistema esta será FALSE.
     */
    private  boolean mostrarFechas = Boolean.TRUE;
     /**
     * Clase de consutla a buscar: Nombre sin partícula: NSP. 
    */
    private static String CLASE_CONSULTA_NSP;
     /**
     * Clase de consutla a buscar: Nombre con partícula: NP. 
    */
    private static String CLASE_CONSULTA_NP;
     /**
     * Clase de consutla a buscar: Nombres con o sin partícula: N%. 
    */
    private static String CLASE_CONSULTA_NOMBRES_CONSULTA;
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
     * PostConstructor del Controlador en el cual
     * se inicializan los atributos necesarios para que el controlador 
     * funcione correctamente. 
     */
    @PostConstruct
    public void init() {
        //carga los mensajes globales por el sistema.
        this.cargarMensajes();
       
        this.tipoSistemas =new ArrayList<String>();
        this.tipoSistemas.add(TIPOINFORMACION_SELECCIONE);
        this.tipoSistemas.add(TIPOINFORMACION_DEFUNCION);
        this.tipoSistemas.add(TIPOINFORMACION_SISTEMA);

        this.tipoSitema = TIPOINFORMACION_SELECCIONE;

       
        this.estadisticoConsulta = new ArrayList<EstadisticoConsultaConvenio>();
     
        this.setGruposEstadisiticos(new ArrayList<GrupoEstadistico>());
        
        
        Calendar calendar =  Calendar.getInstance();
        
        /**Se inicializa por default con el año inicial 
         * para que se muestren los meses de acuerdo a ese año. 
         */
        int anoDefault = calendar.get(Calendar.YEAR ); 
        this.mesesInicio = this.getListaMeses(anoDefault);
        this.mesesFin = this.getListaMeses(anoDefault);
                
        this.anosInicio = new ArrayList<Integer>();
        this.anosFin = new ArrayList<Integer>();
       
        int primerAno = getPrimerAno(); 
        
        int anoActual = Calendar.getInstance().get( Calendar.YEAR );
        
        for( int a=primerAno; a<=anoActual; a++ ){
            this.anosInicio.add(a);
            this.anosFin.add(a);
        }
        //ordeno los años de manera descendentes. 
        Collections.sort( this.anosInicio ,Collections.reverseOrder() ); 
        Collections.sort( this.anosFin ,Collections.reverseOrder() );  
        this.entidades = new ArrayList<Entidad>();
        this.registrosSeleccionados= new HashMap<Integer, Boolean>();
        
        if( primerAno==-1 ){
            this.mostrarFechas=Boolean.FALSE;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporte.error.sinFechasIniciales", FacesMessage.SEVERITY_ERROR);
           
        }
        
  
    }
    /**
     * Se encarga de cargar los mensajes del sistema necesarios. 
    */
    private void cargarMensajes() {
        Locale currentLocale = new Locale("ES");
        this.mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        //this.formatter = new MessageFormat("", currentLocale);

        TIPOINFORMACION_SISTEMA = this.mensajes.getString("reporte.listado.tipoinformacion.sistemas");
        TIPOINFORMACION_DEFUNCION = this.mensajes.getString("reporte.listado.tipoinformacion.defuncion");
        TIPOINFORMACION_SELECCIONE = this.mensajes.getString("reporte.seleccione");

        SISTEMA = this.mensajes.getString("reporte.listado.tipoinformacion.sistemas.valor");
        SISTEMA_DEFUNCION = this.mensajes.getString("reporte.listado.tipoinformacion.defuncion.rd");
        ITEM_PDF= this.mensajes.getString("reporte.item.pdf");
        ITEM_EXCEL = this.mensajes.getString("reporte.item.excel");
        
        TIPO_CONSULTA_CC = this.mensajes.getString("reporte.listado.informe.cc");
        TIPO_CONSULTA_TI = this.mensajes.getString("reporte.listado.informe.ti");
        TIPO_CONSULTA_RC = this.mensajes.getString("reporte.listado.informe.rc");
        CLASE_CONSULTA_DOCUMENTO = this.mensajes.getString("reporte.listado.informe.claseconsulta.documentop");
        CLASE_CONSULTA_NOMBRES = this.mensajes.getString("reporte.listado.informe.claseconsulta.nombres");
        CLASE_CONSULTA_NOMBRES_CONSULTA = this.mensajes.getString("reporte.listado.informe.claseconsulta.nombresConsulta");
        CLASE_CONSULTA_NSP = this.mensajes.getString("reporte.Listado.informe.claseconsulta.nsp");
        CLASE_CONSULTA_NP = this.mensajes.getString("reporte.Listado.informe.claseconsulta.np");
                
        ResourceBundle configuracion = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig", currentLocale);
        String numeroRegistros = configuracion.getString("tabla.filas");
               numeroRegistros = numeroRegistros.replaceAll(" ", "");
        this.numeroFilasPorPagina = Integer.parseInt(numeroRegistros);
    }
    /**
     * Retorna el primer año que se encuentra en estadisticoConvenioConsulta
     * correspondiente al campo perído para mostrar una lista de años valido. 
     * @return primer año en la tabla estadisticoConvenioConsultadel período.
     */
    private int  getPrimerAno(){
       
        JpaGenericController<EstadisticoConsultaConvenio> daoEstadistico
                    = new JpaGenericController<EstadisticoConsultaConvenio>(EstadisticoConsultaConvenio.class);
        
        
        Date fecha =(Date)daoEstadistico.findAttribute("EstadisticoConsultaConvenio.findByPeriodoMinimo",null );
        if( fecha!=null){ 
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(fecha);
            return calendar.get(Calendar.YEAR);
        }
        return -1;
      
    }
    
     
    /**
     * Obtiene los meses del año de tal manera que genera una 
     * lista hasta el mes actual. 
     * 
     * @return  Lista con los meses hasta el actual. 
    */
    private List getListaMeses( int ano )
    {
       
        Calendar calendario = Calendar.getInstance();
        int mesActual = calendario.get( Calendar.MONTH );
        ArrayList<String> meses = new ArrayList<String>();
        
        Date fechaActual = new Date();
        Calendar calendar = Calendar.getInstance();
        int anoActual = calendar.get(Calendar.YEAR);
        
        if( ano<anoActual ){
            meses.addAll(Arrays.asList(this.mesesArray));
        }
        else{
            for( int mes=0; mes<this.mesesArray.length; mes++ )
            {
                if( mes <= mesActual )
                {
                    meses.add( this.mesesArray[mes] ); 
                }
            }
        }
        Collections.reverse( meses );
        return meses;
    }
    /**
     * Busca las entidades que están el período establecido por el usuario.
     * @return  flag que determina si se obtuvieron entidades. 
    */
    public boolean buscarEntidades() 
    {
        /**
         * Limpio el registro ya que se puede volver a llamar la función y
         * repetir registros.
         */
        if (this.estadisticoConsulta != null && !this.estadisticoConsulta.isEmpty()  ) {
            this.estadisticoConsulta.clear();
        }
        if (!this.entidades.isEmpty() && this.entidades != null) {
            this.entidades.clear();
        }
        if (!this.tipoSitema.equals(TIPOINFORMACION_SELECCIONE)) 
        {
            JpaGenericController<EstadisticoConsultaConvenio> daoEstadistico
                    = new JpaGenericController<EstadisticoConsultaConvenio>(EstadisticoConsultaConvenio.class);

            /**
             * Obtengo los registros que aplican filtro por periodo y tipo de
             * información.
             */
            this.estadisticoConsulta = daoEstadistico.findQuery(this.obtenerConsulta(),
                    new String[]{"INICIO", "FIN"}, this.fechaInicio, this.fechaFinal);

            /**
             * Elimino los registros repetidos.
             */
            Map<Integer, EstadisticoConsultaConvenio> estadisticoSinRepeticiones
                    = new TreeMap<Integer, EstadisticoConsultaConvenio>();

            for (EstadisticoConsultaConvenio estadistico : this.estadisticoConsulta) {
                estadisticoSinRepeticiones.put(estadistico.getCodigoEntidad(), estadistico);
            }

            /**
             * Convertir el map al list
             */
            this.estadisticoConsulta.clear();
            for (Iterator it = estadisticoSinRepeticiones.keySet().iterator(); it.hasNext();) {
                int clave = (Integer) it.next();
                this.estadisticoConsulta.add(estadisticoSinRepeticiones.get(clave));
            }

            /*Obteniedo los nombres de las entidades*/
            for (EstadisticoConsultaConvenio estadistico : this.estadisticoConsulta) {

                ANIGenericController<Entidadconvenio> daoEntidad
                        = new ANIGenericController<Entidadconvenio>(Entidadconvenio.class);
                List<Entidadconvenio> entidadConvenio
                        = daoEntidad.findEntities("Entidadconvenio.findByENTCId",
                        new String[]{"eNTCId"}, estadistico.getCodigoEntidad());
                /*si econtro alguna entidad con el código*/
                if ( entidadConvenio != null && !entidadConvenio.isEmpty()  ) 
                {
                    Entidadconvenio entiti = entidadConvenio.get(0);
                    Entidad entity = new Entidad(entiti.getENTCDescr(), estadistico.getCodigoEntidad());
                    entity.setPeriodo( estadistico.getPeriodo() ); 
                    entity.setTipoEntidad( estadistico.getTipoEntidad());
                    this.entidades.add(entity);
                   
                }

            }
            /**
             * Organizando las entidades
             */
            Collections.sort(this.entidades);
            if (this.entidades.isEmpty()) {
                this.existenRegistros = Boolean.FALSE;
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporte.mensaje.sinregistros", FacesMessage.SEVERITY_INFO);
                return false;
            } else {
                this.existenRegistros = Boolean.TRUE;

                return true;
            }

        }
        else{
             super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporte.listado.error.seleccione", FacesMessage.SEVERITY_ERROR);
        }
        return false;

    }
    /**
     * Método que se encarga de mostrar el informe con los resultados
     * filtrados en los métodos anteriormente realizados por el usuario. 
     * @return 
    */
    public boolean mostrarInforme() 
    {
        boolean hayRegistrosSeleccionados = Boolean.FALSE;
        ReporteBusiness logica = new ReporteBusiness();
        
        for (Entidad entidad : this.entidades) 
        {
            if (this.registrosSeleccionados.get(entidad.getCodigo())) 
            {
                hayRegistrosSeleccionados = Boolean.TRUE;

                int codigo = entidad.getCodigo();
                String nombre = entidad.getNombre();
                
                Calendar cInicial = Calendar.getInstance();
                cInicial.setTime(this.fechaInicio);
                int mesInicial = cInicial.get( Calendar.MONTH )+1;
                
                Calendar cFinal = Calendar.getInstance();
                cFinal.setTime(this.fechaFinal);
                int mesFinal =  cFinal.get( Calendar.MONTH )+1; 
                
                ArrayList<Integer> anuales = new ArrayList<Integer>();
                int mesFina = 0;
                int mesi = mesInicial;
                
                if( this.anoInicial==this.anoFinal)
                {
                    anuales.add(this.anoInicial);
                    mesFina= mesFinal;
                    
                }
                else{
                    anuales.add( this.anoInicial );
                    anuales.add( this.anoFinal );
                    mesFina= Calendar.DECEMBER+1;
                }
                int counterAnuales =0;
                for( Integer anual : anuales) 
                {
                    if(  counterAnuales>0 )
                    {
                        mesFina = mesFinal;
                        mesi= 1;
                    }

                    for( int mes = mesi; mes<=mesFina; mes++)
                    {
                        int year = anual; 
                        Calendar calendar = Calendar.getInstance();
                        calendar.set( Calendar.MONTH, mes);
                        calendar.set( Calendar.YEAR, year );
                        Date periodo = calendar.getTime();

                        Estadistico ccDocumentoEstadistico
                            = this.getConsultaEfectuada(
                                    TIPO_CONSULTA_CC, CLASE_CONSULTA_DOCUMENTO,
                                    codigo, nombre, mes,anual );

                        Estadistico ccNombreEstadistico
                                = this.getConsultaEfectuada(
                                        TIPO_CONSULTA_CC, 
                                        CLASE_CONSULTA_NOMBRES_CONSULTA,
                                        codigo, nombre,mes,anual);

                        Estadistico tiDocumentoEstadistico
                                = this.getConsultaEfectuada(
                                        TIPO_CONSULTA_TI, CLASE_CONSULTA_DOCUMENTO,
                                        codigo, nombre, mes,anual);
                        Estadistico tiNombreEstadistico
                                = this.getConsultaEfectuada(TIPO_CONSULTA_TI,
                                        CLASE_CONSULTA_NOMBRES_CONSULTA, 
                                        codigo, nombre,mes,anual);

                        Estadistico rcDocumentoEstadistico
                                = this.getConsultaEfectuada(
                                        TIPO_CONSULTA_RC, CLASE_CONSULTA_DOCUMENTO, 
                                        codigo, nombre,mes,anual );
                        Estadistico rcNombreEstadistico
                                = this.getConsultaEfectuada(TIPO_CONSULTA_RC, 
                                        CLASE_CONSULTA_NOMBRES_CONSULTA, 
                                        codigo, nombre,mes, anual );

                        GrupoEstadistico grupoEstadistico = new GrupoEstadistico(
                                ccDocumentoEstadistico, ccNombreEstadistico,
                                tiDocumentoEstadistico, tiNombreEstadistico, 
                                rcDocumentoEstadistico, rcNombreEstadistico);

                            grupoEstadistico.setTipoEntidad( entidad.getTipoEntidad());
                            grupoEstadistico.determinarTipoEntidad();
                            grupoEstadistico.setFecha( UtilidadesFecha.getInstacia().getNombreMes(mes-1)+"/"+anual);
                            Estadistico total = logica.getEstadisticoTotalEntidad(grupoEstadistico);
                            grupoEstadistico.setTotales(total);
                            if( this.verificarGrupo(grupoEstadistico)){
                                this.gruposEstadisticos.add(grupoEstadistico);
                            }
                    }//FIN FOR MESES
                    counterAnuales++;
                }//FIN FOR ANUAL
            }

        }

        if (!hayRegistrosSeleccionados)
        {
            this.existenRegistros = Boolean.FALSE;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporte.informe.error.seleccioneEntidad", FacesMessage.SEVERITY_ERROR);
           
            return false; 
        } 
        else 
        {        
            /**
             * Realizo la sumatoria de todos los grupos estadistico. *
             */
            if( this.gruposEstadisticos!=null &&!this.gruposEstadisticos.isEmpty()){
                ReporteBusiness logic = new ReporteBusiness();
                this.sumatoria = new GrupoEstadistico();
                this.sumatoria = logic.getTotales(this.gruposEstadisticos);
            }           
        }
        return true;
    }
    /**
     * Método que se encarga de generar el reporte de acuerdo al formato 
     * seleccionado por el usuario si es que así lo indica este.
     */
    public void generarReporte(){
        if(this.formatoSeleccionado.equals("")){
            super.addMessage("mensaje-exportar", AbstractCtrl.MENSAJES_GLOBALES,
                        "reporte.informe.error.seleccione", FacesMessage.SEVERITY_ERROR);
        }
        else{
            if(this.formatoSeleccionado.equals(ITEM_PDF)){
                this.exportarAPDF();
            }
            if(this.formatoSeleccionado.equals(ITEM_EXCEL)){
                this.exportarAExcel();
            }
        }
    
    }
    /**
     * Verifica que el método estadistico que se va a agregar al informe
     * este correcto.
     * @param g Grupo estadistico al cual se le realiza la verificación.
     * @return Estado boleano que verifica.
     */
    private  boolean verificarGrupo( GrupoEstadistico g)
    {
        int verificado = 0;
        
        Estadistico ccd = g.getCcDocumento();
        Estadistico ccn = g.getCcNombres();
        Estadistico tid = g.getTiDocumento();
        Estadistico tin = g.getTiNombres();
        Estadistico rcd = g.getRcDocumento();
        Estadistico rcn = g.getRcNombres();
        
        
        verificado += ccd.getNumeroConsultas() + ccd.getNumeroRegistrosConsultados()
                +ccd.getNumeroRegistrosEncontrados() + ccd.getNumeroRegistrosNoEncontrados();
        verificado += ccn.getNumeroConsultas() + ccn.getNumeroRegistrosConsultados()
                +ccn.getNumeroRegistrosEncontrados() + ccn.getNumeroRegistrosNoEncontrados();
                
        verificado += tid.getNumeroConsultas() + tid.getNumeroRegistrosConsultados()
                +tid.getNumeroRegistrosEncontrados() + tid.getNumeroRegistrosNoEncontrados();
        verificado += tin.getNumeroConsultas() + tin.getNumeroRegistrosConsultados()
                +tin.getNumeroRegistrosEncontrados() + tin.getNumeroRegistrosNoEncontrados();
        verificado += rcd.getNumeroConsultas() + rcd.getNumeroRegistrosConsultados()
                +rcd.getNumeroRegistrosEncontrados() + rcd.getNumeroRegistrosNoEncontrados();
        verificado += rcn.getNumeroConsultas() + rcn.getNumeroRegistrosConsultados()
                +rcn.getNumeroRegistrosEncontrados() + rcn.getNumeroRegistrosNoEncontrados();
        return verificado > 0;
    }
    /**
     * Genera el reporte en formato pdf.
     */
    public void exportarAPDF()
    {
        ArrayList<String> listJasperFiles = new ArrayList<String>();
        
        for(int i=1; i<=4; i++){
              listJasperFiles.add("EstadisticoConsulta"+i+".jasper");
        }
        String[] report =  listJasperFiles.toArray( new String[0]);

        try {
            Map parametros = new HashMap();
            parametros.put("fechaInicio", UtilidadesFecha.getInstacia().formatearFecha(this.fechaInicio));
            parametros.put("fechaFin", UtilidadesFecha.getInstacia().formatearFecha(this.fechaFinal));
            parametros.put("informacionConsultada", this.tipoSitema);
            
            parametros.put("numeroPublicas",this.sumatoria.getEntidadesPublicas());
            parametros.put("numeroPrivadas",this.sumatoria.getEntidadesPrivadas());

            Exporter exporter = new Exporter();
            exporter.exportarPDFS(parametros,this.gruposEstadisticos,report, NOMBRE_ARCHIVO_REPORTE);
            FacesContext.getCurrentInstance().responseComplete();

        } catch (Exception ex) {

            Logger.getLogger(ListadoConsultaController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
     /**
     * Método que se encarga de exportar el reporte
     * en formato XLS para excel.
     *
     */
    public void exportarAExcel()
    {
        String report = "EstadisticoConsulta.jasper";
        
        try {
            Map parametros = new HashMap();
            parametros.put("fechaInicio", UtilidadesFecha.getInstacia().formatearFecha(this.fechaInicio));
            parametros.put("fechaFin", UtilidadesFecha.getInstacia().formatearFecha(this.fechaFinal));
            parametros.put("informacionConsultada", this.tipoSitema);
            
            parametros.put("numeroPublicas",this.sumatoria.getEntidadesPublicas());
            parametros.put("numeroPrivadas",this.sumatoria.getEntidadesPrivadas());

            Exporter exporter = new Exporter(report, parametros, this.gruposEstadisticos, NOMBRE_ARCHIVO_REPORTE);
            exporter.exportarAExcel();
            FacesContext.getCurrentInstance().responseComplete();

        } catch (Exception ex) {

            Logger.getLogger(ListadoConsultaController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    /**
     * Obtiene un estadisticoconvenio para formar un estadístico.
     * @return estadístico formado. 
    */
   private Estadistico getConsultaEfectuada(String tipoConsulta, String claseConsulta, 
            int codigo, String nombre, int mes, int anual ) {
        JpaGenericController<EstadisticoConsultaConvenio> daoEstadistico
                = new JpaGenericController<EstadisticoConsultaConvenio>(EstadisticoConsultaConvenio.class);
        
        List<EstadisticoConsultaConvenio> list = null;
        
        try {
            String query = "SELECT * FROM estadisticoConsultaConvenio e "
                    + "WHERE e.tipoconsulta = '" + tipoConsulta + "'"
                    + " AND e.codigoEntidad = " + codigo
                    + " AND e.claseConsulta LIKE '" + claseConsulta + "'"
                    + " AND MONTH(e.periodo) = " + mes
                    + " AND YEAR(e.periodo) = " + anual 
                    + " AND e.tablasConsulta ";
            
            if (this.tipoSitema.equals(TIPOINFORMACION_DEFUNCION)) {
                query += "LIKE '%" + PropertyGetter.getConfigProperty("REPORTE_DEFUNCION") + "%'";
            } else if (this.tipoSitema.equals(TIPOINFORMACION_SISTEMA)) {
                query += "NOT IN ('" + PropertyGetter.getConfigProperty("REPORTE_DEFUNCION") + "')";
            }
            
            list = daoEstadistico.executeNativeQuery(query, true, null);
        } catch (Exception ex) {
            Logger.getLogger(EstadisticoConsultaController.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        Calendar c = Calendar.getInstance();
        c.set(Calendar.MONTH, mes);
        c.set(Calendar.YEAR, anual);
        Date periodo = c.getTime();
        
        /**
         * Encuentra registros validos.
         */
        if (list != null && !list.isEmpty()) {
            Estadistico et = new Estadistico();
            et.setFecha(UtilidadesFecha.getInstacia().getNombreMes(mes - 1) + "/" + anual); 
            
            for (EstadisticoConsultaConvenio  ec: list) {
                if (list.get(0) != null) {
                   String tipoEntidad = ec.getTipoEntidad();
                   Estadistico e = new Estadistico(nombre, codigo, tipoEntidad, tipoConsulta, claseConsulta);
                   
                   e.setNumeroConsultas(ec.getNumeroConsultas() == null ? 0 : ec.getNumeroConsultas().intValue());
                   e.setNumeroRegistrosConsultados(ec.getTotalRegistros() == null ? 0 : ec.getTotalRegistros().intValue());
                   e.setNumeroRegistrosEncontrados(ec.getTotalRegistrosEncontrados() == null ? 0 : ec.getTotalRegistrosEncontrados().intValue());
                   e.setNumeroRegistrosNoEncontrados(ec.getTotalRegistrosNoEncontrados()== null ? 0 : ec.getTotalRegistrosNoEncontrados().intValue());
                   e.setPeriodo(periodo);
                   e.setNulo(Boolean.TRUE);
                   
                   et.setNombreEntidad(e.getNombreEntidad());
                   et.setCodigo(codigo);
                   et.setTipoEntidad(tipoEntidad);
                   et.setTipoConsulta(tipoConsulta);
                   et.setClaseConsulta(claseConsulta);
                   
                   et.setNumeroConsultas(et.getNumeroConsultas() + e.getNumeroConsultas());
                   et.setNumeroRegistrosConsultados(et.getNumeroRegistrosConsultados() + e.getNumeroRegistrosConsultados());
                   et.setNumeroRegistrosEncontrados(et.getNumeroRegistrosEncontrados() + e.getNumeroRegistrosEncontrados());
                   et.setNumeroRegistrosNoEncontrados(et.getNumeroRegistrosNoEncontrados() + e.getNumeroRegistrosNoEncontrados());
                }
            }
            
            return et;
        } else {
            Estadistico e = new Estadistico();
            e.setNombreEntidad(nombre);
            e.setClaseConsulta(claseConsulta);
            e.setTipoConsulta(tipoConsulta);
            e.setCodigo(codigo);
            e.setPeriodo(periodo);
            e.setNulo(Boolean.FALSE );
            e.setFecha(UtilidadesFecha.getInstacia().getNombreMes(mes - 1) + "/" + anual);
            
            return e;
        }
    }

    /**
     * Ya que JPA no soporta REGEXP según el tipo de información seleccionado se
     * el indica que tipo de consulta realizar.
     * @return String con el named query.  
     */
    private String obtenerConsulta() {
        if (this.tipoSitema.equals(TIPOINFORMACION_DEFUNCION)) {
            return "EstadisticoConsultaConvenio.findByPeriodoYTablaRD";
        }

        if (this.tipoSitema.equals(TIPOINFORMACION_SISTEMA)) {
            return "EstadisticoConsultaConvenio.findByPeriodoYTablaSistema";
        }
        return null;

    }

    /**
     * Controlador para el elemento select para cuando ocurra un cambio.
     */
    public void controladorSelect() {
        if ( UtilidadesFecha.getInstacia().validarFecha(
                        fechaInicio, fechaFinal, MAXIMO_PERIDO)== FECHA_VALIDA ) {
            this.buscarEntidades();
        } 
        else {
           
            this.existenRegistros = Boolean.FALSE;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporte.error.docemeses", FacesMessage.SEVERITY_ERROR);
        }
    }
    
    /**
     * Método que se encarga convertir  las opciones de mes y año
     * en fechas en formato apropiado para el sistema.
    */
    public void formarFecha() {
        int mes = this.getMes(this.mesInicio) + 1;
        
        String fechaInicial = this.anoInicial + "-" 
                + (mes < 10 ? "0" : "") 
                + mes + "-01";
        
        mes = this.getMes(this.mesFin) + 1;
        int diaFinal = UtilidadesFecha.getInstacia().getUltimoDiaMes(this.getMes(this.mesFin));
        
        String fechaF = this.anoFinal + "-" 
                + (mes < 10 ? "0" : "") + mes + "-"
                + (diaFinal < 10 ? "0" : "") + diaFinal;
        
        this.fechaInicio = DateOperations.getFecha(fechaInicial, DateOperations.DATE_FORMAT_YYYY_MM_DD);
        this.fechaFinal= DateOperations.getFecha(fechaF, DateOperations.DATE_FORMAT_YYYY_MM_DD);
    }
     /**
     * Convierte el nombre del mes a número para
     * trabajar de manera adecuada con este. 
     * @param mes Nombre del mes
     * @return número del en un rango correspondiente entre 0 a 10.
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
     * Controlador del botón continuar de la vista listadoConsultas
     * que se encarga de cambiar de fases que puede usar el usuario. 
    */
    public void ejecutar() {
        
        if( this.faseFiltroPeriodo && !this.faseInicial && !this.faseInforme ){
            this.fase = FASE_PERIODO;
        }
        if (this.faseInicial && !this.faseInforme && !this.faseFiltroPeriodo ) {
            this.fase = FASE_INICIAL;
        }
        if (this.faseInforme && !this.faseInicial && !this.faseFiltroPeriodo ) {
            this.fase = FASE_INFORME;
        }

        switch (this.fase) 
        {
            case FASE_PERIODO:
                this.fasePeriodo();
                break;
            case FASE_INICIAL:
                this.faseInicial();
                break;
            case FASE_INFORME:
                break;
        }

    }
    /**
     * Lógica que desarrollo despues de seleccionar todos los filtros
     * que el usuario desea(fecha, entidad).Generando así un estadístico de 
     * acuerdo a la información obtenida.
     */
    public void faseInicial(){
       if( this.mostrarInforme()){
            this.faseInicial = Boolean.FALSE;
            this.faseInforme = Boolean.TRUE;
       }else{
           if( this.buscarEntidades() ){
              this.faseFiltroPeriodo = Boolean.FALSE;
              this.faseInicial = Boolean.TRUE;
            }
       }
    }
    /**
     * Método que se encarga de procesar  los filtros de fecha para mostrar las
     * entidades que se encuentran en el sistema de acuerdo a ello.
     */
    public void fasePeriodo()
    {
        this.formarFecha(); 
        int validacionFecha = UtilidadesFecha.getInstacia().validarFecha(
                        fechaInicio, fechaFinal, MAXIMO_PERIDO);
                
                switch(validacionFecha)
                {
                    case FECHA_VALIDA:{
                        if( this.buscarEntidades() ){
                            this.faseFiltroPeriodo = Boolean.FALSE;
                            this.faseInicial = Boolean.TRUE;
                        }
                        break;
                    }
                    case FECHA_PERIDO_INVALIDO: 
                    {
                        this.existenRegistros = Boolean.FALSE;
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporte.error.docemeses", FacesMessage.SEVERITY_ERROR);
                        break; 
                    }
                    case FECHA_SUPERIOR:{
                        this.existenRegistros = Boolean.FALSE;
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporte.error.fechaSuperior", FacesMessage.SEVERITY_ERROR);
                        break;
                    }
                }
    }
    
     /**
     * Controlador del evento que se genera cuando se selecciona
     * un año diferente en la lista de años para el período inicial.
     * @param event Evento generado por la lista de años inicial. 
     */
    public void cambiarAnoInicial(ValueChangeEvent event ){
       
        this.anoInicial =(Integer)(event.getNewValue());
        this.mesesInicio = this.getListaMeses( this.anoInicial );
    }
    
    /**
     * Controlador del evento que se genera cuando se selecciona
     * un año diferente en la lista de años para el período Final.
     * @param event Evento generado por la lista de años Final. 
     */
    public void cambiarAnoFinal(ValueChangeEvent event ){
       
        this.anoFinal =(Integer)(event.getNewValue());
        this.mesesFin = this.getListaMeses( this.anoFinal );
    }  

    /**
     * Si el usuario se encuentra en la fase en que selecciona solo las 
     * entidades para pasar al filtro por entidades por convenio este método
     * retorna TRUE de lo contrario retorna FALSE.
     * @return Estado en que se encuentra la fase inicial.
     */
    public boolean isFaseInicial() {
        return faseInicial;
    }

    /**
     * Este método se emplea para establecer si  el usuario se encuentra en la 
     * fase en que selecciona solo las  entidades para pasar al filtro por 
     * entidades por convenio
     * @param faseInicial parametro que establece el estado de la faseInicial. 
     */
    public void setFaseInicial(boolean faseInicial) {
        this.faseInicial = faseInicial;
    }

    /**
     * Si el usuario se encuentra en la etapa  en que se muestra el informe
     * de las consultas realizadas el método retorna TRUE de lo contrario FALSE.
     * @return Estado de la fase informe
     */
    public boolean isFaseInforme() {
        return faseInforme;
    }

    /**
     * Establece el estado  si el usuario se encuentra en la fase en que 
     * se generan los reportes aplicando los filtros realizados anteriormente.
     * @param faseInforme parametro que establece el estado de la faseInforme. 
     */
    public void setFaseInforme(boolean faseInforme) {
        this.faseInforme = faseInforme;
    }

    /**
     * Obtiene los tipos de sistemas por los cuales puede realizar una consulta
     * el usuario y estos son mostrados en el formulario
     * @return Lista con los tipos de sistemas.
     */
    public ArrayList<String> getTipoSistemas() {
        return tipoSistemas;
    }


    /**
     * Obtiene el tipo de sistema para realizar el tipo de información  
     * de consulta.
     * @return tipo de información que el usuario seleeciono para realizar la consulta.
     */
    public String getTipoSitema() {
        return tipoSitema;
    }

    /**
     * Establece el tipo de información  por el cual realizar la consulta en la fase 
     * filtro por período.
     * @param tipoSitema parametro con el tipo de sistema
     */
    public void setTipoSitema(String tipoSitema) {
        this.tipoSitema = tipoSitema;
    }

    /**
     * Obtiene la fecha correspondiente al período inicial en la fase filro por
     * período.
     * @return Obtiene la fecha de Inicio del período por el cual filtrar
     *         los resultados en los estadísticos. 
     */
    public Date getFechaInicio() {
        return fechaInicio;
    }

    /**
     * Este método permite establecer la fecha inicio conformado por el  mes y
     * el año que desea el usuario en la fase filtro por período. 
     * @param fechaInicio Establece la fecha Inicio del período por el cual filtrar
     *                    los resultados en los estadísticos.
     */
    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    /**
     * Obtiene la fecha por el cual filtrar  los resultados 
     * en los estadísticos correspondiente al  período final al usuario.
     * @return fecha seleccionada por el usuario
     */
    public Date getFechaFinal() {
        return fechaFinal;
    }

    /**
     * Este método permite establecer el valor de de la fecha final en la fase
     * filtro período.
     * @param fechaFinaal parametro que establece la fecha final
     */
    public void setFechaFinal(Date fechaFinaal) {
        this.fechaFinal = fechaFinaal;
    }

    /**
     * Obtiene las entiadades a mostrar al uusario en las entapas filtro por 
     * entidad y filtro por código de entidad.
     * @return Obtiene las entidades a seleccionar.
     */
    public List<Entidad> getEntidades() {
        return entidades;
    }

    /**
     *  Establece las entidades que el usuario va a seleccionar
     * en las fase filtro por entidad y filtro por entiad convenio
     * @param entidades lista de entidades amostrar al usuario. 
     */
    public void setEntidades(List<Entidad> entidades) {
        this.entidades = entidades;
    }
    /**
     * El usuario puede seleccionar cuales son las entidades
     * a las cuales puede aplicar el filtro por convenio, entonces este
     * método retorna un mapa asociativo con el Código de la entidad 
     * y un estado en el cuál se encuentra esta entidad(seleccionada o no).
     * @return  mapa con los estados de los registros seleccionados
     */
    public Map<Integer, Boolean> getRegistrosSeleccionados() {
        return registrosSeleccionados;
    }
    /**
     * Este método establece los registros seleccionados por el usuario con 
     * clave codigoEntidad y el estado de selcción.
     * @param registrosSeleccionados Establece el mapa de registros seleccionados
     */
    public void setRegistrosSeleccionados(Map<Integer, Boolean> registrosSeleccionados) {
        this.registrosSeleccionados = registrosSeleccionados;
    }

    /**
     * Obtiene el estado de la existencia de registros en las diferentes
     * fases, es decir obtiene el resultado si las consultas que realiza el 
     * usuario arroja resultados o no.
     * 
     * @return flag con el estado obtenido. 
     */
    public boolean isExistenRegistros() {
        return existenRegistros;
    }

    /**
     * Establece el estado de la esistencia de registros
     * en las diferentes fases, es decir si las consultas que el usuario realiza
     * genera resultados se establece TRUE de lo contrario FALSE.
     * @param existenRegistros estado a establecer
     */
    public void setExistenRegistros(boolean existenRegistros) {
        this.existenRegistros = existenRegistros;
    }

    /**
     * Obtiene la lista de grupos estadísticos que conforman el reporte a ser 
     * mostraro
     * @return lista de grupos estadísticos.
     */
    public List<GrupoEstadistico> getGruposEstadisiticos() {
        return gruposEstadisticos;
    }

    /**
     * Este métdo permite agregar una lista con los grupos estadístico que 
     * se emostrarar en el reporte final. 
     * @param gruposEstadisticos Establece los grupos estadísticos que 
     * conforman el reporte. 
     */
    public void setGruposEstadisiticos(List<GrupoEstadistico> gruposEstadisticos) {
        this.gruposEstadisticos = gruposEstadisticos;
    }

    /**
     * @return Obtiene el número de registros máximos por página
     *  que se pueden usar para que el usuario observe las consultas sin 
     *  sobrecargar el contenido. Este se emplea en las tablas como atributo 
     *  paginator para que cuando exceda el número de filas por página
     *  se cree la paginación adecuadamente. 
     *   
     */
    public int getNumeroFilasPorPagina() {
        return numeroFilasPorPagina;
    }

    /**
     * Establece el máximo de filas que puede tener las tablas en los formularios
     * para que el usuario no se sature de contenido.
     * @param numeroFilasPorPagina Establece el número máximo de registros por 
     * página.
     */
    public void setNumeroFilasPorPagina(int numeroFilasPorPagina) {
        this.numeroFilasPorPagina = numeroFilasPorPagina;
    }

    /**
     * Obtiene un grupo estadístico en el cual se guardan 
     * los valores al realizar la sumatoria por columna de  todos los resultados
     * del reporte final. 
     * @return Obtiene un grupo estadístico con el consolidado. 
     */
    public GrupoEstadistico getSumatoria() {
        return sumatoria;
    }

    /**
     * Establece el grupo estadístico con el consulidado por columnas del reporte 
     * final que va a ser mostrado al usuario.
     * @param sumatoria Establece los valores de sumatoria del reporte
     */
    public void setSumatoria(GrupoEstadistico sumatoria) {
        this.sumatoria = sumatoria;
    }

    /**
     * @return Si el usuario se encuentra en el proceso de selección de meses y
     * años por período tanto inical como final este método retorna
     * un estado TRUE si el usuario no se encuentra en esta fase retornara falso.
     */
    public boolean isFaseFiltroPeriodo() {
        return faseFiltroPeriodo;
    }

    /**
     * Si el usuario se encuentra en el proceso de selección de meses y
     * años por período tanto inical como final este método se encarga de 
     * permitir establecer el estado de esta fase en TRUE,  si el usuario no se
     * encuentra en esta fase se establece FALSE.
     * @param faseFiltroPeriodo parametro que establece el estado de la
     * fase filtro periodo
     */
    public void setFaseFiltroPeriodo(boolean faseFiltroPeriodo) {
        this.faseFiltroPeriodo = faseFiltroPeriodo;
    }

    /**
     * Este método permite obtener los meses a mostrar al uusario en la fase
     * filtro perído que corresponden al perído inicial.
     * @return Obtiene la lista de los meses a mostrar en el 
     * período inicial. 
     */
    public List<String> getMesesInicio() {
        return mesesInicio;
    }

    /**
     * Este método permite establecer la lista de meses a mostrar en el período 
     * final en la fase filtro por período para que el usuario seleccione el 
     * deseado.
     * @param mesesInicio Establece la lista de los meses a mostrar en el 
     * período inicial. 
     */
    public void setMesesInicio(List<String> mesesInicio) {
        this.mesesInicio = mesesInicio;
    }

    /**
     * Este método obtiene la lista de los años a mostar al usuario en la fase 
     * filtro por perído correspondientes al perído inical. 
     * @return Obtiene la lista de los años a mostrar en el 
     * período inicial. 
     */
    public List<Integer> getAnosInicio() {
        return anosInicio;
    }

    /**
     * Este método permite establecer los años a mostrar en la fase filtro por 
     * período correspondientes al periodo inicial.
     * @param anosInicio Establece la lista de los años a mostrar en el 
     * período inicial. 
     */
    public void setAnosInicio(List<Integer> anosInicio) {
        this.anosInicio = anosInicio;
    }

    /**
     * Obtiene la lista de meses correspondientes al período final en la etapa
     * filtro por período. 
     * @return Obtiene la lista de los meses a mostrar en el 
     * período Final. 
     */
    public List<String> getMesesFin() {
        return mesesFin;
    }

    /**
     * Este método permite establecer el listado de los meses a mostrar en
     * la fase filtro por perído para que el usuario seleccione el que desee. 
     * @param mesesFin Establece la lista de los meses a mostrar en el 
     * período final. 
     */
    public void setMesesFin(List<String> mesesFin) {
        this.mesesFin = mesesFin;
    }
    /**
     * Obtiene la lista de años a mosrar al usuario en la fase filtro período
     * correspondientes al perídoo final. 
     * @return Obtiene la lista de los años a mostrar en el 
     * período Final. 
     */
    public List<Integer> getAnosFin() {
        return anosFin;
    }

    /**
     * *Este Método permiete establecer la lista de años  a mostrar al usuario
     * para que seleccione el deseado en la fase filtro por período.
     * @param anosFin Establece la lista de los años a mostrar en el 
     * período Final. 
     */
    public void setAnosFin(List<Integer> anosFin) {
        this.anosFin = anosFin;
    }
    /**
     * Este Método permiete obtener  el mes inicial seleccionado por el usuario 
     * en la fase  filtro por período correspondiente al período inicial 
     * por el cual se va a realizar la consulta al sistema.
     * @return Obtiene el mes seleccionado por el usuario en el 
     * período inicial. 
     */
    public String getMesInicio() {
        return mesInicio;
    }
    /**
     * Este método permite establecer el mes seleccionado por el usuario en
     * la fase fase filtro por período que pertenecen al período inicial para 
     * realizar la consulta y obtener las entidades correspondientes.  
     * @param mesInicio Establece el mes seleccionado por el usuario en el 
     * período inicial. 
     */
    public void setMesInicio(String mesInicio) {
        this.mesInicio = mesInicio;
    }
    /**
     * Este método permite establecer el mes seleccionado por el usuario en 
     * la fase filtro por perído que pertenecen al perído final para realizar 
     * la consulta y obtener  las entidades correspondientes
     * @return Obtiene el mes seleccionado por el usuario en el 
     * período Final. 
     */
    public String getMesFin() {
        return mesFin;
    }
    /**
     * Este método permite establecer el mes seleccionado por el usuario en la 
     * fase filtro por período para obtener las entidades en que van hasta este 
     * mes. 
     * @param mesFin Obtiene el mes seleccionado por el usuario en el 
     * período Final. 
     */
    public void setMesFin(String mesFin) {
        this.mesFin = mesFin;
    }
    /**
     * Este Método obtiene el año inicial seleccionado por el usuario en la fase 
     * filtro por período correspondiente al período inicial por el cual se va 
     * a realizar la consulta al sistema.
     * @return  Obtiene el año seleccionado por el usuario en el 
     * período inicial. 
     */
    public int getAnoInicial() {
        return anoInicial;
    }
    /**
     * Este Método permiete establecer el año inicial seleccionado por el usuario 
     * en la fase  filtro por período correspondiente al período inicial 
     * por el cual se va a realizar la consulta al sistema.
     * @param anoInicial Establece el año seleccionado por el usuario en el 
     * período inicial. 
     */
    public void setAnoInicial(int anoInicial) {
        this.anoInicial = anoInicial;
    }
    /**
     * Este Método obtiene el añoFinal  seleccionado por el usuario en la fase 
     * filtro por período correspondiente al período inicial por el cual se va 
     * a realizar la consulta al sistema.
     * @return Obtiene el año seleccionado por el usuario 
     * en el período final.
     */
    public int getAnoFinal() {
        return anoFinal;
    }
    /**
     * Este Método permiete establecer el año inicial seleccionado por el usuario 
     * en la fase  filtro por período correspondiente al período inicial 
     * por el cual se va a realizar la consulta al sistema.
     * @param anoFinal Establece el año  seleccionado por el usuario en el 
     * período final. 
     */
    public void setAnoFinal(int anoFinal) {
        this.anoFinal = anoFinal;
    }

    /**
     * Obtiene el tipo de formato que seleccionno el usuario para 
     * exportar el reporte
     * @return Nombre del tipo de reporte seeleccionado por el usuario.
     */
    public String getFormatoSeleccionado() {
        return formatoSeleccionado;
    }

    /**
     * Establece el formao que el usuario selecciono para exportar  los 
     * reportes
     * @param formatoSeleccionado Nombre del formato a exportar.
     */
    public void setFormatoSeleccionado(String formatoSeleccionado) {
        this.formatoSeleccionado = formatoSeleccionado;
    }

    /**Método que permite conocer el estado actual de la variable mostrar fechas,
     * si el sistema es concsistente y tiene fechas alojadas en la tabla 
     * estadistico consulta convenio el valor será verdadero de lo contrario 
     * el sistema se encarga de establecerlo falso.
     * @return the mostrarFechas
     */
    public boolean isMostrarFechas() {
        return mostrarFechas;
    }

    /**
     * Método que permite establecer si una fecha debe ser mostrada o no 
     * @param mostrarFechas Valor booleano que especifica si s muestran 
     * las fechas.
     */
    public void setMostrarFechas(boolean mostrarFechas) {
        this.mostrarFechas = mostrarFechas;
    }
}
