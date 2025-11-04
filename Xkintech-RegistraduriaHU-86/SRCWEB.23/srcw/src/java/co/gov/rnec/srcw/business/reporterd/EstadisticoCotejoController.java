/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporterd;

import co.gov.rnec.srcw.business.reporte.Exporter;
import co.gov.rnec.srcw.business.reporte.UtilidadesFecha;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.EstadisticoRD;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.AdminValidator;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.math.BigInteger;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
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
import javax.faces.event.ValueChangeEvent;
import javax.persistence.EntityManager;
import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.engine.SessionFactoryImplementor;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;

/**
 * Clase encargada de proporcionar la lógica la vista estadisticoCotejo.xhtml
 * para generar el estadístico cotejo.
 * 
 * <p>Modificacion</p>
 * <ul>
 * <li>Se cambia el tipo de objeto del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se elimina el metodo {@code asociarOficinaUsuario}</li>
 * </ul>
 * <p>Jose Polo 25/10/2018</p>
 * 
 * @author Cristian Camilo Chaparro Africano. 
 */
@ManagedBean
@ViewScoped
public class EstadisticoCotejoController extends AbstractCtrl implements Serializable {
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
     * Meses del año.
     */
    private final String[] mesesArray = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo",
        "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };
    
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
     * Variable booleana que identificar que el usuario se encuentra en la 
     * fase de filtro por fechas.
     */
    private boolean faseFechas = Boolean.TRUE;
    
    /**
     * Variable booleana que identificar que el usuario se encuentra en la 
     * fase de seleccion de oficinas.
     */
    private boolean faseSeleccionarOficinas = Boolean.FALSE;
    /**
     * Variable booleana que identificar que el usuario se encuentra en la 
     * fase de seleccion de departamento o muncipios
     */
    private boolean faseUbicacion = Boolean.FALSE;
    
    /**
     * Fase actual en la que se encuentra el usuario.
     */
    private int fase;
    
    /**
     * Lista de los departamentos a las que pertencen las diferentes 
     * oficinas.
     */
    private List<String> departamentos;
    
    /**
     * Lista de los municipios a las que pertencen las diferentes 
     * oficinas.
     */
    private List<String> municipios;
    
    /**
     * Departamento seleccionado por el usuario para aplicar el filtro
     * a las oficinas.
     */
    private String departamentoSeleccionado = "";
    
    /**
     * Departamento seleccionado por el usuario para aplicar el filtro
     * a las oficinas.
     */
    private String municipioSeleccionado = "";
    
    /**
     * Boundle para obtener los mensajes predeterminados.
     */
    private ResourceBundle mensajes;
    
    /**
     * Mensaje predeterminado a mostrar en las listas de municipios y 
     * departamentos.
     */
    private String SELECCIONE;
    
    /**
     * Mensaje predeterminado a mostrar cuando no se encuentran municipios 
     * asociados a un departamento.
     */
    private String NO_MUNICIPIOS;
    
    /**
     * Variable que identifica que se encuentra en la fase de filtro
     * por fechas.
     */
    public static final int FASE_FECHAS = 0;
    
    /**
     * Variable que identifica que se encuentra en la fase de filtro
     * por departamento o municipio.
     */
    public static final int FASE_UBICACION = 1;
    
    /**
     * Variable que identifica que se encuentra en la fase de filtro
     * por fechas.
     */
    public static final int FASE_SELECCION_OFICINAS = 2;
    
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
     * Permite conocer si las consultas realizadas por los usuarios generan
     * registros que mostrar.
     */
    private boolean  existenRegistros;
    
    /**
     * Variable booleana que permite conocoer al sistema que el usuario se 
     * encuentra observando el estadístico de acuerdo a los datos especificados
     * por este.
     */
    private boolean faseEstadistico = Boolean.FALSE;
    
    /**
     * Número de filas por tabla a mostrar  para configurar el paginador
     * de la tabla a mostrar.
     */
    private  int  NUMERO_REGISTROS_PAGINADOR;
    
    /**
     * Nombre de salida con el cual será nombrado el reporte
     * generado en PDF o Excel.
     */
    private final String NOMBRE_ARCHIVO_REPORTE = "EstadisticoCotejo";
    /**
     * Formato seleccionado por el usuario cuando va a exportar
     * el listado.
     */
    private String formatoSeleccionado;
    
    /**
     * Estadistico al cual se le va a consultar  datos de manera especifica
     * por mes.
     */
    private Object[] estadisticoSeleccionado;
    
    /**
     * Estadisticos que se muestan al usuario para que seleccione a cual
     * desea observar un reporte especifico.
     */
    private List estadisticos;
    
    /**
     * Lista con los datos de un estadistico en especifico.
     */
    private List<EstadisticoRD> reporte;
    
    /**
     * Totales por reporte seleccionado en el estadistico.
     */
    private EstadisticoRD totalesReporte;
    
    /**
     * Variable que permite controlar a la vista si se debe mostrar el
     * estadistico detallado de acuerdo a la selección del registro especificiado.
     */
    private boolean mostrarEstadisticoDestallado = Boolean.FALSE;
    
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
    
    /**
     * Consulta SQL generada para enviarse como parametro al reporte que se genera
     * con jasper report, para que genere el reporte de acuerdo a los parametros
     * seleccionados por el usuario.
     */
    //private String queryParameter = "";
    
    /**
     * Lista de las oficinas filtradas por nombre.
     */
    private List<Oficina> oficinasFiltradas;
    
    /**
     * Oficinas seleccionadas por el administrador central para aplicar filtro
     * y generar el estadístico.
     */
    private List<Oficina> officinasSeleccionadas;
    
    /**
     * Lista Oficinas seleccionadas que se envia como query 
     * al reporte.
     */
    private List<String> listaOficinas;
    
    /** Titulo para el tipo de documento, departameto, periodo, etc., mostrado en el detalle. */
    private String nombreDetalle;
    
    /**
     * Post constructor del controlador, en el cual se verifica que el usuario
     * tenga los permisos necesarios para poder utilizar esta funcionalidad.
     */
    @PostConstruct
    public void inicializar() {
        AdminValidator adminValidator = new AdminValidator();
        this.usuarioValido = adminValidator.isAdministradorCentral();
        if (this.usuarioValido) {
            this.usuario = adminValidator.getUsuario();
            this.iniciar();
        } else {
            super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                    "reporterd.error.esAdministradorCetral", FacesMessage.SEVERITY_ERROR);
        }
    }
    
    /**
     * Método que se encarga de cargar los mensajes predeterminados del sistema.
     */
    public void cargarMensajes() {
        Locale currentLocale = new Locale("ES");
        this.mensajes = ResourceBundle.getBundle(
                "co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        
        SELECCIONE = this.mensajes.getString("reporterd.gui.seleccione");
        NO_MUNICIPIOS = this.mensajes.getString("reporterd.esadisticocotejo.noMunicipios");
        
        ResourceBundle configuracion = ResourceBundle.getBundle(
                "co.gov.rnec.srcw.config.SrcwConfig", currentLocale);
        
        String numeroRegistros = configuracion.getString("tabla.filas");
        numeroRegistros = numeroRegistros.replaceAll(" ", "");
        this.setNUMERO_REGISTROS_PAGINADOR(Integer.parseInt(numeroRegistros));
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
    private void iniciar() {
        this.cargarMensajes();
        this.oficina = this.usuario.getIdOficina();
        this.inicializarFechas();
        this.obtenerDepartamentos();
        this.estadisticos = new ArrayList();
        this.municipios = new ArrayList<String>();
        this.municipioSeleccionado = this.SELECCIONE;
        this.departamentoSeleccionado = this.SELECCIONE;
    }
    
    /**
     * Método que se encarga de formar las fehcas  a mostrar al usuario
     * para que seleccione  valores validos.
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
        } else {
            /*Por alguna razón el campo  en la base de datos en la
             *tabla EstadisticoRD el campo anual esta vacío. 
            */
            this.mostrarFechas = Boolean.FALSE;
        }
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
     * Método encargado de  generar el estadístico en formato pdf.
     */
    public void exportarAPDF() {
        this.exportar("EstadisticoCotejo.jasper", Exporter.TYPEEXPORT_PDF);
    }
    
    /**
     * Método encargado de generar el estadístico en a Excel.
     */
    public void exportarAExcel() {
        this.exportar("EstadisticoCotejo.jasper", Exporter.TYPEEXPORT_EXCEL);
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
                parametros.put("mesInicialInt", this.getMes(this.mesIncio) + 1);
                parametros.put("mesFinalInt", this.getMes(this.mesFin) + 1);
                parametros.put("anualInicial", this.anoInicio);
                parametros.put("anualFinal", this.anoFin);
                parametros.put("listaOficinas", this.listaOficinas);
                parametros.put("mostrarEstDpto", !this.mostrarDepartamentos);
                parametros.put("mostrarEstMpio", !this.mostrarMunicipios);
                parametros.put("mostrarEstTipoOficina", this.listaOficinas.size() > 1);
                
                parametros.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                parametros.put("REPORT_CONNECTION", c);
                
                Exporter exporter = new Exporter(report, parametros, null, "EstadisticoCotejo" );
                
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
            Logger.getLogger(EstadisticoCotejoController.class.getName()).
                    log(Level.SEVERE, "Error al obtener la conexión de Hibernate", ex);
        }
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
     * Método que se encarga de traer los departamentos de la base de datos.
     */
    private void obtenerDepartamentos() {
        JpaGenericController<Depto> daoDepartamento = 
                new JpaGenericController<Depto>(Depto.class);
        List<Depto> deptos = daoDepartamento.findQuery("Depto.findByColombia", null);
        this.departamentos = new ArrayList<String>();
        this.departamentos.add(SELECCIONE);
        for(Depto depto: deptos) {
            this.departamentos.add(depto.getDescripcion());
        }
    }
    
    /**
     * Retorna el primer año que se encuentra en Archivos convenio para mostrar
     * una lista de años valida.
     * 
     * @return primer año en la tabla achivosConvenio.
     */
    private int getPrimerAno() {
        JpaGenericController<EstadisticoRD> daoArchivoConvenio = 
                new JpaGenericController<EstadisticoRD>(EstadisticoRD.class);
        String inicio = (String) 
                (daoArchivoConvenio.findAttribute("EstadisticoRD.findByAnualMinimo", null));
        if (inicio != null) {
            return Integer.parseInt(inicio);
        }
        return -1;
    }
        
    /**
     * Método que se encarga de manejar la lógica de las fases que se
     * presentan al usuario.
     */
    public void ejecutar() {
        if (this.faseFechas && !this.faseUbicacion && !this.isFaseSeleccionarOficinas()) {
            this.fase = FASE_FECHAS;
            this.etapaFechas();
        } else if (!this.faseFechas && this.faseUbicacion && !this.isFaseSeleccionarOficinas()) {
            this.fase = FASE_UBICACION;
            this.etapaUbicacion();
        } else if (!this.faseFechas && !this.faseUbicacion && this.isFaseSeleccionarOficinas()) {
            this.fase = FASE_SELECCION_OFICINAS;
            this.etapaSeleccionOficinas();
        }
    }
    
    /**
     * Lógica que se encarga de desarrollar todas las acciones posteriores
     * a la selección de fechas para luego mostrar los departamentos  y
     * municipios acordes al rango de fechas.
     */
    private void etapaUbicacion() {
        if (this.mostrarOficinas()) {
            this.faseUbicacion = Boolean.FALSE;
            this.setFaseSeleccionarOficinas((boolean) Boolean.TRUE);
            
            if (this.departamentoSeleccionado.equals(this.SELECCIONE)) {
                this.mostrarDepartamentos = Boolean.FALSE;
            }
            if(this.municipioSeleccionado.equals(this.SELECCIONE)) {
                this.mostrarMunicipios = Boolean.FALSE;
            }
        } else {
           super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
        }
    }
    
    /**
     * Método que se encarga de buscar los departamentos que estan en la tabla
     * etadisticoRD filtrados por las fechas seleccionadas.
     */
    private void buscarDepartamentos() {
        try {
            String fecha = (this.anoInicio == this.anoFin) 
                    ? " AND e.anual >= :anualInicial AND e.anual <= :anualFinal AND (e.mes >= :mesInicial AND e.mes <= :mesFinal) " 
                    : " AND ( (e.mes >= :mesInicial AND e.anual = :anualInicial) OR (e.mes <= :mesFinal AND e.anual = :anualFinal))  ";
            String queryDepartamentos =" SELECT DISTINCT d.descripcion\n" +
                    " FROM estadisticoRD e,oficina o,depto d\n" +
                    " WHERE  \n" +
                    " e.codOficina = o.codOficina\n" +
                    " AND o.depto = d.codDepto\n" +
                    fecha;
            
            Map<String,Object> map = new HashMap<String,Object>();
            
            map.put("anualInicial", this.anoInicio);
            map.put("anualFinal", this.anoFin);
            map.put("mesInicial", (this.getMes(this.mesIncio) + 1));
            map.put("mesFinal", (this.getMes(this.mesFin) + 1));
            
            JpaGenericController dao =
                    new JpaGenericController(EstadisticoRD.class);
            List deptos = dao.executeNativeQuery(queryDepartamentos, false, map);
            this.departamentos = new ArrayList<String>();
            this.departamentos.add(this.SELECCIONE);
            this.departamentos.addAll(deptos);
        } catch (Exception ex) {
            Logger.getLogger(EstadisticoCotejoController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    /**
     * Lógica que se encarga de desarrollar todas las acciones posteriores
     * a la selección de oficinas por parte del usuario.
     */
    private void etapaSeleccionOficinas() {
        if (this.officinasSeleccionadas != null && !this.officinasSeleccionadas.isEmpty()) {
            if (this.generarEstadistico()) {
                this.nombreDetalle = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "estrcx.label.departamento");
                
                this.faseSeleccionarOficinas = Boolean.FALSE;
                this.faseEstadistico = Boolean.TRUE;
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "reporterd.error.seleccioneAOficina", FacesMessage.SEVERITY_ERROR );
       }
    }
    
    /**
     * Método que se encarga de la construcción de la consulta SQL que se va a 
     * enviar como parametro a jasper report, además se consulta la información
     * de las entidades especificadas con los filtros seleccionados por el 
     * usuario en la etapas anteriores.
     * @return Estado booleano que especifica si el estadístico se genero o no.
     */
    private boolean generarEstadistico() {
        String fecha = ( this.anoInicio == this.anoFin ) 
                ? " e.anual >= :anualInicial AND e.anual <= :anualFinal AND (e.mes >= :mesInicial AND e.mes <= :mesFinal) " 
                : " ((e.mes >= :mesInicial AND e.anual = :anualInicial) OR (e.mes <= :mesFinal AND e.anual = :anualFinal)) ";
        
        Map<String,Object> map = new HashMap<String,Object>();
        map.put("anualInicial", this.anoInicio);
        map.put("anualFinal", this.anoFin);
        map.put("mesInicial", (this.getMes(this.mesIncio) + 1));
        map.put("mesFinal", (this.getMes(this.mesFin) + 1));
        
        this.listaOficinas = new ArrayList<String>();
        
        for (Oficina office: this.officinasSeleccionadas) {
           this.listaOficinas.add(office.getCodOficina());
        }
        
        map.put("listaOficinas", this.listaOficinas);
        
        JpaGenericController<EstadisticoRD> daoRD = new JpaGenericController<EstadisticoRD>(EstadisticoRD.class);
        List listaEstadisticoRD = null;
        
        String query = "SELECT DISTINCT "
                + "d.descripcion AS DEPARTAMENTO,"
                + "m.descripcion AS MUNICIPIO, "
                + "o.descripcion AS OFICINA,"
                + "e.mes AS MES, "
                + "e.anual AS ANUAL, "
                + "e.id  AS ID,"
                + "t.descripcion AS TIPO_OFICINA, e.codOficina AS codOficina \n" +
          " FROM estadisticoRD e, oficina o, depto d, mpio m, tipoOficina t,pais p \n" +
          " WHERE " + fecha +
          " AND e.codOficina = o.codOficina \n" +
          " AND o.depto = d.codDepto  \n" +
          " AND o.mpio = m.mpio \n" +
          " AND p.codPais = o.pais " +
          " AND p.codPais =  m.pais " +
          " AND m.depto = d.codDepto\n" +
          " AND e.codOficina IN (:listaOficinas)\n " + 
          " AND t.tipoOficina = o.tipoOficina " ;
        
        /**
         * Si el usuario selecciono filtro de departamento.
         */
        if (!this.departamentoSeleccionado.equals(this.SELECCIONE)
                && this.municipioSeleccionado.equals(this.SELECCIONE)) {
            this.mostrarMunicipios = Boolean.FALSE;
            query += " AND d.descripcion = :departamento ";
            map.put("departamento",this.departamentoSeleccionado);
        }
        
        /**
         * Si el usuario selecciono filtro de departamento y municipio para 
         * realizar la consulta del estadistico.
         */
        if (!this.departamentoSeleccionado.equals(this.SELECCIONE) 
                && !this.municipioSeleccionado.equals(this.SELECCIONE)) {
            query += " AND d.descripcion = :departamento AND m.descripcion = :municipio ";
            map.put("departamento", this.departamentoSeleccionado);
            map.put("municipio", this.municipioSeleccionado);
        }
        
        query += " GROUP BY o.descripcion, d.descripcion, m.descripcion, e.mes, e.anual \n" +
                " ORDER BY o.descripcion, e.mes, e.anual ASC";
        
        try {
            listaEstadisticoRD = daoRD.executeNativeQuery(query, false, map);
        } catch (Exception ex) {
            Logger.getLogger(EstadisticoCotejoController.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        if (listaEstadisticoRD != null) {
            this.estadisticos.addAll(listaEstadisticoRD);
        }
        
        return this.estadisticos != null && !this.estadisticos.isEmpty();
    }
    
    /**
     * Lógica que se desarrolla después de que 
     * el usuario ha seleccionado las fechas y departamentos.
     */
    private void etapaFechas() {
       this.formarFecha();
       int validator =  UtilidadesFecha.getInstacia().validarFecha(
                this.fechaInicioSeleccionada,this.fechaFinalSeleccionada , 3);
        
        switch(validator) {
            case(UtilidadesFecha.FECHA_VALIDA):
                this.buscarDepartamentos();
                this.faseFechas = Boolean.FALSE;
                this.faseUbicacion = Boolean.TRUE;
                this.mostrarDepartamentos = Boolean.TRUE;
                this.municipios = new ArrayList<String>();
                this.municipios.add(this.SELECCIONE);
                break;
            case(UtilidadesFecha.FECHA_POSTERIOR):
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                     "reporterd.error.posterior", FacesMessage.SEVERITY_ERROR);
                break;
            case(UtilidadesFecha.FECHA_PERIDO_INVALIDO):
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                     "reporterd.error.tresmeses", FacesMessage.SEVERITY_ERROR);
                break;
        }
    }
    
    /**
     * Método que se encarga de generar la lista de los reportes de defunción
     * para el usuario  administrador nivel central.
     * @return Estado booleano que valida que hayan registros para los criterios
     * especificados.
     */
    private boolean mostrarOficinas() {   
        boolean hayOficinas = Boolean.FALSE;
        
        if (this.oficinas != null &&  !this.oficinas.isEmpty()) {
            this.oficinas.clear();
        }
        
        JpaGenericController<EstadisticoRD> daoRD = 
                new JpaGenericController<EstadisticoRD>(EstadisticoRD.class);
        
        Map<String,Object> map = new HashMap<String,Object>();
        map.put( "anualInicial",this.anoInicio );
        map.put( "anualFinal" , this.anoFin );
        map.put( "mesInicial", (this.getMes(this.mesIncio) +1) );
        map.put( "mesFinal", (this.getMes(this.mesFin) +1) );
        /**
         * Busco todas los registros en EstadisticoRD  que se encuentran entre la fecha incial
         * y fecha final seleccionado por el usuario SIN FILTRO ALGUNO.
         */
        List<EstadisticoRD> listaEstadisticoRD = null;
        String fecha = ( this.anoInicio == this.anoFin )? 
                        " e.anual>=:anualInicial AND e.anual<=:anualFinal AND (e.mes>=:mesInicial  AND e.mes<=:mesFinal ) " 
                       :"  ( (e.mes>=:mesInicial AND e.anual=:anualInicial  )  OR  (e.mes<=:mesFinal AND e.anual=:anualFinal ))  ";
       
        if( this.departamentoSeleccionado.equals(this.SELECCIONE) )
        {
            try 
            {
                String query = "SELECT DISTINCT * FROM estadisticoRD e \n" +
                        "WHERE "+fecha;
                listaEstadisticoRD = daoRD.executeNativeQuery(query, true, map );
                
            } catch (Exception ex) {
                Logger.getLogger(EstadisticoCotejoController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        
        /**
         * Si el usuario selecciono filtro por departamento.
         */
        if( !this.departamentoSeleccionado.equals(this.SELECCIONE) && 
                this.municipioSeleccionado.equals(this.SELECCIONE))
        {
            try {
                String query ="SELECT DISTINCT e.id,e.codOficina,e.claseDocIdentidadFallecido,e.anual\n" +
                        ",e.mes,e.numRegistrosReportados,e.numRegistrosReportadosCotejados,e.numRegistrosReportadosNoCotejados,\n" +
                        " e.numRegistrosCotejadosMes,e.numRegistrosCotejadosRCD,e.numRegistrosCotejadosSIRC_RCD,e.numRegistrosCotejadosNovedades,\n" +
                        " e.numRegistrosCotejadosANI,e.fechaYHoraCreacion,e.usuario\n" +
                        " FROM estadisticoRD e, oficina o, depto d    \n" +
                        " WHERE " +fecha+
                        "                 AND e.codOficina = o.codOficina\n" +
                        "                 AND o.depto = d.codDepto   \n" +
                        "                 AND d.descripcion = :departamento  ";
                map.put( "departamento",this.departamentoSeleccionado);
                
                listaEstadisticoRD = daoRD.executeNativeQuery(query,true, map );
                
            } catch (Exception ex) {
                Logger.getLogger(EstadisticoCotejoController.class.getName()).log(Level.SEVERE, null, ex);
            }

        }
        /**
         * Si el usuario seleccion filtro por departamento y municipio.
         */
        if( !this.departamentoSeleccionado.equals(this.SELECCIONE) && 
            !this.municipioSeleccionado.equals(this.SELECCIONE))
        {
            try {
                String query ="SELECT DISTINCT e.id,e.codOficina,e.claseDocIdentidadFallecido,e.anual\n" +
                        ",e.mes,e.numRegistrosReportados,e.numRegistrosReportadosCotejados,e.numRegistrosReportadosNoCotejados,\n" +
                        " e.numRegistrosCotejadosMes,e.numRegistrosCotejadosRCD,e.numRegistrosCotejadosSIRC_RCD,e.numRegistrosCotejadosNovedades,\n" +
                        " e.numRegistrosCotejadosANI,e.fechaYHoraCreacion,e.usuario\n" +
                        " FROM estadisticoRD e, oficina o, depto d , mpio m   \n" +
                        " WHERE " + fecha +
                        "   AND e.codOficina = o.codOficina\n" +
                        "   AND o.depto = d.codDepto  \n" +
                        "   AND o.mpio = m.mpio\n" +
                        "   AND m.depto = d.codDepto" +
                        "   AND d.descripcion = :departamento "+
                        "   AND m.descripcion = :municipio ";
               
                map.put( "departamento",this.departamentoSeleccionado);
                map.put( "municipio",this.municipioSeleccionado );
                
                listaEstadisticoRD = daoRD.executeNativeQuery(query,true, map );
            } catch (Exception ex) {
                Logger.getLogger(EstadisticoCotejoController.class.getName()).log(Level.SEVERE, null, ex);
            }

        }
        if (listaEstadisticoRD!=null && !listaEstadisticoRD.isEmpty() )
        {
            Map<String,Oficina> oficinasSinRepeticion = new HashMap<String,Oficina>();
            JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
            /**
             * Recorro  todos los RD encontrados y obtengo el código de la oficina 
             * asociados  para generar un nuevo query que busca el nombre de la 
             * oficina.
              */
            for(EstadisticoRD estadistico :listaEstadisticoRD)
            {
                 //String codigoOficina=estadistico.getCodOficina().getCodOficina();
                String codigoOficina=estadistico.getCodOficina().getCodOficina();//.getCodOficina();
                List<Oficina> temporal = daoOficina.findQuery(
                        "Oficina.findByCodOficina", new String[]{"codOficina"},codigoOficina );
                if( temporal!=null && !temporal.isEmpty() ){
                    Oficina office = temporal.get(0);
                    oficinasSinRepeticion.put(office.getCodOficina(),office);
                }
               
            }
            if( !oficinasSinRepeticion.isEmpty())
            {
                this.oficinas = new ArrayList<Oficina>();
                for (String clave : oficinasSinRepeticion.keySet()) {
                    Oficina office =(Oficina)oficinasSinRepeticion.get(clave);
                    this.oficinas.add(office);
                }
                Collections.sort(this.oficinas); 
            }
            /**
             * Valido que existan registros a mostrar.
            */
            if( this.getOficinas()!=null && !this.oficinas.isEmpty() )
            {       
                hayOficinas = Boolean.TRUE;
                this.setExistenRegistros((boolean) Boolean.TRUE);
               
            }
            else{
               super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                     "reporterd.info.noRegistros", FacesMessage.SEVERITY_INFO);  
            }
        }        
        return hayOficinas;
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
     * este. Se considera que los meses van de cero a once.
     *
     * @param mes a convertir
     * @return Mes en número.
     */
    public int getMes(String mes) 
    {
        for (int i = 0; i < this.mesesArray.length; i++) 
        {
            String month = mesesArray[i]; 
            if ( mes.equalsIgnoreCase( month ) ) 
            { 
                return i;
            }
        }
        return -1;
    }
    
    /**
     * Método que se encarga de generar el informe por mes y año de 
     * acuerdo a la entidad seleccionada.
     * @param event Evento generado al seleccionar el registro especificado 
     * por el usuario.
     */
    public void generarReporteOnRowSelect(SelectEvent event) { 
        /**
         * Verifico que el registro seleccionado por el usuario
         * no este vacio.
         */
        if (this.estadisticoSeleccionado != null) {
            JpaGenericController<EstadisticoRD> daoEstadistico = 
                    new JpaGenericController<EstadisticoRD>(EstadisticoRD.class);
            
            List<String> listadoOficinas = new ArrayList<String>();
            listadoOficinas.add((String) this.estadisticoSeleccionado[7]);
            
            this.reporte = daoEstadistico.findQuery(
                    "EstadisticoRD.findByMesAnualYCodOficina",
                    new String[]{"ANUAL", "MES", "codOficina"},
                    this.estadisticoSeleccionado[4],
                    this.estadisticoSeleccionado[3],
                    listadoOficinas
            );
            
            if (this.reporte != null && !this.reporte.isEmpty()) {
                this.setMostrarEstadisticoDestallado((boolean) Boolean.TRUE);
                this.totalesReporte = new EstadisticoRD();
                totalesReporte.setNumRegistrosReportados(BigInteger.ZERO);
                totalesReporte.setNumRegistrosReportadosCotejados(BigInteger.ZERO);
                totalesReporte.setNumRegistrosReportadosNoCotejados(BigInteger.ZERO);
                totalesReporte.setNumRegistrosCotejadosMes(BigInteger.ZERO);
                totalesReporte.setNumRegistrosCotejadosRCD(BigInteger.ZERO);
                totalesReporte.setNumRegistrosCotejadosSIRCRCD(BigInteger.ZERO);
                totalesReporte.setNumRegistrosCotejadosNovedades(BigInteger.ZERO);
                totalesReporte.setNumRegistrosCotejadosANI(BigInteger.ZERO);
                
                for(EstadisticoRD e: this.reporte) {
                    totalesReporte.setNumRegistrosReportados(
                        totalesReporte.getNumRegistrosReportados().add(e.getNumRegistrosReportados()));
                    totalesReporte.setNumRegistrosReportadosCotejados(
                        totalesReporte.getNumRegistrosReportadosCotejados().add(e.getNumRegistrosReportadosCotejados())
                    );
                    totalesReporte.setNumRegistrosReportadosNoCotejados(
                        totalesReporte.getNumRegistrosReportadosNoCotejados().add(e.getNumRegistrosReportadosNoCotejados())
                    );
                    totalesReporte.setNumRegistrosCotejadosMes(
                        totalesReporte.getNumRegistrosCotejadosMes().add(e.getNumRegistrosCotejadosMes())
                    );
                    totalesReporte.setNumRegistrosCotejadosRCD(
                        totalesReporte.getNumRegistrosCotejadosRCD().add(e.getNumRegistrosCotejadosRCD())
                    );
                    totalesReporte.setNumRegistrosCotejadosSIRCRCD(
                        totalesReporte.getNumRegistrosCotejadosSIRCRCD().add(e.getNumRegistrosCotejadosSIRCRCD())
                    );
                    totalesReporte.setNumRegistrosCotejadosNovedades(
                        totalesReporte.getNumRegistrosCotejadosNovedades().add(e.getNumRegistrosCotejadosNovedades())
                    );
                    totalesReporte.setNumRegistrosCotejadosANI(
                        totalesReporte.getNumRegistrosCotejadosANI().add(e.getNumRegistrosCotejadosANI())
                    );
                }
            }
        }
    }
    
    /**
     * Método que se encarga de controlar el evento cuando se 
     * deselecciona un registro en la etapa de informe.
     * @param event Evento generado al deseleccionar el registro especificado.
     */
    public void deseleccionar(UnselectEvent event) 
    {  
        this.setReporte(null);
        this.setMostrarEstadisticoDestallado((boolean) Boolean.FALSE);
        
    } 
    /**
     * Método que obtiene el nombre de un mes a partir del número de este.
     * @param mes Número del mes 
     * @return Nombre del mes
     */
    public String getNombreMes(int mes){
        return UtilidadesFecha.getInstacia().getNombreMes(mes);
    }
    /**
     * Controlador del evento que se genera cuando se selecciona
     * un año diferente en la lista de años para el período inicial.
     * @param event Evento generado por la lista de años inicial. 
     */
    public void cambiarAnoInicial(ValueChangeEvent event ){
       
        this.anoInicio =(Integer)(event.getNewValue());
        this.mesesInicio = this.getListaMeses( this.anoInicio );
    }
     /**
     * Controlador del evento que se genera cuando se selecciona
     * un año diferente en la lista de años para el período Final.
     * @param event Evento generado por la lista de años Final. 
     */
    public void cambiarAnoFinal(ValueChangeEvent event ){
       
        this.anoFin =(Integer)(event.getNewValue());
        this.mesesFin = this.getListaMeses( this.anoFin );
    } 
    /**
     * Método que se encarga de actualizar la lista de municipios a
     * mostrar según el departamento seleccionado.
     * @param event Evento generado al seleccionar un departamento
     */
    public void actualizarMunicipios(ValueChangeEvent event)
    {
        this.departamentoSeleccionado = (String)(event.getNewValue() );
        /**
         * Se verifica que haya seleccionado un departamento.
         */
        if( !this.departamentoSeleccionado.equals(this.SELECCIONE) )
        {
            try {
                JpaGenericController dao =
                        new JpaGenericController(EstadisticoRD.class);
                String fecha = ( this.anoInicio == this.anoFin )? 
                        "  e.anual>=:anualInicial AND e.anual<=:anualFinal AND (e.mes>=:mesInicial  AND e.mes<=:mesFinal ) " 
                       :"  ( (e.mes>=:mesInicial AND e.anual=:anualInicial  )  OR  (e.mes<=:mesFinal AND e.anual=:anualFinal ))  ";
                String query = "SELECT DISTINCT m.descripcion\n" +
                        " FROM estadisticoRD e, oficina o, depto d , mpio m  \n" +
                        " WHERE " + fecha+
                        " AND e.codOficina = o.codOficina\n" +
                        " AND o.depto = d.codDepto  \n" +
                        " AND o.mpio = m.mpio\n" +
                        " AND m.depto = d.codDepto\n" +
                        " AND d.descripcion = :departamento \n" +
                        " ORDER BY m.descripcion ASC ";
                Map<String,Object> map =  new HashMap<String,Object>();
                map.put( "anualInicial",this.anoInicio );
                map.put( "anualFinal",this.anoFin );
                map.put( "departamento",this.departamentoSeleccionado );
                map.put( "mesInicial", (this.getMes(this.mesIncio) +1) );
                map.put( "mesFinal", (this.getMes(this.mesFin) +1) );
                
                List mpios = dao.executeNativeQuery(query, false, map);
                if( mpios!=null && !mpios.isEmpty() ){
                    this.municipios = new ArrayList<String>();
                    this.municipios.add( this.SELECCIONE );
                    this.municipios.addAll(mpios);
                    this.mostrarMunicipios = Boolean.TRUE;
                }
            }
            
            catch (Exception ex) {
                Logger.getLogger(EstadisticoCotejoController.class.getName()).log(Level.SEVERE, null, ex);
            }
                
            
        }

        else{
            this.mostrarMunicipios = Boolean.FALSE;
            this.departamentoSeleccionado="";
        }
    }
    /**
     * Método que se encarga de calcular de manera adecuada el 
     * porcentaje de cotejados en el mes.
     * @param a Número de registros reportados cotejados
     * @param b Número de registros cotejados en el mes
     * @return  Porcentaje calculado
     */
    public String getPorcentaje(BigInteger a, BigInteger b){
        if( b.intValue()==0){
            return "0";
        }
        else{
           double porcentaje = a.doubleValue()*100/b.doubleValue();
           int cifras=(int) Math.pow(10,2);
           porcentaje = Math.rint(porcentaje*cifras)/cifras;
           return String.valueOf(porcentaje);
        }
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
     * Retorna la lista de años  para conformar la fecha final 
     * del período de producción del estadístico.
     * @return {@link #anosFin}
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
     * @param anoInicio Año para conformar el período de producción del estadístico.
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
     * Establece el año final para conformar la fecha final del período de producción
     * del estadístico.
     * @param anoFin Año seleccionado por el usuario.
     */
    public void setAnoFin(int anoFin) {
        this.anoFin = anoFin;
    }

    /**
     * Retorna el estado actual de la etapa para seleccionara fechas y filtros.
     * @return {@link #faseFechas}
     */
    public boolean isFaseFechas() {
        return faseFechas;
    }

    /**
     * Establece si el usuario se encuentra en la etapa de selección de fechas.
     * @param faseFechas Estado booleano para modificar el valor de la etapa.
     */
    public void setFaseFechas(boolean faseFechas) {
        this.faseFechas = faseFechas;
    }

    /**
     * Retorna la lista de departamentos a mostrar al usuario para la selección
     * de filtros de la consulta para formar el estadístico.
     * @return {@link #departamentos}
     */
    public List<String> getDepartamentos() {
        return departamentos;
    }
    /**
     * Establece la lista de departamentos a mostrar al usuario. 
     * @param departamentos Lista de departamentos.
     */
    public void setDepartamentos(List<String> departamentos) {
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
     * Retorna el departamento seleccionado por el usuario cuando seleccionó los
     * filtros para la producción del estadístico.
     * @return {@link #departamentoSeleccionado}
     */
    public String getDepartamentoSeleccionado() {
        return departamentoSeleccionado;
    }

    /**
     * Establece el departamento para aplicar filtro y generar el estadístico
     * @param departamentoSeleccionado Nombre del departamento que selecciona el 
     * usuario.
     */
    public void setDepartamentoSeleccionado(String departamentoSeleccionado) {
        this.departamentoSeleccionado = departamentoSeleccionado;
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
     * Obtiene las oficinas que están asociadas a los reportes de defunción.
     * @return {@link #oficinas}
     */
    public List<Oficina> getOficinas() {
        return oficinas;
    }

    /**
     * Establece las oficinas que estan asociadas a los reportes de defunción.
     * @param oficinas nueva lista de oficinas.
     */
    public void setOficinas(List<Oficina> oficinas) {
        this.oficinas = oficinas;
        
    }

    /**
     * Retorna si existen registros generados por las consultas de el usuario
     * de acuerdo a los filtros seleccionados en las diferentes etapas. Si la consulta
     * generar información el valor será true de lo contrario false.
     * @return {@link #existenRegistros}
     */
    public boolean isExistenRegistros() {
        return existenRegistros;
    }

    /**
     * Establece un valor booleano si existen registros de acuerdo a las consultas
     * generadas por los usuarios dependiendo de los filtros seleccionados por
     * el usuario.
     * @param existenRegistros Valor booleano que identifica la existencia de registros
     * por consulta 
     */
    public void setExistenRegistros(boolean existenRegistros) {
        this.existenRegistros = existenRegistros;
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
     * aún no se encuentra en está fase o que se está abandonando.
     */
    public void setFaseSeleccionarOficinas(boolean faseSeleccionarOficinas) {
        this.faseSeleccionarOficinas = faseSeleccionarOficinas;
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
    public List<EstadisticoRD> getReporte() {
        return reporte;
    }

    /**
     * Establece la lista de datos que conforman el estadístico detallado.
     * @param reporte Nueva lista de datos de estadísticos de reportes de 
     * defunción de acuerdo a la entidad seleccionada por el usuario.
     */
    public void setReporte(List<EstadisticoRD> reporte) {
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
     * Retorna el estado actual de la fase de selección de filtros por ubicación
     * si el usuario se encuentra en esta el valor será true de lo contrario será
     * false.
     * @return {@link #faseUbicacion} 
     */
    public boolean isFaseUbicacion() {
        return faseUbicacion;
    }
    /**
     * Establece el estado actual de la fase de selección de filtros por ubicación
     * si el usuario se encuentra en esta el valor será true de lo contrario será
     * false.
     * @param faseUbicacion Nuevo estado booleano.
     */
    public void setFaseUbicacion(boolean faseUbicacion) {
        this.faseUbicacion = faseUbicacion;
    }

    /**
     * Obtiene el estadístico en el cual se calculan los totales por mes.
     * @return {@link #totalesReporte}
     */
    public EstadisticoRD getTotalesReporte() {
        return totalesReporte;
    }

    /**
     * Establece el consolidado de totales por mes.
     * @param totalesReporte Estadístico con los totales.
     */
    public void setTotalesReporte(EstadisticoRD totalesReporte) {
        this.totalesReporte = totalesReporte;
    }
    
    /**
     * <p>Retorna el título a presentar para identificar el tipo de documento, 
     * el país, el departamento, el municipio, el periodo, el tipo de oficina o 
     * la oficina mostrada en los detalles estadísticos..</p>
     * 
     * @return {@link #nombreDetalle}.
     */
    public String getNombreDetalle() {
        return nombreDetalle;
    }
}
