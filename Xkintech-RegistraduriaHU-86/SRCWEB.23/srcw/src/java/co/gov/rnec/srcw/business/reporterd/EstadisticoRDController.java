/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporterd;

import co.gov.rnec.srcw.business.reporte.Exporter;
import co.gov.rnec.srcw.business.reporte.UtilidadesFecha;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.EstadisticoRD;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.TipoDocRD;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.AdminValidator;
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
import java.util.HashSet;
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
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.persistence.EntityManager;
import javax.servlet.ServletContext;
import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.engine.SessionFactoryImplementor;

/**
 *Clase que se encarga de controlar el comportamiento para vista de estadisticoRD.xhtml
 * 
 * <p>Modificacion</p>
 * <ul>
 * <li>Se cambia el tipo de objeto del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se elimina el metodo {@code asociarOficinaUsuario}</li>
 * </ul>
 * <p>Jose Polo 25/10/2018</p>
 * 
 * @author Cristian Camilo Chaparro A.
 */

@ManagedBean
@ViewScoped
public class EstadisticoRDController extends AbstractCtrl implements Serializable
{
   /**
     * Boundle para obtener los mensajes predeterminados.
    */
    private ResourceBundle mensajes;
    /**
     * Número de filas por tabla a mostrar  para configurar el paginador
     * de la tabla a mostrar.
     */
    private  int  NUMERO_REGISTROS_PAGINADOR; 
    /**
     * Usuario actual en el sistema. 
     */
    private SgrUsuario usuario;
    /**
     */
    private boolean usuarioValido = Boolean.FALSE;
    /**
     * Oficina a la que pertenece el usuario logoeado.
     */
    private Oficina oficina;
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
     * Variable que permite mostrar las fechas si existen registros
     * validos en la base de datos.
     */
    private boolean mostrarFechas = Boolean.TRUE;
    /**
     * Variable booleana que identifica que el usuario se encuentra en la 
     * fase de filtro por fechas.
     */
    private boolean faseFechas = Boolean.TRUE;
    /**
     * Variable booleana que identifica que el usuario se encuentra en la 
     * fase para generar reporte.
     */
    private boolean faseEstadistico = Boolean.FALSE;
    /**
     * Fase actual en la que se encuentra el usuario.
     */
    private int fase;
    /**
     * Variable que identifica que se encuentra en la fase de filtro
     * por fechas.
     */
    public static final int FASE_FECHAS = 0;
    /**
     * Variable que identifica que se encuentra en la fase para generar
     * el estadistico.
     */
    public static final int FASE_ESTADISTICO = 1;
    /**
     * Meses del año.
     */
    private final String[] mesesArray = {"Enero", "Febrero", "Marzo", "Abril", "Mayo",
        "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
    /**
     * Fecha incial seleccionada por el seleccionada por el usuario.
     */
    private Date fechaInicioSeleccionada;
    /**
     * Fecha final seleccionada por el seleccionada por el usuario.
     */
    private Date fechaFinalSeleccionada;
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
     * Variable que identifica si hay registrados generadosen las consultas
     * generadas por los usuarios.
     */
    private boolean existenRegisros = Boolean.FALSE;
    /**
     * Lista dee los valores generardos para el estadístico.
     */
    //private List<List> estadistico;
    /**
     * Documentos que son validos para reportes de defunción.
     */
    private ArrayList<String> documentosRD;
     /**
     * Identificador para exportar en formato pdf.
     */
    private String ITEM_PDF;
    /**
     * Identificador para exportar en formato pdf.
     */
    private String ITEM_EXCEL;
    /**
     * Label que etiqueta la columna en que se muestran los
     * documentos validos para reportes de defunción.
     */
    private String CLASE_DOCUMENTO;
    /**
     * Totales generados por cada columna para el estadístico.
     */
    private ArrayList totales;
    /**
     * Cabeceras de la tabla del estadístico generado.
     */
    private ArrayList headers;
    /**
     * Lista con la información del estadístico de reportes de defunción.
     */
    private List estadistico;
    /**
     * Formato seleccionado por el usuario cuando va a exportar
     * el estadístico.
     */
    private String formatoSeleccionado;
    /**
     * Cantidad de meses seleccionados por el usuario.
     */
    private int numeroMeses = -1;
    /**
     * Establece que la cantidad de meses seleccionado por el usuario es uno.
     */
    public final static int MESES_UNO = 1; 
    /**
     * Establece que la cantidad de meses seleccionado por el usuario es dos.
     */
    public final static int MESES_DOS = 2; 
    /**
     * Establece que la cantidad de meses seleccionado por el usuario es tres.
     */
    public final static int MESES_TRES = 3; 
    /**
     * Paramétros que se envian a jasper report para generar el estadístico
     * de reportes de defunción en formtao pdf, o excel.
     */
    private final Map parametros = new HashMap();
    /**
     * Label que se presenta en el estadístico.
     */
    private String TOTALES_LABEL;
    /**
     * Label que se presenta en el estadístico.
     */
    private String MES_LABEL;
    /**
     * Label que se presenta en el estadístico.
     */
    private String ANUAL_LABEL;
    /**
     * Postconstructor del controlador EstadisticoRD, que permite conocer
     * si el usuario tiene permisos para desarrollar las funcionalidades
     * del controlador o no .
     */
    @PostConstruct
    public void inicializar()
    {

        AdminValidator adminValidator = new AdminValidator();
        this.usuarioValido = adminValidator.isAdministradorCentral();
        if (usuarioValido) {
            this.usuario = adminValidator.getUsuario();
            this.iniciar();
        } else {
            super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                    "reporterd.error.noAdministradorCentral", FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Método que se encarga de gestionar toda la lógica del controlador 
     * después de haber validado que el usuario no corresponde a un administrador
     * de nivel central.
     * 
     * <p>Modificacion</p>
     * <p>Ahora la oficina se obtiene usando el objeto {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</p>
     * <p>Jose Polo - 25/10/2018</p>
     * 
     */
    private void iniciar(){
        this.cargarMensajes();
        this.oficina = usuario.getIdOficina();
        this.inicializarFechas();
        
        this.totales = new ArrayList();
        this.headers = new ArrayList();
        
        
        this.headers.add( this.CLASE_DOCUMENTO );
        this.totales.add( this.TOTALES_LABEL );
        
        this.estadistico = new ArrayList();
        
        this.documentosRD = new ArrayList<String>();
        this.documentosRD.addAll( this.getDocumentosValidosRD()  );        
    }
    
    /**
     * Método que se encarga de cargar mensajes los mensajes
     * predeterminados del sistema y valores de configuraciónn. 
    */
    private void cargarMensajes()
    {
        Locale currentLocale = new Locale("ES");
       
        this.mensajes = ResourceBundle.getBundle(
                "co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        this.CLASE_DOCUMENTO = this.mensajes.getString( 
                "reporterd.esadisticord.claseDocumento" );
        
        this.TOTALES_LABEL = this.mensajes.getString("reporterd.totales");
        this.ANUAL_LABEL = this.mensajes.getString("reporterd.gui.anual");
        this.MES_LABEL = this.mensajes.getString("reporterd.gui.mes");
        
        ITEM_PDF = this.mensajes.getString("reporte.item.pdf");
        ITEM_EXCEL = this.mensajes.getString("reporte.item.excel");
        ResourceBundle configuracion = ResourceBundle.getBundle(
                "co.gov.rnec.srcw.config.SrcwConfig", currentLocale);

        String numeroRegistros = configuracion.getString("tabla.filas");
        numeroRegistros = numeroRegistros.replaceAll(" ", "");
        this.setNUMERO_REGISTROS_PAGINADOR(Integer.parseInt(numeroRegistros));
    }
    /**
     * Método que se encarga de ejecutar las diferentes fases del reporte
     * estadístico.
     */
    public void ejecutar(){
        if( this.faseFechas  && !this.faseEstadistico ){
            this.fase = FASE_FECHAS;
        }
        if(this.faseEstadistico && !this.faseFechas){
            this.fase = FASE_ESTADISTICO;
        }
        switch(this.fase){
            case FASE_FECHAS:{
                this.etapaFecha();
                break;
            }
            case FASE_ESTADISTICO:{
                this.etapaEstadistico();
                break;
            }
        }
    }
    
    /**
     * Lógica de la etapa fecha.
     */
    private void etapaFecha()
    {
        this.formarFecha();
        int validator =  UtilidadesFecha.getInstacia().validarFecha(this.fechaInicioSeleccionada,this.fechaFinalSeleccionada , 3);
        
        switch(validator){
            case(UtilidadesFecha.FECHA_VALIDA):
            {
                if(this.generarEstadistico())
                {
                    this.faseFechas = Boolean.FALSE;
                    this.faseEstadistico = Boolean.TRUE;
                    
                }
                else{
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
                     "reporterd.error.tresmeses", FacesMessage.SEVERITY_ERROR);
                break;
            }
        }
    }
    /**
     * Generá un estadístico a partir de las consulta realizada por el suario.
     * @return  Estado boleano que identifica si la consulta genero resultados. 
     */
    private boolean generarEstadistico()
    {
        boolean valido = Boolean.FALSE;
        
        JpaGenericController<EstadisticoRD> daoEstadisticoRD =
                new JpaGenericController<EstadisticoRD>(EstadisticoRD.class);
        
        String fecha = ( this.anoInicio == this.anoFin )? 
                        " AND e.anual>=:anualInicial AND e.anual<=:anualFinal AND (e.mes>=:mesInicial  AND e.mes<=:mesFinal ) " 
                       :" AND ( (e.mes>=:mesInicial AND e.anual=:anualInicial  )  OR  (e.mes<=:mesFinal AND e.anual=:anualFinal ))  ";
           
        String q="SELECT DISTINCT * FROM estadisticoRD e WHERE  e.codOficina=:codigoOficina "+fecha;
        
        Map<String,Object> map = new HashMap<String,Object>();
            map.put( "anualInicial",this.anoInicio);
            map.put( "anualFinal",this.anoFin);
            map.put( "mesInicial",this.getMes(this.mesIncio)+1 );
            map.put( "mesFinal", this.getMes(this.mesFin)+1);
            map.put( "codigoOficina",this.oficina.getCodOficina());
        
        List<EstadisticoRD> temp = null;
        try {
            temp = daoEstadisticoRD.executeNativeQuery(q, true, map );
        } catch (Exception ex) {
            Logger.getLogger(EstadisticoRDController.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        if( temp!=null && !temp.isEmpty() ) 
        {
            Map<String,Object> mapa = new HashMap<String,Object>();
            
            int mesInicial = this.getMes(this.mesIncio) +1;
            int mesFinal = this.getMes(this.mesFin) + 1;
            this.numeroMeses = mesFinal-mesInicial  >=0  ? mesFinal-mesInicial : 2; 
           List<Integer> anuales = new ArrayList<Integer>();
           if( this.anoInicio==this.anoFin){
               anuales.add(this.anoInicio);
           }
           else{
                anuales.add(this.anoInicio);
                anuales.add(this.anoFin);
           }
           
           String campos = " SELECT c.descripcion AS documento,  ";
           String total ="";
           
           int count = 0;
           int contadorMes = 0;
           for( Integer anual: anuales )
           {
               int mFinal;
               mFinal = (this.anoInicio==this.anoFin) ? (this.getMes(this.mesFin)+1) : 12;
               int mInicio= mesInicial;
               
               if(count>0)
               {
                   mFinal = mesFinal;
                   mInicio = 1;
               }
               for( int mes=mInicio; mes<=mFinal; mes++)
               {
                   this.parametros.put( "nmes"+contadorMes,UtilidadesFecha.getInstacia().getNombreMes(mes-1)  );
                   this.parametros.put( "mes"+contadorMes,mes );
                   this.parametros.put( "anual"+contadorMes,anual );
                   
                   this.headers.add( this.MES_LABEL+" "+UtilidadesFecha.getInstacia().getNombreMes(mes-1)
                           + " \n\n"+this.ANUAL_LABEL+" " +anual );
                   campos +=" IFNULL(( " +
                        "    SELECT SUM( IF (e.numRegistrosReportados IS NULL, 0, e.numRegistrosReportados) )  " +
                        "    FROM estadisticoRD e  " +
                        "    WHERE e.codOficina=:codigoOficina " +
                        "    AND e.mes=:mes"+mes+" AND e.anual=:anual"+anual+" " +
                        "    AND e.claseDocIdentidadFallecido = c.claseDoc " +
                        "    GROUP BY e.claseDocIdentidadFallecido),0 " +
                        " ) AS mes"+contadorMes;
                   total +=" IFNULL(( " +
                        "   SELECT SUM( IF (e.numRegistrosReportados IS NULL, 0, e.numRegistrosReportados) )  " +
                        "    FROM estadisticoRD e  " +
                        "    WHERE e.codOficina=:codigoOficina " +
                        "    AND e.mes=:mes"+mes+" AND e.anual=:anual"+anual+" " +
                        "    AND e.claseDocIdentidadFallecido = c.claseDoc " +
                        "    GROUP BY e.claseDocIdentidadFallecido),0 " +
                        " ) ";
                   campos +=",";  
                   total +="+";
                   contadorMes++;
                   mapa.put( "mes"+mes, mes);
                   mapa.put( "anual"+anual, anual);
               }
              
               count++;
           }//FIN FOR ANUALES
           this.headers.add( this.TOTALES_LABEL );
           campos = campos.substring(0, campos.length()-1); 
           total = total.substring(0, total.length()-1); 
           
           String where = " FROM estadisticoRD e,claseDoc c  " +
                "  WHERE e.codOficina=:codigoOficina  " +
                "  AND e.claseDocIdentidadFallecido = c.claseDoc " +
                fecha+
                "  GROUP BY e.claseDocIdentidadFallecido ";
           
           String query = campos+","+" ("+total+") AS TOTAL " + where;
           
           mapa.put( "codigoOficina", this.oficina.getCodOficina() );
           mapa.put( "anualInicial",this.anoInicio);
           mapa.put( "anualFinal",this.anoFin );
           mapa.put( "mesInicial",mesInicial);
           mapa.put( "mesFinal",mesFinal);
           
           JpaGenericController daoEstadistico = 
                   new JpaGenericController(EstadisticoRD.class);
           
            try 
            {
                this.estadistico = daoEstadistico.executeNativeQuery(query,false,mapa);
               
            } 
            catch (Exception ex) {
                Logger.getLogger(EstadisticoRDController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        /*
         *Se realizan los calculos de los totales por mes.
        */
        if( this.estadistico!=null && !this.estadistico.isEmpty() )
        {
            
            Object []arreglo = (Object[])this.estadistico.get(0);
            int sizeArreglo = arreglo.length;
            int sizeEstadistico = this.estadistico.size();
            int index=0;
            
                //Inicia en 1 ya que la posicion 0 es el nombre del documento.
                for( int o=1; o<sizeArreglo; o++)
                {
                    int suma = 0;
                    for( int i=0; i<this.estadistico.size(); i++)
                    {
                        Object []arr = (Object[]) this.estadistico.get(i);
                        String value = String.valueOf( arr[o] );
                        int val = Integer.parseInt( value );
                        suma+=val;
                    }
                    this.totales.add( suma );
                } 
        }
        return this.estadistico!=null && !this.estadistico.isEmpty();
    }
    
    
     /**
     * Obtiene los documentos que son validos para 
     * Reportes de defunción.
     */
    private ArrayList<String> getDocumentosValidosRD()
    {
        JpaGenericController<TipoDocRD> daoDocRD = 
                new JpaGenericController<TipoDocRD>(TipoDocRD.class);
        List<TipoDocRD> docs = daoDocRD.findQuery("TipoDocRD.findByAplica",
                new String[]{"aplica"},true );
        
        ArrayList<String> documents = new ArrayList<String>();
        
        for( TipoDocRD tipo : docs )
        {
            /**Se verifica que aplique el documento. */
            if( tipo.getAplica() ){
                documents.add( tipo.getTipoDoc() );
            }
        }
        /**Se eleiminan las repeticiones. */
        HashSet hs = new HashSet();
        hs.addAll( documents );
        documents.clear();
        documents.addAll( hs );
        Collections.sort(documents); 
        return  documents; 
    }
    /**
     * Obtiene la descripción de una lista de documentos.
     * @param list Lista de con las iniciales de los documentos.
     * @param Lista de documentos con su descripción total.
     */
    private ArrayList getDocumentosDescripcion(ArrayList list)
    {
        JpaGenericController<ClaseDoc> daoClaseDOC = 
                new JpaGenericController<ClaseDoc>( ClaseDoc.class);
        
        ArrayList documentos = new ArrayList();
        for( String claseDocumento : this.documentosRD ){
          List<ClaseDoc> claseDoc =  daoClaseDOC.findQuery("ClaseDoc.findByClaseDoc", 
                  new String[]{"claseDoc"},claseDocumento);
          if( claseDoc!=null && !claseDoc.isEmpty() ){
              documentos.add( claseDoc.get(0).getDescripcion() );
          }
        }
        return documentos;
        
    }
    /**
     * Lógica de la etapa estadístico.
     */
    private void etapaEstadistico(){}
    
    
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
        this.mesesFin = this.getListaMeses(this.anoFin);
    }
    /**
     * Método que se encarga convertir las opciones de mes y año en fechas en
     * formato apropiado para el sistema.
     */
    public void formarFecha()
    {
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
     * Convierte el nombre del mes a número para trabajar de manera adecuada con
     * este.Se debe tener en cuenta que los meses inician en cero(0) y terminan
     * en once(11).
     *
     * @param mes a convertir
     * @return mes en número.
     */
    public int getMes(String mes) {

        for (int i = 0; i < this.mesesArray.length; i++) {
            if (mesesArray[i].equals(mes)) {
                return i;
            }
        }
        return -1;
    }
    
    public void etapaExportar() {
        if (this.getFormatoSeleccionado().equals("")) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporte.informe.error.seleccione", FacesMessage.SEVERITY_ERROR);
        } else 
        {
            if (this.getFormatoSeleccionado().equals(ITEM_PDF)) {
                this.exportarAPDF();
            }
            if (this.getFormatoSeleccionado().equals(ITEM_EXCEL)) {
                this.exportarAExcel();
            }
        }
    }
      /**
     * Método encargado de generar el estadístico de reportes de defunción en
     * pdf.
     */
    public void exportarAPDF() {
         this.exportar("EstadisticoRD.jasper", Exporter.TYPEEXPORT_PDF);
    }
      /**
     * Método encargado de generar el estadístico de reportes de defunción en
     * excel.
     */
    public void exportarAExcel() {
        this.exportar("EstadisticoRD.jasper", Exporter.TYPEEXPORT_EXCEL);
        
    }
    /**
     * Método que se encarga de exportar el reporte
     *
     * @param report Ruta de reporte .jasper
     * @param typeExport Formato a exportar, pdf o excel.
     *
     */
        public void exportar(final String report, final String typeExport) {
        try {
            String SUBREPORTE = "";
           
            int numMeses = this.numeroMeses;
            
            switch(numMeses){
                case(0):
                    SUBREPORTE = "EstadisticoRD_sub1.jasper";
                    break;
                case(1):
                     SUBREPORTE = "EstadisticoRD_sub2.jasper";
                    break;
                case(2):
                     SUBREPORTE = "EstadisticoRD_sub3.jasper";
                    break;
            }
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();           
            ServletContext servletContext = (ServletContext) externalContext.getContext();
            String subreport = servletContext.getRealPath("/rpt/"+SUBREPORTE );
           
            
            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();
            
            Session session = em.unwrap(Session.class);
            SessionFactoryImplementor sessionFactoryImplementation = (SessionFactoryImplementor) session.getSessionFactory();
            org.hibernate.connection.ConnectionProvider connectionProvider = sessionFactoryImplementation.getConnectionProvider();
            
            Connection c = connectionProvider.getConnection();

            if( c!=null)
            {
                parametros.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                parametros.put("REPORT_CONNECTION",c);
                parametros.put( "anualInicio",this.anoInicio );
                parametros.put( "anualFinal",this.anoFin );
                
                parametros.put( "entidad",this.oficina.getDescripcion());
                parametros.put( "codigoEntidad", this.oficina.getCodOficina()  );
                parametros.put( "tipo",this.oficina.getTipoOficina().getDescripcion() );
                
                parametros.put( "mesInicio",this.getMes(this.mesIncio)+1 );
                parametros.put( "mesFinal",this.getMes(this.mesFin)+1 );
                
                parametros.put( "fechaInicial", this.fechaInicioSeleccionada );
                parametros.put( "fechaFinal", this.fechaFinalSeleccionada );
                parametros.put( "SUBREPORTE",subreport ); 

                Exporter exporter = new Exporter(report, parametros, 
                       null, "EstadisticoRD" );            
                if (typeExport.equals(Exporter.TYPEEXPORT_PDF)) {
                  exporter.exportarAPDF(c);
                }
                if (typeExport.equals(Exporter.TYPEEXPORT_EXCEL)) {
                  exporter.exportarAExcel(c);
                }
                FacesContext.getCurrentInstance().responseComplete();
            }
            
             
        } 
        catch (HibernateException ex) {
            Logger.getLogger(EstadisticoRDController.class.getName()).log(Level.SEVERE, 
                    "Error al obtener la conexión de hibernate", ex);
        } catch (SQLException ex) {
            Logger.getLogger(EstadisticoRDController.class.getName()+"Error al obtener la conexión de Hibernate").
                    log(Level.SEVERE, null, ex);
        }
    }
    
    
    /**
     * Método que se encarga de configurar las fechas que se van a mostrar
     * al usuario para la selección de filtros.
     */
    private void inicializarFechas(){
        Calendar calendar = Calendar.getInstance();
        int anoDefault = calendar.get(Calendar.YEAR);
        this.mesesInicio = this.getListaMeses(anoDefault);
        this.mesesFin = this.getListaMeses(anoDefault);

        this.anosInicio = new ArrayList<Integer>();
        this.anosFin = new ArrayList<Integer>();

        int anoInicial = this.getPrimerAno();
        int anoActual = Calendar.getInstance().get(Calendar.YEAR);
        if( anoInicial != -1){
            for (int a = anoInicial; a <= anoActual; a++) {
                this.anosInicio.add(a);
                this.anosFin.add(a);
            }
            Collections.reverse(this.anosInicio);
            Collections.reverse(this.anosFin);
        }
        else
        {
            /**Entra aquí si por alguna razón el campo  en la base de datos en la
             *tabla EstadisticoRD el campo anual esta vacío. 
            */
            this.mostrarFechas = Boolean.FALSE;
        }

        
    }
     /**
     * Retorna el primer año que se encuentra en la tabla EstadisticoRD para mostrar
     * una lista de años valida.
     *
     * @return primer año en la tabla achivosConvenio.
     */
    private int getPrimerAno() {
        JpaGenericController<EstadisticoRD> daoArchivoConvenio = 
                new JpaGenericController<EstadisticoRD>(EstadisticoRD.class);
        String inicio = (String) (daoArchivoConvenio.findAttribute("EstadisticoRD.findByAnualMinimo", null));
        if (inicio != null) {
            return Integer.parseInt(inicio);
        }
        return -1;

    }
     /**
     * Obtiene los meses del año de tal manera que genera una lista hasta el mes
     * actual.
     *
     * @return Lista con los meses hasta el mes actual.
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
     * Retorna la lista de meses que se muestran al usuario en la 
     * fase de selección de fechas {@link #faseFechas} en los meses para
     * conformar la fecha inicial del período a consultar.
     * @return {@link #mesesInicio}
     */
    public List<String> getMesesInicio() {
        return mesesInicio;
    }

    /**
     * Establece la lista de meses que se muestran al usuario en la 
     * fase de selección de fechas {@link #faseFechas} en los meses para
     * conformar la fecha inicial del período a consultar.
     * @param mesesInicio Nueva lista de meses para la fecha inicial 
     * {@link #fechaInicioSeleccionada}.
     */
    public void setMesesInicio(List<String> mesesInicio) {
        this.mesesInicio = mesesInicio;
    }

    /**
     * Retorna los años que conforma la fecha inicial  de acuerdo el estado
     * en la base de datos.
     * @return {@link #anosInicio}
     */
    public List<Integer> getAnosInicio() {
        return anosInicio;
    }

    /**
     * Establece los años {@link #anosInicio} que conforma la fecha inicial  de
     * acuerdo el estado en la base de datos.
     * @param anosInicio Nuevo lista de años.
     */
    public void setAnosInicio(List<Integer> anosInicio) {
        this.anosInicio = anosInicio;
    }

    /**
     * Retorna la lista {@link #mesesFin} que deben mostrarse al usuario para 
     * formar la fecha final del período de consulta de estadístico.
     * @return 
     */
    public List<String> getMesesFin() {
        return mesesFin;
    }

    /**
     * Establece la lista de meses que deben conformar la fecha final que debe
     * seleccionar el usuario.
     * @param mesesFin Nueva lista de meses a para conformar el período de 
     * produccón del estadístico.
     */
    public void setMesesFin(List<String> mesesFin) {
        this.mesesFin = mesesFin;
    }

    /**
     * Retorna la lista de años {@link #anosFin} para conformar la fecha final 
     * del período de producción del estadístico.
     * @return the anosFin
     */
    public List<Integer> getAnosFin() {
        return anosFin;
    }
    /**
     * Retorna el estado actual de la fase fechas, si el usuario se encuentra 
     * en esta etapa el valor será true de lo contrario será false.
     * @return {@link #faseFechas}
     */
    public boolean isFaseFechas() {
        return faseFechas;
    }

    /**
     * Establece el valor de la fase fechas.
     * @param faseFechas Valor booleano que modifica si el usuario se encuentra
     * en esta etapa.
     */
    public void setFaseFechas(boolean faseFechas) {
        this.faseFechas = faseFechas;
    }

    /**
     * Permite conocer si el usuario se encuentra en la etapa de  genearación
     * del estadístico.Si el usuario se encuentran en esta fase el valor será
     * true de lo contrario false.
     * @return {@link #faseEstadistico}
     */
    public boolean isFaseEstadistico() {
        return faseEstadistico;
    }

    /**
     * Establece el valor de la variable booleana de esta fase.
     * @param faseEstadistico Valor que establece si el usuario se encuentra en 
     * esta fase o no.
     */
    public void setFaseEstadistico(boolean faseEstadistico) {
        this.faseEstadistico = faseEstadistico;
    }

    /**
     * Retorna si se deben mostrar las fechas ya que se pueden presentar 
     * inconsistencias en la base de datos.
     * @return {@link #mostrarFechas}
     */
    public boolean isMostrarFechas() {
        return mostrarFechas;
    }

    /**
     * Establece el estado booleano para mostrar las fechas.
     * @param mostrarFechas Nuevo estado booleano para establecer si se deben
     *  mostrar las fechas al usuario.
     */
    public void setMostrarFechas(boolean mostrarFechas) {
        this.mostrarFechas = mostrarFechas;
    }
    /**
     * Retorna el mes  inicial seleccionado por el usuario para
     * generar el estadístico.
     * @return {@link #mesIncio}
     */
    public String getMesIncio() {
        return mesIncio;
    }

    /**
     * Establece el mes inicial que selecciona el usuario para conformar el
     * período de producción del estadístico.
     * @param mesIncio Nombre del mes que ha seleccionado el usuario.
     */
    public void setMesIncio(String mesIncio) {
        this.mesIncio = mesIncio;
    }

    /**
     * Retorna el año seleccionado en la fecha inicial para conformar el período
     * de producción del estadístico.
     * @return {@link #anoInicio}
     */
    public int getAnoInicio() {
        return anoInicio;
    }

    /**
     * Establece el año seleccionado por el usuario para formar la fecha inicial.
     * @param anoInicio Año para conformar el períido de producción del estadístico.
     */
    public void setAnoInicio(int anoInicio) {
        this.anoInicio = anoInicio;
    }

    /**
     * Retorna el mes que el usuario ha seleccionado en la fecha final para conformar
     * el período de producción del estadístico.
     * @return {@link #mesFin}
     */
    public String getMesFin() {
        return mesFin;
    }

    /**
     * Establece el  mes seleccionado por el usuario  para formar la fecha final 
     * del período  de producción.
     * @param mesFin Nombre del mes seleccionado por el usuario.
     */
    public void setMesFin(String mesFin) {
        this.mesFin = mesFin;
    }

    /**
     * Retorna el año final seleccionado por el usuario en la fecha final 
     * {@link #fechaFinalSeleccionada}
     * @return {@link #anoFin}
     */
    public int getAnoFin() {
        return anoFin;
    }

    /**
     * Estable el año final para conformar la fecha final del período de producción
     * del estadístico.
     * @param anoFin Año seleccionado por el usuario.
     */
    public void setAnoFin(int anoFin) {
        this.anoFin = anoFin;
    }
      /**
     * Retorna si existen registros generados por las consultas de el usuario
     * de acuerdo a los filtros seleccionados en las diferentes etapas.Si la consulta
     * generar información el valor será true de lo contrario false.
     * @return {@link #existenRegisros}
     */
    public boolean isExistenRegisros() {
        return existenRegisros;
    }

      /**
     * Establece un valor booleano si existen registros de acuerdo a las consultas
     * generadas por los usuarios dependiendo de los filtros seleccionados por
     * el usuario.
     * @param existenRegisros Valor booleano que identificsa la existencia de registros
     * por consulta 
     */
    public void setExistenRegisros(boolean existenRegisros) {
        this.existenRegisros = existenRegisros;
    }
    /**
     * Retorna la cantidad de registros por página que se muestra al usuario.
     * @return {@link #NUMERO_REGISTROS_PAGINADOR}
     */
    public int getNUMERO_REGISTROS_PAGINADOR() {
        return NUMERO_REGISTROS_PAGINADOR;
    }

    /**
     * Establece la cantidad de registros por página que debe observar el usuario.
     * @param NUMERO_REGISTROS_PAGINADOR Número de registros que observa el usuario
     * por página.
     */
    public void setNUMERO_REGISTROS_PAGINADOR(int NUMERO_REGISTROS_PAGINADOR) {
        this.NUMERO_REGISTROS_PAGINADOR = NUMERO_REGISTROS_PAGINADOR;
    }

    /**
     * Retorna los calculos por mes para mostrar en la tabla de estadístico.
     * @return {@link #totales}
     */
    public ArrayList getTotales() {
        return totales;
    }

    /**
     * Establece los valores de los totales por mes  para mostrar en la 
     * tabla del estadístico.
     * @param totales Lista con los calculos de los totales por mes.
     */
    public void setTotales(ArrayList totales) {
        this.totales = totales;
    }

    /**
     * Retorna los nombres de las cabeceras de la tabla de estadístico.
     * @return {@link #headers}
     */
    public ArrayList getHeaders() {
        return headers;
    }

    /**
     * Establece las cabeceras que se van a mostrar en la tabla del 
     * estadístico ya que es dinámica.
     * @param headers Lista con los nombres de las cabeceras a mostrar 
     * en la tabla del estadístico.
     */
    public void setHeaders(ArrayList headers) {
        this.headers = headers;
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
     * Retorna la lista con la información del estadístico de reportes de 
     * defunción
     * @return  {@link #estadistico}
     */
    public List getEstadistico() {
        return estadistico;
    }

    /**
     * Estable la información del estadístico de reportes de defunción.
     * @param estadistico  Nueva lista con los reportes de defunción.
     */
    public void setEstadistico(List estadistico) {
        this.estadistico = estadistico;
    }
}
