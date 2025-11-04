/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporterd;

import co.gov.rnec.srcw.business.reporte.Exporter;
import co.gov.rnec.srcw.business.reporte.UtilidadesFecha;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Diligencia;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.AdminValidator;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.primefaces.event.SelectEvent;


/**
 *
 * <p>Modificacion</p>
 * <ul>
 * <li>Se elimina el metodo {@code asociarOficinaUsuario}</li>
 * <li>Se moodifica el tipo del atributo {@link #usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario}</li>
 * </ul>
 * <p>Jose Polo - 1/11/2018</p>
 * 
 * @author Cristian Camilo Chaparro Africano.
 */
@ManagedBean
@ViewScoped
public class ListadoRDController extends AbstractCtrl implements Serializable
{
     /**
     * Boundle para obtener los mensajes predeterminados.
    */
    private ResourceBundle mensajes;
    /**
     * Datos del usuario que se encuentra actualemente en el sistema. 
     */
    private SgrUsuario usuario;
    /**
     * Datos de la oficina a la que pertenece el usuario que se encuentra
     * en el sistema.
     */
    private Oficina oficina;
    
    /**
     * Variable booleana que identifica si el usuario actual en el sistema
     * es un administrador de nivel central, es decir tiene acceso para consultar
     * información de cualquier oficina.
     */
    private boolean usuarioAdminCentral = Boolean.FALSE;
    
    /**
     * Fecha inicial en la que se quiere filtrar el período de producción de 
     * defunción.
     */
    private Date fechaInicial;
    /**
     * Fecha final en la que se quiere filtrar el período de producción de 
     * defunción.
     */
    private Date fechaFinal;
    /**
     * Fecha actual para controlar los calendarios que se muestran en a vista,
     * de tal manera que no se pueda seleccionar una fecha superior a la actual.
     */
    private Date fechaActual = new Date();
    
    /**
     * Variable booleana que permite conocoer si el usuario se encuentra seleccionado
     * fechas para realizar el reporte de defunción.
     */
    private boolean faseFechas = Boolean.TRUE;
    
    /**
     * Variable boolean que permite conocer si el usuario esta en la fase 
     * en la que se generar el listado de las consultas filtradas por el usuario.
     */
    private boolean faseListadoReportes = Boolean.FALSE;
    /**
     * Variable boolean que permite conocer si el administrador de nivel central 
     * esta en la fase en la que selecciona la oficina a la cual generar el 
     * listado de reportes  de defunción.
     */
    private boolean faseSeleccionOficinas = Boolean.FALSE;
    /**
     * Variable booleana que permite conocer que el usuario esta en el
     * estadistico detallado.
     */
    private boolean faseConsultaDetallada = Boolean.FALSE;
    /**
     * Fase actual en la que se encuentra el usuario.
     */
    private int fase ;
    
    private static final int FASE_FECHA = 0;
    private static final int FASE_LISTADO_REPORTES = 2;
    private static final int FASE_SELECCION_OFICINA = 1;
    /**
     * Oficinas que se se muestran al usuario en la fase mostrar oficinas 
     * para su posterior filtro. 
     */
    private List<Oficina> oficinas;
    /**
     * Lista de oficinas q donde se guardan las oficinas a las que se les 
     * aplica filtro de busqueda or nombre de oficina.
     */
    private List<Oficina> oficinasFiltradas;
    /**
     * Variable que permite verificar si las consultas realizadas por los usuarios
     * generar registros.
     */
    private boolean existenRegistros = Boolean.FALSE;
    /**
     * Número de filas por tabla a mostrar  para configurar el paginador
     * de la tabla a mostrar.
     */
    private  int  NUMERO_REGISTROS_PAGINADOR; 
    /**
     * Oficina seleccionada por el usuario.
     */
    private Oficina oficinaSeleccionada;
    /**
     * Reportes de defunción generados por los filtros especificados por 
     * el usuario.
     */
    private List<Rd> reportesDefuncion;
    
    /**
     * Registro seleccionado en la etapa de listado de reportes de defunción
     * para efecutar una conulta detallada sobre esta.
     */
    private Rd reporteDefuncionSeleccionado = null;

    private String formatoSeleccionado;
    /**
     * Nombre del archivo* del reporte.
     */
    private static final String NOMBRE_ARCHIVO_REPORTE = "ListadoReporteDefuncion";
    /**
     * Identificador para exportar en formato pdf.
     */
    private String ITEM_PDF;
    /**
     * Identificador para exportar en formato pdf.
     */
    private String ITEM_EXCEL;
   
    /**
     * Oficina asociada al usuario en el sistema.
     */
    private Oficina office;
    
    /**
     * Reportes que aplican filtro de acuerdo  a lo que ingresa el usuario.
     */
    private List<Rd> reportesFiltrados;
    /**
     * Listado de generos en el sistema.
     */
    private Map<String,String> generos;
    /**
     * Listado de tipo de particulas en el sistema
     */
    private Map<String,String> particulas;
    /**
     * Lista de documentos en el sistema.
     */
    private Map<String,String> documentos;
    
    /**
     * Lista de diligencias en el sistema.
     */
    private Map<String,String> diligencias;
    /**
     * Oficina seleccionada por el usuario.
     */
    private Oficina selectedOffice;
    /**
     * Fecha minima que debe mostrar los calendarios para realizar aplicar 
     * los filtros especificados.
     */
    private Date minDate;
    
    /**
     * Descripción del documento antedente del reporte de defunción consultado.
     */
    private String documentoAntecendete;
    
    /**
     * Postconstuctor que se encarga de determinar que tipo de administrador
     * se encuentra en el sistema.
     * 
     * <p>Modificacion</p>
     * <p>Se modifica la forma en que se consulta de la oficina del usuario</p>
     * <p>Jose Polo - 1/11/2019</p>
     * 
     */
    @PostConstruct
    public void inicializar()
    {
        AdminValidator adminValidator= new AdminValidator();
        this.usuario = adminValidator.getUsuario();
        this.usuarioAdminCentral = adminValidator.isAdministradorCentral();
        if(!usuarioAdminCentral){
            this.oficina = usuario.getIdOficina();
            this.office = this.oficina;
        }
        this.reportesDefuncion = new ArrayList<Rd>(); 
        this.init();
        this.cargarMensajes();
    }
    /**
     * Método que se encarga de carar elementos del sistema necesarios para el 
     * correcto funciomiento.
     */
    private void init()
    {
        this.generos = new HashMap<String,String>();
        this.particulas = new HashMap<String,String>();
        this.documentos = new HashMap<String,String>();
        
        JpaGenericController<Sexo> daoSexo= new 
            JpaGenericController<Sexo>( Sexo.class );
        List<Sexo> listaGeneros = daoSexo.findEntities();
        
        if( listaGeneros!=null && !listaGeneros.isEmpty() )
        {
            for( Sexo s:listaGeneros)
            {
                String descripcion =  s.getCodSexo().equalsIgnoreCase("0") ?  "":s.getDescripcion();
                this.generos.put( String.valueOf(s.getCodSexo()), descripcion);
            }
        }
        JpaGenericController<Particula> daoParticula = 
                new JpaGenericController<Particula>(Particula.class);
        
        List<Particula> listaParticulas = daoParticula.findEntities();
        if( listaParticulas!=null && !listaParticulas.isEmpty() )
        {
            for(Particula p : listaParticulas )
            {
                String descripcion =  p.getPARId() == 0 ? "" : p.getPARDescr();
                 this.particulas.put( String.valueOf(p.getPARId()), descripcion);
            }
        }
        JpaGenericController<ClaseDoc> daoDoc =
                new JpaGenericController<ClaseDoc>(ClaseDoc.class);
        List<ClaseDoc> listaDocumentos = daoDoc.findEntities();
        
        if( listaDocumentos!=null && !listaDocumentos.isEmpty() )
        {
            for( ClaseDoc c: listaDocumentos)
            {
               this.documentos.put( c.getClaseDoc(),c.getDescripcion() ); 
            }
            
        }
        JpaGenericController<Diligencia> daoDiligencia= new
            JpaGenericController<Diligencia>(Diligencia.class); 
        
        List<Diligencia> listadoDiligencias = daoDiligencia.findEntities();
        if( listadoDiligencias!=null && !listadoDiligencias.isEmpty() )
        {
            this.diligencias = new HashMap<String,String>();
            for(Diligencia d: listadoDiligencias){
                this.diligencias.put( d.getCodDiligencia(), d.getNombreDiligencia());
            }
        }
    }
    /**
     * Método que se encarga de inicializar las fechas que presenta el sistema.
     * @return Variable booleana indicando si se pudo inicializar las fechas 
     * del sistema.
     */
    private boolean inicializarFechas()
    {
        JpaGenericController<Rd> dao = 
                new JpaGenericController<Rd>(Rd.class);
        
         this.minDate = (Date) dao.findAttribute("Rd.findByPeriodoGrabacionMinimo", null);
        
        return this.minDate!=null;
    }
     /**
     * Método que se encarga de cargar mensajes los mensajes
     * predeterminados del sistema y valores de configuración. 
    */
    private void cargarMensajes()
    {
        Locale currentLocale = new Locale("ES");
       
        this.mensajes =
                ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes",
                        currentLocale);
         ITEM_PDF = this.mensajes.getString("reporte.item.pdf");
        ITEM_EXCEL = this.mensajes.getString("reporte.item.excel");
      
        ResourceBundle configuracion = 
                ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig", currentLocale);

        String numeroRegistros = configuracion.getString("tabla.filas");
        numeroRegistros = numeroRegistros.replaceAll(" ", "");
        this.setNUMERO_REGISTROS_PAGINADOR(Integer.parseInt(numeroRegistros));
    }
    
    /**
     * Método que se encarga de ejecutar todas las acciones del ciclo de vida 
     * del controlador cuando el botón continuar es oprimido.
     */
    public void ejecutar(){
        if( this.faseFechas && !this.faseListadoReportes && !this.faseSeleccionOficinas ){
            this.fase = FASE_FECHA;
        }
        if( this.faseSeleccionOficinas && !this.faseFechas && !this.faseListadoReportes ){
            this.fase = FASE_SELECCION_OFICINA;
        }
        if( !this.faseSeleccionOficinas && !this.faseFechas && this.faseListadoReportes ){
            this.fase = FASE_LISTADO_REPORTES;
        }
        switch(this.fase){
            case(FASE_FECHA):{
                this.etapaFecha();
                break;
            }
            case(FASE_SELECCION_OFICINA):{
                this.etapaSeleccionOficina();
                break;
            }
            case(FASE_LISTADO_REPORTES):{
                break;
            }
        }
    }
    
    /**
     * Lógica que se encarga de mostrar una consulta detallada
     * de un registro de defunción seleccionado.
     */
    public void consultar() {
        if (this.reporteDefuncionSeleccionado != null) {
            this.faseListadoReportes = Boolean.FALSE;
            this.faseConsultaDetallada = Boolean.TRUE;
            
            JpaGenericController<TipoDocAntecedente> dao = new JpaGenericController<TipoDocAntecedente>(TipoDocAntecedente.class);
            TipoDocAntecedente t = dao.find(this.reporteDefuncionSeleccionado.getDocAntecedente());
            this.documentoAntecendete = t != null ? t.getDescripcion() : "";
        } else {
             super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                         "reporterd.error.noRegistrosSeleccionados", FacesMessage.SEVERITY_ERROR);

        }
    }
    /**
     * Función que se encarga de volver del reporte detallado al listado
     * de reporte de defunción.
     */
    public void retornar(){
        this.faseConsultaDetallada =  Boolean.FALSE;
        this.faseListadoReportes = Boolean.TRUE;
        this.etapaSeleccionOficina();
    }
    /**
     * Lógica de la etapa fecha.
     */
    private void etapaFecha(){
        /**
         * Si el usuario en el sistema un administrador de nivel central
         * debe mostrar las oficinas para seleccionar una y aplicar 
         * los filtros correspondientes.
         */
        if( this.usuarioAdminCentral )
        {
            /**
             * Si hay fechas seleccionadas.
             */
            if( this.fechaInicial != null && this.fechaFinal != null)
            {
                int validador  = this.validarFecha(fechaInicial, fechaFinal, 1);

                switch(validador)
                {
                    /**
                     * el período seleccionado es valido entonces el sistema 
                     * muestra las oficinas.
                     */
                    case(UtilidadesFecha.FECHA_VALIDA):
                    {
                        /**
                         * Si el sistema encuentra registros de acuerdo a los filtros
                         * por fechas hace valida la etapa de seleccion de oficinas.
                         */
                        if( this.mostrarOficinas() )
                        {
                            this.faseFechas = Boolean.FALSE;
                            this.faseSeleccionOficinas =  Boolean.TRUE;
                        }
                        else{
                            super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                             "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
                        }
                        break;
                    }
                    case(UtilidadesFecha.FECHA_POSTERIOR):{
                        super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                             "reporterd.error.posterior", FacesMessage.SEVERITY_ERROR);
                        break;
                    }
                    case(UtilidadesFecha.FECHA_PERIDO_INVALIDO):{
                        super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                             "reporterd.error.unmes", FacesMessage.SEVERITY_ERROR);

                        break;
                    }
                }
            }
            /**
             * Si no se selcciono ninguna fecha.
             */
            else
            {
                 super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                             "reporterd.error.fecha", FacesMessage.SEVERITY_ERROR);
            }
            
        }
        /**
         * Si el usuario en el sistema no es un administrador de nivel central
         * el sistema muestra el listado de reportes de defunción de acuerdo a la 
         * oficina a la que pertenece el usuario.
         */
        else{
            
           if( this.generarListado() ){
               this.faseFechas = Boolean.FALSE;
               this.faseListadoReportes = Boolean.TRUE;
           }
           else{
                super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                     "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
           }
        }
    }   
    /**
     * Método que se encarga de generar la lista de los reportes de defunción
     * para el usuario  administrador nivel central.
     * @return Estado booleano que valida que hayan registros para los criterios
     * especificados.
     */
   private  boolean  mostrarOficinas()
    {   
        try {
            boolean hayOficinas = Boolean.FALSE;
            
            if( this.oficinas!=null &&  !this.oficinas.isEmpty() ){
                this.oficinas.clear();
            }
            JpaGenericController<Rd> daoRD = new JpaGenericController<Rd>(Rd.class);
            
            String inicio = UtilidadesFecha.getInstacia().formatearFecha(fechaInicial);
            String fin = UtilidadesFecha.getInstacia().formatearFecha(fechaFinal);
            
            java.sql.Date fechaInicio = UtilidadesFecha.getInstacia().stringToSQLDate(inicio);
            java.sql.Date fechaFin = UtilidadesFecha.getInstacia().stringToSQLDate(fin);
            /**
             * Busco todas los registros en RD  que se encuentran entre la fecha incial
             * y fecha final seleccionado por el usuario.
             */
            String  query = "SELECT * FROM RD r WHERE r.fechaYHoraGrabacion "
                    + "BETWEEN ADDDATE(:INICIO, INTERVAL -1 DAY)  AND ADDDATE(:FIN, INTERVAL 1 DAY)  ";
            
            Map<String,Object> map = new HashMap<String,Object>();
            map.put( "INICIO",fechaInicio);
            map.put( "FIN",fechaFin);
            
            List<Rd> listaRD =  daoRD.executeNativeQuery(query,true,map);
            
            if (listaRD!=null && !listaRD.isEmpty() )
            {
                Map<String,Oficina> oficinasSinRepeticion = new HashMap<String,Oficina>();
                JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
                /**
                 * Recorro  todos los RD encontrados y obtengo el código de la oficina
                 * asociados  para generar un nuevo query que busca el nombre de la
                 * oficina.
                 */
                for(Rd reporte :listaRD){
                    String codigoOficina=reporte.getCodOficina();
                    List<Oficina> temporal = daoOficina.findQuery("Oficina.findByCodOficina",
                            new String[]{"codOficina"},codigoOficina );
                    if( temporal!=null && !temporal.isEmpty() ){
                        Oficina officina = temporal.get(0);
                        oficinasSinRepeticion.put(officina.getCodOficina(),officina);
                    }
                    
                }
                if( !oficinasSinRepeticion.isEmpty()) 
                {
                    this.oficinas = new ArrayList<Oficina>();
                    for (String clave : oficinasSinRepeticion.keySet()) {
                        Oficina officina =(Oficina)oficinasSinRepeticion.get(clave);
                        this.oficinas.add(officina);
                    }
                    Collections.sort(this.oficinas);
                }
                /**
                 * Valido que existan registros a mostrar.
                 */
                if( this.getOficinas()!=null && !this.oficinas.isEmpty() ){
                    hayOficinas = Boolean.TRUE;
                    this.existenRegistros = Boolean.TRUE;
                }
                else{
                    super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                            "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
                }
            }
            return hayOficinas;
        } catch (Exception ex) {
            Logger.getLogger(ListadoRDController.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    
    }
    /**
     * Lógica de la fase seleccion de oficina.
     */
    private void etapaSeleccionOficina()
    {
        if( this.selectedOffice !=null ){
            this.oficinaSeleccionada = this.selectedOffice;
        }
        if(this.oficinaSeleccionada!=null)
        {
            this.selectedOffice = this.oficinaSeleccionada;
            this.setOffice(this.oficinaSeleccionada);
            if( this.generarListado() )
            {
                this.faseSeleccionOficinas = Boolean.FALSE;
                this.faseListadoReportes = Boolean.TRUE;
                
            }
            else{
                this.etapaFecha();
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                     "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
            }
        }
        else{
           super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                     "reporterd.error.seleccioneOficina", FacesMessage.SEVERITY_ERROR);
        }
    
    } 
   
    /**
     * Genera el listado de reportes de defunción de acuerdo a los parametros
     * especificados por el usuario.
     * @return Estado booleano que identifica si se encontraron registros
     * para los parametros especificados.
     */
    private boolean generarListado()
    {
        try {
            /**
             * Generar el listado a partir de la oficina seleccionada.
             */
            String codigoOficina;
            
            if(this.usuarioAdminCentral)
            {
                codigoOficina = this.oficinaSeleccionada.getCodOficina();
                
            }
            /**
             * Generar el listado a partir de la oficina del usuario en el
             * sistema.
             */
            else{
                codigoOficina = this.oficina.getCodOficina();
                
            }
            
            NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));
            
            JpaGenericController<Rd> daoRD = new JpaGenericController<Rd>(Rd.class);
            String  query = "SELECT * FROM RD r WHERE r.fechaYHoraGrabacion "
                    + "BETWEEN ADDDATE(:INICIO, INTERVAL -1 DAY)  "
                    + "AND ADDDATE(:FIN, INTERVAL 1 DAY) AND r.codOficina=:CODIGOOFOCINA ";
            
            Map<String,Object> map  = new HashMap<String,Object>();
            map.put( "INICIO",this.fechaInicial);
            map.put( "FIN",this.fechaFinal );
            map.put( "CODIGOOFOCINA",codigoOficina  );
            this.reportesDefuncion = daoRD.executeNativeQuery(query, true, map);
            
            if( this.reportesDefuncion!=null && !this.reportesDefuncion.isEmpty() )
            {
                
                for(Rd r: this.reportesDefuncion)
                {
                    r.setNumDocIdentidadFallecido(valNumDoc.restaurarNumDoc(r.getClaseDocIdentidadFallecido(), r.getNumDocIdentidadFallecido()));
                    r.setClaseDocIdentidadFallecido( this.getDocumento( r.getClaseDocIdentidadFallecido() ));
                }
            }
            /**
             * Ordeno el listado de reportes de defuncion por fecha y
             * hora de grabación.
             */
            Collections.sort(this.reportesDefuncion, new Comparator<Rd>() {
                @Override
                public int compare(Rd o1, Rd o2) {
                    if( o1.getFechaYHoraGrabacion()!=null&& o2.getFechaYHoraGrabacion()!=null){
                        return o1.getFechaYHoraGrabacion().compareTo(o2.getFechaYHoraGrabacion());
                    }
                    return -1;
                    
                }
            });
            return !this.reportesDefuncion.isEmpty();
        } catch (Exception ex) {
            Logger.getLogger(ListadoRDController.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }
  
    
    /**
     * Método que se encarga de validar la fecha inicial cuando
     * cambia el calendario.
     * 
     * @param event Evento generado al cambiar la fecha del calendario 
     */
    public void controladorFechaInicial(SelectEvent event){
        this.fechaInicial = (Date)(event.getObject());
        if( this.fechaInicial !=null && this.fechaFinal!=null ){
             int validador = UtilidadesFecha.getInstacia().validarFecha(fechaInicial, fechaFinal,1);
            this.mensajeFecha(validador);
        }
       
    }
    /**
     * Método que se encarga de validar la fecha final cuando
     * cambia el calendario.
     * 
     * @param event Evento generado al cambiar la fecha del calendario
    */
    public void controladorFechaFinal(SelectEvent event){
        this.fechaFinal = (Date)(event.getObject());
        if( this.fechaInicial !=null && this.fechaFinal!=null ){
            int validador = UtilidadesFecha.getInstacia().validarFecha(fechaInicial, fechaFinal,1);
            this.mensajeFecha(validador);
        }
    }
    /**
     * Este método se encarga de verificar que las fechas están dentro de un
     * período especificado.
     *
     * @param inicio fecha en la cual inicial el período a validar
     * @param fin fecha en la cual termina el período a validar
     * @param diferencia período de diferencia a validar.
     * 
     * @return Estado de la validación del período.
     */
    public int  validarFecha(Date inicio, Date fin,int diferencia ) {
        Date fecha = (Date) (inicio.clone());
        Calendar fechaMaxima = Calendar.getInstance();
        fechaMaxima.setTime(fecha);
        fechaMaxima.add(Calendar.MONTH, diferencia);
        
        Calendar cinicio = Calendar.getInstance();
        cinicio.setTime(inicio);
        Calendar cfin = Calendar.getInstance();
        cfin.setTime(fin);
        
       
        if( inicio.after(fin) ){
            return UtilidadesFecha.FECHA_POSTERIOR;
        }
        if( fin.after( fechaMaxima.getTime())){
             return  UtilidadesFecha.FECHA_PERIDO_INVALIDO;
        }
        if( inicio.before(fin) && fin.before(fechaMaxima.getTime()) && fin.after(inicio)  ){
            return UtilidadesFecha. FECHA_VALIDA;
        }
        if( cinicio.get(Calendar.MONTH)==cfin.get(Calendar.MONTH) && 
                cinicio.get(Calendar.YEAR)==cfin.get(Calendar.YEAR) 
                && cinicio.get(Calendar.DAY_OF_WEEK) == cfin.get(Calendar.DAY_OF_WEEK)){
             return UtilidadesFecha. FECHA_VALIDA;
        }
        return UtilidadesFecha.FECHA_PERIDO_INVALIDO;

    }
    
    /**
     * Método que se encarga de mostrar los mensajes adecuados cuando una fecha
     * no es valida.
     * @param validador Código generado al validar una fecha.
     */
    private void mensajeFecha(int validador )
    {
        switch(validador){
            case(UtilidadesFecha.FECHA_VALIDA):{
                break;
            }
            case(UtilidadesFecha.FECHA_POSTERIOR):{
                super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                     "reporterd.error.posterior", FacesMessage.SEVERITY_ERROR);
                break;
            }
            case(UtilidadesFecha.FECHA_PERIDO_INVALIDO):{
                super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                     "reporterd.error.unmes", FacesMessage.SEVERITY_ERROR);
               
                break;
            }
        }
    }
    
    /**
     * Método que se encarga de controlar el evento generado cuando el usuario
     * oprime el botón exportar.
     */
    public void etapaExportar() {
        if (this.formatoSeleccionado.equals("")) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporte.informe.error.seleccione", FacesMessage.SEVERITY_ERROR);
        } else  {
            if (this.office != null) {
                if (this.formatoSeleccionado.equals(ITEM_PDF)) {
                    this.exportarAPDF();
                }
                if (this.formatoSeleccionado.equals(ITEM_EXCEL)) {
                    this.exportarAExcel();
                }
            }
        }
    }
    
    /**
     * Método encargado de exportar el listado en formato pdf.
     */
    public void exportarAPDF() {
        this.exportar("ListadoRD.jasper", Exporter.TYPEEXPORT_PDF);
    }
    
    /**
     * Método encargado de exportar el listado en formato excel.
     */
    public void exportarAExcel() {
        this.exportar("ListadoRD.jasper", Exporter.TYPEEXPORT_EXCEL);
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
            parametros.put("fechaIncial", DateOperations.getFechaFormateada(this.fechaInicial, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            parametros.put("fechaFinal", DateOperations.getFechaFormateada(this.fechaFinal,DateOperations.DATE_FORMAT_DD_MM_YYYY));
            parametros.put("entidad", this.office.getDescripcion());
            parametros.put("tipo", this.office.getTipoOficina().getDescripcion());
            
            Exporter exporter = new Exporter(report, parametros, this.reportesDefuncion, NOMBRE_ARCHIVO_REPORTE);
            
            if (typeExport.equals(Exporter.TYPEEXPORT_PDF)) {
                exporter.exportarAPDF();
            }
            
            if (typeExport.equals(Exporter.TYPEEXPORT_EXCEL)) {
                exporter.exportarAExcel();
            }
            
            FacesContext.getCurrentInstance().responseComplete();
        } catch (Exception ex) {
            Logger.getLogger(ListadoRDController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    /**
     * Método que se encarga de retornar el tipo de particula de acuerdo
     * al código de este.
     * @param codigo Código de la partícula
     * @return Nombre de la partícula
     */
    public String getParticula(String codigo) {
        return this.particulas.get(codigo) != null ? this.particulas.get(codigo) : "";
    }
    /**
     * Método que se encarga de obtener el nombre del tipo de documento.
     * @param tipoDocumento Abreviatura del tipo de documento.
     * @return Nombre del tipo de documento.
     */
    public String getDocumento(String tipoDocumento)
    {
        return this.documentos.get(tipoDocumento) !=null ? this.documentos.get(tipoDocumento) : "";
    }
    /**
    * Método que se encarga de retornar el nombre del genero de acuerdo al
    * código de este.
    * 
     * @param codigo Código del género.
     * @return Nombre del género
    */
    public String getGenero(String codigo )
    {
        if( this.generos.get(codigo) != null ){
            String genero = String.valueOf(this.generos.get(codigo)).toLowerCase();
            String primera = genero.substring(0,1).toUpperCase();
            genero = genero.substring(1,genero.length() );
            return primera+genero;
        }
        return "";
    }
    /**
     * Método que se encarga de aplicar el formato dd/mm/yyyy en las 
     * fechas que se muestran en el listado.
     * @param fecha Fecha a la cual aplicar el formato.
     * @return Fecha con el formato dd/mm/yyy
     */
    public String getFormatoFecha(Date fecha )
    {
        if( fecha!=null ){
             return DateOperations.getFechaFormateada(fecha, DateOperations.DATE_FORMAT_DD_MM_YYYY);
        }
        else return "";
       
    }
    /**
     * Método que se encarga de aplicar el formato HH:mm  en las 
     * horas que se muestran en el listado.
     * @param fecha Fecha de la cual obtener la hora
     * @return Hora 
     */
    public String getHoraDefuncion(Date fecha){
        return fecha!=null ? DateOperations.getFechaFormateada(fecha, DateOperations.DATE_FORMAT_HHMMAA) : "";
    }
    
    /**
     * Obtiene el nombre de la diligencia de acuerdo al código de esta.
     * @param codigo Código de la diligencia
     * @return Nombre de la diligencia
     */
    public String getDiligencia(String codigo ){
        return this.diligencias.get(codigo) !=null ? this.diligencias.get(codigo) : "";
        
    }
    /**
     * Retorna la oficina asociada al usuario.
     * @return {@link #oficina}
     */
    public Oficina getOficina() {
        return oficina;
    }

    /**
     * Establece la oficina a la que pertenece el usuario que se encuentra en
     * el sistema.
     * @param oficina Información de la oficina
     */
    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }
    /**
     * Retorna si el usuario es un administrador central.
     * @return {@link #usuarioAdminCentral}
     */
    public boolean isUsuarioAdminCentral() {
        return usuarioAdminCentral;
    }

    /**
     * Establece si el usuario es un usuario es un administrador central
     * @param usuarioValido Valor booleano que valida o no que el usuario en el 
     * sistema sea un administrador central.
     */
    public void setUsuarioAdminCentral(boolean usuarioValido) {
        this.usuarioAdminCentral = usuarioValido;
    }
    /**
     * Obtiene  la nueva fecha inicial del calendario
     * mostrado al usuario para listar las oficinas.
     * @return Fecha inicial.
     */
    public Date getFechaInicial() {
        return fechaInicial;
    }

    /**
     * Establece  la nueva fecha Final  del calendario
     * mostrado al usuario para listar las oficinas.
     * @param fechaInicial nueva fecha final.
     */
    public void setFechaInicial(Date fechaInicial) {
        this.fechaInicial = fechaInicial;
    }

    /**
     * Obtiene  la nueva fecha inicial del calendario
     * mostrado al usuario para listar las oficinas.
     * @return Fecha final.
     */
    public Date getFechaFinal() {
        return fechaFinal;
    }

    /**
     * Establece  la nueva fecha final  del calendario
     * mostrado al usuario para listar las oficinas.
     * @param fechaFinal nueva fecha final.
     */
    public void setFechaFinal(Date fechaFinal) {
        this.fechaFinal = fechaFinal;
    }


    /**
     * Retorna el estado actual de fase fechas , si el usuario se 
     * encuentra en esta etapa el valor será true de lo contrario será false.
     * @return {@link #faseFechas}
     */
    public boolean isFaseFechas() {
        return faseFechas;
    }

    /**
     * Establece si el usuario se encuentra en la fase fechas
     * @param faseFechas Valor booleano que permite identificar si el usuario
     * esta en esta etapa.
     */
    public void setFaseFechas(boolean faseFechas) {
        this.faseFechas = faseFechas;
    }
    /**
     * Obtiene la fecha actual del sistema para validar la fecha máxima que
     * pueden mostrar los calendarios.
     * @return Fecha actual del sistema.
     */
    public Date getFechaActual() {
        return fechaActual;
    }

    /**
     * Establece la fecha actual del sistema para validar la fecha máxima que
     * pueden mostrar los calendarios.
     * @param fechaActual nueva Fecha.
     */
    public void setFechaActual(Date fechaActual) {
        this.fechaActual = fechaActual;
    }

    /**
     * Retorna si el usuario se encuentra en la fase de listado de reportes
     * de defunción.
     * @return {@link #faseListadoReportes}
     */
    public boolean isFaseListadoReportes() {
        return faseListadoReportes;
    }

    /**
     * Establece si el usuario se encuentra en la fase de listado de reportes
     * de defunción.
     * @param faseListadoReportes Valor booleano que permite identificar si 
     * el usuario se encuentra en esta fase o no.
     */
    public void setFaseListadoReportes(boolean faseListadoReportes) {
        this.faseListadoReportes = faseListadoReportes;
    }
    /**
     * Obtiene las oficinas que están asociadas a los reportes de defunción.
     * @return Lista de oficinas
     */
    public List<Oficina> getOficinas() {
        return oficinas;
    }

    /**
     * Establece las oficinas que están asociadas a los reportes de defunción.
     * @param oficinas nueva lista de oficinas.
     */
    public void setOficinas(List<Oficina> oficinas) {
        this.oficinas = oficinas;
        
    }
    /**
     * Obtiene el estado de la existencia de registros a mostrar en las 
     * diferentes etapas a las cuales accede el usuario. 
     * @return Estado actual de la existencia de registros. 
     */
    public boolean isExistenRegistros() {
        return existenRegistros;
    }

    /**
     * Establece el estado de la existencia de registros a mostrar a los usuarios 
     * en las diferentes etapas  a las cuales accede el usuario. 
     * @param existenRegistros Estado nuevo que establece si hay registros o no. 
     */
    public void setExistenRegistros(boolean existenRegistros) {
        this.existenRegistros = existenRegistros;
    }

    /**
     * Retorna el estado actual de la variable booleana que permite conocer 
     * si el usuario se encuentra en la fase de selección de oficinas, si es así
     * entonces el valor será true de lo contrario será false
     * @return {@link #faseSeleccionOficinas}
     */
    public boolean isFaseSeleccionOficinas() {
        return faseSeleccionOficinas;
    }

    /**
     * Establece si el usuario se encuentra en la fase de selección de oficinas.
     * @param faseSeleccionOficinas Variable booleana que le permite saber 
     * al sistema si el usuario esta o no en esta etapa.
     */
    public void setFaseSeleccionOficinas(boolean faseSeleccionOficinas) {
        this.faseSeleccionOficinas = faseSeleccionOficinas;
    }
    
    /**
     * Obtiene la cantidad de registros que puede mostrar una tabla en la vista
     * de tal manera que se crea una pagina de acuerdo a la cantidad especificada.
     * @return Número de filas por página.
     */
    public int getNUMERO_REGISTROS_PAGINADOR() {
        return NUMERO_REGISTROS_PAGINADOR;
    }

    /**
     * Establece  la cantidad de registros que puede mostrar una tabla en la vista
     * de tal manera que se crea una página de acuerdo a la cantidad especificada.
     * @param NUMERO_REGISTROS_PAGINADOR Número de registros por página.
     */
    public void setNUMERO_REGISTROS_PAGINADOR(int NUMERO_REGISTROS_PAGINADOR) {
        this.NUMERO_REGISTROS_PAGINADOR = NUMERO_REGISTROS_PAGINADOR;
    }
    /**
     * Obtiene la oficina seleccionada por el usuario para mostrar en detalle 
     * el reporte de defunción generada para esta.
     * @return {@link #oficinaSeleccionada}
     */
    public Oficina getOficinaSeleccionada() {
        return oficinaSeleccionada;
    }

    /**
     * Establece la oficina seleccionada por el usuario para mostrar en detalle 
     * el reporte de defunción generada para esta.
     * @param oficinaSeleccionada oficina seleccionada.
     */
    public void setOficinaSeleccionada(Oficina oficinaSeleccionada) {
        this.oficinaSeleccionada = oficinaSeleccionada;
    }

    /**
     * Obtiene la lista de reportes de defunción que cumplen con los parámetros 
     * especificados por el usuario.
     * @return {@link #reportesDefuncion}
     */
    public List<Rd> getReportesDefuncion() {
        return reportesDefuncion;
    }

    /**
     * Establece los reportes de defunción que se van a mostrar en el listado
     * @param reportesDefuncion Lista con los reportes de defunción que cumplen
     * con los parámetros especificados por el usuario.
     */
    public void setReportesDefuncion(List<Rd> reportesDefuncion) {
        this.reportesDefuncion = reportesDefuncion;
    }

    /**
     * Retorna el reporte de defunción seleccionado por el usuario del cual se 
     * va a obtener el detalle.
     * @return {@link #reporteDefuncionSeleccionado}
     */
    public Rd getReporteDefuncionSeleccionado() {
        return reporteDefuncionSeleccionado;
    }

    /**
     * Establece el reporte de defunción del cual se va a obtener el detalle.
     * @param reporteDefuncionSeleccionado Reporte de defunción seleccionado
     * en la tabla de estadísticos.
     */
    public void setReporteDefuncionSeleccionado(Rd reporteDefuncionSeleccionado) {
        this.reporteDefuncionSeleccionado = reporteDefuncionSeleccionado;
    }

    /**Retorna el valor actual de la fase consulta detallada. Si el usuario 
     * se encuentra en esta etapa el valor será true de lo contrario será false.
     * @return {@link #formatoSeleccionado}
     */
    public boolean isFaseConsultaDetallada() {
        return faseConsultaDetallada;
    }

    /**
     * Establece si el usuario se encuentra en la fase en la que se muestra el
     * detalle de la entidad.
     * @param faseConsultaDetallada Variable booleana que permite establecer al 
     * sistema si se debe mostrar los formularios de consulta detallada.
     */
    public void setFaseConsultaDetallada(boolean faseConsultaDetallada) {
        this.faseConsultaDetallada = faseConsultaDetallada;
    }

    /**
     * Lista con las oficinas que se han encontrado de acuerdo al filtro que
     * el usuario ha aplicado para buscar una oficina.
     * @return {@link #oficinasFiltradas}
     */
    public List<Oficina> getOficinasFiltradas() {
        return oficinasFiltradas;
    }

    /**
     * Establece la lista de las oficinas filtradas
     * @param oficinasFiltradas Lista de las oficinas que concuerdan con el filtro
     * aplicado por el usuario.
     */
    public void setOficinasFiltradas(List<Oficina> oficinasFiltradas) {
        this.oficinasFiltradas = oficinasFiltradas;
    }
     /**
     * Retorna el nombre del formato seleccionado para exportar el estadístico.
     * @return {@link #formatoSeleccionado}
     */
    public String getFormatoSeleccionado() {
        return formatoSeleccionado;
    }

    /**
     * Establece el formato que el usuario selecciono para exportar el estadístico.
     * @param formatoSeleccionado Nombre del formato seleccionado por el usuario.
     */
    public void setFormatoSeleccionado(String formatoSeleccionado) {
        this.formatoSeleccionado = formatoSeleccionado;
    }
    /**
     * Retorna la oficina asociada al usuario. 
     * @return {@link #office}
     */
    public Oficina getOffice() {
        return office;
    }

    /**
     * Establece la oficina a la que pertenece el usuario en el sistema
     * @param office Oficina a la que  pertenece el usuario.
     */
    public void setOffice(Oficina office) {
        this.office = office;
    }

    /**
     * Retorna la lista de registros Rd filtrados por  nombres, apellidos
     * según lo indique el usuario.
     * @return {@link #reportesFiltrados}
     */
    public List<Rd> getReportesFiltrados() {
        return reportesFiltrados;
    }
    /**
     * Establece la lista de registros Rd encontrados por nombres, apellidos
     * segundo lo indique el usuario.
     * @param reportesFiltrados Resultados del filtro aplicado.
     */
    public void setReportesFiltrados(List<Rd> reportesFiltrados) {
        this.reportesFiltrados = reportesFiltrados;
    }
    /**
     * Retorna la fecha mínima que se debe mostrar en los calendarios.
     * @return {@link #minDate}
     */
    public Date getMinDate() {
        return minDate;
    }
    /**
     * Establece la fecha mínima que se debe mostrar en los calendarios.
     * @param minDate Fecha límite  inferior.
     */
    public void setMinDate(Date minDate) {
        this.minDate = minDate;
    } 
    
    /**
     * Retorna la descripción del tipo de documento antecedete del reporte de defunción seleccionado.
     * @return {@link #documentoAntecendete}.
     */
    public String getDocumentoAntecendete() {
        return documentoAntecendete;
    }
}
