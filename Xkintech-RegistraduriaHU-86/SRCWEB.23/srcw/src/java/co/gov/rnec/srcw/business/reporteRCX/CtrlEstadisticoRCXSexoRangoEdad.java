/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.business.reporteRCX;

import co.gov.rnec.srcw.business.reporte.Exporter;
import co.gov.rnec.srcw.business.reporte.UtilidadesFecha;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.ClaseMatrimonio;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.EstadisticoReportesRCD;
import co.gov.rnec.srcw.model.EstadisticoReportesRCM;
import co.gov.rnec.srcw.model.EstadisticoReportesRCN;
import co.gov.rnec.srcw.model.EstadisticoSexoRangoEdad;
import co.gov.rnec.srcw.model.EstadisticoSexoRangoEdadDetalle;
import co.gov.rnec.srcw.model.EstadisticoSexoRangoEdadDetalleEstado;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Mes;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoOficina;
import co.gov.rnec.srcw.model.TipoRC;
import co.gov.rnec.srcw.utilities.AdminValidator;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;

/**
 * Clase Control para administración del estadístico de registros civiles producidos
 * segun Sexo - Rango de Edad.
 * 
 * @author Leonardo Reyes
 */
@ManagedBean
@ViewScoped
public class CtrlEstadisticoRCXSexoRangoEdad extends AbstractCtrl implements Serializable {
    private static final long serialVersionUID = 20011002L;
    
    /** Objeto de localización geográfica. */
    private Locale currentLocale;
    
    /** Listado de meses del año. */
    private String[] mesesArray;
    
    /** Cantidad de registros civiles por página a mostrar al usuario. */
    private Integer cantidadDeFilasMostrar;
    
    /** Oficina a la cual esta asociado el usuario. */
    private Oficina oficinaUsuario;
    
    /** Indica si el usuario tiene permisos de administrador central. */
    private Boolean administradorCentral;
    
    /** Objeto de consultas a la base de datos para el departamento. */
    private JpaGenericController<Depto> daoDepto;
    
    /** Objeto de consultas a la base de datos para el departamento. */
    private JpaGenericController<Mpio> daoMpio;
    
    //Fases del formulario
    /** Indica que el formulario debe presentar la sección inicial. */
    private Boolean fase1;
    
    /** Indica que el formulario debe presentar la selección de oficina. */
    private Boolean faseOficina;
    
    /** Indica que el formulario debe presentar la selección de registros estadísticos. */
    private Boolean faseRegistros;
    
    /** Indica que el formulario debe presentar el detalle de un registro presentado. */
    private Boolean faseDetalle;
    
    /** Indica que el formulario debe presentar el estadístico por: país, departamento, municipio, periodo, tipo de oficina u oficina. */
    private Boolean faseEstadistico;
    
    /** Indica que se debe presentar el estadístico de los RCD. */
    private Boolean mostrarRCD;
    
    /** Indica que se debe presentar el estadístico de los RCM. */
    private Boolean mostrarRCM;
    
    /** Indica que se debe presentar el estadístico de los RCN. */
    private Boolean mostrarRCN;
    
    //Selección fase inicial
    /** Listado de tipos de registros civiles a usar en el proceso. */
    private List<TipoRC> tiposRC;
    
    /** Lista de años que hacen parte de la fecha inicio. */
    private List<Integer> yearsIniciales;
    
    /** Lista de años que hacen parte de la fecha final. */
    private List<Integer> yearsFinales;
    
    /** Lista de meses que hacen parte de la fecha inicial. */
    private List<Mes> mesesIniciales;
    
    /** Lista de meses que hacen parte de la fecha final. */
    private List<Mes> mesesFinales;
    
    /**
     * Listado de objetos de tipo {@link co.gov.rnec.srcw.model.Pais Pais} con 
     * el listado de paises.
     */
    private List<Pais> paises;
    
    /**
     * Listado de objetos de tipo {@link co.gov.rnec.srcw.model.Depto Depto} con 
     * el listado de departamentos.
     */
    private List<Depto> departamentos;
    
    /**
     * Listado de objetos de tipo {@link co.gov.rnec.srcw.model.Mpio Mpio} con 
     * el listado de municipios.
     */
    private List<Mpio> municipios;
    
    //Selección fase oficinas
    /** Listado de oficinas para filtro. */
    private List<Oficina> oficinas;
    
    /** Listado del estadístico para un tipo de registro civil. */
    private List<EstadisticoSexoRangoEdad> listadoEstadistico;
    
    /** Titulo para el tipo de documento, país, departameto, periodo, etc., mostrado en el detalle. */
    private String nombreDetalle;
    
    /** Estadístico consultado si procesar. */
    private List<Object[]> estadistico;
    
    //Valores seleccionados fase inicial
    /** Tipo de registro seleccionado para filtrar los datos. */
    private String tipoRegistro;
    
    /** Año inicial seleccionado para el filtro de periodo. */
    private int yearInicial;
    
    /** Año final seleccionado para el filtro de periodo. */
    private int yearFinal;
    
    /** Mes inicial seleccionado para el filtro de periodo. */
    private Integer mesInicial;
    
    /** Mes final seleccionado para el filtro de periodo. */
    private Integer mesFinal;
    
    /**
     * Objeto de tipo {@link co.gov.rnec.srcw.model.Pais Pais} seleccionado para la búsqueda.
     */
    private Pais paisSeleccionado;
    
    /**
     * Objeto de tipo {@link co.gov.rnec.srcw.model.Depto Depto} seleccionado para la búsqueda.
     */
    private Depto dptoSeleccionado;
    
    /**
     * Objeto de tipo {@link co.gov.rnec.srcw.model.Mpio Mpio} seleccionado para la búsqueda.
     */
    private Mpio mpioSeleccionado;
    
    //Valores seleccionados fase Oficina
    /** Listado de oficinas seleccionadas. */
    private List<Oficina> oficinasSeleccionadas;
    
    /** Listado de oficinas filtradas. */
    private List<Oficina> oficinasFiltradas;
    
    /** Listado de oficinas que han sido seleccionadas. */
    private List<Oficina> oficinasGuardadas;
    
    /** Estadístico seleccionado. */
    private EstadisticoSexoRangoEdad estadisticoSeleccionado;
    
    /** Estadistico por oficinas a mostrar al usuario. */
    private List<EstadisticoSexoRangoEdadDetalle> estadisticoOfinas;
    
    /** Estadistico por tipo de oficinas a mostrar al usuario. */
    private List<EstadisticoSexoRangoEdadDetalle> estadisticoTipoOfinas;
    
    /** Estadistico por periodos a mostrar al usuario. */
    private List<EstadisticoSexoRangoEdadDetalle> estadisticoPeriodos;
    
    /** Estadistico por paises a mostrar al usuario. */
    private List<EstadisticoSexoRangoEdadDetalle> estadisticoPaises;
    
    /** Estadistico por departamentos a mostrar al usuario. */
    private List<EstadisticoSexoRangoEdadDetalle> estadisticoDepartamentos;
    
    /** Estadistico por municipios a mostrar al usuario. */
    private List<EstadisticoSexoRangoEdadDetalle> estadisticoMunicipios;
    
    /** Indica si se genera o no el estadístico por país. */
    private Boolean estadisticoPorPais;
    
    /** Indica si se genera o no el estadístico por departamento. */
    private Boolean estadisticoPorDpto;
    
    /** Indica si se genera o no el estadístico por municipio. */
    private Boolean estadisticoPorMpio;
    
    /** Indica si se genera o no el estadístico por oficina. */
    private Boolean estadisticoPorTipoOficina;
    
    /**
     * <p>Retorna la cantidad de registros civiles a mostrar por página.</p>
     * 
     * @return {@link #cantidadDeFilasMostrar}.
     */
    public Integer getCantidadDeFilasMostrar() {
        return cantidadDeFilasMostrar;
    }
    
    /**
     * <p>Retorna si el usuario tiene permisos de administrador central.</p>
     * 
     * @return {@link #administradorCentral}.
     */
    public Boolean getAdministradorCentral() {
        return administradorCentral;
    }
    
    /**
     * <p>Retorna si se debe redirigir el proceso a la parte inicial.</p>
     * 
     * @return {@link #fase1}
     */
    public Boolean getFase1() {
        return fase1;
    }
    
    /**
     * <p>Retorna si se debe redirigir el proceso a la segunda fase o no.</p>
     * 
     * @return {@link #faseOficina}
     */
    public Boolean getFaseOficina() {
        return faseOficina;
    }
    
    /**
     * <p>Retorna si se debe redirigir el proceso selección de registros estadísticos.</p>
     * 
     * @return {@link #faseRegistros}
     */
    public Boolean getFaseRegistros() {
        return faseRegistros;
    }
    
    /**
     * <p>Retorna si se debe redirigir el proceso al detalle de un estadístico.</p>
     * 
     * @return {@link #faseDetalle}
     */
    public Boolean getFaseDetalle() {
        return faseDetalle;
    }
    
    /**
     * <p>Retorna si se debe redirigir el proceso al detalle del estadístico por:
     * país, departamento, municipio, periodo, tipo de oficina u oficina.</p>
     * 
     * @return {@link #faseEstadistico}
     */
    public Boolean getFaseEstadistico() {
        return faseEstadistico;
    }
    
    /**
     * <p>Retorna si se presenta o no el estadístico de los RCD.</p>
     * 
     * @return {@link #mostrarRCD}.
     */
    public Boolean getMostrarRCD() {
        return mostrarRCD;
    }
    
    /**
     * <p>Retorna si se presenta o no el estadístico de los RCM.</p>
     * 
     * @return {@link #mostrarRCM}.
     */
    public Boolean getMostrarRCM() {
        return mostrarRCM;
    }
    
    /**
     * <p>Retorna si se presenta o no el estadístico de los RCN.</p>
     * 
     * @return {@link #mostrarRCN}.
     */
    public Boolean getMostrarRCN() {
        return mostrarRCN;
    }
    /**
     * <p>Retorna el listado de los tipos de registros civiles a usar en el proceso.</p>
     * 
     * @return {@link #tiposRC}.
     */
    public List<TipoRC> getTiposRC() {
        return tiposRC;
    }
    
    /**
     * Retorna el listado de años iniciales a usar en el filtro del periodo.
     * 
     * @return {@link #yearsIniciales}.
     */
    public List<Integer> getYearsIniciales() {
        return yearsIniciales;
    }
    
    /**
     * Retorna el listado de años finales a usar en el filtro del periodo.
     * 
     * @return {@link #yearsFinales}.
     */
    public List<Integer> getYearsFinales() {
        return yearsFinales;
    }
    
    /**
     * Retorna el listado de meses iniciales a usar en el filtro del periodo.
     * 
     * @return {@link #mesesIniciales}.
     */
    public List<Mes> getMesesIniciales() {
        return mesesIniciales;
    }
    
    /**
     * Retorna el listado de meses finales a usar en el filtro del periodo.
     * 
     * @return {@link #mesesFinales}.
     */
    public List<Mes> getMesesFinales() {
        return mesesFinales;
    }
    
    /**
     * <p>Retorna el listado de paises a mostrar al usuario.</p>
     * 
     * @return {@link #paises}.
     */
    public List<Pais> getPaises() {
        return paises;
    }
    
    /**
     * Retorna el listado de departamentos a mostrar al usuario.
     * 
     * @return {@link #departamentos}.
     */
    public List<Depto> getDepartamentos() {
        return departamentos;
    }
    
    /**
     * Retorna el listado de municipios a mostrar al usuario.
     * 
     * @return {@link #municipios}.
     */
    public List<Mpio> getMunicipios() {
        return municipios;
    }
    
    /**
     * Retorna el tipo de registro civil seleccionado.
     * 
     * @return {@link #tipoRegistro}.
     */
    public String getTipoRegistro() {
        return tipoRegistro;
    }
    
    /**
     * Establece el valor seleccionado del tipo de registro civil.
     * 
     * @param tipoRegistro
     *        tipo de registro civil seleccionado.
     */
    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }
    
    /**
     * Retorna el año inicial seleccionado para el filtro por periodo.
     * 
     * @return {@link #yearInicial}.
     */
    public int getYearInicial() {
        return yearInicial;
    }
    
    /**
     * Establece el año inicial seleccionado para el filtro por periodo.
     * 
     * @param yearInicial
     *        año inicial.
     */
    public void setYearInicial(int yearInicial) {
        this.yearInicial = yearInicial;
    }
    
    /**
     * Retorna el año final seleccionado para el filtro por periodo.
     * 
     * @return {@link #yearFinal}.
     */
    public int getYearFinal() {
        return yearFinal;
    }
    
    /**
     * Establece el año final seleccionado para el filtro por periodo.
     * 
     * @param yearFinal
     *        año final.
     */
    public void setYearFinal(int yearFinal) {
        this.yearFinal = yearFinal;
    }
    
    /**
     * Retorna el mes inicial seleccionado para el filtro por periodo.
     * 
     * @return {@link #mesInicial}.
     */
    public Integer getMesInicial() {
        return mesInicial;
    }
    
    /**
     * Establece el mes inicial seleccionado para el filtro por periodo.
     * 
     * @param mesInicial
     *        mes inicial.
     */
    public void setMesInicial(Integer mesInicial) {
        this.mesInicial = mesInicial;
    }
    
    /**
     * Retorna el mes final seleccionado para el filtro por periodo.
     * 
     * @return {@link #mesFinal}.
     */
    public Integer getMesFinal() {
        return mesFinal;
    }
    
    /**
     * Establece el mes final seleccionado para el filtro por periodo.
     * 
     * @param mesFinal
     *        mes final.
     */
    public void setMesFinal(Integer mesFinal) {
        this.mesFinal = mesFinal;
    }
    
    /**
     * <p>Retorna el país seleccionado.</p>
     * 
     * @return {@link #paisSeleccionado}
     */
    public Pais getPaisSeleccionado() {
        return paisSeleccionado;
    }
    
    /**
     * <p>Establece el país seleccionado por el usuario.</p>
     * 
     * @param pais
     *        objeto {@code Pais} seleccionado.
     */
    public void setPaisSeleccionado(Pais pais) {
        this.paisSeleccionado = pais;
    }
    
    /**
     * <p>Retorna el departamento seleccionado.</p>
     * 
     * @return {@link #dptoSeleccionado}
     */
    public Depto getDptoSeleccionado() {
        return dptoSeleccionado;
    }
    
    /**
     * <p>Establece el departamento seleccionado por el usuario.</p>
     * 
     * @param dpto
     *        objeto {@code Depto} seleccionado.
     */
    public void setDptoSeleccionado(Depto dpto) {
        this.dptoSeleccionado = dpto;
    }
    
    /**
     * <p>Retorna el municipio seleccionado.</p>
     * 
     * @return {@link #mpioSeleccionado}
     */
    public Mpio getMpioSeleccionado() {
        return mpioSeleccionado;
    }
    
    /**
     * <p>Establece el municipio seleccionado por el usuario.</p>
     * 
     * @param mpio
     *        objeto {@code Mpio} seleccionado.
     */
    public void setMpioSeleccionado(Mpio mpio) {
        this.mpioSeleccionado = mpio;
    }
    
    /**
     * <p>Retorna el listado de oficinas encontradas.</p>
     * 
     * @return {@link #oficinas}.
     */
    public List<Oficina> getOficinas() {
        return oficinas;
    }
    
    /**
     * <p>Retorna el listado de estadístico de registros civiles encontrados con 
     * el filtro seleccionado por el usuario.</p>
     * 
     * @return {@link #listadoEstadistico}.
     */
    public List<EstadisticoSexoRangoEdad> getListadoEstadistico() {
        return listadoEstadistico;
    }
    
    /**
     * <p>Retorna el título a presentar para identificar el tipo de documento, 
     * el país, el departamento, el municipio, el periodo, el tipo de oficina o 
     * la oficina mostrada en los detalles estadísticos.</p>
     * 
     * @return {@link #nombreDetalle}.
     */
    public String getNombreDetalle() {
        return nombreDetalle;
    }
    
    /**
     * <p>Retorna un listado de oficinas con uno de los siguientes valores:</p>
     * <ul>
     * <li>Si el usuario es administrador central, las oficinas seleccionadas para filtrar los registros civiles.</li>
     * <li>Si el usuario no es administrador central, la oficina a la cual esta asociado el usuario.</li>
     * </ul>
     * 
     * @return {@link #oficinasSeleccionadas}.
     */
    public List<Oficina> getOficinasSeleccionadas() {
        return this.oficinasSeleccionadas;
    }
    
    /**
     * <p>Establece el listado de oficinas seleccionadas por un usuario.</p>
     * 
     * @param oficinasSeleccionadas
     *        listado de oficinas seleccionadas.
     */
    public void setOficinasSeleccionadas(List<Oficina> oficinasSeleccionadas) {
        this.oficinasSeleccionadas = oficinasSeleccionadas != null ? oficinasSeleccionadas : new ArrayList<Oficina>();
        
        if (this.oficinasFiltradas != null) {
            for (Oficina o: this.oficinasGuardadas) {
                if (!this.oficinasFiltradas.contains(o)) {
                    this.oficinasSeleccionadas.add(o);
                }
            }
        }
        
        if (this.oficinasSeleccionadas != null) {
            this.oficinasGuardadas = new ArrayList<Oficina>(this.oficinasSeleccionadas);
        }
    }
    
    /**
     * <p>Retorna el listado de oficinas filtradas.</p>
     * 
     * @return {@link #oficinasFiltradas}.
     */
    public List<Oficina> getOficinasFiltradas() {
        return oficinasFiltradas;
    }

    /**
     * <p>Establece el listado de oficinas filtradas.</p>
     *
     * @param oficinasFiltradas 
     *        Listado de oficinas.
     */
    public void setOficinasFiltradas(List<Oficina> oficinasFiltradas) {
        this.oficinasFiltradas = oficinasFiltradas;
    }
    
    /**
     * <p>Retorna el estadístico RCx seleccionado por el usuario.</p>
     * 
     * @return {@link #estadisticoSeleccionado}.
     */
    public EstadisticoSexoRangoEdad getEstadisticoSeleccionado() {
        return estadisticoSeleccionado;
    }
    
    /**
     * <p>Establece el estadístico RCx seleccionado.</p>
     * 
     * @param estadisticoSeleccionado
     *        estadístico RCx seleccionado por el usuario.
     */
    public void setEstadisticoSeleccionado(EstadisticoSexoRangoEdad estadisticoSeleccionado) {
        this.estadisticoSeleccionado = estadisticoSeleccionado;
    }
    
    /**
     * <p>Retorna el listado estadístico por oficinas.</p>
     * 
     * @return {@link #estadisticoOfinas}.
     */
    public List<EstadisticoSexoRangoEdadDetalle> getEstadisticoOfinas() {
        return estadisticoOfinas;
    }
    
    /**
     * <p>Retorna el listado estadístico por tipos de oficinas.</p>
     * 
     * @return {@link #estadisticoTipoOfinas}.
     */
    public List<EstadisticoSexoRangoEdadDetalle> getEstadisticoTipoOfinas() {
        return estadisticoTipoOfinas;
    }
    
    /**
     * <p>Retorna el listado estadístico por periodos.</p>
     * 
     * @return {@link #estadisticoPeriodos}.
     */
    public List<EstadisticoSexoRangoEdadDetalle> getEstadisticoPeriodos() {
        return estadisticoPeriodos;
    }
    
    /**
     * <p>Retorna el listado estadístico por paises.</p>
     * 
     * @return {@link #estadisticoPaises}.
     */
    public List<EstadisticoSexoRangoEdadDetalle> getEstadisticoPaises() {
        return estadisticoPaises;
    }
    
    /**
     * <p>Retorna el listado estadístico por departamentos.</p>
     * 
     * @return {@link #estadisticoDepartamentos}.
     */
    public List<EstadisticoSexoRangoEdadDetalle> getEstadisticoDepartamentos() {
        return estadisticoDepartamentos;
    }
    
    /**
     * <p>Retorna el listado estadístico por municipios.</p>
     * 
     * @return {@link #estadisticoMunicipios}.
     */
    public List<EstadisticoSexoRangoEdadDetalle> getEstadisticoMunicipios() {
        return estadisticoMunicipios;
    }
    
    /**
     * <p>Retorna si se genera o no el estadístico por país.</p>
     * 
     * @return {@link #estadisticoPorPais}.
     */
    public Boolean getEstadisticoPorPais() {
        return estadisticoPorPais;
    }
    
    /**
     * <p>Retorna si se genera o no el estadístico por departamento.</p>
     * 
     * @return {@link #estadisticoPorDpto}.
     */
    public Boolean getEstadisticoPorDpto() {
        return estadisticoPorDpto;
    }
    
    /**
     * <p>Retorna si se genera o no el estadístico por municipio.</p>
     * 
     * @return {@link #estadisticoPorMpio}.
     */
    public Boolean getEstadisticoPorMpio() {
        return estadisticoPorMpio;
    }
    
    /**
     * <p>Retorna si se genera o no el estadístico por tipo de oficina.</p>
     * 
     * @return {@link #estadisticoPorTipoOficina}.
     */
    public Boolean getEstadisticoPorTipoOficina() {
        return estadisticoPorTipoOficina;
    }
    
    /**
     * Post constructor que se encarga de cargar la 
     * configuración y datos iniciales. 
     */
    @PostConstruct
    public void inicializar() {
        this.cantidadDeFilasMostrar = Integer.parseInt(PropertyGetter.getConfigProperty("tabla.filas"));
        this.oficinasGuardadas = new ArrayList<Oficina>();
        
        
        String idioma = (String) super.getFromSession("language");
        
        if (idioma == null || idioma.isEmpty()) {
            idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }
        
        this.currentLocale = new Locale(idioma);
        
        TipoRC t;
        this.tiposRC = new ArrayList<TipoRC>();
        
        t = new TipoRC(Rcd.class.getSimpleName(), super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "tiporc.label.rcd"));
        this.tiposRC.add(t);
        
        t = new TipoRC(Rcm.class.getSimpleName(), super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "tiporc.label.rcm"));
        this.tiposRC.add(t);
        
        t = new TipoRC(Rcn.class.getSimpleName(), super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "tiporc.label.rcn"));
        this.tiposRC.add(t);
        
        this.mesesArray = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "meses.listado").split(",");
        
        /**
         * Se inicializa por default con el año inicial 
         * para que se muestren los meses de acuerdo a ese año. 
         */
        Calendar calendar = Calendar.getInstance();
        
        int yearActual = calendar.get(Calendar.YEAR); 
        this.mesesIniciales = this.getListaMeses(yearActual);
        this.mesesFinales = this.getListaMeses(yearActual);
        
        this.yearsIniciales = new ArrayList<Integer>();
        this.yearsFinales = new ArrayList<Integer>();
       
        int aInicial = this.getPrimerAnio();
        
        if (aInicial > 0) {
            for(int a = aInicial; a <= yearActual; a++){
                this.yearsIniciales.add(a);
                this.yearsFinales.add(a);
            }
            
            //se ordenan los años de manera descendentes.
            Collections.sort(this.yearsIniciales, Collections.reverseOrder());
            Collections.sort(this.yearsFinales, Collections.reverseOrder());
            
            this.yearInicial = this.yearsIniciales.get(0);
            this.yearFinal = this.yearsFinales.get(0);
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "reporte.error.sinFechasIniciales", FacesMessage.SEVERITY_ERROR);
        }
        
        this.fase1 = Boolean.TRUE;
        this.faseOficina = Boolean.FALSE;
        this.faseRegistros = Boolean.FALSE;
        
        this.oficinaUsuario = (Oficina) super.getFromSession("oficina");
        this.oficinasGuardadas = new ArrayList<Oficina>();
        
        AdminValidator validador = new AdminValidator();
        this.administradorCentral = validador.isAdministradorCentral();
        
        JpaGenericController<Pais> daoP = new JpaGenericController<Pais>(Pais.class);
        this.paises = daoP.findQuery("Pais.findAll", null);
        
        this.daoDepto = new JpaGenericController<Depto>(Depto.class);
        this.daoMpio = new JpaGenericController<Mpio>(Mpio.class);
    }
    
    /**
     * <p>Obtiene los meses del año de tal manera que genera una 
     * lista hasta el mes actual.</p>
     * 
     * @param year
     *        año del cual se dese obtener los meses.
     * 
     * @return  Lista con los meses hasta el actual. 
    */
    private List<Mes> getListaMeses(int year) {
        List<Mes> meses = new ArrayList<Mes>();
        
        Calendar calendario = Calendar.getInstance();
        
        int mesActual = calendario.get(Calendar.MONTH);
        int yearActual = calendario.get(Calendar.YEAR);
        
        if (year < yearActual) {
            for(int mes = 0; mes< this.mesesArray.length; mes++) {
                meses.add(new Mes(mes, this.mesesArray[mes]));
            }
        } else {
            for(int mes = 0; mes< this.mesesArray.length; mes++) {
                if(mes <= mesActual) {
                    meses.add(new Mes(mes, this.mesesArray[mes]));
                }
            }
        }
        
        Collections.reverse(meses);
        
        return meses;
    }
    
    /**
     * <p>Retorna el primer año que se encuentra en las tablas de estadístico
     * para mostrar una lista de años válida.</p>
     * 
     * @return primer año en las tablas de estadístico.
     */
    private int getPrimerAnio() {
        int year = 0;
        
        try {
            String str = "";
            
            JpaGenericController dao = new JpaGenericController(null);
            
            String s = (String) dao.find("EstadisticoReportesRCD.findMinYear", null);
            
            if (s != null) {
                str = s;
            }

            s = (String) dao.find("EstadisticoReportesRCM.findMinYear", null);

            if (s != null && (str.isEmpty() || s.compareTo(str) < 0)) {
                str = s;
            }

            s = (String) dao.find("EstadisticoReportesRCN.findMinYear", null);

            if (s != null && (str.isEmpty() || s.compareTo(str) < 0)) {
                str = s;
            }
            
            if (str.matches("\\d+")) {
                year = Integer.parseInt(str);
            }
        } catch (Exception e) {
            Logger.getLogger(CtrlEstadisticoRCXSexoRangoEdad.class.getName()).log(Level.SEVERE, "getPrimerAnio", e);
        }
        
        return year;
    }
    
    /**
     * Cambia la lista de meses para el periodo inicial a partir de un año inicial
     * seleccionado.
     *
     * @param event 
     *        Objeto {@code ValueChangeEvent} generado al cambiar el año inicial.
     */
    public void cambiarYearInicial(ValueChangeEvent event) {
        this.yearInicial = (Integer) (event.getNewValue());
        this.mesesIniciales = this.getListaMeses(this.yearInicial);
    }
    
    /**
     * <p>Cambia la lista de meses para el periodo final a partir de un año final
     * seleccionado.</p>
     *
     * @param event 
     *        Objeto {@code ValueChangeEvent} generado al cambiar el año final.
     */
    public void cambiarYearFinal(ValueChangeEvent event) {
        this.yearFinal = (Integer) (event.getNewValue());
        this.mesesFinales = this.getListaMeses(this.yearFinal);
    }
    
    /**
     * <p>Retorna el nombre del tipo de registro civil seleccionado.</p>
     * 
     * @return Nombre del tipo de registro civil seleccionado.
     */
    public String tipoRegistroAString() {
        String tipoRegistroStr = "";
        
        for (TipoRC t: this.tiposRC) {
            if (t.getCodTipoRC().equals(this.tipoRegistro)) {
                tipoRegistroStr = t.getNombre();
                break;
            }
        }
        
        return tipoRegistroStr;
    }
    
    /**
     * <p>Retorna el periodo de consulta indicado.</p>
     * 
     * @return Periodo de consulta.
     */
    public String periodoConsultaAString() {
        String periodoInicial = "";
        String periodoFinal = "";
        
        for (Mes m: this.mesesIniciales) {
            if (m.getNumeroMes() == this.mesInicial) {
                periodoInicial = m.getNombreMes() + "-" + this.yearInicial;
                break;
            }
        }
        
        for (Mes m: this.mesesFinales) {
            if (m.getNumeroMes() == this.mesFinal) {
                periodoFinal = m.getNombreMes() + "-" + this.yearFinal;
                break;
            }
        }
        
        return periodoInicial 
                + (!periodoInicial.isEmpty() ? " " + super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "reporte.filtro.A") + " " : "") 
                + periodoFinal;
    }
    
    /**
     * <p>Retorna la localidad (País-Departamento-Municipio) donde se consulta.</p>
     */
    public String localidadConsulta() {
        return this.paisSeleccionado == null ? "" : 
                (this.paisSeleccionado.getDescripcion()
                + (this.dptoSeleccionado != null ? " - " + this.dptoSeleccionado.getDescripcion() : "")
                + (this.mpioSeleccionado != null ? " - " + this.mpioSeleccionado.getDescripcion() : ""));
    }
    
    /**
     * Listener cuando cambia el valor para país.
     *
     * @param e 
     *        Evento de cambio de valor JSF
     */
    public void paisValueChange(ValueChangeEvent e) {
        try {
            Pais p = (Pais) e.getNewValue();
            
            if ( p!= null) {
                if (p.getTieneDpto()) {
                    this.departamentos = this.daoDepto.findEntity("Depto.findByColombia", null);
                    
                    this.municipios = null;
                } else {
                    this.departamentos = this.daoDepto.findEntity("Depto.findByExterior", null);
                    
                    if (this.departamentos != null && !this.departamentos.isEmpty()) {
                        this.dptoSeleccionado = this.departamentos.get(0);
                        
                        this.actualizaListaMunicipios(p, dptoSeleccionado);
                    }
                }
            } else {
                this.departamentos = null;
                this.municipios = null;
            }
        } catch (Exception ex) {
            Logger.getLogger(CtrlEstadisticoRCXSexoRangoEdad.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }

    /**
     * Listener cuando cambia el valor para departamento.
     *
     * @param e 
     *        Evento de cambio de valor JSF
     */
    public void departamentoValueChange(ValueChangeEvent e) {
        Depto d = (Depto) e.getNewValue();
        
        if (d != null) {
            this.actualizaListaMunicipios(this.paisSeleccionado, d);
        } else {
            this.municipios = null;
        }
    }
    
    /**
     * <p>Método que actualiza el listado de municipios a mostrar al usuario.</p>
     * 
     * @param pais
     *        objeto {@code Pais} con la información del país a donde 
     *        pertenecen los municipios a buscar.
     * 
     * @param depto
     *        objeto {@code Depto} con la información del departamento a donde 
     *        pertenecen los municipios a buscar.
     */
    private void actualizaListaMunicipios(Pais pais,Depto depto) {
        try {
            HashMap<String, Object> tipoDocumentosParam = new HashMap<String, Object>();
            tipoDocumentosParam.put("pais", pais);
            tipoDocumentosParam.put("depto", depto);
            
            this.municipios = this.daoMpio.findEntity("Mpio.findByPaisDepto", tipoDocumentosParam);
        } catch (Exception ex) {
            Logger.getLogger(CtrlEstadisticoRCXSexoRangoEdad.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
    }
    
    /**
     * Método encargado de realizar las validaciones necesarias para la 
     * realización del proceso de listado.
     */
    public void continuar() {
        if (this.fase1) {
            this.procesarFaseInicial();
        } else if (this.faseOficina) {
            this.buscarEstadisticos();
        } else if (this.faseRegistros) {
            if (this.estadisticoSeleccionado == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "label.seleccion.registro.detalle.error", FacesMessage.SEVERITY_ERROR);
                return;
            }
            
            this.mostrarRCD = this.tipoRegistro.equals(Rcd.class.getSimpleName());
            this.mostrarRCM = this.tipoRegistro.equals(Rcm.class.getSimpleName());
            this.mostrarRCN = this.tipoRegistro.equals(Rcn.class.getSimpleName());
            
            this.nombreDetalle = super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "reporterd.esadisticoc.ttipoDocumento");
            
            if (this.mostrarRCM) {
                this.nombreDetalle = super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_MATRIMONIO, "claseMatrimonio");
            } else if (this.mostrarRCN) {
                this.nombreDetalle = super.getMessageFormat(currentLocale, 
                        AbstractCtrl.MENSAJES_NACIMIENTO, "exprcn.label.nacimiento.docantecedente").toUpperCase();
            }
            
            this.faseRegistros = Boolean.FALSE;
            this.faseEstadistico = Boolean.FALSE;
            this.faseDetalle = Boolean.TRUE;
        }
    }
    
    /**
     * Método encargado de retornar el formulario a una vista de formulario anterior.
     */
    public void regresar() {
        if (this.faseOficina) {
            this.fase1 = Boolean.TRUE;
            this.faseOficina = Boolean.FALSE;
            this.faseRegistros = Boolean.FALSE;
            this.faseDetalle = Boolean.FALSE;
            this.faseEstadistico = Boolean.FALSE;
        } else if (this.faseRegistros) {
            this.fase1 = !this.administradorCentral;
            this.faseOficina = this.administradorCentral;
            this.faseRegistros = Boolean.FALSE;
            this.faseDetalle = Boolean.FALSE;
            this.faseEstadistico = Boolean.FALSE;
        } else if (this.faseDetalle || this.faseEstadistico) {
            this.fase1 = Boolean.FALSE;
            this.faseOficina = Boolean.FALSE;
            this.faseRegistros = Boolean.TRUE;
            this.faseDetalle = Boolean.FALSE;
            this.faseEstadistico = Boolean.FALSE;
            this.mostrarRCD = Boolean.FALSE;
            this.mostrarRCM = Boolean.FALSE;
            this.mostrarRCN = Boolean.FALSE;
        }
    }
    
    /**
     * <p>Realiza el proceso consulta requerido de registros civiles para buscar 
     *    las oficinas donde se registraron los estadísticos (usuario Administrador 
     *    Central) o los estadísticos en una o más oficinas.</p>
     */
    private void procesarFaseInicial() {
        this.oficinas = null;
        this.oficinasSeleccionadas = null;
        
        try {
            int rangoMeses = Integer.parseInt(PropertyGetter.getConfigProperty("LISTADO.MESES.RANGO"));
            
            Date fechaInicio = this.getFechaSeleccionada(yearInicial, mesInicial, true);
            Date fechaFinal = this.getFechaSeleccionada(yearFinal, mesFinal, false);
            
            UtilidadesFecha u = UtilidadesFecha.getInstacia();
            
            int fechaValida = u.validarFecha(fechaInicio, fechaFinal, rangoMeses);
            
            switch (fechaValida) {
                case UtilidadesFecha.FECHA_PERIDO_INVALIDO:
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "fecha.rango.consulta.meses", FacesMessage.SEVERITY_ERROR, 
                            rangoMeses);
                    break;
                case UtilidadesFecha.FECHA_POSTERIOR:
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "reporterd.error.posterior", FacesMessage.SEVERITY_ERROR);
                    break;
                case UtilidadesFecha.FECHA_VALIDA:
                    if (!this.administradorCentral) {
                        this.oficinasSeleccionadas = new ArrayList<Oficina>();
                        this.oficinasSeleccionadas.add(this.oficinaUsuario);
                    }
                    
                    HashMap<String, Object> paramestros = new HashMap<String, Object>();
                    
                    paramestros.put("fechaInicial",  fechaInicio);
                    paramestros.put("fechaFinal", fechaFinal);
                    
                    if (this.tipoRegistro.equals(Rcd.class.getSimpleName())) {
                        if (this.administradorCentral) {
                            String namedQuery = "EstadisticoReportesRCD.findOficinasByPeriodo";
                            
                            if (this.paisSeleccionado != null) {
                                namedQuery = "EstadisticoReportesRCD.findOficinasByPeriodoPais";
                                paramestros.put("pais", this.paisSeleccionado);
                                
                                if (this.dptoSeleccionado != null) {
                                    namedQuery = "EstadisticoReportesRCD.findOficinasByPeriodoPaisDpto";
                                    paramestros.put("dpto", this.dptoSeleccionado);
                                    
                                    if (this.mpioSeleccionado != null) {
                                        namedQuery = "EstadisticoReportesRCD.findOficinasByPeriodoPaisDptoMpio";
                                        paramestros.put("mpio", this.mpioSeleccionado.getMpio());
                                    }
                                }
                            }
                            
                            JpaGenericController<Oficina> dao = new JpaGenericController<Oficina>(Oficina.class);
                            
                            this.oficinas = dao.findEntity(namedQuery, paramestros);
                            
                            if (this.oficinas == null || this.oficinas.isEmpty()) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                                        "reporterd.info.noRegistros", FacesMessage.SEVERITY_ERROR);
                            } else {
                                this.fase1 = Boolean.FALSE;
                                this.faseOficina = Boolean.TRUE;
                                this.faseRegistros = Boolean.FALSE;
                            }
                        } else {
                            buscarEstadisticos();
                        }
                    } else if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
                        if (this.administradorCentral) {
                            String namedQuery = "EstadisticoReportesRCM.findOficinasByPeriodo";
                            
                            if (this.paisSeleccionado != null) {
                                namedQuery = "EstadisticoReportesRCM.findOficinasByPeriodoPais";
                                paramestros.put("pais", this.paisSeleccionado);
                                
                                if (this.dptoSeleccionado != null) {
                                    namedQuery = "EstadisticoReportesRCM.findOficinasByPeriodoPaisDpto";
                                    paramestros.put("dpto", this.dptoSeleccionado);
                                    
                                    if (this.mpioSeleccionado != null) {
                                        namedQuery = "EstadisticoReportesRCM.findOficinasByPeriodoPaisDptoMpio";
                                        paramestros.put("mpio", this.mpioSeleccionado.getMpio());
                                    }
                                }
                            }
                            
                            JpaGenericController<Oficina> dao = new JpaGenericController<Oficina>(Oficina.class);
                            
                            this.oficinas = dao.findEntity(namedQuery, paramestros);
                            
                            if (this.oficinas == null || this.oficinas.isEmpty()) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                                        "reporterd.info.noRegistros", FacesMessage.SEVERITY_ERROR);
                            } else {
                                this.fase1 = Boolean.FALSE;
                                this.faseOficina = Boolean.TRUE;
                                this.faseRegistros = Boolean.FALSE;
                            }
                        } else {
                            buscarEstadisticos();
                        }
                    } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
                        if (this.administradorCentral) {
                            String namedQuery = "EstadisticoReportesRCN.findOficinasByPeriodo";
                            
                            if (this.paisSeleccionado != null) {
                                namedQuery = "EstadisticoReportesRCN.findOficinasByPeriodoPais";
                                paramestros.put("pais", this.paisSeleccionado);
                                
                                if (this.dptoSeleccionado != null) {
                                    namedQuery = "EstadisticoReportesRCN.findOficinasByPeriodoPaisDpto";
                                    paramestros.put("dpto", this.dptoSeleccionado);
                                    
                                    if (this.mpioSeleccionado != null) {
                                        namedQuery = "EstadisticoReportesRCN.findOficinasByPeriodoPaisDptoMpio";
                                        paramestros.put("mpio", this.mpioSeleccionado.getMpio());
                                    }
                                }
                            }
                            
                            JpaGenericController<Oficina> dao = new JpaGenericController<Oficina>(Oficina.class);
                            
                            this.oficinas = dao.findEntity(namedQuery, paramestros);
                            
                            if (this.oficinas == null || this.oficinas.isEmpty()) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                                        "reporterd.info.noRegistros", FacesMessage.SEVERITY_ERROR);
                            } else {
                                this.fase1 = Boolean.FALSE;
                                this.faseOficina = Boolean.TRUE;
                                this.faseRegistros = Boolean.FALSE;
                            }
                        } else {
                            buscarEstadisticos();
                        }
                    } else {
                        
                    }
                    break;
            }
        } catch (Exception ex) {
            Logger.getLogger(CtrlEstadisticoRCXSexoRangoEdad.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    /**
     * <p>Construye un objeto {@code Date} a partir de un año y un mes.</p>
     * <p>Si el parámetro {@code fechaInicial} es true el objeto retornado hace 
     * referencia al último día del mes, en caso contrario el objeto retornado 
     * corresponde al primer día del mes. </p>
     * 
     * @param year
     *        año de la fecha.
     * 
     * @param mes
     *        mes de la fecha.
     * 
     * @param fechaInicial
     *        
     * 
     * @return Objeto {@code Date} con la fecha indicada.
     */
    private Date getFechaSeleccionada(int year, int mes, boolean fechaInicial) {
        int dia = 1;
        
        Calendar c = Calendar.getInstance();
        
        c.set(Calendar.YEAR, year);
        c.set(Calendar.MONTH, mes);
        
        UtilidadesFecha u = UtilidadesFecha.getInstacia();
        
        if (!fechaInicial) {
            dia = u.getUltimoDiaMes(mes);
        }
        
        c.set(Calendar.DAY_OF_MONTH, dia);
        
        return DateOperations.getFechaFormateada(DateOperations.DATE_FORMAT_YYYY_MM_DD, c.getTime());
    }
    
    /**
     * <p>Método encargado de buscar los estadísticos en una o más oficinas dentro 
     *    de un periodo indicado.</p>
     */
    private void buscarEstadisticos() {
        try {
            if (this.oficinasSeleccionadas == null || this.oficinasSeleccionadas.isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "oficina.seleccion.varias.error", FacesMessage.SEVERITY_ERROR);
                return;
            }
            
            this.estadistico = null;
            this.estadisticoPorPais = Boolean.TRUE;
            this.estadisticoPorDpto = Boolean.TRUE;
            this.estadisticoPorMpio = Boolean.TRUE;
            this.estadisticoPorTipoOficina = Boolean.TRUE;
            
            if (this.oficinasSeleccionadas.size() <= 1) {
                this.estadisticoPorTipoOficina = Boolean.FALSE;
                this.estadisticoPorPais = Boolean.FALSE;
                this.estadisticoPorDpto = Boolean.FALSE;
                this.estadisticoPorMpio = Boolean.FALSE;
            }
            
            if (this.paisSeleccionado != null) {
                this.estadisticoPorPais = Boolean.FALSE;
            }
            
            if (this.dptoSeleccionado != null) {
                this.estadisticoPorDpto = Boolean.FALSE;
            }
            
            if (this.mpioSeleccionado != null) {
                this.estadisticoPorMpio = Boolean.FALSE;
            }
            
            int numeroTotales = 1; //1 para Rcd
            
            if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
                numeroTotales = 2;
            } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
                numeroTotales = 4;
            }
            
            Date fechaInicio = this.getFechaSeleccionada(yearInicial, mesInicial, true);
            Date fechaFinal = this.getFechaSeleccionada(yearFinal, mesFinal, false);
            
            HashMap<String, Object> paramentros = new HashMap<>();
            paramentros.put("oficinas", this.oficinasSeleccionadas);
            paramentros.put("fechaInicial", fechaInicio);
            paramentros.put("fechaFinal", fechaFinal);
            
            if (this.tipoRegistro.equals(Rcd.class.getSimpleName())) {
                paramentros.put("sexoF", PropertyGetter.getConfigProperty("SEXO_FEMENINO"));
                paramentros.put("sexoM", PropertyGetter.getConfigProperty("SEXO_MASCULINO"));
                
                JpaGenericController<EstadisticoReportesRCD> dao = 
                        new JpaGenericController<>(EstadisticoReportesRCD.class);
                
                this.estadistico = dao.findColumns("EstadisticoReportesRCD.findEstadisticoByOficinaperiodo", paramentros);
            } else if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
                JpaGenericController<EstadisticoReportesRCM> dao = 
                        new JpaGenericController<>(EstadisticoReportesRCM.class);
                
                this.estadistico = dao.findColumns("EstadisticoReportesRCM.findEstadisticoByOficinaperiodo", paramentros);
            } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
                paramentros.put("sexoF", PropertyGetter.getConfigProperty("SEXO_FEMENINO"));
                paramentros.put("sexoM", PropertyGetter.getConfigProperty("SEXO_MASCULINO"));
                paramentros.put("rango1", new Character(PropertyGetter.getConfigProperty("RANGO_EDAD_MENOR_IGUAL_CINCO").charAt(0)));
                paramentros.put("rango2", new Character(PropertyGetter.getConfigProperty("RANGO_EDAD_MENOR_IGUAL_DOCE").charAt(0)));
                paramentros.put("rango3", new Character(PropertyGetter.getConfigProperty("RANGO_EDAD_MENOR_IGUAL_DIECIOCHO").charAt(0)));
                paramentros.put("rango4", new Character(PropertyGetter.getConfigProperty("RANGO_EDAD_MAYOR_DIECIOCHO").charAt(0)));
                
                JpaGenericController<EstadisticoReportesRCN> dao = 
                        new JpaGenericController<>(EstadisticoReportesRCN.class);
                
                this.estadistico = dao.findColumns("EstadisticoReportesRCN.findEstadisticoByOficinaperiodo", paramentros);
            } else {
                
            }
            
            if (this.estadistico == null || this.estadistico.isEmpty()) {
                this.faseRegistros = Boolean.FALSE;
                
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "reporterd.info.noRegistros", FacesMessage.SEVERITY_ERROR);
            } else {
                this.listadoEstadistico = new ArrayList<>();
                
                EstadisticoSexoRangoEdad estSRE = null;
                EstadisticoSexoRangoEdadDetalle estSREDetalle = null;
                EstadisticoSexoRangoEdadDetalleEstado estadoGrabado = null;
                EstadisticoSexoRangoEdadDetalleEstado estadoSerialImpreso = null;
                EstadisticoSexoRangoEdadDetalleEstado estadoOtorgado = null;
                EstadisticoSexoRangoEdadDetalleEstado estadoSerialAutorizado = null;
                
                List<EstadisticoSexoRangoEdadDetalle> detalles = null;
                
                Oficina oficina;
                Integer anio;
                String mes;
                String docDescripcion = null;
                Estados e;
                List<BigInteger> totalF;
                List<BigInteger> totalM;
                BigInteger totalRegistro;
                
                long idEstadistico = 0;
                
                List<BigInteger> total;
                
                boolean nuevo = false;
                boolean nuevoDetalle = false;
                
                int indiceTotalF = 7;                 //En el arreglo de estadístico donde inician los totales femeninos
                int indiceTotalM = 7 + numeroTotales; //En el arreglo de estadístico donde inician los totales masculinos
                
                for (Object[] est: this.estadistico) {
                    oficina = (Oficina) est[2];
                    oficina.setMpioDescripcion(((Mpio) est[5]).getDescripcion().trim());
                    anio = Integer.parseInt((String) est[0]);
                    mes = this.mesesArray[Integer.parseInt((String) est[1]) - 1];
                    
                    if (this.tipoRegistro.equals(Rcd.class.getSimpleName())) {
                        docDescripcion = ((ClaseDoc) est[3]).getDescripcion().trim();
                    } else if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
                        docDescripcion = ((ClaseMatrimonio) est[3]).getDescripcion().trim();
                    } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
                        docDescripcion = ((TipoDocAntecedente) est[3]).getDescripcion().trim();
                    }
                    
                    e = (Estados) est[4];
                    
                    totalRegistro = (BigInteger) est[6];
                    
                    totalF = new ArrayList<BigInteger>();
                    totalM = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        totalF.add((BigInteger) est[indiceTotalF + i]);
                    }
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        totalM.add((BigInteger) est[indiceTotalM + i]);
                    }
                    
                    if (estSRE == null) {
                        nuevo = true;
                    } else if (anio.equals(estSRE.getAno()) && mes.compareTo(estSRE.getMes()) == 0 
                            && oficina.equals(estSRE.getOficina())
                            && !docDescripcion.equals(estSREDetalle.getTipoDocumento())) {
                        nuevoDetalle = true;
                    } else if (!anio.equals(estSRE.getAno()) || mes.compareTo(estSRE.getMes()) != 0 
                            || !oficina.equals(estSRE.getOficina())) {
                        estSREDetalle.setEstadoGrabado(estadoGrabado);
                        estSREDetalle.setEstadoOtorgado(estadoOtorgado);
                        estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
                        estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
                        
                        detalles.add(estSREDetalle);
                        estSRE.setRegistros(detalles);
                        estSRE.setTotalEstadistico(calcularTotalDetalle(estSRE));
                        this.listadoEstadistico.add(estSRE);
                        
                        nuevo = true;
                    }
                    
                    if (nuevo) {
                        detalles = new ArrayList<EstadisticoSexoRangoEdadDetalle>();
                        estSRE = new EstadisticoSexoRangoEdad(++idEstadistico, anio, mes, oficina);
                        
                        nuevoDetalle = true;
                    }
                    
                    if (nuevoDetalle) {
                        if (!nuevo) {
                            estSREDetalle.setEstadoGrabado(estadoGrabado);
                            estSREDetalle.setEstadoOtorgado(estadoOtorgado);
                            estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
                            estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
                            
                            detalles.add(estSREDetalle);
                        }
                        
                        estSREDetalle = new EstadisticoSexoRangoEdadDetalle();
                        estSREDetalle.setTipoDocumento(docDescripcion);
                        
                        estadoGrabado = new EstadisticoSexoRangoEdadDetalleEstado();
                        estadoSerialImpreso = new EstadisticoSexoRangoEdadDetalleEstado();
                        estadoOtorgado = new EstadisticoSexoRangoEdadDetalleEstado();
                        estadoSerialAutorizado = new EstadisticoSexoRangoEdadDetalleEstado();
                        
                        //Totales
                        estadoGrabado.setTotalEstado(new BigInteger("0"));
                        estadoSerialImpreso.setTotalEstado(new BigInteger("0"));
                        estadoOtorgado.setTotalEstado(new BigInteger("0"));
                        estadoSerialAutorizado.setTotalEstado(new BigInteger("0"));
                        
                        //Totales masculino
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoGrabado.setTotalMasculino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoSerialImpreso.setTotalMasculino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoOtorgado.setTotalMasculino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoSerialAutorizado.setTotalMasculino(total);
                        
                        
                        //Totales femenino
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoGrabado.setTotalFemenino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoSerialImpreso.setTotalFemenino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoOtorgado.setTotalFemenino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoSerialAutorizado.setTotalFemenino(total);
                    }
                    
                    if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_GRABADO").trim()) 
                            || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO").trim())) {
                        estadoGrabado.setTotalEstado(estadoGrabado.getTotalEstado().add(totalRegistro));
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            estadoGrabado.getTotalFemenino().set(i, estadoGrabado.getTotalFemenino().get(i).add(totalF.get(i)));
                            estadoGrabado.getTotalMasculino().set(i, estadoGrabado.getTotalMasculino().get(i).add(totalM.get(i)));
                        }
                    } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO").trim())) {
                        estadoSerialImpreso.setTotalEstado(estadoSerialImpreso.getTotalEstado().add(totalRegistro));
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            estadoSerialImpreso.getTotalFemenino().set(i, estadoSerialImpreso.getTotalFemenino().get(i).add(totalF.get(i)));
                            estadoSerialImpreso.getTotalMasculino().set(i, estadoSerialImpreso.getTotalMasculino().get(i).add(totalM.get(i)));
                        }
                    } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_OTORGADO").trim())) {
                        estadoOtorgado.setTotalEstado(estadoOtorgado.getTotalEstado().add(totalRegistro));
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            estadoOtorgado.getTotalFemenino().set(i, estadoOtorgado.getTotalFemenino().get(i).add(totalF.get(i)));
                            estadoOtorgado.getTotalMasculino().set(i, estadoOtorgado.getTotalMasculino().get(i).add(totalM.get(i)));
                        }
                    } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO").trim()) 
                            || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG").trim().trim())) {
                        estadoSerialAutorizado.setTotalEstado(estadoSerialAutorizado.getTotalEstado().add(totalRegistro));
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            estadoSerialAutorizado.getTotalFemenino().set(i, estadoSerialAutorizado.getTotalFemenino().get(i).add(totalF.get(i)));
                            estadoSerialAutorizado.getTotalMasculino().set(i, estadoSerialAutorizado.getTotalMasculino().get(i).add(totalM.get(i)));
                        }
                    }
                    
                    nuevo = false;
                    nuevoDetalle = false;
                }
                
                estSREDetalle.setEstadoGrabado(estadoGrabado);
                estSREDetalle.setEstadoOtorgado(estadoOtorgado);
                estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
                estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
                
                detalles.add(estSREDetalle);
                
                estSRE.setRegistros(detalles);
                estSRE.setTotalEstadistico(calcularTotalDetalle(estSRE));
                
                this.listadoEstadistico.add(estSRE);
                
                this.fase1 = Boolean.FALSE;
                this.faseOficina = Boolean.FALSE;
                this.faseRegistros = Boolean.TRUE;
             }
        } catch (Exception e) {
            Logger.getLogger(CtrlEstadisticoRCXSexoRangoEdad.class.getName()).log(Level.SEVERE, "buscarEstadisticos", e);
        }
    }
    
    /**
     * <p>Método encargado de procesar la información de detalle de un registro seleccionado.</p>
     * 
     * @param estadistico
     *        objeto {@link #EstadisticoSexoRangoEdad EstadisticoSexoRangoEdadDetalle} 
     *        con la información a totalizar.
     * 
     * @return Objeto EstadisticoSexoRangoEdadDetalle con el total del estadístico calculado.
     */
    private EstadisticoSexoRangoEdadDetalle calcularTotalDetalle(EstadisticoSexoRangoEdad estadistico) {
        EstadisticoSexoRangoEdadDetalleEstado estadoGrabado = new EstadisticoSexoRangoEdadDetalleEstado();
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialImpreso = new EstadisticoSexoRangoEdadDetalleEstado();
        EstadisticoSexoRangoEdadDetalleEstado estadoOtorgado = new EstadisticoSexoRangoEdadDetalleEstado();
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialAutorizado = new EstadisticoSexoRangoEdadDetalleEstado();
        
        List<BigInteger> total;
        
        int numeroTotales = 1; //1 para Rcd
        
        if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
            numeroTotales = 2;
        } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
            numeroTotales = 4;
        }
        
        estadoGrabado.setTotalEstado(new BigInteger("0"));
        estadoSerialImpreso.setTotalEstado(new BigInteger("0"));
        estadoOtorgado.setTotalEstado(new BigInteger("0"));
        estadoSerialAutorizado.setTotalEstado(new BigInteger("0"));
        
        //Totales masculino
        total = new ArrayList<BigInteger>();
        
        for (int i = 0; i < numeroTotales; i++) {
            total.add(new BigInteger("0"));
        }
        
        estadoGrabado.setTotalMasculino(total);

        total = new ArrayList<BigInteger>();
        
        for (int i = 0; i < numeroTotales; i++) {
            total.add(new BigInteger("0"));
        }
        
        estadoSerialImpreso.setTotalMasculino(total);
        
        total = new ArrayList<BigInteger>();
        
        for (int i = 0; i < numeroTotales; i++) {
            total.add(new BigInteger("0"));
        }
        
        estadoOtorgado.setTotalMasculino(total);
        
        total = new ArrayList<BigInteger>();
        
        for (int i = 0; i < numeroTotales; i++) {
            total.add(new BigInteger("0"));
        }
        
        estadoSerialAutorizado.setTotalMasculino(total);
        
        //Totales femenino
        total = new ArrayList<BigInteger>();
        
        for (int i = 0; i < numeroTotales; i++) {
            total.add(new BigInteger("0"));
        }
        
        estadoGrabado.setTotalFemenino(total);
        
        total = new ArrayList<BigInteger>();
        
        for (int i = 0; i < numeroTotales; i++) {
            total.add(new BigInteger("0"));
        }
        
        estadoSerialImpreso.setTotalFemenino(total);
        
        total = new ArrayList<BigInteger>();
        
        for (int i = 0; i < numeroTotales; i++) {
            total.add(new BigInteger("0"));
        }
        
        estadoOtorgado.setTotalFemenino(total);
        
        total = new ArrayList<BigInteger>();
        
        for (int i = 0; i < numeroTotales; i++) {
            total.add(new BigInteger("0"));
        }
        
        estadoSerialAutorizado.setTotalFemenino(total);
        
        for (EstadisticoSexoRangoEdadDetalle e: estadistico.getRegistros()) {
            for (int i = 0; i < numeroTotales; i++) {
                estadoGrabado.getTotalFemenino().set(i, estadoGrabado.getTotalFemenino().get(i).add(e.getEstadoGrabado().getTotalFemenino().get(i)));
                estadoGrabado.getTotalMasculino().set(i, estadoGrabado.getTotalMasculino().get(i).add(e.getEstadoGrabado().getTotalMasculino().get(i)));
                
                estadoSerialImpreso.getTotalFemenino().set(i, estadoSerialImpreso.getTotalFemenino().get(i).add(e.getEstadoSerialImpreso().getTotalFemenino().get(i)));
                estadoSerialImpreso.getTotalMasculino().set(i, estadoSerialImpreso.getTotalMasculino().get(i).add(e.getEstadoSerialImpreso().getTotalMasculino().get(i)));
                
                estadoOtorgado.getTotalFemenino().set(i, estadoOtorgado.getTotalFemenino().get(i).add(e.getEstadoOtorgado().getTotalFemenino().get(i)));
                estadoOtorgado.getTotalMasculino().set(i, estadoOtorgado.getTotalMasculino().get(i).add(e.getEstadoOtorgado().getTotalMasculino().get(i)));
                
                estadoSerialAutorizado.getTotalFemenino().set(i, estadoSerialAutorizado.getTotalFemenino().get(i).add(e.getEstadoSerialAutorizado().getTotalFemenino().get(i)));
                estadoSerialAutorizado.getTotalMasculino().set(i, estadoSerialAutorizado.getTotalMasculino().get(i).add(e.getEstadoSerialAutorizado().getTotalMasculino().get(i)));
            }
            
            estadoGrabado.setTotalEstado(estadoGrabado.getTotalEstado().add(e.getEstadoGrabado().getTotalEstado()));
            estadoSerialImpreso.setTotalEstado(estadoSerialImpreso.getTotalEstado().add(e.getEstadoSerialImpreso().getTotalEstado()));
            estadoOtorgado.setTotalEstado(estadoOtorgado.getTotalEstado().add(e.getEstadoOtorgado().getTotalEstado()));
            estadoSerialAutorizado.setTotalEstado(estadoSerialAutorizado.getTotalEstado().add(e.getEstadoSerialAutorizado().getTotalEstado()));
        }
        
        EstadisticoSexoRangoEdadDetalle totalEstadistico = new EstadisticoSexoRangoEdadDetalle();
        totalEstadistico.setEstadoGrabado(estadoGrabado);
        totalEstadistico.setEstadoOtorgado(estadoOtorgado);
        totalEstadistico.setEstadoSerialAutorizado(estadoSerialAutorizado);
        totalEstadistico.setEstadoSerialImpreso(estadoSerialImpreso);
        
        return totalEstadistico;
    }
    
    /**
     * <p>Procesa la petición de generar el estadístico por:</p>
     * <ul>
     * <li>País: recibe como parámetro el valor 'PA'.</li>
     * <li>Departamento: recibe como parámetro el valor 'DE'.</li>
     * <li>Municipio: recibe como parámetro el valor 'MU'.</li>
     * <li>Periodo: recibe como parámetro el valor 'PE'.</li>
     * <li>Tipo Oficina: recibe como parámetro el valor 'TO'.</li>
     * <li>Oficina: recibe como parámetro el valor 'OF'.</li>
     * </ul>
     * 
     * @param estadistico
     *        estadístico a procesar.
     */
    public void generarEstadistico(String estadistico) {
        if (estadistico == null || estadistico.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "est.error.invalido", FacesMessage.SEVERITY_ERROR);
        } else {
            if (estadistico.equals("PA")) {
                this.estadisticoSeleccionado = this.generarEstadisticoPais();
                
                this.nombreDetalle = super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "estrcx.label.pais");
            } else if (estadistico.equals("DE")) {
                this.estadisticoSeleccionado = this.generarEstadisticoDpto();
                
                this.nombreDetalle = super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "estrcx.label.departamento");
            } else if (estadistico.equals("MU")) {
                this.estadisticoSeleccionado = this.generarEstadisticoMpio();
                
                this.nombreDetalle = super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "estrcx.label.municipio");
            } else if (estadistico.equals("PE")) {
                this.estadisticoSeleccionado = this.generarEstadisticoPeriodo();
                
                this.nombreDetalle = super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "label.periodo");
            } else if (estadistico.equals("TO")) {
                this.estadisticoSeleccionado = this.generarEstadisticoTipoOficina();
                
                this.nombreDetalle = super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "label.oficina.tipo");
            } else if (estadistico.equals("OF")) {
                this.estadisticoSeleccionado = this.generarEstadisticoOficina();
                
                this.nombreDetalle = super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "label.oficina");
            }
            
            this.mostrarRCD = this.tipoRegistro.equals(Rcd.class.getSimpleName());
            this.mostrarRCM = this.tipoRegistro.equals(Rcm.class.getSimpleName());
            this.mostrarRCN = this.tipoRegistro.equals(Rcn.class.getSimpleName());
            
            this.faseRegistros = Boolean.FALSE;
            this.faseDetalle = Boolean.FALSE;
            this.faseEstadistico = Boolean.TRUE;
        }
    }
    
    /**
     * <p>Genera el estadístico encontrado por países.</p>
     * 
     * @return Objeto {@code #EstadisticoSexoRangoEdad EstadisticoSexoRangoEdad} con
     *         el total estadístico por país.
     */
    private EstadisticoSexoRangoEdad generarEstadisticoPais() {
        int numeroTotales = 1; //1 para Rcd
        
        if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
            numeroTotales = 2;
        } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
            numeroTotales = 4;
        }
        
        EstadisticoSexoRangoEdadDetalle estSREDetalle = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoGrabado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialImpreso = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoOtorgado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialAutorizado = null;
        
        Oficina oficina;
        Pais pais;
        Pais paisAnterior = null;
        Estados e;
        List<BigInteger> totalF;
        List<BigInteger> totalM;
        
        BigInteger totalRegistro;
        
        List<BigInteger> total;
        
        List<EstadisticoSexoRangoEdadDetalle> detalles = new ArrayList<EstadisticoSexoRangoEdadDetalle>();
        
        int indiceTotalF = 7;                 //En el arreglo de estadístico donde inician los totales femeninos
        int indiceTotalM = 7 + numeroTotales; //En el arreglo de estadístico donde inician los totales masculinos
        
        for (Object[] est: this.estadistico) {
            oficina = (Oficina) est[2];
            pais = oficina.getPais();
            e = (Estados) est[4];
            totalRegistro = (BigInteger) est[6];
            totalF = new ArrayList<BigInteger>();
            totalM = new ArrayList<BigInteger>();
            
            for (int i = indiceTotalF; i < (indiceTotalF + numeroTotales); i++) {
                totalF.add((BigInteger) est[i]);
            }
            
            for (int i = indiceTotalM; i < (indiceTotalM + numeroTotales); i++) {
                totalM.add((BigInteger) est[i]);
            }
            
            if (paisAnterior != null && !paisAnterior.equals(pais)) {
                estSREDetalle.setEstadoGrabado(estadoGrabado);
                estSREDetalle.setEstadoOtorgado(estadoOtorgado);
                estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
                estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
                
                detalles.add(estSREDetalle);
            }
            
            if (paisAnterior == null || !paisAnterior.equals(pais)) {
                estSREDetalle = new EstadisticoSexoRangoEdadDetalle();
                estSREDetalle.setTipoDocumento(pais.getDescripcion().trim());
                
                estadoGrabado = new EstadisticoSexoRangoEdadDetalleEstado();
                estadoSerialImpreso = new EstadisticoSexoRangoEdadDetalleEstado();
                estadoOtorgado = new EstadisticoSexoRangoEdadDetalleEstado();
                estadoSerialAutorizado = new EstadisticoSexoRangoEdadDetalleEstado();
                
                //Totales
                estadoGrabado.setTotalEstado(new BigInteger("0"));
                estadoSerialImpreso.setTotalEstado(new BigInteger("0"));
                estadoOtorgado.setTotalEstado(new BigInteger("0"));
                estadoSerialAutorizado.setTotalEstado(new BigInteger("0"));
                
                //Totales masculino
                total = new ArrayList<BigInteger>();
                
                for (int i = 0; i < numeroTotales; i++) {
                    total.add(new BigInteger("0"));
                }
                
                estadoGrabado.setTotalMasculino(total);
                
                
                total = new ArrayList<BigInteger>();
                
                for (int i = 0; i < numeroTotales; i++) {
                    total.add(new BigInteger("0"));
                }
                
                estadoSerialImpreso.setTotalMasculino(total);
                
                
                total = new ArrayList<BigInteger>();
                
                for (int i = 0; i < numeroTotales; i++) {
                    total.add(new BigInteger("0"));
                }
                
                estadoOtorgado.setTotalMasculino(total);
                
                
                total = new ArrayList<BigInteger>();
                
                for (int i = 0; i < numeroTotales; i++) {
                    total.add(new BigInteger("0"));
                }
                
                estadoSerialAutorizado.setTotalMasculino(total);
                
                
                //Totales femenino
                total = new ArrayList<BigInteger>();
                
                for (int i = 0; i < numeroTotales; i++) {
                    total.add(new BigInteger("0"));
                }
                
                estadoGrabado.setTotalFemenino(total);
                
                
                total = new ArrayList<BigInteger>();
                
                for (int i = 0; i < numeroTotales; i++) {
                    total.add(new BigInteger("0"));
                }
                
                estadoSerialImpreso.setTotalFemenino(total);
                
                
                total = new ArrayList<BigInteger>();
                
                for (int i = 0; i < numeroTotales; i++) {
                    total.add(new BigInteger("0"));
                }
                
                estadoOtorgado.setTotalFemenino(total);
                
                
                total = new ArrayList<BigInteger>();
                
                for (int i = 0; i < numeroTotales; i++) {
                    total.add(new BigInteger("0"));
                }
                
                estadoSerialAutorizado.setTotalFemenino(total);
            }
            
            if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_GRABADO").trim()) 
                    || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO").trim())) {
                estadoGrabado.setTotalEstado(estadoGrabado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoGrabado.getTotalFemenino().set(i, estadoGrabado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoGrabado.getTotalMasculino().set(i, estadoGrabado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO").trim())) {
                estadoSerialImpreso.setTotalEstado(estadoSerialImpreso.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoSerialImpreso.getTotalFemenino().set(i, estadoSerialImpreso.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoSerialImpreso.getTotalMasculino().set(i, estadoSerialImpreso.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_OTORGADO").trim())) {
                estadoOtorgado.setTotalEstado(estadoOtorgado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoOtorgado.getTotalFemenino().set(i, estadoOtorgado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoOtorgado.getTotalMasculino().set(i, estadoOtorgado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO").trim()) 
                    || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG").trim())) {
                estadoSerialAutorizado.setTotalEstado(estadoSerialAutorizado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoSerialAutorizado.getTotalFemenino().set(i, estadoSerialAutorizado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoSerialAutorizado.getTotalMasculino().set(i, estadoSerialAutorizado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            }
            
            paisAnterior = new Pais(pais.getCodPais().intValue());
            paisAnterior.setDescripcion(pais.getDescripcion().trim());
        }
        
        estSREDetalle.setEstadoGrabado(estadoGrabado);
        estSREDetalle.setEstadoOtorgado(estadoOtorgado);
        estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
        estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
        
        detalles.add(estSREDetalle);
        
        EstadisticoSexoRangoEdad estadisticoPais = new EstadisticoSexoRangoEdad();
        estadisticoPais.setRegistros(detalles);
        estadisticoPais.setTotalEstadistico(calcularTotalDetalle(estadisticoPais));
        
        return estadisticoPais;
    }
    
    /**
     * Genera el estadístico encontrado por Departamentos.
     * 
     * @return Objeto {@code #EstadisticoSexoRangoEdad EstadisticoSexoRangoEdad} con
     *         el total estadístico por país.
     */
    private EstadisticoSexoRangoEdad generarEstadisticoDpto() {
        int numeroTotales = 1; //1 para Rcd
        
        if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
            numeroTotales = 2;
        } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
            numeroTotales = 4;
        }
        
        EstadisticoSexoRangoEdadDetalle estSREDetalle = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoGrabado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialImpreso = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoOtorgado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialAutorizado = null;
        
        Oficina oficina;
        Pais pais;
        Depto dpto = null;
        Depto dptoAnterior = null;
        Estados e;
        List<BigInteger> totalF;
        List<BigInteger> totalM;
        
        BigInteger totalRegistro;
        
        List<BigInteger> total;
        
        HashMap<Integer, EstadisticoSexoRangoEdadDetalle> detalles = new HashMap<Integer, EstadisticoSexoRangoEdadDetalle>();
        
        int indiceTotalF = 7;                 //En el arreglo de estadístico donde inician los totales femeninos
        int indiceTotalM = 7 + numeroTotales; //En el arreglo de estadístico donde inician los totales masculinos
        
        for (Object[] est: this.estadistico) {
            oficina = (Oficina) est[2];
            pais = oficina.getPais();
            
            if (pais.getTieneDpto()) {
                dpto = oficina.getDepto();
                e = (Estados) est[4];
                totalRegistro = (BigInteger) est[6];
                totalF = new ArrayList<BigInteger>();
                totalM = new ArrayList<BigInteger>();
                
                for (int i = indiceTotalF; i < (indiceTotalF + numeroTotales); i++) {
                    totalF.add((BigInteger) est[i]);
                }
                
                for (int i = indiceTotalM; i < (indiceTotalM + numeroTotales); i++) {
                    totalM.add((BigInteger) est[i]);
                }
                
                if (dptoAnterior != null && !dptoAnterior.equals(dpto)) {
                    estSREDetalle.setEstadoGrabado(estadoGrabado);
                    estSREDetalle.setEstadoOtorgado(estadoOtorgado);
                    estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
                    estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
                    
                    detalles.put(dptoAnterior.getCodDepto().intValue(), estSREDetalle);
                }
                
                if (dptoAnterior == null || !dptoAnterior.equals(dpto)) {
                    if (detalles.containsKey(dpto.getCodDepto().intValue())) {
                        estSREDetalle = detalles.get(dpto.getCodDepto().intValue());
                        
                        estadoGrabado = estSREDetalle.getEstadoGrabado();
                        estadoSerialImpreso = estSREDetalle.getEstadoSerialImpreso();
                        estadoOtorgado = estSREDetalle.getEstadoOtorgado();
                        estadoSerialAutorizado = estSREDetalle.getEstadoSerialAutorizado();
                    } else {
                        estSREDetalle = new EstadisticoSexoRangoEdadDetalle();
                        estSREDetalle.setTipoDocumento(dpto.getDescripcion().trim());
                        
                        estadoGrabado = new EstadisticoSexoRangoEdadDetalleEstado();
                        estadoSerialImpreso = new EstadisticoSexoRangoEdadDetalleEstado();
                        estadoOtorgado = new EstadisticoSexoRangoEdadDetalleEstado();
                        estadoSerialAutorizado = new EstadisticoSexoRangoEdadDetalleEstado();
                        
                        //Totales
                        estadoGrabado.setTotalEstado(new BigInteger("0"));
                        estadoSerialImpreso.setTotalEstado(new BigInteger("0"));
                        estadoOtorgado.setTotalEstado(new BigInteger("0"));
                        estadoSerialAutorizado.setTotalEstado(new BigInteger("0"));
                        
                        //Totales masculino
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoGrabado.setTotalMasculino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoSerialImpreso.setTotalMasculino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoOtorgado.setTotalMasculino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoSerialAutorizado.setTotalMasculino(total);
                        
                        
                        //Totales femenino
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoGrabado.setTotalFemenino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoSerialImpreso.setTotalFemenino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoOtorgado.setTotalFemenino(total);
                        
                        
                        total = new ArrayList<BigInteger>();
                        
                        for (int i = 0; i < numeroTotales; i++) {
                            total.add(new BigInteger("0"));
                        }
                        
                        estadoSerialAutorizado.setTotalFemenino(total);
                    }
                }
                
                if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_GRABADO").trim()) 
                    || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO").trim())) {
                    estadoGrabado.setTotalEstado(estadoGrabado.getTotalEstado().add(totalRegistro));
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        estadoGrabado.getTotalFemenino().set(i, estadoGrabado.getTotalFemenino().get(i).add(totalF.get(i)));
                        estadoGrabado.getTotalMasculino().set(i, estadoGrabado.getTotalMasculino().get(i).add(totalM.get(i)));
                    }
                } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO").trim())) {
                    estadoSerialImpreso.setTotalEstado(estadoSerialImpreso.getTotalEstado().add(totalRegistro));
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        estadoSerialImpreso.getTotalFemenino().set(i, estadoSerialImpreso.getTotalFemenino().get(i).add(totalF.get(i)));
                        estadoSerialImpreso.getTotalMasculino().set(i, estadoSerialImpreso.getTotalMasculino().get(i).add(totalM.get(i)));
                    }
                } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_OTORGADO").trim())) {
                    estadoOtorgado.setTotalEstado(estadoOtorgado.getTotalEstado().add(totalRegistro));
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        estadoOtorgado.getTotalFemenino().set(i, estadoOtorgado.getTotalFemenino().get(i).add(totalF.get(i)));
                        estadoOtorgado.getTotalMasculino().set(i, estadoOtorgado.getTotalMasculino().get(i).add(totalM.get(i)));
                    }
                } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO").trim()) 
                        || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG").trim())) {
                    estadoSerialAutorizado.setTotalEstado(estadoSerialAutorizado.getTotalEstado().add(totalRegistro));
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        estadoSerialAutorizado.getTotalFemenino().set(i, estadoSerialAutorizado.getTotalFemenino().get(i).add(totalF.get(i)));
                        estadoSerialAutorizado.getTotalMasculino().set(i, estadoSerialAutorizado.getTotalMasculino().get(i).add(totalM.get(i)));
                    }
                }
                
                dptoAnterior = new Depto(dpto.getCodDepto().shortValue());
                dptoAnterior.setDescripcion(dpto.getDescripcion().trim());
            }
        }
        
        if (dpto != null) {
            estSREDetalle.setEstadoGrabado(estadoGrabado);
            estSREDetalle.setEstadoOtorgado(estadoOtorgado);
            estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
            estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
            
            detalles.put(dpto.getCodDepto().intValue(), estSREDetalle);
        }
        
        EstadisticoSexoRangoEdad estadisticoDpto = new EstadisticoSexoRangoEdad();
        estadisticoDpto.setRegistros(new ArrayList<EstadisticoSexoRangoEdadDetalle>(detalles.values()));
        estadisticoDpto.setTotalEstadistico(calcularTotalDetalle(estadisticoDpto));
        
        return estadisticoDpto;
    }
    
    /**
     * Genera el estadístico encontrado por Municipios.
     * 
     * @return Objeto {@code #EstadisticoSexoRangoEdad EstadisticoSexoRangoEdad} con
     *         el total estadístico por país.
     */
    private EstadisticoSexoRangoEdad generarEstadisticoMpio() {
        int numeroTotales = 1; //1 para Rcd
        
        if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
            numeroTotales = 2;
        } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
            numeroTotales = 4;
        }
        
        EstadisticoSexoRangoEdadDetalle estSREDetalle = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoGrabado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialImpreso = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoOtorgado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialAutorizado = null;
        
        Oficina oficina;
        Pais pais;
        Depto dpto;
        Mpio mpio = null;
        Mpio mpioAnterior = null;
        Estados e;
        List<BigInteger> totalF;
        List<BigInteger> totalM;
        
        BigInteger totalRegistro;
        
        List<BigInteger> total;
        
        HashMap<Integer, EstadisticoSexoRangoEdadDetalle> detalles = new HashMap<Integer, EstadisticoSexoRangoEdadDetalle>();
        
        int indiceTotalF = 7;                 //En el arreglo de estadístico donde inician los totales femeninos
        int indiceTotalM = 7 + numeroTotales; //En el arreglo de estadístico donde inician los totales masculinos
        
        for (Object[] est: this.estadistico) {
            oficina = (Oficina) est[2];
            pais = oficina.getPais();
            dpto = oficina.getDepto();
            mpio = (Mpio) est[5];
            e = (Estados) est[4];
            totalRegistro = (BigInteger) est[6];
            totalF = new ArrayList<BigInteger>();
            totalM = new ArrayList<BigInteger>();
            
            for (int i = indiceTotalF; i < (indiceTotalF + numeroTotales); i++) {
                totalF.add((BigInteger) est[i]);
            }
            
            for (int i = indiceTotalM; i < (indiceTotalM + numeroTotales); i++) {
                totalM.add((BigInteger) est[i]);
            }
            
            if (mpioAnterior != null && !mpioAnterior.equals(mpio)) {
                estSREDetalle.setEstadoGrabado(estadoGrabado);
                estSREDetalle.setEstadoOtorgado(estadoOtorgado);
                estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
                estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
                
                detalles.put(mpioAnterior.getCodMpio().intValue(), estSREDetalle);
            }
            
            if (mpioAnterior == null || !mpioAnterior.equals(mpio)) {
                if (detalles.containsKey(mpio.getCodMpio().intValue())) {
                    estSREDetalle = detalles.get(mpio.getCodMpio().intValue());
                    
                    estadoGrabado = estSREDetalle.getEstadoGrabado();
                    estadoSerialImpreso = estSREDetalle.getEstadoSerialImpreso();
                    estadoOtorgado = estSREDetalle.getEstadoOtorgado();
                    estadoSerialAutorizado = estSREDetalle.getEstadoSerialAutorizado();
                } else {
                    estSREDetalle = new EstadisticoSexoRangoEdadDetalle();
                    estSREDetalle.setTipoDocumento(pais.getDescripcion().trim()
                            + (pais.getTieneDpto() ? " - " + dpto.getDescripcion().trim() : "")
                            + " - " + mpio.getDescripcion().trim());
                    
                    estadoGrabado = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoSerialImpreso = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoOtorgado = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoSerialAutorizado = new EstadisticoSexoRangoEdadDetalleEstado();
                    
                    //Totales
                    estadoGrabado.setTotalEstado(new BigInteger("0"));
                    estadoSerialImpreso.setTotalEstado(new BigInteger("0"));
                    estadoOtorgado.setTotalEstado(new BigInteger("0"));
                    estadoSerialAutorizado.setTotalEstado(new BigInteger("0"));
                    
                    //Totales masculino
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoGrabado.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialImpreso.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoOtorgado.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialAutorizado.setTotalMasculino(total);
                    
                    
                    //Totales femenino
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoGrabado.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialImpreso.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoOtorgado.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialAutorizado.setTotalFemenino(total);
                }
            }
            
            if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_GRABADO").trim()) 
                    || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO").trim())) {
                estadoGrabado.setTotalEstado(estadoGrabado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoGrabado.getTotalFemenino().set(i, estadoGrabado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoGrabado.getTotalMasculino().set(i, estadoGrabado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO").trim())) {
                estadoSerialImpreso.setTotalEstado(estadoSerialImpreso.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoSerialImpreso.getTotalFemenino().set(i, estadoSerialImpreso.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoSerialImpreso.getTotalMasculino().set(i, estadoSerialImpreso.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_OTORGADO").trim())) {
                estadoOtorgado.setTotalEstado(estadoOtorgado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoOtorgado.getTotalFemenino().set(i, estadoOtorgado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoOtorgado.getTotalMasculino().set(i, estadoOtorgado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO").trim()) 
                    || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG").trim())) {
                estadoSerialAutorizado.setTotalEstado(estadoSerialAutorizado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoSerialAutorizado.getTotalFemenino().set(i, estadoSerialAutorizado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoSerialAutorizado.getTotalMasculino().set(i, estadoSerialAutorizado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            }
            
            mpioAnterior = new Mpio(mpio.getCodMpio());
            mpioAnterior.setDescripcion(mpio.getDescripcion().trim());
        }
        
        estSREDetalle.setEstadoGrabado(estadoGrabado);
        estSREDetalle.setEstadoOtorgado(estadoOtorgado);
        estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
        estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
        
        detalles.put(mpio.getCodMpio().intValue(), estSREDetalle);
        
        EstadisticoSexoRangoEdad estadisticoMpio = new EstadisticoSexoRangoEdad();
        estadisticoMpio.setRegistros(new ArrayList<EstadisticoSexoRangoEdadDetalle>(detalles.values()));
        estadisticoMpio.setTotalEstadistico(calcularTotalDetalle(estadisticoMpio));
        
        return estadisticoMpio;
    }
    
    /**
     * Genera el estadístico encontrado por periodo.
     * 
     * @return Objeto {@code #EstadisticoSexoRangoEdad EstadisticoSexoRangoEdad} con
     *         el total estadístico por país.
     */
    private EstadisticoSexoRangoEdad generarEstadisticoPeriodo() {
        int numeroTotales = 1; //1 para Rcd
        
        if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
            numeroTotales = 2;
        } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
            numeroTotales = 4;
        }
        
        EstadisticoSexoRangoEdadDetalle estSREDetalle = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoGrabado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialImpreso = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoOtorgado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialAutorizado = null;
        
        String periodo = null;
        String periodoAnterior = null;
        Estados e;
        List<BigInteger> totalF;
        List<BigInteger> totalM;
        
        BigInteger totalRegistro;
        
        List<BigInteger> total;
        
        HashMap<String, EstadisticoSexoRangoEdadDetalle> detalles = new HashMap<String, EstadisticoSexoRangoEdadDetalle>();
        
        int indiceTotalF = 7;                 //En el arreglo de estadístico donde inician los totales femeninos
        int indiceTotalM = 7 + numeroTotales; //En el arreglo de estadístico donde inician los totales masculinos
        
        for (Object[] est: this.estadistico) {
            int mes = Integer.parseInt((String) est[1]);
            
            periodo = (String) est[0] + " - " + (mes < 10 ? "0" : "") + mes;
            e = (Estados) est[4];
            totalRegistro = (BigInteger) est[6];
            totalF = new ArrayList<BigInteger>();
            totalM = new ArrayList<BigInteger>();
            
            for (int i = indiceTotalF; i < (indiceTotalF + numeroTotales); i++) {
                totalF.add((BigInteger) est[i]);
            }
            
            for (int i = indiceTotalM; i < (indiceTotalM + numeroTotales); i++) {
                totalM.add((BigInteger) est[i]);
            }
            
            if (periodoAnterior != null && !periodoAnterior.equals(periodo)) {
                estSREDetalle.setEstadoGrabado(estadoGrabado);
                estSREDetalle.setEstadoOtorgado(estadoOtorgado);
                estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
                estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
                
                detalles.put(periodoAnterior, estSREDetalle);
            }
            
            if (periodoAnterior == null || !periodoAnterior.equals(periodo)) {
                if (detalles.containsKey(periodo)) {
                    estSREDetalle = detalles.get(periodo);
                    
                    estadoGrabado = estSREDetalle.getEstadoGrabado();
                    estadoSerialImpreso = estSREDetalle.getEstadoSerialImpreso();
                    estadoOtorgado = estSREDetalle.getEstadoOtorgado();
                    estadoSerialAutorizado = estSREDetalle.getEstadoSerialAutorizado();
                } else {
                    estSREDetalle = new EstadisticoSexoRangoEdadDetalle();
                    estSREDetalle.setTipoDocumento(periodo);
                    
                    estadoGrabado = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoSerialImpreso = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoOtorgado = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoSerialAutorizado = new EstadisticoSexoRangoEdadDetalleEstado();
                    
                    //Totales
                    estadoGrabado.setTotalEstado(new BigInteger("0"));
                    estadoSerialImpreso.setTotalEstado(new BigInteger("0"));
                    estadoOtorgado.setTotalEstado(new BigInteger("0"));
                    estadoSerialAutorizado.setTotalEstado(new BigInteger("0"));
                    
                    //Totales masculino
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoGrabado.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialImpreso.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoOtorgado.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialAutorizado.setTotalMasculino(total);
                    
                    
                    //Totales femenino
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoGrabado.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialImpreso.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoOtorgado.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialAutorizado.setTotalFemenino(total);
                }
            }
            
            if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_GRABADO").trim()) 
                    || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO").trim())) {
                estadoGrabado.setTotalEstado(estadoGrabado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoGrabado.getTotalFemenino().set(i, estadoGrabado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoGrabado.getTotalMasculino().set(i, estadoGrabado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO").trim())) {
                estadoSerialImpreso.setTotalEstado(estadoSerialImpreso.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoSerialImpreso.getTotalFemenino().set(i, estadoSerialImpreso.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoSerialImpreso.getTotalMasculino().set(i, estadoSerialImpreso.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_OTORGADO").trim())) {
                estadoOtorgado.setTotalEstado(estadoOtorgado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoOtorgado.getTotalFemenino().set(i, estadoOtorgado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoOtorgado.getTotalMasculino().set(i, estadoOtorgado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO").trim()) 
                    || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG").trim())) {
                estadoSerialAutorizado.setTotalEstado(estadoSerialAutorizado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoSerialAutorizado.getTotalFemenino().set(i, estadoSerialAutorizado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoSerialAutorizado.getTotalMasculino().set(i, estadoSerialAutorizado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            }
            
            periodoAnterior = periodo;
        }
        
        estSREDetalle.setEstadoGrabado(estadoGrabado);
        estSREDetalle.setEstadoOtorgado(estadoOtorgado);
        estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
        estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
        
        detalles.put(periodo, estSREDetalle);
        
        EstadisticoSexoRangoEdad estadisticoPeriodo = new EstadisticoSexoRangoEdad();
        estadisticoPeriodo.setRegistros(new ArrayList<EstadisticoSexoRangoEdadDetalle>(detalles.values()));
        estadisticoPeriodo.setTotalEstadistico(calcularTotalDetalle(estadisticoPeriodo));
        
        return estadisticoPeriodo;
    }
    
    /**
     * Genera el estadístico encontrado por tipo de oficinas.
     * 
     * @return Objeto {@code #EstadisticoSexoRangoEdad EstadisticoSexoRangoEdad} con
     *         el total estadístico por país.
     */
    private EstadisticoSexoRangoEdad generarEstadisticoTipoOficina() {
        int numeroTotales = 1; //1 para Rcd
        
        if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
            numeroTotales = 2;
        } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
            numeroTotales = 4;
        }
        
        EstadisticoSexoRangoEdadDetalle estSREDetalle = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoGrabado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialImpreso = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoOtorgado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialAutorizado = null;
        
        Oficina oficina;
        TipoOficina tipoOficina = null;
        TipoOficina tipoOficinaAnterior = null;
        Estados e;
        List<BigInteger> totalF;
        List<BigInteger> totalM;
        
        BigInteger totalRegistro;
        
        List<BigInteger> total;
        
        HashMap<String, EstadisticoSexoRangoEdadDetalle> detalles = new HashMap<String, EstadisticoSexoRangoEdadDetalle>();
        
        int indiceTotalF = 7;                 //En el arreglo de estadístico donde inician los totales femeninos
        int indiceTotalM = 7 + numeroTotales; //En el arreglo de estadístico donde inician los totales masculinos
        
        for (Object[] est: this.estadistico) {
            oficina = (Oficina) est[2];
            tipoOficina = oficina.getTipoOficina();
            e = (Estados) est[4];
            totalRegistro = (BigInteger) est[6];
            totalF = new ArrayList<BigInteger>();
            totalM = new ArrayList<BigInteger>();
            
            for (int i = indiceTotalF; i < (indiceTotalF + numeroTotales); i++) {
                totalF.add((BigInteger) est[i]);
            }
            
            for (int i = indiceTotalM; i < (indiceTotalM + numeroTotales); i++) {
                totalM.add((BigInteger) est[i]);
            }
            
            if (tipoOficinaAnterior != null && !tipoOficinaAnterior.equals(tipoOficina)) {
                estSREDetalle.setEstadoGrabado(estadoGrabado);
                estSREDetalle.setEstadoOtorgado(estadoOtorgado);
                estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
                estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
                
                detalles.put(tipoOficinaAnterior.getTipoOficina(), estSREDetalle);
            }
            
            if (tipoOficinaAnterior == null || !tipoOficinaAnterior.equals(tipoOficina)) {
                if (detalles.containsKey(tipoOficina.getTipoOficina())) {
                    estSREDetalle = detalles.get(tipoOficina.getTipoOficina());
                    
                    estadoGrabado = estSREDetalle.getEstadoGrabado();
                    estadoSerialImpreso = estSREDetalle.getEstadoSerialImpreso();
                    estadoOtorgado = estSREDetalle.getEstadoOtorgado();
                    estadoSerialAutorizado = estSREDetalle.getEstadoSerialAutorizado();
                } else {
                    estSREDetalle = new EstadisticoSexoRangoEdadDetalle();
                    estSREDetalle.setTipoDocumento(tipoOficina.getDescripcion().trim());
                    
                    estadoGrabado = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoSerialImpreso = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoOtorgado = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoSerialAutorizado = new EstadisticoSexoRangoEdadDetalleEstado();
                    
                    //Totales
                    estadoGrabado.setTotalEstado(new BigInteger("0"));
                    estadoSerialImpreso.setTotalEstado(new BigInteger("0"));
                    estadoOtorgado.setTotalEstado(new BigInteger("0"));
                    estadoSerialAutorizado.setTotalEstado(new BigInteger("0"));
                    
                    //Totales masculino
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoGrabado.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialImpreso.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoOtorgado.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialAutorizado.setTotalMasculino(total);
                    
                    
                    //Totales femenino
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoGrabado.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialImpreso.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoOtorgado.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialAutorizado.setTotalFemenino(total);
                }
            }
            
            if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_GRABADO").trim()) 
                    || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO").trim())) {
                estadoGrabado.setTotalEstado(estadoGrabado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoGrabado.getTotalFemenino().set(i, estadoGrabado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoGrabado.getTotalMasculino().set(i, estadoGrabado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO").trim())) {
                estadoSerialImpreso.setTotalEstado(estadoSerialImpreso.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoSerialImpreso.getTotalFemenino().set(i, estadoSerialImpreso.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoSerialImpreso.getTotalMasculino().set(i, estadoSerialImpreso.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_OTORGADO").trim())) {
                estadoOtorgado.setTotalEstado(estadoOtorgado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoOtorgado.getTotalFemenino().set(i, estadoOtorgado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoOtorgado.getTotalMasculino().set(i, estadoOtorgado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO").trim()) 
                    || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG").trim())) {
                estadoSerialAutorizado.setTotalEstado(estadoSerialAutorizado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoSerialAutorizado.getTotalFemenino().set(i, estadoSerialAutorizado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoSerialAutorizado.getTotalMasculino().set(i, estadoSerialAutorizado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            }
            
            tipoOficinaAnterior = new TipoOficina(tipoOficina.getTipoOficina());
            tipoOficinaAnterior.setDescripcion(tipoOficina.getDescripcion().trim());
        }
        
        estSREDetalle.setEstadoGrabado(estadoGrabado);
        estSREDetalle.setEstadoOtorgado(estadoOtorgado);
        estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
        estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
        
        detalles.put(tipoOficina.getTipoOficina(), estSREDetalle);
        
        EstadisticoSexoRangoEdad estadisticoTipoOficina = new EstadisticoSexoRangoEdad();
        estadisticoTipoOficina.setRegistros(new ArrayList<EstadisticoSexoRangoEdadDetalle>(detalles.values()));
        estadisticoTipoOficina.setTotalEstadistico(calcularTotalDetalle(estadisticoTipoOficina));
        
        return estadisticoTipoOficina;
    }
    
    /**
     * Genera el estadístico encontrado por oficina.
     * 
     * @return Objeto {@code #EstadisticoSexoRangoEdad EstadisticoSexoRangoEdad} con
     *         el total estadístico por país.
     */
    private EstadisticoSexoRangoEdad generarEstadisticoOficina() {
        int numeroTotales = 1; //1 para Rcd
        
        if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
            numeroTotales = 2;
        } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
            numeroTotales = 4;
        }
        
        EstadisticoSexoRangoEdadDetalle estSREDetalle = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoGrabado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialImpreso = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoOtorgado = null;
        EstadisticoSexoRangoEdadDetalleEstado estadoSerialAutorizado = null;
        
        Oficina oficina = null;
        Oficina oficinaAnterior = null;
        Mpio mpio;
        Estados e;
        List<BigInteger> totalF;
        List<BigInteger> totalM;
        
        BigInteger totalRegistro;
        
        List<BigInteger> total;
        
        HashMap<String, EstadisticoSexoRangoEdadDetalle> detalles = new HashMap<String, EstadisticoSexoRangoEdadDetalle>();
        
        int indiceTotalF = 7;                 //En el arreglo de estadístico donde inician los totales femeninos
        int indiceTotalM = 7 + numeroTotales; //En el arreglo de estadístico donde inician los totales masculinos
        
        for (Object[] est: this.estadistico) {
            oficina = (Oficina) est[2];
            e = (Estados) est[4];
            mpio = (Mpio) est[5];
            totalRegistro = (BigInteger) est[6];
            totalF = new ArrayList<BigInteger>();
            totalM = new ArrayList<BigInteger>();
            
            for (int i = indiceTotalF; i < (indiceTotalF + numeroTotales); i++) {
                totalF.add((BigInteger) est[i]);
            }
            
            for (int i = indiceTotalM; i < (indiceTotalM + numeroTotales); i++) {
                totalM.add((BigInteger) est[i]);
            }
            
            if (oficinaAnterior != null && !oficinaAnterior.equals(oficina)) {
                estSREDetalle.setEstadoGrabado(estadoGrabado);
                estSREDetalle.setEstadoOtorgado(estadoOtorgado);
                estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
                estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
                
                detalles.put(oficinaAnterior.getCodOficina(), estSREDetalle);
            }
            
            if (oficinaAnterior == null || !oficinaAnterior.equals(oficina)) {
                if (detalles.containsKey(oficina.getCodOficina())) {
                    estSREDetalle = detalles.get(oficina.getCodOficina());
                    
                    estadoGrabado = estSREDetalle.getEstadoGrabado();
                    estadoSerialImpreso = estSREDetalle.getEstadoSerialImpreso();
                    estadoOtorgado = estSREDetalle.getEstadoOtorgado();
                    estadoSerialAutorizado = estSREDetalle.getEstadoSerialAutorizado();
                } else {
                    estSREDetalle = new EstadisticoSexoRangoEdadDetalle();
                    estSREDetalle.setTipoDocumento(oficina.getPais().getDescripcion().trim()
                            + (oficina.getPais().getTieneDpto() ? " - " + oficina.getDepto().getDescripcion().trim() : "")
                            + " - " + mpio.getDescripcion().trim()
                            + " - " + oficina.getDescripcion().trim());
                    
                    estadoGrabado = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoSerialImpreso = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoOtorgado = new EstadisticoSexoRangoEdadDetalleEstado();
                    estadoSerialAutorizado = new EstadisticoSexoRangoEdadDetalleEstado();
                    
                    //Totales
                    estadoGrabado.setTotalEstado(new BigInteger("0"));
                    estadoSerialImpreso.setTotalEstado(new BigInteger("0"));
                    estadoOtorgado.setTotalEstado(new BigInteger("0"));
                    estadoSerialAutorizado.setTotalEstado(new BigInteger("0"));
                    
                    //Totales masculino
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoGrabado.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialImpreso.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoOtorgado.setTotalMasculino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialAutorizado.setTotalMasculino(total);
                    
                    
                    //Totales femenino
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoGrabado.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialImpreso.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoOtorgado.setTotalFemenino(total);
                    
                    
                    total = new ArrayList<BigInteger>();
                    
                    for (int i = 0; i < numeroTotales; i++) {
                        total.add(new BigInteger("0"));
                    }
                    
                    estadoSerialAutorizado.setTotalFemenino(total);
                }
            }
            
            if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_GRABADO").trim()) 
                    || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO").trim())) {
                estadoGrabado.setTotalEstado(estadoGrabado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoGrabado.getTotalFemenino().set(i, estadoGrabado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoGrabado.getTotalMasculino().set(i, estadoGrabado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO").trim())) {
                estadoSerialImpreso.setTotalEstado(estadoSerialImpreso.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoSerialImpreso.getTotalFemenino().set(i, estadoSerialImpreso.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoSerialImpreso.getTotalMasculino().set(i, estadoSerialImpreso.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_OTORGADO").trim())) {
                estadoOtorgado.setTotalEstado(estadoOtorgado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoOtorgado.getTotalFemenino().set(i, estadoOtorgado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoOtorgado.getTotalMasculino().set(i, estadoOtorgado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            } else if (e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO").trim()) 
                    || e.getCodEstados().trim().equals(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG").trim())) {
                estadoSerialAutorizado.setTotalEstado(estadoSerialAutorizado.getTotalEstado().add(totalRegistro));
                
                for (int i = 0; i < numeroTotales; i++) {
                    estadoSerialAutorizado.getTotalFemenino().set(i, estadoSerialAutorizado.getTotalFemenino().get(i).add(totalF.get(i)));
                    estadoSerialAutorizado.getTotalMasculino().set(i, estadoSerialAutorizado.getTotalMasculino().get(i).add(totalM.get(i)));
                }
            }
            
            oficinaAnterior = new Oficina(oficina.getCodOficina());
            oficinaAnterior.setDescripcion(oficina.getDescripcion().trim());
        }
        
        estSREDetalle.setEstadoGrabado(estadoGrabado);
        estSREDetalle.setEstadoOtorgado(estadoOtorgado);
        estSREDetalle.setEstadoSerialAutorizado(estadoSerialAutorizado);
        estSREDetalle.setEstadoSerialImpreso(estadoSerialImpreso);
        
        detalles.put(oficina.getCodOficina(), estSREDetalle);
        
        EstadisticoSexoRangoEdad estadisticoOficina = new EstadisticoSexoRangoEdad();
        estadisticoOficina.setRegistros(new ArrayList<EstadisticoSexoRangoEdadDetalle>(detalles.values()));
        estadisticoOficina.setTotalEstadistico(calcularTotalDetalle(estadisticoOficina));
        
        return estadisticoOficina;
    }
    
    /** 
     * <p>Usado para exportar los estadísticos de registros civiles.</p>
     * <p>Listado de valores recibidos para la exportación:</p>
     * <ul>
     * <li>E - Exportar a Excel</li>
     * <li>P - Exportar a PDF</li>
     * </ul>
     * 
     * @param opcion
     *        indica a que tipo de archivo se exportara.
     */
    public void exportarEstadistico(String opcion) {
        if (opcion == null || opcion.isEmpty()) {
            super.addMessage("mensaje-exportar", AbstractCtrl.MENSAJES_GLOBALES,
                    "error.exportar.formato.error", FacesMessage.SEVERITY_ERROR);
            
            return;
        }
        
        String reporte = "";
        String nombreReporte = "EstadisticoSexoRangoEdadRC";
        
        if (this.tipoRegistro.equals(Rcd.class.getSimpleName())) {
            reporte = "EstadisticoSexoRangoEdadRCD.jasper";
            nombreReporte += "D";
        } else if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
            reporte = "EstadisticoSexoRangoEdadRCM.jasper";
            nombreReporte += "M";
        } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
            reporte = "EstadisticoSexoRangoEdadRCN.jasper";
            nombreReporte += "N";
        } else {
            
        }
        
        try {
            EstadisticoSexoRangoEdad est;
            
            Map parametros = new HashMap();
            
            est = this.generarEstadisticoPais();
            Collections.sort(est.getRegistros());
            parametros.put("estadisticoPais", est);
            
            est = this.generarEstadisticoDpto();
            Collections.sort(est.getRegistros());
            parametros.put("estadisticoDpto", est);
            
            est = this.generarEstadisticoMpio();
            Collections.sort(est.getRegistros());
            parametros.put("estadisticoMpio", est);
            
            est = this.generarEstadisticoPeriodo();
            Collections.sort(est.getRegistros());
            parametros.put("estadisticoPeriodo", est);
            
            est = this.generarEstadisticoTipoOficina();
            Collections.sort(est.getRegistros());
            parametros.put("estadisticoTipoOficina", est);
            
            est = this.generarEstadisticoOficina();
            Collections.sort(est.getRegistros());
            parametros.put("estadisticoOficina", est);
            
            parametros.put("mostrarEstadisticoPais", this.estadisticoPorPais);
            parametros.put("mostrarEstadisticoDpto", this.estadisticoPorDpto);
            parametros.put("mostrarEstadisticoMpio", this.estadisticoPorMpio);
            parametros.put("mostrarEstadisticoTipoOficina", this.estadisticoPorTipoOficina);
            parametros.put("periodo", this.periodoConsultaAString());
            
            Exporter e = new Exporter(reporte, parametros, this.listadoEstadistico, nombreReporte);
            
            if (opcion.equals("E")) {
                e.exportarAExcel();
            } else if (opcion.equals("P")) {
                e.exportarAPDF();
            }
            
            FacesContext.getCurrentInstance().responseComplete();
        } catch (Exception ex) {
            Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.SEVERE, null, ex);
            
            super.addMessage("mensaje-exportar", AbstractCtrl.MENSAJES_GLOBALES,
                    "error.exportar.generacion", FacesMessage.SEVERITY_ERROR, 
                    ex.getMessage() != null ? ex.getMessage().replace("'", "") : "");
        }
    }
}
