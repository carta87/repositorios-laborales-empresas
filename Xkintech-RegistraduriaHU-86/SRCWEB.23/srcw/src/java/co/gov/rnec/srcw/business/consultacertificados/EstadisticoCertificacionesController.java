    /*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.business.consultacertificados;

import co.gov.rnec.srcw.business.reporte.Exporter;
import co.gov.rnec.srcw.business.reporte.UtilidadesFecha;
import co.gov.rnec.srcw.business.reporterd.EstadisticoCotejoController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.EstadisticoCertificaciones;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Resumen;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.AdminValidator;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.math.BigDecimal;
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
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.persistence.EntityManager;
import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.engine.SessionFactoryImplementor;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;

/**
 *Controlador de las funciones para la vista que se encarga de generar
 * los estadísticos de certificaciones expedidas. 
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
public class EstadisticoCertificacionesController extends AbstractCtrl implements Serializable
{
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
     * Mes inicial seleccionado por el usuario para conformar la fecha inicial 
     * de consulta de certificaciones.
    */
    private String mesInicial ;
    /**
     * Año inicial para conformar la fecha inicial del periodo de consulta
     * de certificaciones.
     */
    private int anualInicial;
    /**
     * Mes final seleccionado por el usuario para conformar la fecha final  
     * de consulta de certificaciones.
    */
    private String mesFinal;
    /**
     * Año final para conformar la fecha final del periodo de consulta
     * de certificaciones.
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
    private final String[] mesesArray = 
    {"Enero", "Febrero", "Marzo", "Abril", "Mayo",
        "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
     /**
     * Variable que permite mostrar las fechas si existen registros
     * validos en la base de datos.
     */
    private boolean mostrarFechas = Boolean.TRUE;
  
     /**
     * Variable booleana que indica al sistema que el usuario se encuentra 
     * seleccionado filtros por fechas para realizar la búsqueda de certificaciones.
     */
    private boolean faseFechas = Boolean.TRUE;
     /**
     * Variable booleana que identificar que el usuario se encuentra en la 
     * fase de seleccion de oficinas.
     */
    private boolean faseSeleccionarOficinas = Boolean.FALSE;
       /**
     * Variable booleana que permite conocer al sistema que el usuario se 
     * encuentra observando el estadístico de acuerdo a los datos especificados
     * por este.
     */
    private boolean faseEstadistico = Boolean.FALSE;
    /**
     * Variable booleana que permite conocer al sistema que el administrador de 
     * oficina se encuentra observando el estadístico de acuerdo a los datos 
     * especificados or este.
     */
    private boolean faseReporte = Boolean.FALSE;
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
     * Variable que identifica que se encuentra en la fase de filtro
     * por fechas.
     */
    public static final int FASE_SELECCION_OFICINAS = 1;
    /**
     * Variable que identifica que se encuentra en la fase para generar
     * el estadístico.
     */
    public static final int FASE_ESTADISTICO = 1;
     /**
     * Variable booleana que permite establecer si se deben mostrar la lista de
     * municipios en la selección de filtros especificados por el usuario
     * Se muestra la lista si se selecciona un departamento y la lista de municipios
     * debe ser actualizada, de lo contrario se debe ocultar.
     */
    private boolean mostrarMunicipios = Boolean.FALSE;
    
    /**Variable booleana que permite establecer si se deben mostrar etiquetas
     * referentes al departamento en etapas posteriores a la de seleccion de filtros
     * especificados por el usuario, en caso de que el usuario seleccione un 
     * departamento esta variable tendrá un estado verdadero en caso contrario
     * será falso.
     */
    private boolean mostrarDepartamentos = Boolean.FALSE;
     /**Variable booleana que permite establecer si se deben mostrar etiquetas
     * referentes al departamento en etapas posteriores a la de seleccion de filtros
     * especificados por el usuario, en caso de que el usuario seleccione un 
     * departamento esta variable tendrá un estado verdadero en caso contrario
     * será falso.
     */
    private boolean mostrarPais = Boolean.TRUE;
      /**
     * Lista de los paises a las que pertencen las diferentes 
     * oficinas.
     */
    private List<String> paises;
     /**
     * Lista de los departamentos a las que pertencen las diferentes 
     * oficinas.
     */
    private List<Depto> departamentos;
      /**
     * Lista de los municipios a las que pertencen las diferentes 
     * oficinas.
     */
    private List<String> municipios;
    /**
     * Departamento seleccionado por el usuario para aplicar el filtro
     * a las oficinas.
     */
    private Depto departamentoSeleccionado  ;
    /**
     * País seleccionado por el usuario para aplicar el filtro
     * a las oficinas.
     */
    private String  paisSeleccionado = "";
     /**
     * Departamento seleccionado por el usuario para aplicar el filtro
     * a las oficinas.
     */
    private String municipioSeleccionado = "";
    /**
     * Mensaje predeterminado a mostrar en las listas de municipios y 
     * departamentos.
     */
    private String SELECCIONE;
    /**
     * Número de filas por tabla a mostrar  para configurar el paginador
     * de la tabla a mostrar.
     */
    private  int  NUMERO_REGISTROS_PAGINADOR; 
    /**
     * Mensaje predeterminado a mostrar cuando no se encuentran municipios 
     * asociados a un departamento.
     */
    private String NO_MUNICIPIOS;
     /**
     * Fecha incial seleccionada por el seleccionada por el usuario.
     */
    private Date fechaInicioSeleccionada;
    /**
     * Fecha final seleccionada por el seleccionada por el usuario.
     */
    private Date fechaFinalSeleccionada;
    /**
     * Oficinas que se se muestran al usuario en la fase mostrar oficinas 
     * para su posterior filtro. 
     */
    private List<Oficina> oficinas;
     
    /**
     * Oficinas seleccionadas para realizar el filtro por entidad y 
     * luego generar el estadístico.
     */
    private List<Oficina> listaOficinasSeleccionadas;
    /**
     * Estadisticos que se muestan al usuario para que seleccione a cual
     * desea observar un reporte especifico.
     */
    private List estadisticos;
    /**
     * Lista con los totoales de cada reporte por mes.
     */
    private List totalesReportes;
    
    /**
     * Variable que permite controlar a la vista si se debe mostrar el
     * estadistico detallado de acuerdo a la selección del registro especificiado.
     */
    private boolean mostrarEstadisticoDestallado = Boolean.FALSE;
       /**
     * Lista con los datos de un estadistico en especifico.
     */
    private List reporte;
      /**
     * Estadistico al cual se le va a consultar  datos de manera especifica
     * por mes.
     */
    private Object[] estadisticoSeleccionado;
    /**
     * Resumen para el estadistico seleccionado.
     */
    private List<Resumen> resumen ;
    
    /**
     * Nombres de las cabeceras para el resumen.
     */
    private List headerResumen ;
    /**
     * Oficinas seleccionadas por el administrador central para aplicar filtro
     * y generar el estadístico.
     */
    private List<Oficina> officinasSeleccionadas;
    
    /***
     * Listado con cada uno de los estadistico generados por mes a presentar
     * al administrador de una oficina.
     */
    private List< List> reportes;
    /**
     * Headers del reporte presentado a los administradores de tipo oficina.
     */
    private List headersReporte;
    /**
     * Arreglo que contiene el resumen en el periodo seleccionado por el 
     * administrador de una oficina.
     */
    private List resumenReporte;
    /**
     * Arreglo que contiene los totales del resumen para el administrador de oficina.
     */
    private Object[] totalResumenReporte;
    /**
     * Formato seleccionado por el usuario cuando va a exportar
     * el listado.
     */
    private String formatoSeleccionado="";
    
    /**
     * Query que se envia a jasper reports para generar el reporte en pdf o excel.
     */
    //private String queryParameter;
    /**
     * Query que se envia a jasper reports para generar el resumen en pdf o excel.
     */
    //private String queryResumen;
        /**
     * Lista de las oficinas filtradas por nombre.
     */
    private List<Oficina> oficinasFiltradas;
    /**
     * Lista de oficinas que se pasa al query en el ireport.
     */
    private String listaOficinas;
    /**
     * Cabecera de una tabla que identifica el año.
     */
    private String ANUAL;
    /**
     * Cabecera de una tabla que identifica el mes.
     */
    private String MES;
   
    /**
     * Cabecera de una tabla que identifica el tipo de registro.
     */
    private String TIPO_REGISTRO;
    /**
     * Cabecera de una tabla que identifica el tipo de certificación.
     */
    private String TIPO_CERTIFICACION;
    /**
     * Cabecera de una tabla que identifica el tipo de solicitante.
     */
    private String TIPO_SOLICITANTE;
    /**
     * Cabecera de una tabla que identifica los certificados con costo.
     */
    private String CERTIFICAIONES_COSTO;
    /**
     * Cabecera de una tabla que identifica los certificados sin costo.
     */
    private String CERTIFICAIONES_SIN_COSTO;
    /**
     * Cabecera de una tabla que identifica el número de copias solicitadas.
     */
    private String NCOPIAS_SOLICITADAS;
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
     * Tipo de registro civil para   matrimonio.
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
     * Label de totales por resumen de certificados.
     */
    private String TOTALES_LABEL ;
    /**
     * Footer del resumen donde se guardan los resultados de los totales
     * por certificados.
     */
    private List totalesResumen;
    
    private String format="DEFAULT";
    
    /**
     * Post constructor del controlador en el cual se verifica el tipo 
     * de administrador en el sistema.
     * 
     * <ul>
     * <li>Ahora la oficina se obtiene usando el objeto {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
     * </ul>
     * 
     * <p>Jose Polo - 25/10/2018</p>
     * 
     */
    @PostConstruct
    public void init()
    {
        AdminValidator validador = new AdminValidator();
        this.usuario = validador.getUsuario();
        this.setOficina(usuario.getIdOficina());
        this.administradorCentral = validador.isAdministradorCentral();
        iniciar();
    
    }
    
   /**
     * Método que se encarga de generar los datos necesarios para mostrar al 
     * usuario e iniciar la selección de filtro por el usuario para generar
     * el estadistico  de certificados expedidos.
     */
    private void iniciar()
    {
        this.cargarMensajes();
        this.inicializarFechas();
        this.paises = new ArrayList<String>();
        this.departamentos= new ArrayList<Depto>();
        this.municipios = new ArrayList<String>();
        this.paisSeleccionado = this.SELECCIONE;
        this.municipioSeleccionado = this.SELECCIONE;
       
        
        if( this.cargarPaises() ){
            this.mostrarPais = Boolean.TRUE;
        }
        else
        {
            this.mostrarPais = Boolean.FALSE;
            this.mostrarFechas = Boolean.FALSE;
            super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                     "certificacionese.error.noPaises", FacesMessage.SEVERITY_INFO); 
        }
    }
    /**
     * Método que se encarga de formar las fehcas  a mostrar al usuario
     * para que seleccione  valores validos.
     */
    private void inicializarFechas()
    {
        Calendar calendar = Calendar.getInstance();
        int anoDefault = calendar.get(Calendar.YEAR);
        this.mesesInicio = this.getListaMeses(anoDefault);
        this.mesesFin = this.getListaMeses(anoDefault);

        this.anosInicio = new ArrayList<Integer>();
        this.anosFin = new ArrayList<Integer>();

        int anoInicial = this.getPrimerAno();
        int anoActual = Calendar.getInstance().get(Calendar.YEAR);
        
        if( anoInicial != -1)
        {
            for (int a = anoInicial; a <= anoActual; a++) 
            {
                this.anosInicio.add(a);
                this.anosFin.add(a);
            }
            /**
             * Se ordena de mayor a menor
             */
            Collections.reverse(this.anosFin);
            Collections.reverse(this.anosInicio);
            this.mostrarFechas = Boolean.TRUE;
        }
        else
        {
            /*Por alguna razón el campo  en la base de datos en la
             *tabla EstadisticoRD el campo anual esta vacío. 
            */
            super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                     "certificacionese.error.informacion", FacesMessage.SEVERITY_ERROR );
            this.mostrarFechas = Boolean.FALSE;
        } 
    }
    /**
     * Método que se encarga de cargar los mensajes predeterminados del sistema. 
     */
    public void cargarMensajes(){
        Locale currentLocale = new Locale("ES");
        this.mensajes = ResourceBundle.getBundle(
                "co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        
        SELECCIONE = this.mensajes.getString("cmb.contenidobase");
        NO_MUNICIPIOS = this.mensajes.getString("reporterd.esadisticocotejo.noMunicipios");
        this.ANUAL = this.mensajes.getString("certificaciones.anual");
        this.MES = this.mensajes.getString("certificaciones.mes");
        this.TIPO_REGISTRO = this.mensajes.getString("certificacionese.tiporegistro");
        this.TIPO_SOLICITANTE = this.mensajes.getString("certificacionese.tiposolictante");
        this.TIPO_CERTIFICACION = this.mensajes.getString("certificacionese.tipocertificacion");
        this.CERTIFICAIONES_COSTO = this.mensajes.getString("certificacionese.ncertificacioncosto");
        this.CERTIFICAIONES_SIN_COSTO = this.mensajes.getString("certificacionese.ncertificacionsincosto");
        this.NCOPIAS_SOLICITADAS  = this.mensajes.getString("certificacionese.ncopiassolicitads");
        
        this.PERSONA_JURIDICA = this.mensajes.getString("PERSONA_JURIDICA");
        this.PERSONA_NATURAL = this.mensajes.getString("PERSONA_NATURAL");
        this.NO_APLICA  = this.mensajes.getString("certificaciones.noAplica");
        this.TOTALES_LABEL  = this.mensajes.getString("reporterd.totales");
        
        ResourceBundle configuracion = ResourceBundle.getBundle(
                "co.gov.rnec.srcw.config.SrcwConfig", currentLocale);
        
        String numeroRegistros = configuracion.getString("tabla.filas");
        numeroRegistros = numeroRegistros.replaceAll(" ", "");
        this.setNUMERO_REGISTROS_PAGINADOR(Integer.parseInt(numeroRegistros));
          
        this.TIPO_REGISTRO_RCD  = configuracion.getString("TIPO_REGISTRO_DEFUNCION");
        this.TIPO_REGISTRO_RCM  = configuracion.getString("TIPO_REGISTRO_MATRIMONIO");
        this.TIPO_REGISTRO_RCN  = configuracion.getString("TIPO_REGISTRO_NACIMIENTO");
        this.CODIGO_PERSONA_NATURAL = configuracion.getString("CODIGO_PERSONA_NATURAL");
        this.CODIGO_PERSONA_JURIDICA = configuracion.getString("CODIGO_PERSONA_JURIDICA");
        
    }
     /**
     * Obtiene los meses del año de tal manera que genera una lista hasta el mes
     * actual iniciando por el primer mes que se encuentra en la tabla 
     * Certificaciones haciendo referencia al campo fecha de expedición y
     * termina en el mes actual asociado al año de búsqueda.
     *
     * @return Lista con los meses hasta el actual.
     */
    private List getListaMeses(int ano)
    {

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
    private int getPrimerAno() 
    {
        JpaGenericController<EstadisticoCertificaciones> daoArchivoConvenio = 
                new JpaGenericController<EstadisticoCertificaciones>(EstadisticoCertificaciones.class);
        
       String anual= (String)
                (daoArchivoConvenio.findAttribute("EstadisticoCertificaciones.findByAnualMinimo", null));
        if (anual != null && !anual.equals("")) 
        {
           return Integer.parseInt(anual);
        }
        return -1;
    }
    
    /**
     * Método que se encarga de cargar los paises a mostrar al usuario 
     */
    private boolean cargarPaises(){
        JpaGenericController<Pais>  dao=
                new JpaGenericController<Pais>( Pais.class );
        
        List<Pais> countries = dao.findQuery("Pais.findAll", null);
        
        if( countries!=null && !countries.isEmpty() )
        {
            this.paises.add(this.SELECCIONE);
            for( Pais p:countries){
                this.paises.add(p.getDescripcion());
            }
        }
        return this.paises!=null && !this.paises.isEmpty();
    }
    /**
     * Controlador del evento que se genera cuando se selecciona un año
     * diferente en la lista de años para el período inicial.
     *
     * @param event Evento generado por la lista de años inicial.
     */
    public void cambiarAnoInicial(ValueChangeEvent event) {
        this.anualInicial= (Integer) (event.getNewValue());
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
     * Método que se encarga de actualizar la lista de Departamentos
     * de acuerdo al departamento seleccionado.
     * @param event Evento producido cuando el usuario selecciona una opción 
     * del menú.
     */
    public void actualizarDepartamento(ValueChangeEvent event)
    {
        this.paisSeleccionado =(String)(event.getNewValue());
        
        JpaGenericController<Pais> dao = new JpaGenericController<Pais>(Pais.class);
        List<Pais> paiss = dao.findQuery("Pais.findByDescripcion", new String[]{"descripcion"}, this.paisSeleccionado);
        
        if( paiss!=null && !paiss.isEmpty() )
        {
            Pais p = paiss.get(0);
            JpaGenericController<Depto> daoDepto = 
                        new JpaGenericController<Depto>(Depto.class);
            this.departamentos = new ArrayList<Depto>();
            
                    
            List<Depto> deptos ;
            if( p.getTieneDpto() )
            {
                deptos = daoDepto.findQuery( "Depto.findByColombia", null );  
            }
            else{
                deptos = daoDepto.findQuery("Depto.findByExterior", null );
            }
            if( deptos !=null && !deptos.isEmpty() )
            {
                    this.departamentos.addAll( deptos ); 
                    
                    if( this.departamentos!=null && !this.departamentos.isEmpty() )
                    {
                        this.mostrarDepartamentos = Boolean.TRUE;
                        this.mostrarMunicipios = Boolean.FALSE;
                    } 
            }
        }
        
    }
    /**
     * Método que se encarga de actualizar la lista de municipios
     * de acuerdo al departamento seleccionado.
     * @param event Evento producido cuando el usuario selecciona una opción 
     * del menú.
     */
    public void actualizarMunicipios(ValueChangeEvent event)
    {
        this.departamentoSeleccionado = (Depto)(event.getNewValue() );
        /**
         * Se verifica que haya seleccionado un departamento.
         */
        if( this.departamentoSeleccionado !=null  )
        {
                
                    Depto departamento = this.departamentoSeleccionado;
                    JpaGenericController<Mpio> daoMunicipio =
                            new JpaGenericController<Mpio>(Mpio.class);
                    JpaGenericController<Pais> paisDao =
                            new JpaGenericController<Pais>(Pais.class);
                    
                    List<Pais> p = paisDao.findQuery("Pais.findByDescripcion", 
                            new String[]{"descripcion"}, this.paisSeleccionado );
                    Pais pais = null;
                    if( p!=null && !p.isEmpty() )
                    {
                        pais = p.get(0);
                    }
                    /**
                     * Se consultan los municipios asociados al departamento
                     * seleccionado.
                     */
                    List<Mpio> mpios = daoMunicipio.findQuery("Mpio.findByPaisDepto", 
                            new String[]{"pais","depto"}, p,departamento );
                    
                    if(mpios != null && !mpios.isEmpty() )
                    {
                        this.municipios = new ArrayList<String>();
                        this.municipios.add( this.SELECCIONE ); 
                        this.mostrarMunicipios = Boolean.TRUE;
                        for( Mpio municipio : mpios){
                            this.municipios.add( municipio.getDescripcion() );
                        }
                        this.municipioSeleccionado = this.SELECCIONE;
                       
                    }
                    else{
                      super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                         "reporterd.esadisticocotejo.noMunicipios", FacesMessage.SEVERITY_INFO);  
                    }
        }
        /**
         * Si el departamento tiene la etiqueta SELECCIONE.
         */
        else{
            this.mostrarMunicipios = Boolean.FALSE;
        }
    }
    /**
     * Método que se encarga de ejecutar todas la etapas 
     * para obtener el reporte de certificados expedidos.
     */
    public void ejecutar()
    {
        if( this.faseFechas && !this.faseSeleccionarOficinas){
            this.fase = FASE_FECHAS;
        }
        if( this.faseSeleccionarOficinas && !this.faseFechas ){
            this.fase = FASE_SELECCION_OFICINAS;
        }
        if( this.faseEstadistico && !this.faseFechas && !this.faseSeleccionarOficinas){
        }
        switch(this.fase){
            case FASE_FECHAS:
                this.etapaFechas();
                break;
            case(FASE_SELECCION_OFICINAS):{
                this.etapaSeleccionOficinas();
                break;
            }
        }
    }
        /**
     * Lógica que se encarga de desarrollar todas las acciones posteriores
     * a la selección de oficinas por parte del usuario.
     */
    private void etapaSeleccionOficinas()
    {
        
        if( this.officinasSeleccionadas!=null && !this.officinasSeleccionadas.isEmpty() )
        {
           this.listaOficinasSeleccionadas = new ArrayList<Oficina>();
           if( this.generarEstadistico() )
           {
                this.setFaseSeleccionarOficinas((boolean) Boolean.FALSE);
                this.faseEstadistico = Boolean.TRUE;  
                
               
            }
            else{
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
            }
        }
        else{
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                "reporterd.error.seleccioneAOficina", FacesMessage.SEVERITY_ERROR );
       }
    }
    /**
     * Método que se encarga de acuerdo a los paramétros especificados por 
     * el usuario(Administrador central).
     * @return Variable booleana que identifica si se genero el reporte 
     * satisfactoriamente.
     */
    private boolean generarEstadistico()
    {
        try {
            String fecha = ( this.anualInicial == this.anualFinal )? 
                        "  e.anual>=:anualInicial AND e.anual<=:anualFinal AND (e.mes>=:mesInicial  AND e.mes<=:mesFinal ) " 
                       :" ( (e.mes>=:mesInicial AND e.anual=:anualInicial  )  OR  (e.mes<=:mesFinal AND e.anual=:anualFinal ))  ";
               
            String fields ="SELECT DISTINCT p.descripcion as PAIS,d.descripcion as DEPARTAMENTO,"
                    + "m.descripcion AS MUNICIPIO , o.descripcion AS OFICINA, CONCAT_WS( p.descripcion,d.descripcion, m.descripcion,o.descripcion )  AS id " ;
            String tablas=" FROM estadisticoCertificaciones e, oficina o, pais p, depto d, mpio m " ;
            
            
            String where = " WHERE " + fecha+
                    " AND e.oficinaExpide = o.codOficina \n" +
                    " AND o.pais = p.codPais \n" +
                    " AND o.depto = d.codDepto \n" +
                    " AND o.mpio = m.mpio AND m.depto = d.codDepto AND "
                    + "  m.pais = p.codPais"
                    + " AND e.oficinaExpide  IN (:oficinas) ";
            
            
            String listOffices = "";
            List<String> parametroOficinas = new ArrayList<String>();
            for( Oficina office:this.officinasSeleccionadas)
            {
               listOffices +=" '"+office.getCodOficina()+"',";
               parametroOficinas.add( office.getCodOficina() );
            }
            
            listOffices = listOffices.substring( 0, listOffices.length()-1 );
            Map<String,Object> map = new HashMap<String,Object>();
            map.put( "anualInicial",this.anualInicial );
            map.put( "anualFinal",this.anualFinal );
            map.put( "mesInicial",(this.getMes(this.mesInicial)+1) );
            map.put( "mesFinal",(this.getMes(this.mesFinal)+1) );
            map.put( "mesFinal",(this.getMes(this.mesFinal)+1) );
            map.put( "oficinas",parametroOficinas );
            
            this.listaOficinas = listOffices;
            if( !this.paisSeleccionado.equals(this.SELECCIONE)){
                where+=" AND p.descripcion=:pais ";
                map.put( "pais",this.paisSeleccionado);
            }
            if( this.departamentoSeleccionado !=null ){
                where+=" AND d.descripcion=:departamento ";
                map.put( "departamento", this.departamentoSeleccionado.getDescripcion() );
            }
            if( !this.municipioSeleccionado.equals(this.SELECCIONE)){
                where+=" AND m.descripcion = :municipio ";
                map.put( "municipio", this.municipioSeleccionado );
            }
            JpaGenericController dao =
                    new JpaGenericController(EstadisticoCertificaciones.class);
            
            String query = fields + tablas+ where + " ORDER BY p.descripcion,d.descripcion,m.descripcion,o.descripcion";
            List rreportes = dao.executeNativeQuery(query, false, map);
            
            if( rreportes!=null && !rreportes.isEmpty() )
            {
                this.estadisticos = new ArrayList();            
                this.estadisticos.addAll(rreportes);
            }
            return (this.estadisticos!=null && !this.estadisticos.isEmpty());
          
        } catch (Exception ex) {
            Logger.getLogger(EstadisticoCertificacionesController.class.getName()).log(Level.SEVERE, null, ex);  
            return false;
        }
    }

     /**
     * Lógica que se desarrolla después de que 
     * el usuario ha seleccionado las fechas y departamentos.
     */
    private void etapaFechas()
    {
       this.formarFecha();
       int validator =  UtilidadesFecha.getInstacia().validarFecha(
                this.fechaInicioSeleccionada,this.fechaFinalSeleccionada , 6);
        
        switch(validator)
        {
            case(UtilidadesFecha.FECHA_VALIDA):
            {
                if( this.administradorCentral )
                {
                    if(this.mostrarOficinas())
                    {
                        this.faseFechas = Boolean.FALSE;
                        this.faseSeleccionarOficinas = Boolean.TRUE;
                    }
                    else{
                        /** SOLUCIÓN  #1
                        this.departamentoSeleccionado = this.SELECCIONE;
                        this.municipioSeleccionado = this.SELECCIONE;
                        this.paisSeleccionado = this.SELECCIONE;
                        this.mostrarMunicipios = Boolean.FALSE;
                        this.mostrarDepartamentos = Boolean.FALSE;
                        */
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                         "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
                    }
                }
                else
                {
                    this.officinasSeleccionadas = new ArrayList<Oficina>();
                    this.officinasSeleccionadas.add( this.oficina ); 
                    if( this.generarReporte() )
                    {
                        this.faseFechas = Boolean.FALSE;
                        this.faseReporte = Boolean.TRUE;
                    }
                    else{
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                         "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
                    }
                }
            }
            break;
            case(UtilidadesFecha.FECHA_POSTERIOR):{
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                     "reporterd.error.posterior", FacesMessage.SEVERITY_ERROR);
                break;
            }
            case(UtilidadesFecha.FECHA_PERIDO_INVALIDO):{
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                     "reporte.error.seismeses", FacesMessage.SEVERITY_ERROR);
                break;
            }
            
        }
    }
    /**
     * Método que encarga de generar el reporte para los administradores que 
     * no so centrales.
     */
    private boolean generarReporte()
    {
        
        JpaGenericController dao = 
                new JpaGenericController(EstadisticoCertificaciones.class);
        this.headersReporte = new ArrayList();
        String[] cabecera = new String[]{this.ANUAL,this.MES,this.TIPO_REGISTRO,
            this.TIPO_SOLICITANTE,this.TIPO_CERTIFICACION,this.CERTIFICAIONES_COSTO,
            this.CERTIFICAIONES_SIN_COSTO,this.NCOPIAS_SOLICITADAS};
        this.headersReporte.addAll( Arrays.asList(cabecera) );
        
         List<Integer> anuales = new ArrayList<Integer>();
         if( this.anualInicial==this.anualFinal){
             anuales.add(this.anualInicial);
         }
         else{
             anuales.add(this.anualInicial); 
             anuales.add(this.anualFinal); 
         }
         int mesi = this.getMes(this.mesInicial)+1;
         int mesf =( this.anualInicial==this.anualFinal)?  this.getMes(this.mesFinal)+1 : 12 ;
         int contador = 0;
         String oficinas ="";
         for( Oficina  o: this.officinasSeleccionadas){
             oficinas+=" '"+o.getCodOficina()+"' ,";
         }
         oficinas = oficinas.substring(0, oficinas.length()-1);
         
         this.listaOficinas = oficinas;
         this.reportes = new ArrayList<List>();
         this.totalesReportes = new ArrayList();
         for( Integer anual : anuales )
         {
             if(contador>0)
             {
                mesf =  this.getMes(this.mesFinal)+1;
                mesi=1;
             }
             for( int mes= mesi; mes<=mesf; mes++)
             {
                 try 
                 {
                     String query ="SELECT  e.anual, \n" +
                    "    e.mes,\n" +
                    "    e.tipoRegistro, \n" +
                    "    e.tipoSolicitante, \n" +
                    "    e.tipoCertificacion,\n" +
                    "    SUM(IF( e.tieneCosto='1',1,0 )) AS ConCosto,\n" +
                    "    SUM(IF( e.tieneCosto='0',1,0 )) AS SinCosto,\n" +
                    "    SUM(e.numCopias)\n" +
                    " FROM  estadisticoCertificaciones e, oficina o   \n" +
                    " WHERE  e.oficinaExpide = o.codOficina\n" +
                    "    AND o.codOficina=:codigoOficina  \n" +
                    "    AND e.anual=:anual AND  e.mes=:mes \n" +
                    " GROUP BY e.anual, e.mes,e.tipoRegistro, e.tipoSolicitante, e.tipoCertificacion";
                    
                     Map<String,Object> map = new HashMap<String,Object>();
                        map.put("codigoOficina",this.oficina.getCodOficina() );
                        map.put("anual",anual );
                        map.put("mes",mes);
                     
                     List eestadisticos =
                             dao.executeNativeQuery(query, false, map );
                     
                     if( eestadisticos!=null && !eestadisticos.isEmpty() )
                     {
                         for(Object o: eestadisticos )
                         {
                             Object[] arr=(Object[])o;
                             arr[1] = this.getNombreMesMenosUno( (String) arr[1] );
                             //cambiando 0,1  Tipo de solicitante
                             Character tipo = (Character)arr[3];
                             arr[3] = this.getTipoSolicitante( String.valueOf(tipo));
                             arr[4] = this.getTipoCertificacion(String.valueOf(arr[2]),String.valueOf(arr[4]) );
                         }
                         this.reportes.add( eestadisticos );
                         this.totalesReportes.add( this.calcularTotol(eestadisticos));
                     }
                 } 
                 catch (Exception ex) 
                 {
                     Logger.getLogger(EstadisticoCertificacionesController.class.getName()).log(Level.SEVERE, null, ex);  
                 }
             }
             contador++;
         }
        
         this.obtenerResumen();
         return this.reportes!=null && !this.reportes.isEmpty();
    }
    /**
     * Método que se encarga de calcular el total de un estadistico mensual.
     */
    private Object[] calcularTotol(List estadistico)
    {
        int  conCosto = 0;
        int  sinCosto = 0;
        int  copias = 0;
        
        for(Object o:estadistico)
        {
            Object[] registro =(Object[])o;
            if( registro.length>=7)
            {
                BigDecimal reg5 = (BigDecimal) registro[5];
                BigDecimal reg6 = (BigDecimal) registro[6];
                BigDecimal reg7 = (BigDecimal) registro[7];
                conCosto += reg5.intValue();
                sinCosto +=reg6.intValue();
                copias +=  reg7.intValue();
            }
            
        }
        Object [] total = new Object[3];
            total[0] = conCosto;
            total[1] = sinCosto;
            total[2] = copias;
        return total;
    }
    /**
     * Método que se encarga de generar el resumen para el periodo de un usuario
     * sin privilegios de administrador central.
     */
    private  void obtenerResumen(){
        try {
           String fecha = ( this.anualInicial == this.anualFinal )? 
                        " AND e.anual>=:anualInicial AND e.anual<=:anualFinal AND (e.mes>=:mesInicial  AND e.mes<=:mesFinal ) " 
                       :" AND ( (e.mes>=:mesInicial AND e.anual=:anualInicial  )  OR  (e.mes<=:mesFinal AND e.anual=:anualFinal ))  ";
           
           String query="SELECT \n" +
                    "    e.tipoRegistro,\n" +
                    "    SUM(IF( e.tieneCosto=1,1,0 )) AS ConCosto,\n" +
                    "    SUM(IF( e.tieneCosto=0,1,0 )) AS SinCosto,\n" +
                    "    SUM(e.numCopias)\n" +
                    " FROM  estadisticoCertificaciones e, oficina o   \n" +
                    " WHERE  e.oficinaExpide = o.codOficina\n" +
                    "    AND o.codOficina=:oficina  \n" +
                    fecha  +
                    " GROUP BY e.tipoRegistro";
            
            Map<String,Object> map = new HashMap<String,Object>();
                map.put( "oficina",this.oficina.getCodOficina());
                map.put( "anualInicial", this.anualInicial );
                map.put( "anualFinal", this.anualFinal );
                map.put( "mesInicial", (this.getMes(this.mesInicial)+1) );
                map.put( "mesFinal", (this.getMes(this.mesFinal)+1) );
            
            JpaGenericController dao =
                    new JpaGenericController(EstadisticoCertificaciones.class);
            
            List summary = dao.executeNativeQuery(query, false, map);
            if( summary!=null && !summary.isEmpty() )
            {
                String cabeceras []= 
                        new String[]{this.TIPO_REGISTRO, 
                        this.CERTIFICAIONES_COSTO,
                        this.CERTIFICAIONES_SIN_COSTO,this.NCOPIAS_SOLICITADAS};
                this.headerResumen = new ArrayList();
                this.headerResumen.addAll( Arrays.asList(cabeceras)); 
                this.resumenReporte = summary;
                if( this.resumenReporte!=null && !this.resumenReporte.isEmpty() ){
                    this.obtenerTotales();
                }
            }
        } catch (Exception ex) {
            Logger.getLogger(EstadisticoCertificacionesController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    /**
     * Método que se encarga de calcular los totales del resumen para 
     * administrador de oficina.
     */
    private void obtenerTotales()
    {
        int totalCosto = 0;
        int totalSinCosto = 0;
        int totalCopias = 0;
        for( Object o : this.resumenReporte)
        {
            Object[] registro = (Object[])o;
            BigDecimal  certificacionesCosto = (BigDecimal) registro[1];
            BigDecimal certificacionesSinCosto = (BigDecimal) registro[2];
            BigDecimal nCopias = (BigDecimal) registro[3];
            
            totalCosto += certificacionesCosto.intValue();
            totalSinCosto += certificacionesSinCosto.intValue();
            totalCopias += nCopias.intValue();           
        }
        Object totals [] = new Object[3]; 
               totals[0] = totalCosto;
               totals[1] = totalSinCosto;
               totals[2] = totalCopias;
        this.totalResumenReporte = totals;
               
    }  
    /**
     * Método que se encarga de generar la lista de oficinas de acuerdo al filtro
     * por periodo seleccionado por el usuario.
     */
    private boolean mostrarOficinas()
    {
        try {
            JpaGenericController dao =
                    new JpaGenericController(EstadisticoCertificaciones.class);
            
            List<EstadisticoCertificaciones> listaEstadisticos;
            String fecha = ( this.anualInicial == this.anualFinal )? 
                        " AND e.anual>=:anualInicial AND e.anual<=:anualFinal AND (e.mes>=:mesInicial  AND e.mes<=:mesFinal ) " 
                       :" AND ( (e.mes>=:mesInicial AND e.anual=:anualInicial  )  OR  (e.mes<=:mesFinal AND e.anual=:anualFinal ))  ";
               
            /**
             * Query basico que sirve para realizar el filtro más simple solo por
             * fechas.
             */
            String fields =" SELECT DISTINCT e.id, e.oficinaExpide, \n" +
                " e.tipoRegistro, e.tipoSolicitante, e.tipoCertificacion,\n" +
                " e.tieneCosto,e.anual,e.mes,e.numCertificacion,\n" +
                " e.numCopias,e.fechaYHoraCreacion, e.usuario\n" +
                " FROM estadisticoCertificaciones e, oficina o , pais p, depto d, mpio m     " ;
            String where = " WHERE o.codOficina = e.oficinaExpide\n" +
                " AND o.pais= p.codPais \n" +
                " AND o.depto = d.codDepto \n" +
                " AND o.mpio = m.mpio \n" +
                " AND d.codDepto = m.depto  " + 
                fecha ;
                   
            
            Map<String,Object> map = new HashMap<String,Object>();
                map.put("anualInicial", this.anualInicial );
                map.put("anualFinal", this.anualFinal);
                map.put("mesInicial", (this.getMes(this.mesInicial)+1) );
                map.put("mesFinal", (this.getMes(this.mesFinal)+1) );
                
            this.mostrarDepartamentos = Boolean.FALSE;
            this.mostrarMunicipios = Boolean.FALSE;
            this.mostrarPais = Boolean.FALSE;
            /**
             * Si el usuario selecciono fitro por periodo y pais.
             */            
            if( !this.paisSeleccionado.equals( this.SELECCIONE ) )
            {
                where +="  AND p.descripcion=:pais ";
                map.put("pais",this.paisSeleccionado);
                this.mostrarPais = Boolean.TRUE;
            }
             /**
             * Si el usuario selecciono fitro por periodo y pais.
             */            
            if(  this.departamentoSeleccionado !=null  )
            {
             
                where  +=" AND d.descripcion=:departamento ";
                map.put( "departamento",this.departamentoSeleccionado.getDescripcion() );
                this.mostrarDepartamentos = Boolean.TRUE;
            }
            if( !this.municipioSeleccionado.equals(this.SELECCIONE)){
                
                where += " AND m.descripcion = :municipio ";
                map.put("municipio",this.municipioSeleccionado);
                this.mostrarMunicipios = Boolean.TRUE;
            }
            String query = fields + where  + " ORDER BY o.descripcion ASC " ;
            
            listaEstadisticos = dao.executeNativeQuery(query, true, map );
            /**
             * Para cada estadístico de certifaciones de acuerdo a los filtros
             * busco la oficina que lo expidio.
             */
            if( listaEstadisticos!=null && !listaEstadisticos.isEmpty() )
            {
                this.oficinas = new ArrayList<Oficina>();
                for(EstadisticoCertificaciones e:listaEstadisticos )
                {
                    JpaGenericController<Oficina> daoOficina =
                            new JpaGenericController<Oficina>(Oficina.class);
                    String codigo = e.getOficinaExpide();
                    List<Oficina> office = daoOficina.findQuery("Oficina.findByCodOficina", 
                            new String[]{"codOficina"}, codigo);
                    if( office!=null && !office.isEmpty() ){
                        this.oficinas.add( office.get(0) ); 
                    }
                }
            }
            /**
             * Elimino los nombres  que estan duplicados.
             */
            if( this.oficinas!=null && !this.oficinas.isEmpty() )
            {
                HashSet hs = new HashSet();
                hs.addAll( this.oficinas );
                this.oficinas.clear();
                this.oficinas.addAll(hs);
                Collections.sort(this.oficinas);
            }
            return this.oficinas!=null && !this.oficinas.isEmpty();
        } catch (Exception ex) {
            Logger.getLogger(EstadisticoCertificacionesController.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }
    /**
     * Método que se encarga convertir las opciones de mes y año en fechas en
     * formato apropiado para el sistema.
     */
    public void formarFecha()
    {
        Calendar calendarInicio = Calendar.getInstance();
        Calendar calendarFin = Calendar.getInstance();

        calendarInicio.set( Calendar.MONTH,this.getMes(this.mesInicial) );
        calendarInicio.set( Calendar.YEAR,this.anualInicial );

        calendarFin.set( Calendar.MONTH,this.getMes(this.mesFinal) );
        calendarFin.set( Calendar.YEAR, this.anualFinal );
        int lastDay = UtilidadesFecha.getInstacia().getUltimoDiaMes(this.getMes(this.mesFinal));
        calendarFin.set(Calendar.DAY_OF_MONTH, lastDay );
        this.fechaInicioSeleccionada = DateOperations.getFechaFormateada(
                DateOperations.DATE_FORMAT_MMYYYY, calendarInicio.getTime());
        this.fechaFinalSeleccionada = DateOperations.getFechaFormateada(
                DateOperations.DATE_FORMAT_YYYYMMDD, calendarFin.getTime());
    }
    /**
     * Método que se encarga de verificar que tipo de certificación es. 
     * @param tipoRegistro Certificación
     * @param tipoCertificacion Tipo de certificación
     * @return  Tipo de certificación validado
     */
    public String getTipoCertificacion(String tipoRegistro,String tipoCertificacion )
    {
       return tipoRegistro.equals( this.TIPO_REGISTRO_RCD) || 
               tipoRegistro.equals( this.TIPO_REGISTRO_RCM)   ? this.NO_APLICA : 
               ( tipoRegistro.equals( this.TIPO_REGISTRO_RCN) ? tipoCertificacion : ""  );
    }
     /**
     * Convierte el nombre del mes a número para trabajar de manera adecuada con
     * esté. Se considera que los meses van de cero a once.
     *
     * @param mes a convertir
     * @return Mes en número.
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
     * Método que se encarga de generar el reporte detallado de acuerdo al 
     * estadístico seleccionado.
     * @param event Evento generado cuando se selecciona el estadístico.
     */
    public void generarReporteOnRowSelect(SelectEvent event)
    {
        JpaGenericController<EstadisticoCertificaciones> dao=
                new JpaGenericController<EstadisticoCertificaciones>(EstadisticoCertificaciones.class);
       
        
        if( this.estadisticoSeleccionado !=null )
        {
            
            /**
             * Se generar el detalle del estadistico.
             */
            try {
                String fecha = ( this.anualInicial == this.anualFinal )? 
                        " AND e.anual>=:anualInicial AND e.anual<=:anualFinal AND (e.mes>=:mesInicial  AND e.mes<=:mesFinal ) " 
                       :" AND ( (e.mes>=:mesInicial AND e.anual=:anualInicial  )  OR  (e.mes<=:mesFinal AND e.anual=:anualFinal ))  ";
               
                String pais = (String) this.estadisticoSeleccionado[0];
                String departamento = (String) this.estadisticoSeleccionado[1];
                String municipio = (String) this.estadisticoSeleccionado[2];
                String Officina = (String) this.estadisticoSeleccionado[3];

                String query ="SELECT \n" +
                    "    e.anual,"
                        + "e.mes, \n" +
                    "    e.tipoRegistro, \n" +
                    "    e.tipoSolicitante, \n" +
                    "    IF(e.tipoRegistro=:RCD OR e.tipoRegistro=:RCM, :NOAPLICA ,IF(e.tipoRegistro=:RCN ,e.tipoCertificacion,'' ) ), \n" +
                    "    e.oficinaExpide, \n" +
                    "    o.descripcion, \n" +
                    "    d.descripcion, \n" +
                    "    m.descripcion, \n" +
                    "    p.descripcion, \n" +
                    "    SUM( IF(e.tieneCosto='1',1,0) ) AS CON_COSTO, \n" +
                    "    SUM( IF(e.tieneCosto='0',1,0) ) AS SIN_COSTO, \n" +
                    "    SUM(e.numCopias) \n" +
                    " FROM  estadisticoCertificaciones e, oficina o, depto d,mpio m,pais p \n" +
                    " WHERE e.oficinaExpide=o.codOficina \n" +
                    " AND o.depto = d.codDepto \n" +
                    " AND m.mpio=o.mpio \n" +
                    " AND d.codDepto=m.depto \n" +
                    " AND p.codPais=o.pais \n" +
                      fecha +
                    " AND p.descripcion=:pais  \n" +
                    " AND d.descripcion=:departamento  \n" +
                    " AND m.descripcion=:municipio  \n" +
                    " AND o.descripcion=:oficina  "+ 
                    " GROUP BY e.anual,e.mes,p.descripcion,d.descripcion, \n  " +
                    " m.descripcion,o.codOficina,e.anual,e.mes, e.tipoRegistro,e.tipoSolicitante,e.tipoCertificacion \n" +
                    " ORDER BY p.descripcion,d.descripcion,\n " +
                    " m.descripcion,o.codOficina, e.anual,e.mes,e.tipoRegistro ASC";

                Map<String,Object> parametros = new HashMap<String,Object>();
                parametros.put("oficina",Officina );
                parametros.put("pais",pais);
                parametros.put("departamento",departamento);
                parametros.put("municipio",municipio);
                parametros.put("anualInicial",this.anualInicial );
                parametros.put("anualFinal",this.anualFinal );
                parametros.put("mesInicial",(this.getMes(this.mesInicial)+1));
                parametros.put("mesFinal",(this.getMes(this.mesFinal)+1));
                parametros.put("RCD",this.TIPO_REGISTRO_RCD);
                parametros.put("RCM",this.TIPO_REGISTRO_RCM);
                parametros.put("NOAPLICA",this.NO_APLICA);
                parametros.put("RCN",this.TIPO_REGISTRO_RCN);
                this.reporte = dao.executeNativeQuery(query, false, parametros ); 

                if( this.reporte!=null &&!this.reporte.isEmpty() )
                {
                    this.resumen = new ArrayList<Resumen>();
                    String cabeceras []= new String[]{this.TIPO_REGISTRO, 
                        this.CERTIFICAIONES_COSTO,this.CERTIFICAIONES_SIN_COSTO,this.NCOPIAS_SOLICITADAS};
                    
                    this.headerResumen = new ArrayList();
                    this.headerResumen.addAll( Arrays.asList(cabeceras)); 
                    Map<String,Object[]> map = 
                        new HashMap<String,Object[]>();
                    
                    for(Object  e: reporte)
                    {
                        Object []arreglo = (Object[])e;
                        
                        map.put( String.valueOf(arreglo[5]) +String.valueOf(arreglo[0])
                                + String.valueOf(arreglo[1]) , arreglo );
                    }
                    List report = new ArrayList();
                    
                    for( String key : map.keySet() ){
                        Object[] e = map.get(key);
                        report.add(e);
                    }
                    
                    for( Object e: report)
                    {
                        Object []arreglo = (Object[])e;
                        Resumen summary= 
                                this.generarResumen(Officina, pais, departamento, 
                                        municipio, String.valueOf(arreglo[1]), String.valueOf(arreglo[0]) );
                        if( summary !=null)
                        {
                            this.resumen.add( summary ); 
                        }
                    }
                    /**
                     * Calculando el total por mes del detalle
                     */
                    if( this.resumen!=null && !this.resumen.isEmpty() )
                    { 
                        
                        for(Resumen r: this.resumen)
                        {
                            int conCosto = 0;
                            int sinCosto = 0;
                            int copias = 0;
                            
                            for( Object  o : r.getDetalle())
                            {
                                 Object registro[]=(Object[])o;
                                 int reg5 =Integer.parseInt( String.valueOf(registro[1]));
                                 int reg6 = Integer.parseInt( String.valueOf( registro[2]));
                                 int  reg7 = Integer.parseInt( String.valueOf(registro[3]));
                                 conCosto += reg5;
                                 sinCosto +=reg6;
                                 copias +=  reg7;
                            }
                            List totales = new ArrayList();
                            totales.add(this.TOTALES_LABEL);
                            totales.add(conCosto);
                            totales.add(sinCosto);
                            totales.add(copias);
                            r.setTotales(totales);
                        }
                        
                        
                    }
                    
                    this.mostrarEstadisticoDestallado = Boolean.TRUE;
                }
                else{
                     this.mostrarEstadisticoDestallado = Boolean.FALSE;
                }
            } 
            catch (Exception ex) 
            {
                Logger.getLogger(EstadisticoCertificacionesController.class.getName()).log(Level.SEVERE, null, ex);
                this.reporte = null;
                this.mostrarEstadisticoDestallado = Boolean.FALSE;
            }
        }
    }
    /**
     * Método que se encarga de generar el resumen para una entidad en un mes
     * especifico.
     */
    private Resumen  generarResumen( String officina, String pais, 
            String departamento, 
            String municipio,
            String mes, String anual)
    {
        try {
            String query ="SELECT e.tipoRegistro, " +
                    "       SUM(IF( e.tieneCosto='1', 1,0 ) ) AS CON_COSTO, " +
                    "       SUM(IF( e.tieneCosto='0', 1,0 ) ) AS SIN_COSTO," +
                    "       SUM(e.numCopias) " +
                    " FROM  estadisticoCertificaciones e, oficina o, pais p , " +
                    "    depto d, mpio m " +
                    " WHERE  e.oficinaExpide = o.codOficina  " +
                    "      AND o.pais = p.codPais " +
                    "      AND o.depto = d.codDepto " +
                    "      AND m.depto = d.codDepto " +
                    "      AND o.mpio = m.mpio  " +
                    " AND o.descripcion= :oficina  "+
                    " AND p.descripcion= :pais " +
                    " AND d.descripcion= :departamento" +
                    " and m.descripcion= :municipio "+
                    "      AND e.anual= :anual " +
                    "      AND e.mes= :mes  " +
                    " GROUP BY e.tipoRegistro  "+
                    " ORDER BY e.mes,e.anual ASC";
            
            Map<String,Object> map = new HashMap<String,Object>();
                map.put( "oficina",officina );
                map.put( "pais",pais );
                map.put( "departamento",departamento );
                map.put( "municipio",municipio );
                map.put( "anual",anual );
                map.put( "mes",mes );
            
            JpaGenericController dao =
                    new JpaGenericController( EstadisticoCertificaciones.class );
            
            
            List summary = dao.executeNativeQuery( query, false, map );
            List arreglo = new ArrayList();
            
            for( Object o:summary)
            {
                Object []arr = (Object[])o;
                Object []newobj = new Object[arr.length];
                for( int i=0; i<arr.length; i++)
                {
                   newobj[i]=  String.valueOf(arr[i]);
    
                }
                arreglo.add( newobj );
            }
            int mess = Integer.parseInt(mes);
            String month = UtilidadesFecha.getInstacia().getNombreMes( mess-1 );
            return  new Resumen( anual, month, arreglo );
        } catch (Exception ex) {
            Logger.getLogger(EstadisticoCertificacionesController.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    } 
 
    /**
     * Método que permite controla el evento cuando un usuario selecciona la
     * opción de exportar el estadístico para generarlo en formato pdf o excel.
     */
    public void etapaExportar() 
    {
        if (this.formatoSeleccionado.equals("")) 
        {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporte.informe.error.seleccione", FacesMessage.SEVERITY_ERROR);
        } else 
        {
           
            if (this.getFormatoSeleccionado().equals(Exporter.PDF)) {
                this.exportarAPDF();
            }
            if (this.getFormatoSeleccionado().equals(Exporter.EXCEL)) {
                this.exportarAExcel();
            }
        }
    }
    /**
     * Método encargado de  generar el estadístico en formato pdf.
     */
    public void exportarAPDF() {
        if( this.administradorCentral ){
            this.exportar("EstadisticoCertificaciones.jasper", Exporter.TYPEEXPORT_PDF);
        }
        else{
            this.exportar("EstadisticoCertificacionesOf.jasper", Exporter.TYPEEXPORT_PDF);
        }
        
    }
     /**
     * Método encargado de generar el estadístico en a Excel.
     */
    public void exportarAExcel() {
        if( this.administradorCentral ){
            this.exportar("EstadisticoCertificaciones.jasper", Exporter.TYPEEXPORT_EXCEL);
        }
        else{
            this.exportar("EstadisticoCertificacionesOf.jasper", Exporter.TYPEEXPORT_EXCEL);
        }
    }
     /**
     * Método que se encarga de exportar el reporte
     *
     * @param report Ruta de reporte .jasper
     * @param typeExport Formato a exportar, pdf o excel.
     *
     */
    public void exportar(String report, String typeExport) 
    {
        Map parametros = new HashMap();
          try {
            
            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();
            
             Session session = em.unwrap(Session.class);
             SessionFactoryImplementor sessionFactoryImplementation = (SessionFactoryImplementor) 
                     session.getSessionFactory();
             org.hibernate.connection.ConnectionProvider 
                     connectionProvider = sessionFactoryImplementation.getConnectionProvider();
             
             Connection c = connectionProvider.getConnection();
             
           
             if( c!=null)
             {
                parametros.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                parametros.put( "REPORT_CONNECTION",c);
                parametros.put( "anualInicial", String.valueOf(this.anualInicial));
                parametros.put( "anualFinal", String.valueOf(this.anualFinal ));
                parametros.put( "mesInicial",(this.getMes(this.mesInicial)+1 ) );
                parametros.put( "mesFinal",(this.getMes(this.mesFinal)+1) ); 
                parametros.put( "fechaInicial",this.fechaInicioSeleccionada ); 
                parametros.put( "fechaFinal",this.fechaFinalSeleccionada ); 
                parametros.put( "pais", this.paisSeleccionado );
                String depto = ( this.departamentoSeleccionado !=null ) ?
                        this.departamentoSeleccionado.getDescripcion() : this.SELECCIONE;
                parametros.put( "departamento",depto );
                parametros.put( "municipio", this.municipioSeleccionado );
                parametros.put( "listaOficinas", this.listaOficinas );
                
                Exporter exporter = new Exporter(report, parametros, 
                       null, "EstadisticoCertificaciones" );
                
                if (typeExport.equals(Exporter.TYPEEXPORT_PDF)) {
                  exporter.exportarAPDF(c);
                }
                if (typeExport.equals(Exporter.TYPEEXPORT_EXCEL)) {
                  exporter.exportarAExcel(c);
                }
                FacesContext.getCurrentInstance().responseComplete();
             }     
        } 
        catch (HibernateException ex) 
        {
            Logger.getLogger(EstadisticoCotejoController.class.getName()).log(Level.SEVERE, 
                    "Error al obtener la conexión de hibernate", ex);
        } catch (SQLException ex) {
            Logger.getLogger(EstadisticoCotejoController.class.getName()+"Error al obtener la conexión de Hibernate").
                    log(Level.SEVERE, null, ex);
        }
    }
    /**
     * Método que se encarga de transformar el tipo de solicitante en
     * el adecuado.
     * 
     * @param code Código del solicitante
     * @return Tipo de solicitante
     */
    public String getTipoSolicitante( String code )
    {
        return code.equals( this.CODIGO_PERSONA_JURIDICA) ? this.PERSONA_JURIDICA 
                : (code.equals(this.CODIGO_PERSONA_NATURAL) ? this.PERSONA_NATURAL : code ); 
    }
    /**
     * Método que muestra el nombre de un mes de acuerdo a l número del mes.
     * 
     * @param mes Mes al cual obtener el nombre.
     * @return Nombre del mes convertido.
     */
    public String  getNombreMes(String  mes)
    {
        return UtilidadesFecha.getInstacia().getNombreMes( Integer.parseInt(mes));
    }
      /**
     * Método que muestra el nombre de un mes de acuerdo a l número del mes.
     * 
     * @param mes Mes al cual obtener el nombre.
     * @return Nombre del mes convertido.
     */
    public String  getNombreMesMenosUno(String  mes)
    {
        return UtilidadesFecha.getInstacia().getNombreMes( Integer.parseInt(mes)-1);
    }
    
    /**
     * Método que se ejecuta cuando un registro es deseleccionado.
     * @param event Evento generado cuando se deselecciona el detalle.
     */
    public void deseleccionar(UnselectEvent event){
        this.reporte = null;
        this.mostrarEstadisticoDestallado = Boolean.FALSE;
    }
    /**
     * Retorna si el usuario en el sistema posee permisos como administrador
     * de nivel central.
     * @return  {@link #administradorCentral}.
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
     * Retorna la oficina asociada al usuario en el sistema.
     * @return {@link #oficina}
     */
    public Oficina getOficina() {
        return oficina;
    }
    /**
     * Establece la oficia a la que pertenece el usuario que se encuentra en el
     * sistema.
     * @param oficina Datos de la oficina a la cual pertenece el usuario en el 
     * sistema.
     */
    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }
    /**
     * Retorna el nombre del mes inicial seleccionado por el usuario 
     * para conformar la fecha de inicio del periodo de consulta.
     * @return {@link #mesInicial}.
     */
    public String getMesInicial() {
        return mesInicial;
    }

    /**
     * Establece el nombre del mes inicial seleccionado por el usuario 
     * para conformar la fecha de inicio del periodo de consulta.
     * @param mesInicial Mes seleccionado por el usuario.
     */
    public void setMesInicial(String mesInicial) {
        this.mesInicial = mesInicial;
    }

    /**
     * Retorna el año inicial seleccionado por el usuario 
     * para conformar la fecha de inicio del periodo de consulta.
     * @return {@link #anualInicial}.
     */
    public int getAnualInicial() {
        return anualInicial;
    }

    /**
     * Establece el año inicial seleccionado por el usuario 
     * para conformar la fecha de inicio del periodo de consulta.
     * @param anualInicial Año seleccionado por el usuario.
     */
    public void setAnualInicial(int anualInicial) {
        this.anualInicial = anualInicial;
    }

    /**
     * Retorna el nombre del mes final seleccionado por el usuario 
     * para conformar la fecha de final del periodo de consulta.
     * @return {@link #mesFinal}.
     */
    public String getMesFinal() {
        return mesFinal;
    }

    /**
     * Establece el nombre del mes final seleccionado por el usuario 
     * para conformar la fecha de final del periodo de consulta.
     * @param mesFinal Mes seleccionado por el usuario.
     */
    public void setMesFinal(String mesFinal) {
        this.mesFinal = mesFinal;
    }

    /**
     * Retorna el año final seleccionado por el usuario 
     * para conformar la fecha de final del periodo de consulta.
     * @return {@link #anualFinal}.
     */
    public int getAnualFinal() {
        return anualFinal;
    }

    /**
     * Establece el año final seleccionado por el usuario 
     * para conformar la fecha de final del periodo de consulta.
     * @param anualFinal Año seleccionado por el usuario.
     */
    public void setAnualFinal(int anualFinal) {
        this.anualFinal = anualFinal;
    }

    /**
     * Retorna el estado actual de la fase fechas. Si le usuario se encuentra en 
     * filtrado la consulta de certificados por fechas entonces el valor de esta
     * variable será verdadero de lo contrario será falso.
     * @return {@link #faseFechas}.
     */
    public boolean isFaseFechas() {
        return faseFechas;
    }

    /**
     * Establece el estado actual de la fase fechas. Si le usuario se encuentra en 
     * filtrado la consulta de certificados por fechas entonces el valor de esta
     * variable será verdadero de lo contrario será falso.
     * @param faseFechas Variable booleana para indicar el cambio de fase.
     */
    public void setFaseFechas(boolean faseFechas) {
        this.faseFechas = faseFechas;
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
     * Retorna la lista  que deben mostrarse al usuario para 
     * formar la fecha final del período de consulta de estadístico.
     * @return {@link #mesesFin}
     */
    public List<String> getMesesFin() {
        return mesesFin;
    }

    /**
     * Establece la lista de meses que deben conformar la fecha final que debe
     * seleccionar el usuario.
     * @param mesesFin Nueva lista de meses a para conformar el período de 
     * producción del estadístico.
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
     * Establece la lista de años que se va a mostrar al usuario para conformar
     * la fecha final.
     * @param anosFin Nueva lista de años que conforman la fecha final del período
     * de producción del estadístico.
     */
    public void setAnosFin(List<Integer> anosFin) {
        this.anosFin = anosFin;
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
     * Retorna el estado actual para conocer si se deben mostrar la lista de 
     * municipios e información relacionada con estos.
     * @return {@link #mostrarMunicipios}
     */
    public boolean isMostrarMunicipios() {
        return mostrarMunicipios;
    }

    /**Establece el estado actual para la variable {@link #mostrarMunicipios} 
     * para determinar si se deben mostrar la lista de municipios e información
     * relacionada con municipios(etiquetas, mensajes,. etc).
     * @param mostrarMunicipios Estado booleano para cambiar el estado actual.
     */
    public void setMostrarMunicipios(boolean mostrarMunicipios) {
        this.mostrarMunicipios = mostrarMunicipios;
    }

    /**
     * Retorna el estado actual de la variable booleana que permite 
     * mostrar o no información relacionada con los departamentos.
     * @return {@link #mostrarDepartamentos}
     */
    public boolean isMostrarDepartamentos() {
        return mostrarDepartamentos;
    }

    /**
     * Establece el estado actual si se deben mostrar datos relacionados con 
     * el departamento.
     * @param mostrarDepartamentos Nuevo estado booleano.
     */
    public void setMostrarDepartamentos(boolean mostrarDepartamentos) {
        this.mostrarDepartamentos = mostrarDepartamentos;
    }
    /**
     * Retorna el departamento seleccionado por el usuario cuando seleccionó los
     * filtros para la producción del estadístico.
     * @return {@link #departamentoSeleccionado}
     */
    public Depto getDepartamentoSeleccionado() {
        return departamentoSeleccionado;
    }

    /**
     * Establece el departamento para aplicar filtro y generar el estadístico
     * @param departamentoSeleccionado Nombre del departamento que selecciona el 
     * usuario.
     */
    public void setDepartamentoSeleccionado(Depto departamentoSeleccionado) {
        this.departamentoSeleccionado = departamentoSeleccionado;
    }
    /**
     *  Retorna la lista de países a mostrar al usuario para la selección
     * de filtros de la consulta para formar el estadístico.
     * @return {@link #paises}
     */
    public List<String> getPaises() {
        return paises;
    }

    /**
     * Establece la lista de departamentos a mostrar al usuario.
     * @param paises Lista de países.
     */
    public void setPaises(List<String> paises) {
        this.paises = paises;
    }
     /**
     * Retorna la lista de departamentos a mostrar al usuario para la selección
     * de filtros de la consulta para formar el estadístico.
     * @return {@link #departamentos}
     */
    public List<Depto> getDepartamentos() {
        return departamentos;
    }
    /**
     * Establece la lista de departamentos a mostrar al usuario. 
     * @param departamentos Lista de departamentos.
     */
    public void setDepartamentos(List<Depto> departamentos) {
        this.departamentos = departamentos;
    }

    /**
     * Retorna la lista de municipios que se muestran al usuario para seleccionar
     * como filtro.
     * @return {@link #municipios}
     */
    public List<String> getMunicipios() {
        return municipios;
    }

    /**
     * Establece la lista de municipios que se muestran al usuario para
     * conformar los filtros para generar el estadístico.
     * @param municipios Lista de municipios de acuerdo al departamento 
     * seleccionado.
     */
    public void setMunicipios(List<String> municipios) {
        this.municipios = municipios;
    }

    /**
     * Retorna la lista de países que se muestran al usuario para seleccionar
     * como filtro.
     * @return {@link #paisSeleccionado}
     */
    public String getPaisSeleccionado() {
        return paisSeleccionado;
    }

    /**
     * Establece la lista de países que se muestran al usuario para
     * conformar los filtros para generar el estadístico.
     * @param paisSeleccionado Lista de países
     */
    public void setPaisSeleccionado(String paisSeleccionado) {
        this.paisSeleccionado = paisSeleccionado;
    }
     /**
     * Retorna el municipio seleccionado por el usuario para obtener el estadístico.
     * @return {@link #municipioSeleccionado}
     */
    public String getMunicipioSeleccionado() {
        return municipioSeleccionado;
    }

    /**Establece el municipio para aplicar filtro y generar el estadístico.
     * @param municipioSeleccionado Nombre del municipio seleccionado por el 
     * usuario.
     */
    public void setMunicipioSeleccionado(String municipioSeleccionado) {
        this.municipioSeleccionado = municipioSeleccionado;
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
     * Retorna el estado actual de la variable booleana que permite 
     * mostrar o no información relacionada con los países.
     * @return {@link #mostrarPais}
     */
    public boolean isMostrarPais() {
        return mostrarPais;
    }
    /**
     * Estado el estado actual de la variable booleana que permite 
     * mostrar o no información relacionada con los departamentos.
     * @param mostrarPais Nuevo estado booleano.
     */
    public void setMostrarPais(boolean mostrarPais) {
        this.mostrarPais = mostrarPais;
    }
        /**
     * Retorna el estado actual booleano de la fase de selección de oficinas 
     * para conocer si el usuario se encuentra en esta etapa.
     * @return {@link #faseSeleccionarOficinas}
     */
    public boolean isFaseSeleccionarOficinas() {
        return faseSeleccionarOficinas;
    }

    /**
     * Establece el estado actual de la etapa en la que el usuario selecciona 
     * oficinas para aplicar filtro y generar el estadístico de reportes de 
     * defunción.
     * @param faseSeleccionarOficinas Valor booleano para cambiar de fase. Si el 
     * valor es true significa que se pasa a esta fase si es false significa que 
     * aún no se encuentra en esta fase o que se está abandonando.
     */
    public void setFaseSeleccionarOficinas(boolean faseSeleccionarOficinas) {
        this.faseSeleccionarOficinas = faseSeleccionarOficinas;
    }
     /**
     * Obtiene las oficinas que están asociadas a los reportes de defunción.
     * @return {@link #oficinas}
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
     * Retorna el estado actual de la fase para mostrar los estadísticos
     * de reportes de defunción. Si el usuario se encuentra en esta fase el valor
     * será true de lo contrario false.
     * @return {@link #faseEstadistico}
     */
    public boolean isFaseEstadistico() {
        return faseEstadistico;
    }

    /**
     * Establece el valor actual para la fecha en la que el usuario selecciona
     * un estadístico para mostrar el estadístico de reportes de defunción.
     * @param faseEstadistico Valor booleano que permite conocer si se debe o no
     * mostrar esta fase al usuario.
     */
    public void setFaseEstadistico(boolean faseEstadistico) {
        this.faseEstadistico = faseEstadistico;
    }  
    /**
     * Retorna la información de los estadísticos que se muestran al usuario
     * de acuerdo a los filtros seleccionados por este.
     * @return {@link #estadisticos}
     */
    public List getEstadisticos() {
        return estadisticos;
    }

    /**
     * Establece los datos relacionados con los estadísticos a mostrar al usuario
     * de acuerdo a los filtros que el mismo selecciona.
     * @param estadisticos Lista de datos estadísticos
     */
    public void setEstadisticos(List estadisticos) {
        this.estadisticos = estadisticos;
    }
   
      /**
     * Retorna la lista de información que conforman el detalle estadístico
     * de acuerdo a la entidad y al mes seleccionada por el usuario.
     * @return {@link #reporte}
     */
    public List getReporte() {
        return reporte;
    }

    /**
     * Establece la lista de datos que conforman el estadístico detallado.
     * @param reporte Nueva lista de datos de estadísticos de reportes de 
     * defunción de acuerdo a la entidad seleccionada por el usuario.
     */
    public void setReporte(List reporte) {
        this.reporte = reporte;
    }

    /**
     * Retorna el estado actual para mostrar el detalle de cotejo, si retorna
     * true el detalle se muestra de lo contrario no.
     * @return {@link #mostrarEstadisticoDestallado}
     */
    public boolean isMostrarEstadisticoDestallado() {
        return mostrarEstadisticoDestallado;
    }

    /**
     * Establece  si se debe mostrar al usuario el estadístico detallado de cotejo
     * si el usuario selecciona una entidad para desplegarlo.
     * @param mostrarEstadisticoDestallado Valor booleano que determina si se 
     * muestra o no el detalle.
     */
    public void setMostrarEstadisticoDestallado(boolean mostrarEstadisticoDestallado) {
        this.mostrarEstadisticoDestallado = mostrarEstadisticoDestallado;
    }
    /**
     * Retorna el estadístico seleccionado por el usuario para mostrar el 
     * detalle referente a este.
     * @return {@link #estadisticoSeleccionado}
     */
    public Object[] getEstadisticoSeleccionado() {
        return estadisticoSeleccionado;
    }

    /**
     * Establece el estadístico seleccionado por el usuario para mostrar el 
     * detalle referente a este
     * @param estadisticoSeleccionado Nuevo estadístico de reportes de defunción
     * en la tabla de  estadísticos.
     */
    public void setEstadisticoSeleccionado(Object[] estadisticoSeleccionado) {
        this.estadisticoSeleccionado = estadisticoSeleccionado;
    }

    /**
     * Retorna la lista que genera el resumen del detalle del estadístico
     * de certificación por mes y año de una entidad en especial.
     * @return {@link #resumen}
     */
    public List<Resumen> getResumen() {
        return resumen;
    }

    /**
     * Establece el resumen que se va mostrar al usuario.
     * @param resumen Nueva lista con el resumen.
     */
    public void setResumen(List<Resumen> resumen) {
        this.resumen = resumen;
    }

    /**
     * Retorna la lista de los nombres de las cabeceras del resumen estadístico.
     * @return {@link #headerResumen}
     */
    public List getHeaderResumen() {
        return headerResumen;
    }

    /**
     * Establece la lista de los nombres de las cabeceras del resumen estadístico.
     * @param headerResumen Lista de los nombres de las cabeceras.
     */
    public void setHeaderResumen(List headerResumen) {
        this.headerResumen = headerResumen;
    }

    /**
     * Retorna el mapa de las oficinas seleccionadas por el usuario para generar
     * el estadístico.
     * @return {@link #officinasSeleccionadas}
     */
    public List<Oficina> getOfficinasSeleccionadas() {
        return officinasSeleccionadas;
    }

    /**
     * Establece la lista de oficinas para realizar filtros.
     * @param officinasSeleccionadas Lista de oficinas seleccionadas por el 
     * usuario.
     */
    public void setOfficinasSeleccionadas(List<Oficina> officinasSeleccionadas) {
        this.officinasSeleccionadas = officinasSeleccionadas;
    }

    /**
     * Retorna el estado actual de la fase reporte, si un administrador de oficina
     * se encuentra en el sistema y esta observando el estadístico el valor será
     * true de lo contrario será false.
     * @return {@link #faseReporte}
     */
    public boolean isFaseReporte() {
        return faseReporte;
    }

    /**
     * Retorna el estado actual de la fase reporte, si un administrador de oficina
     * se encuentra en el sistema y está observando el estadístico el valor será
     * true de lo contrario será false.
     * @param faseReporte Variable booleana que cambia indicando que se cambia de 
     * fase o llega a la fase.
     */
    public void setFaseReporte(boolean faseReporte) {
        this.faseReporte = faseReporte;
    }

    /**
     * Retorna el listado con cada uno de los estadístico generados por mes a 
     * presentar  al administrador de una oficina
     * @return {@link #reportes}
     */
    public List< List> getReportes() {
        return reportes;
    }

    /**
     * Establece el listado con cada uno de los estadístico generados por mes a 
     * presentar  al administrador de una oficina
     * @param reportes Estadísticos generados por el sistema.
     */
    public void setReportes(List<List> reportes) {
        this.reportes = reportes;
    }

    /**
     * Obtiene las cabeceras dinámicas de los reportes.
     * @return {@link #reportes}
     */
    public List getHeadersReporte() {
        return headersReporte;
    }

    /**
     * Establece las cabeceras dinámicas de los reportes.
     * @param headersReporte Lista de los nombres de las cabeceras de los reportes.
     */
    public void setHeadersReporte(List headersReporte) {
        this.headersReporte = headersReporte;
    }

    /**
     * Retorna un arreglo con los totales para cada mes generado en el estadístico.
     * @return {@link #totalesReportes}
     */
    public List getTotalesReportes() {
        return totalesReportes;
    }

    /**
     * Establece la lista con los resultados de los totales generados por cada
     * mes en el estadístico.
     * @param totalesReportes Lista con los cálculos de los totales por mes.
     */
    public void setTotalesReportes(List totalesReportes) {
        this.totalesReportes = totalesReportes;
    }

    /**
     * Retorna una lista que contiene el resumen del periodo seleccionado por el
     * usuario.
     * @return {@link #resumenReporte}
     */
    public List getResumenReporte() {
        return resumenReporte;
    }

    /**
     * Establece una lista que contiene el resumen del periodo seleccionado por el
     * usuario.
     * @param resumenReporte Lista con el resumen en el periodo.
     */
    public void setResumenReporte(List resumenReporte) {
        this.resumenReporte = resumenReporte;
    }

    /**
     * Retorna Un arreglo con los totales del resumen del reporte para un 
     * administrador de oficina.
     * @return {@link #totalResumenReporte}
     */
    public Object[] getTotalResumenReporte() {
        return totalResumenReporte;
    }

    /**
     * Establece los totales para el resumen del reporte.
     * @param totalResumenReporte Arreglo con los valores de los totales.
     */
    public void setTotalResumenReporte(Object[] totalResumenReporte) {
        this.totalResumenReporte = totalResumenReporte;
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
     * Obtiene la lista con los totales por mes generados en el resumen.
     * @return {@link #totalesResumen }
     */
    public List getTotalesResumen() {
        return totalesResumen;
    }

    /**
     * Establece los valores de los totales por mes  para mostrar en la 
     * tabla del  resumen del estadístico.
     * @param totalesResumen Nueva lista con los totales
     */
    public void setTotalesResumen(List totalesResumen) {
        this.totalesResumen = totalesResumen;
    }
}
