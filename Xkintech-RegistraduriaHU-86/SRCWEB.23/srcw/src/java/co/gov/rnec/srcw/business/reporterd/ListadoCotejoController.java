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
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.ani.Usuario;
import co.gov.rnec.srcw.utilities.AdminValidator;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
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
 * Clase que se encarga de mostrar de controlar  el listado cotejo.
 * 
 * @author Cristian Camilo chaparro 
 */
@ManagedBean
@ViewScoped
public class ListadoCotejoController extends AbstractCtrl implements Serializable {
    /**
     * Boundle para obtener los mensajes predeterminados.
    */
    private ResourceBundle mensajes;
    /**
     *Variable que permite identificar al controlador que el usuario se encuentra
     *en la etapa para seleccionar las fechas y mostrar las oficinas a las cuales
     * corresponeden la consulta.
     */
    private boolean faseFecha = Boolean.TRUE;
    /**
     * Variable que permite identificar al controlador que el usuario se 
     * encuentra en donde se muestran las oficinas para aplicar filtro por 
     * oficina seleccionada.
     */
    private boolean  faseSeleccionOficina = Boolean.FALSE; 
    /**
     * Variable que permite identificar al controlador que el usuario se 
     * encuentra en el listado de resultados de cotejo, para reportes de 
     * defunción.
     */
    private boolean faseResultadosCotejo  = Boolean.FALSE;
    /**
     * Variable que permite identificar al controlador que el usuario se 
     * encunetra en la etapa de selcción de registros para cotejo manual.
     */
    private Boolean faseCotejoManual;
    /**
     * Variable que controla el calendario para la fecha inicial que se muestra 
     * en la etapa para listar las oficinas que pertenecen a la tabla RD.
     */
    private Date fechaInicial;
     /**
     * Variable que controla el calendario para la fecha final  que se muestra 
     * en la etapa para listar las oficinas que pertenecen a la tabla RD.
     */
    private Date fechaFinal;
    
    /**
     * Fase actual en la que se encuentra el usuario.
     */
    private int fase;
    /**
     * Variable que indica que el usuario se enecuentra en la 
     * fase de selección de fechas para listar las oficinas de la tabla RD.
     */
    private static final int FASE_FECHA = 0;
   /**
     * Variable que indica que el usuario se enecuentra en la 
     * fase de selección de oficinas  para mostrar información detallada de los
     * reportes de defunción emitidos por dicha oficina.
     */
    private static final int FASE_SELECCION_OFICINA = 1;     
    /**
     * Oficinas que se se muestran al usuario en la fase mostrar oficinas 
     * para su posterior filtro. 
     */
    private List<Oficina> oficinas;
    
    /**
     * Número de filas por tabla a mostrar  para configurar el paginador
     * de la tabla a mostrar.
     */
    private  int  NUMERO_REGISTROS_PAGINADOR; 
    /**
     * Valor que se le asignará al  campo  tablaEncuentroCotejo cuando se 
     * realice el cotejo manual.
     */
    private static String COTEJAR_COTEJO_MANUAL;
    /**
     * Fecha máxima que puede mostrar los calendarios.
     */
    private  Date fechaActual = new Date(); 
    
    /**
     * Variable que permite verificar si las consultas realizadas por los usuarios
     * generar registros.
     */
    private boolean existenRegistros = Boolean.FALSE;
    
    /**
     * Oficina seleccionada por el usuario.
     */
    private Oficina oficinaSeleccionada;
    /**
     * Listado de reportes de defunciones generda a partir de la 
     * oficina seleccionada.
     */
    private List<Rd> reportesDefuncion;
    /**
     * Listado de reportes de defunciones que no tienen asignado la fecha
     * de cotejo.
     */
    private List<Rd> reportesDefuncionSinCotejo;
    
     /**
     * Usuario actual en el sistema. 
     */
    private Usuario usuario;
    /**
     */
    private boolean usuarioValido = Boolean.FALSE;
    /**
     * Formato seleccionado por el usuario cuando va a exportar
     * el listado.
     */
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
     * Fecha minima que debe mostrar los calendarios para realizar aplicar 
     * los filtros especificados.
     */
    private Date minDate;
    /**
     * Lista de las oficinas filtradas por nombre.
     */
    private List<Oficina> oficinasFiltradas;
    /**
     * Lista de los regisros Rd filtrados por el primer nombre.
     */
    private List<Oficina> filtrosRD;
    /**
     * Oficina seleccionada por el usuario.
     */
    private Oficina selecctedOffice;
    /**
     * Listaa de registros Rd seleccionados por el usuario para aplicar cotejo
     * manual.
     */
    private List<Rd> registroACotejar;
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
     * Validación de formatos de documentos
     */
    private NumDocValidations valNumDoc;
    /**
     * PostContructor del controlador ListadoCotejo.
     */
    @PostConstruct
    public void inicializar() {
        this.init();
        
        valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));
        
        AdminValidator adminValidator = new AdminValidator();
        
        if (adminValidator.isAdministradorCentral()) {
            this.setOficinas(new ArrayList<Oficina>());
            this.reportesDefuncion = new ArrayList<Rd>();
            this.usuarioValido = Boolean.TRUE;
            
            if (!this.inicializarFechas()) {
                this.faseFecha = Boolean.FALSE;
                super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                        "certificacionese.error.informacion", FacesMessage.SEVERITY_ERROR ); 
            }
        } else {
              super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                      "reporterd.error.esAdministradorCetral", FacesMessage.SEVERITY_ERROR ); 
        }
        
        this.cargarMensajes();
    }
    
    /**
     * Método que se encarga de carar elementos del sistema necesarios para el 
     * correcto funciomiento.
     */
    private void init() {
        this.generos = new HashMap<String,String>();
        this.particulas = new HashMap<String,String>();
        this.documentos = new HashMap<String,String>();
        
        JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
        List<Sexo> listaGeneros = daoSexo.findEntities();
        
        if (listaGeneros != null && !listaGeneros.isEmpty()) {
            for(Sexo s:listaGeneros) {
                String descripcion = s.getCodSexo().equalsIgnoreCase("0") ? "" : s.getDescripcion();
                this.generos.put(String.valueOf(s.getCodSexo()), descripcion);
            }
        }
        
        JpaGenericController<Particula> daoParticula = new JpaGenericController<Particula>(Particula.class);
        
        List<Particula> listaParticulas = daoParticula.findEntities();
        
        if (listaParticulas !=null && !listaParticulas.isEmpty()) {
            for (Particula p : listaParticulas) {
                String descripcion = p.getPARId() == 0 ? "" : p.getPARDescr();
                this.particulas.put(String.valueOf(p.getPARId()), descripcion);
            }
        }
        
        JpaGenericController<ClaseDoc> daoDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
        List<ClaseDoc> listaDocumentos = daoDoc.findEntities();
        
        if (listaDocumentos != null && !listaDocumentos.isEmpty()) {
            for(ClaseDoc c: listaDocumentos) {
                this.documentos.put(c.getClaseDoc(), c.getDescripcion()); 
            }
        }
    }
    
    /**
     * Método que se encarga de inicializar las fechas que presenta el sistema.
     * @return Variable booleana indicando si se pudo inicializar las fechas 
     * del sistema.
     */
    private boolean inicializarFechas() {
        JpaGenericController<Rd> dao = 
                new JpaGenericController<Rd>(Rd.class);
        
         this.minDate = (Date) dao.findAttribute("Rd.findByPeriodoGrabacionMinimo", null);
        
        return this.minDate != null;
    }
    
    /**
     * Método que se encarga de cargar mensajes los mensajes
     * predeterminados del sistema y valores de configuraciónn. 
    */
    private void cargarMensajes() {
        Locale currentLocale = new Locale("ES");
       
        this.mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        COTEJAR_COTEJO_MANUAL = this.mensajes.getString("reporterd.listadocotejo.rd.tablaEncuentroCotejo");
        ITEM_PDF = this.mensajes.getString("reporte.item.pdf");
        ITEM_EXCEL = this.mensajes.getString("reporte.item.excel");
        ResourceBundle configuracion = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig", currentLocale);

        String numeroRegistros = configuracion.getString("tabla.filas");
        numeroRegistros = numeroRegistros.replaceAll(" ", "");
        this.setNUMERO_REGISTROS_PAGINADOR(Integer.parseInt(numeroRegistros));
    }
    
    /**
     * Método que se encarga de ejecutar el ciclo de vida 
     * de la vista listadoCotejo.
     */
    public void ejecutar() {
        if (this.faseFecha && !this.isFaseSeleccionOficina()){
            this.fase = FASE_FECHA;
        }
        
        if (this.isFaseSeleccionOficina() && !this.faseFecha){
            this.fase = FASE_SELECCION_OFICINA;
        }
        
        switch (this.fase) {
            case FASE_FECHA: {
                this.etapaFecha();
                break;
            }
            case FASE_SELECCION_OFICINA: {
                this.etapaSeleccionOficina();
                break;
            }
        }
    
    }
    
    /**
     * Etapa que se encarga de realizar el cotejo manual evaluando los posibles
     * casos de validación.
     */
    public void etapaCotejar() {
        if (this.oficinaSeleccionada == null && this.selecctedOffice != null) {
            this.oficinaSeleccionada = this.selecctedOffice;
        }
        
        if (this.seleccionarRegistosACotejar()) {
            this.faseResultadosCotejo = Boolean.FALSE;
            this.faseCotejoManual = Boolean.TRUE; 
        } else {
            this.existenRegistros = Boolean.FALSE;
            this.faseResultadosCotejo = Boolean.TRUE;
            this.etapaSeleccionOficina();
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                     "reporterd.info.noRegistroACotejar", FacesMessage.SEVERITY_INFO );
        }
    }
    
    /**
     * Función que se encarga de crear una lista de reportes de 
     * defunción donde la fecha y hora de cotejo no ha sido asignadas.
     * @return variable que indica se creo correctamente la lista.
     */
    private boolean seleccionarRegistosACotejar() {
        this.reportesDefuncionSinCotejo = new ArrayList<Rd>();
        
        for (Rd reporte :this.reportesDefuncion ) {
            if (reporte.getFechaYHoraCotejo() == null) {
                reporte.setNumDocIdentidadFallecido(valNumDoc.restaurarNumDoc(reporte.getClaseDocIdentidadFallecido(), reporte.getNumDocIdentidadFallecido()));
                this.reportesDefuncionSinCotejo.add(reporte);
            }
        }
        
        return !this.reportesDefuncionSinCotejo.isEmpty();
    }
    /**
     * Función que permite retorna de la fase cotejo manual  a la 
     * fase en que se muestran los resultados de cotejo, para reportes de defunción.
     */
    public void retornar() {
        this.faseCotejoManual = Boolean.FALSE;
        this.etapaSeleccionOficina();
    }
    
    /**
     * Lógica de la fase cotejo en donde se valida que se realice correctamente. 
     */
    public void cotejar() {
        if (this.oficinaSeleccionada == null && this.selecctedOffice != null) {
            this.oficinaSeleccionada = this.selecctedOffice;
        }
        
        if (this.registroACotejar != null && !this.registroACotejar.isEmpty()) {
            if (this.realizarCotejo()) {
                this.faseCotejoManual = Boolean.FALSE;
                this.etapaSeleccionOficina();
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporterd.info.cotejoExitoso", FacesMessage.SEVERITY_INFO );
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporterd.error.seleccioneRegistrosACotejar", FacesMessage.SEVERITY_ERROR );
        }
    }
    
    /**
     * Lógica que se encarga de cotejar manualemete los reportes de defunción 
     * que han sido seleccionados por  el usuario. 
     * @return Estado de el cotejo manual, si se realizo correctamente retorna True.
     */
    private boolean realizarCotejo() {
        int totalCotejado = 0;
        
        for (Rd reporte: this.registroACotejar) {
            try {
                JpaGenericController<Rd> daoRD = new JpaGenericController<Rd>(Rd.class);
                reporte.setNumDocIdentidadFallecido(valNumDoc.completarNumDoc(reporte.getClaseDocIdentidadFallecido(), reporte.getNumDocIdentidadFallecido()));
                reporte.setClaseDocIdentidadFallecido(this.getAVDocumento(reporte.getClaseDocIdentidadFallecido()));
                reporte.setTablaEncuentroCotejo(COTEJAR_COTEJO_MANUAL);
                reporte.setFechaYHoraCotejo(new Date());
                daoRD.edit(reporte);
                totalCotejado ++;
            } catch (Exception ex) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                         "reporterd.error.cotejo.manual", FacesMessage.SEVERITY_ERROR,
                         ex.getMessage());
                
                Logger.getLogger(ListadoCotejoController.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }
        }
        
        if (totalCotejado == 0 && this.registroACotejar != null && !this.registroACotejar.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporterd.error.cotejo.manual.no", FacesMessage.SEVERITY_ERROR);
        }
        
        return totalCotejado > 0;
    }
    
    /**
     * Lógica de la fase seleccion de oficina.
     */
    private void etapaSeleccionOficina() {
        if (this.selecctedOffice != null) {
            this.oficinaSeleccionada = this.selecctedOffice;
        }
        
        if (this.oficinaSeleccionada != null) {
            this.selecctedOffice = this.oficinaSeleccionada;
            if (this.mostrarReporteDefuncion()) {
                this.setFaseSeleccionOficina((boolean) Boolean.FALSE);
                this.setFaseResultadosCotejo((boolean) Boolean.TRUE);
              
            } else {
                this.etapaFecha();
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporterd.error.seleccioneOficina", FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Método que se encarga de listar los resultados de cotejo para reportes 
     * de defunción.
     * @return Validación de que el método se ejecuto correctamente. 
     */
    public boolean mostrarReporteDefuncion() {
        if (this.selecctedOffice == null) {
            return false;
        } else {
            try {
                JpaGenericController<Rd> daoRD = new JpaGenericController<Rd>(Rd.class);
                String query = "SELECT * FROM RD r WHERE r.fechaYHoraGrabacion "
                        + "BETWEEN ADDDATE(:INICIO, INTERVAL -1 DAY)  "
                        + "AND ADDDATE(:FIN, INTERVAL 1 DAY) AND r.codOficina=:CODIGOOFOCINA ";
                Map<String,Object> map  = new HashMap<String,Object>();
                map.put( "INICIO",this.fechaInicial);
                map.put( "FIN",this.fechaFinal );
                map.put( "CODIGOOFOCINA",this.selecctedOffice.getCodOficina()  );
                
                this.reportesDefuncion = daoRD.executeNativeQuery(query, true, map);
                
                if (this.reportesDefuncion != null && !this.reportesDefuncion.isEmpty()) {
                    for (Rd r: this.reportesDefuncion) {
                        r.setNumDocIdentidadFallecido(valNumDoc.restaurarNumDoc(r.getClaseDocIdentidadFallecido(), r.getNumDocIdentidadFallecido()));
                        r.setClaseDocIdentidadFallecido(this.getDocumento(r.getClaseDocIdentidadFallecido()));
                    }
                    
                    this.existenRegistros = Boolean.TRUE;
                    return true;
                }
            } catch (Exception ex) {
                Logger.getLogger(ListadoCotejoController.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }
        }
        
        return false;
    }
    
    /**
     * Lógica de la etapa fecha.
     */
    private void  etapaFecha()
    {
       if( this.fechaInicial != null && this.fechaFinal != null ) 
       {
           int validador = this.
                    validarFecha(this.fechaInicial, this.fechaFinal, 1);
            switch(validador)
            {
                case(UtilidadesFecha.FECHA_VALIDA):{
                    if(this.mostrarOficinas())
                    {
                        this.faseFecha= Boolean.FALSE;
                        this.setFaseSeleccionOficina((boolean) Boolean.TRUE);
                    }
                    else{
                        this.faseFecha= Boolean.TRUE;
                        this.setFaseSeleccionOficina((boolean) Boolean.FALSE);
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                          "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
                    }
                    break;
                }
                case(UtilidadesFecha.FECHA_POSTERIOR):{
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                          "reporterd.error.posterior", FacesMessage.SEVERITY_ERROR);
                    break;
                }
                case(UtilidadesFecha.FECHA_PERIDO_INVALIDO):{
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                          "reporterd.error.unmes", FacesMessage.SEVERITY_ERROR);
                    break;
                }
            }
       }
       else{
           if( this.fechaInicial == null )
           {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                          "reporterd.error.seleccioneFechaInicial", FacesMessage.SEVERITY_ERROR);
           }
           if( this.fechaFinal == null )
           {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                          "reporterd.error.seleccioneFechaFinal", FacesMessage.SEVERITY_ERROR);
           }
       }
    }
    /**
     * Este método se encarga de verificar que las fechas estén dentro de un
     * período especificado.
     *
     * @param inicio fecha en la cual inicial el período a validar
     * @param fin fecha en la cual termina el período a validar
     * @param diferencia período de diferencia a validar.
     * 
     * @return Estado de la validación del período.
     */
     public int validarFecha(Date inicio, Date fin,int diferencia ) {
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
     * Método que se encarga de crear una lista de oficinas de acuerdo a los filtros
     * de fechas seleccionadas por el usuario.
     * @return Valida que se haya creado la lista de oficinas.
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
            
            List<Rd> listaRD = daoRD.executeNativeQuery(query,true,map);
            
            if (listaRD!=null && !listaRD.isEmpty() )
            {
                Map<String,Oficina> oficinasSinRepeticion =
                        new HashMap<String,Oficina>();
                JpaGenericController<Oficina> daoOficina =
                        new JpaGenericController<Oficina>(Oficina.class);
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
                        Oficina office = temporal.get(0);
                        oficinasSinRepeticion.put(office.getCodOficina(),office);
                    }
                    
                }
                if( !oficinasSinRepeticion.isEmpty()) 
                {
                    for (String clave : oficinasSinRepeticion.keySet()) {
                        Oficina oficina =(Oficina)oficinasSinRepeticion.get(clave);
                        this.oficinas.add(oficina);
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
            Logger.getLogger(ListadoCotejoController.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    
    }
   
    /**
     * Método que se encarga de validar la fecha inicial cuando
     * cambia el calendario.
     * 
     * @param event Evento generado al cambiar la fecha del calendario 
     */
    public void controladorFechaInicial(SelectEvent event) {
        this.fechaInicial = (Date)(event.getObject());
        if (this.fechaInicial != null && this.fechaFinal != null) {
             int validador = this.validarFecha(fechaInicial, fechaFinal, 1);
            this.mensajeFecha(validador);
        }
    }
    
    /**
     * Método que se encarga de validar la fecha final cuando
     * cambia el calendario.
     * 
     * @param event Evento generado al cambiar la fecha del calendario
    */
    public void controladorFechaFinal(SelectEvent event) {
        this.fechaFinal = (Date)(event.getObject());
        if (this.fechaInicial != null && this.fechaFinal != null) {
            int validador = this.validarFecha(fechaInicial, fechaFinal,1);
            this.mensajeFecha(validador);
        }
    }
    
    /**
     * Método que se encarga de mostrar los mensajes adecuados cuando una fecha
     * no es valida.
     */
    private void mensajeFecha(int validador ){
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
     * Etapa que se encarga de realizar la exportación del listado.
     */
    public void etapaExportar() {
        if (this.formatoSeleccionado.equals("")) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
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
     * Método encargado de controlar el evento del botón exportar a pdf.
     */
    public void exportarAPDF() {
        this.exportar("ListadoCotejo.jasper", Exporter.TYPEEXPORT_PDF);
    }
    
    /**
     * Método encargado de controlar el evento del botón exportar a Excel.
     */
    public void exportarAExcel() {
        this.exportar("ListadoCotejo.jasper", Exporter.TYPEEXPORT_EXCEL);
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
            parametros.put("entidad",this.selecctedOffice.getDescripcion());
            parametros.put("tipo",this.selecctedOffice.getTipoOficina().getDescripcion());
            
            Exporter exporter = new Exporter(report, parametros, this.reportesDefuncion, NOMBRE_ARCHIVO_REPORTE);
            
            if (typeExport.equals(Exporter.TYPEEXPORT_PDF)) {
                exporter.exportarAPDF();
            }
            
            if (typeExport.equals(Exporter.TYPEEXPORT_EXCEL)) {
                exporter.exportarAExcel();
            }
            
            FacesContext.getCurrentInstance().responseComplete();
        } catch (Exception ex) {
            Logger.getLogger(ListadoCotejoController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

   /**
    * Método que se encarga de retornar el nombre del genero de acuerdo al
    * código de este.
    * 
     * @param codigo Código del genero.
     * @return Nombre del género
    */
    public String getGenero(String codigo) {
        if (this.generos.get(codigo) != null) {
            String genero = String.valueOf(this.generos.get(codigo)).toLowerCase();
            String primera = genero.substring(0, 1).toUpperCase();
            genero = genero.substring(1, genero.length() );
            return primera+genero;
        }
        return "";
    }
    /**
     * Método que se encarga de retornar el tipo de partícula de acuerdo
     * al código de este.
     * @param codigo Código de la partícula a consultar.
     * @return Nombre de la partícula
     */
    public String getParticula(String codigo )
    {
        return this.particulas.get(codigo) !=null ? this.particulas.get(codigo) : "";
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
     * Método que se encarga de obtener la abreviatura del nombre de un documento.
     * @param documento Nombre del documento
     * @reutrn Iniciales del nombre del documento
     */
    private String getAVDocumento(String documento)
    {
        if( this.documentos.containsValue(documento)){
            for (Entry<String, String> entry : this.documentos.entrySet()) {
                if (entry.getValue().equals(documento)) {
                    return entry.getKey();
                }
            }
        }
        return "";
    }
    /**
     * Método que se encarga de retornar una fecha en formato dd/MM/yyyy.
     * 
     * @param fecha Objeto tipo Date en formato 
     * @return Fecha formateada 
     */
    public String getFormatoFecha(Date fecha)
    {
        return fecha!=null ? DateOperations.getFechaFormateada(fecha, DateOperations.DATE_FORMAT_DD_MM_YYYY) : "" ;
    }
   
    
    /**
     * Obtiene el estado en que se encuentra la fase fecha, si el 
     * usuario se encuentra seleccionado fecha inicial y final para listar
     * oficinas de la tabla RD, esta variable tendrá un estado TRUE, de lo 
     * contrario será FALSE.
     * @return Estado actual en que se encuentra  la fase fecha. 
     */
    public boolean isFaseFecha() {
        return faseFecha;
    }

    /**
     * Establece el estado en que se encuentra la fase fecha, si el 
     * usuario se encuentra seleccionado fecha inicial y final para listar
     * oficinas de la tabla RD, esta variable tendrá un estado TRUE, de lo 
     * contrario será FALSE.
     * @param faseFecha nuevo estado de la fase Fecha 
     */
    public void setFaseFecha(boolean faseFecha) {
        this.faseFecha = faseFecha;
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
     * Obtiene el estado actual para la fase mostrar oficinas, si el usuario
     * se encuentra en esta fase el estado será True, de lo contrario será False.
     *
     * @return Estado actual de la fase Mostrar oficinas.
     */
    public boolean isFaseMostrarOficinas() {
        return isFaseSeleccionOficina();
    }

    /**
     * Establece un nuevo estado para la fase mostrar oficinas, si el usuario
     * se encuentra en esta fase el estado será True, de lo contrario será False.
     * @param faseMostrarOficinas nuevo estado de la fase.
     */
    public void setFaseMostrarOficinas(boolean faseMostrarOficinas) {
        this.setFaseSeleccionOficina(faseMostrarOficinas);
    }

    /**
     * Obtiene la cantidad de registros que puede mostrar una tabla en la vista
     * de tal manera que se crea una pagina de acuerdo a la cantidad especificada.
     * @return Número de filas por pagina.
     */
    public int getNUMERO_REGISTROS_PAGINADOR() {
        return NUMERO_REGISTROS_PAGINADOR;
    }

    /**
     * Establece  la cantidad de registros que puede mostrar una tabla en la vista
     * de tal manera que se crea una pagina de acuerdo a la cantidad especificada.
     * @param NUMERO_REGISTROS_PAGINADOR Número de registros por página.
     */
    public void setNUMERO_REGISTROS_PAGINADOR(int NUMERO_REGISTROS_PAGINADOR) {
        this.NUMERO_REGISTROS_PAGINADOR = NUMERO_REGISTROS_PAGINADOR;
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
     * Obtiene el estado actual de la fase selección de oficina si el usuario
     * se encuentra en esta etapa el valor será TRUE, de lo contrario será FALSE.
     * @return Estado actual de la fase selección de oficina.
     */
    public boolean isFaseSeleccionOficina() {
        return faseSeleccionOficina;
    }

    /**
     * Establece el estado actual de la fase selección de oficina si el usuario
     * se encuentra en esta etapa el valor asignado será TRUE, de lo contrario 
     * será FALSE.
     * @param faseSeleccionOficina Nuevo estado sobre la fase selección de oficina.
     */
    public void setFaseSeleccionOficina(boolean faseSeleccionOficina) {
        this.faseSeleccionOficina = faseSeleccionOficina;
    }

    /**
     * Obtiene el estado actual de la fase resultados de cotejo, si el usuario
     * se encuentra en esta fase el valor será TRUE, de lo contrario será FALSE.
     * @return Estado actual de la fase resultados cotejo.
     */
    public boolean isFaseResultadosCotejo() {
        return faseResultadosCotejo;
    }

    /**
     * Establece el estado actual de la fase resultados de cotejo, si el usuario
     * se encuentra en esta fase el valor asignado será TRUE, de lo 
     * contrario será asignado FALSE.
     * 
     * @param faseResultadosCotejo Nuevo estado de la fase resultados cotejo.
     */
    public void setFaseResultadosCotejo(boolean faseResultadosCotejo) {
        this.faseResultadosCotejo = faseResultadosCotejo;
    }

    /**
     * Obtiene la lista de los registros  de reportes de defunción a partir 
     * de la selección de la oficina por el usuario.
     * @return Lista de registros con reportes de defunción.
     */
    public List<Rd> getReportesDefuncion() {
        return reportesDefuncion;
    }

    /**
     * Establece la lista de los registros  de reportes de defunción a partir 
     * de la selección de la oficina por el usuario.
     * @param reportesDefuncion Nueva lista de reportes de defunción.
     */
    public void setReportesDefuncion(List<Rd> reportesDefuncion) {
        this.reportesDefuncion = reportesDefuncion;
    }

    /**
     * Obtiene el estado actual de la fase cotejo manual, si el usuario ha 
     * decido realizar un cotejo  manual a los registros de reporte de defunción
     * entonces el valor obtenido será TRUE, de lo contrario será FALSE.
     * @return Estado actual de la fase cotejo manual.
     */
    public Boolean getFaseCotejoManual() {
        return faseCotejoManual;
    }

    /**
     * Establece el estado actual de la fase cotejo manual, si el usuario ha 
     * decido realizar un cotejo  manual a los registros de reporte de defunción
     * entonces el valor asignado será TRUE, de lo contrario será FALSE.
     * @param faseCotejoManual Nuevo estado de la fase cotejo manual.
     */
    public void setFaseCotejoManual(Boolean faseCotejoManual) {
        this.faseCotejoManual = faseCotejoManual;
    }

   

    /**
     * Obtiene la lista de reportes de defunción donde la fecha y hora de cotejo
     * no han sido asignados.
     * @return Lista de reportes de defunción sin cotejar.
     */
    public List<Rd> getReportesDefuncionSinCotejo() {
        return reportesDefuncionSinCotejo;
    }

    /**
     * Establece  la lista de reportes de defunción donde la fecha y hora de cotejo
     * no han sido asignados.
     * @param reportesDefuncionSinCotejo Lista de reportes de defunción sin cotejar.
     */
    public void setReportesDefuncionSinCotejo(List<Rd> reportesDefuncionSinCotejo) {
        this.reportesDefuncionSinCotejo = reportesDefuncionSinCotejo;
    }  

   /**
     * Retorna si el usuario en el sistema tiene permisos para desarrollar
     * esta funcionalidad.
     * @return {@link #usuarioValido}
     */
    public boolean isUsuarioValido() {
        return usuarioValido;
    }

    /**
     * Método que cambia el estado booleano de la validez del usuario en el
     * sistema.
     * @param usuarioValido Nuevo estado booleano haciendo valido o no el 
     * usuario en el sistema.
     */
    public void setUsuarioValido(boolean usuarioValido) {
        this.usuarioValido = usuarioValido;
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
     * Retorna la lista de nombres de oficinas de acuerdo al filtro
     * aplicado por el usuario.
     * @return {@link #oficinasFiltradas}
     */
    public List<Oficina> getOficinasFiltradas() {
        return oficinasFiltradas;
    }

    /**
     * Establece  la lista de nombres de oficinas de acuerdo al filtro
     * aplicado por el usuario.
     * @param oficinasFiltradas Lista de nombres de oficinas.
     */
    public void setOficinasFiltradas(List<Oficina> oficinasFiltradas) {
        this.oficinasFiltradas = oficinasFiltradas;
    }

    /**
     * Retorna la lista de registros Rd de  acuerdo al filtro
     * aplicado por el usuario en el campo primer, segundo nombre y 
     * primer, segundo apellido.
     * @return {@link #filtrosRD}
     */
    public List<Oficina> getFiltrosRD() {
        return filtrosRD;
    }

    /**
     * Establece la lista de registros rd encontrados al aplicar filtro por 
     * nombres y apellidos.
     * @param filtrosRD Lista de registros rd.
     */
    public void setFiltrosRD(List<Oficina> filtrosRD) {
        this.filtrosRD = filtrosRD;
    }

    /**
     * Obtiene la lista de registros seleccionados en la etapa de cotejo manual.
     * @return {@link #registroACotejar}
     */
    public List<Rd> getRegistroACotejar() {
        return registroACotejar;
    }

    /**
     * Establece la lista de registros seleccionados en la etapa de cotejo manual
     * @param registroACotejar Nueva lista de registros seleccionados por el usuario.
     */
    public void setRegistroACotejar(List<Rd> registroACotejar) {
        this.registroACotejar = registroACotejar;
    }
}
