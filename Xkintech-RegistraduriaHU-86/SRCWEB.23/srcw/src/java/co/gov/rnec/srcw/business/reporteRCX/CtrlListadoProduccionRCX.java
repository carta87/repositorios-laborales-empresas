/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporteRCX;

import co.gov.rnec.srcw.business.reporte.Exporter;
import co.gov.rnec.srcw.business.reporte.UtilidadesFecha;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.Mes;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TipoRC;
import co.gov.rnec.srcw.utilities.AdminValidator;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.sql.Connection;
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
import javax.persistence.EntityManager;
import org.hibernate.Session;
import org.hibernate.engine.SessionFactoryImplementor;
import org.primefaces.event.SelectEvent;

/**
 * Clase Control para administración del listado de producción de los Registros 
 * Civiles en el sistema.
 * 
 * Fecha Modificacion: 18/01/2016 Sergio Andres Reyes Lopez
 * 
 * @author Leonardo Reyes
 */
@ManagedBean
@ViewScoped
public class CtrlListadoProduccionRCX extends AbstractCtrl implements Serializable {
    private static final long serialVersionUID = 20011001L;
    
    /** Listado de tipos de registros civiles a usar en el proceso. */
    private List<TipoRC> tiposRC;
    
    /** Listado de todos los estados de registro.*/
    private List<Estados> estados;
    
    /** Lista de años que hacen parte de la fecha inicio. */
    private List<Integer> yearsIniciales;
    
    /** Lista de años que hacen parte de la fecha final. */
    private List<Integer> yearsFinales;
    
    /** Lista de meses que hacen parte de la fecha inicial. */
    private List<Mes> mesesIniciales;
    
    /** Lista de meses que hacen parte de la fecha final. */
    private List<Mes> mesesFinales;
    
    /** Listado de oficinas para filtro. */
    private List<Oficina> oficinas;
    
    /** Listado de RCD encontrados con el filtro seleccionado. */
    private List<Rcd> listadoRcd;
    
    /** Listado de RCM encontrados con el filtro seleccionado. */
    private List<Rcm> listadoRcm;
    
    /** Listado de RCN encontrados con el filtro seleccionado. */
    private List<Rcn> listadoRcn;
    
    //Fases del formulario
    /** Indica que el formulario debe presentar la sección inicial. */
    private Boolean fase1;
    
    /** Indica que el formulario debe presentar la selección de oficina. */
    private Boolean faseOficina;
    
    /** Indica que el formulario debe presentar la selección de registros civiles. */
    private Boolean faseRegistros;
    
    /** Indica que se debe presentar el listado de RCDs encontrados. */
    private Boolean mostrarRCD;
    
    /** Indica que se debe presentar el listado de RCMs encontrados. */
    private Boolean mostrarRCM;
    
    /** Indica que se debe presentar el listado de RCNs encontrados. */
    private Boolean mostrarRCN;
    
    /** Tipo de registro seleccionado para filtrar los datos. */
    private String tipoRegistro;
    
    /** Estados seleccionados por el usuario. */
    private List<String> estadosSeleccionado;
    
    /** Año inicial seleccionado para el filtro de periodo. */
    private int yearInicial;
    
    /** Año final seleccionado para el filtro de periodo. */
    private int yearFinal;
    
    /** Mes inicial seleccionado para el filtro de periodo. */
    private Integer mesInicial;
    
    /** Mes final seleccionado para el filtro de periodo. */
    private Integer mesFinal;
    
    /** Oficina donde se expidió el listado de registros civiles a mostrar. */
    private Oficina oficinaSeleccionada;
    
    /** Cantidad de registros civiles por página a mostrar al usuario. */
    private Integer cantidadDeFilasMostrar;
    
    /** RCD seleccionado por el usuario para imprimir. */
    private Rcd rcdSeleccionado;
    
    /** RCM seleccionado por el usuario para imprimir. */
    private Rcm rcmSeleccionado;
    
    /** RCN seleccionado por el usuario para imprimir. */
    private Rcn rcnSeleccionado;
    
    /** Listado de meses del año. */
    private String[] mesesArray;
    
    /** Objeto de localización geográfica. */
    private Locale currentLocale;
    
    /** Oficina a la cual está asociado el usuario. */
    private Oficina oficinaUsuario;
    
    /** Objeto para indicar que el usuario tiene permisos de administrador central. */
    private Boolean administradorCentral;
    
    /** Fecha inicial seleccionada por el usuario para realizar el filtro de registros. */
    private Date fechaInicio;
    
    /** Fecha Final seleccionada por el usuario para realizar el filtro de registros. */
    private Date fechaFinal;
    
    /** Indica si el tipo de declarante del registro civil seleccionado es jurídico o no. */
    private Boolean declaranteJuridico;
    
    /** Listado de notas del registro civil seleccionado. */
    private List<Notas> notasRegistroCivil;
    
    /** Objeto municipio usado para presentar el nombre de un municipio indicado. */
    private Mpio mpio;
    
    /** Objeto municipio usado para presentar el nombre de una oficina indicada. */
    private Oficina oficina;
    
    /** Listado de RCD encontrados con el filtro de la primera fase. */
    private List<Rcd> listadoRcdInicial;
    
    /** Listado de RCM encontrados con el filtro de la primera fase. */
    private List<Rcm> listadoRcmInicial;
    
    /** Listado de RCN encontrados con el filtro de la primera fase. */
    private List<Rcn> listadoRcnInicial;
    
    /** Hora formateada del registro civil: Hora de nacimiento, Hora de defunción. */
    private String horaRC;
    
    // Listado de Oficinas para el filtro
    private List<Oficina> listadoOficina;
    
    // Listado de Oficinas Seleccionadas
    private List<String> selectedOficinas;
    // Listado para el filtro de RCD
    private List<Rcd> lisFiltroRcd;
    // Listado para elfiltro de RCM
    private List<Rcm> lisFiltroRCM;
    // Listado para el Filtro RCN
    private List<Rcn> lisFiltroRCN;
    // Flag Mostrar Filtro
    private boolean mostrarFiltro;
    // Flag Mostrar Tabla
    private boolean mostrarTabla;
    
    //Sección de gettes y setters.
    
    /**
     * <p>Retorna el listado de los tipos de registros civiles a usar en el proceso.</p>
     * 
     * @return {@link #tiposRC}.
     */
    public List<TipoRC> getTiposRC() {
        return tiposRC;
    }
    
    /**
     * <p>Retorna el listado de los estados a usar en el proceso.</p>
     * 
     * @return {@link #estados}.
     */
    public List<Estados> getEstados() {
        return estados;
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
     * <p>Retorna si se debe redirigir el proceso selección de registros civiles.</p>
     * 
     * @return {@link #faseRegistros}
     */
    public Boolean getFaseRegistros() {
        return faseRegistros;
    }
    
    /**
     * <p>Retorna si se presenta o no el listado de RCDs.</p>
     * 
     * @return {@link #mostrarRCD}.
     */
    public Boolean getMostrarRCD() {
        return mostrarRCD;
    }
    
    /**
     * <p>Retorna si se presenta o no el listado de RCMs.</p>
     * 
     * @return {@link #mostrarRCM}.
     */
    public Boolean getMostrarRCM() {
        return mostrarRCM;
    }
    
    /**
     * <p>Retorna si se presenta o no el listado de RCNs.</p>
     * 
     * @return {@link #mostrarRCN}.
     */
    public Boolean getMostrarRCN() {
        return mostrarRCN;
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
     * <p>Retorna el listado de registros civiles de defunción encontrados con 
     * el filtro seleccionado por el usuario.</p>
     * 
     * @return {@link #listadoRcd}.
     */
    public List<Rcd> getListadoRcd() {
        return listadoRcd;
    }
    
    /**
     * <p>Retorna el listado de registros civiles de matrimonio encontrados con 
     * el filtro seleccionado por el usuario.</p>
     * 
     * @return {@link #listadoRcm}.
     */
    public List<Rcm> getListadoRcm() {
        return listadoRcm;
    }
    
    /**
     * <p>Retorna el listado de registros civiles de nacimiento encontrados con 
     * el filtro seleccionado por el usuario.</p>
     * 
     * @return {@link #listadoRcn}.
     */
    public List<Rcn> getListadoRcn() {
        return listadoRcn;
    }
    
    /**
     * <p>Retorna la cantidad de registros civiles a mostrar por página.</p>
     * 
     * @return {@link #cantidadDeFilasMostrar}.
     */
    public Integer getCantidadDeFilasMostrar() {
        return cantidadDeFilasMostrar;
    }
    
    /**
     * <p>Retorna uno de los siguientes valores:</p>
     * <ul>
     * <li>Si el usuario es administrador central, la oficina seleccionada para filtrar los registros civiles.</li>
     * <li>Si el usuario no es administrador central, la oficina a la cual está asociado el usuario.</li>
     * </ul>
     * 
     * @return {@link #oficinaSeleccionada}.
     */
    public Oficina getOficinaSeleccionada() {
        return oficinaSeleccionada;
    }
    
    /**
     * <p>Establece la oficina seleccionada por un usuario.</p>
     * 
     * @param oficinaSeleccionada
     *        oficina seleccionada por el usuario.
     */
    public void setOficinaSeleccionada(Oficina oficinaSeleccionada) {
        this.oficinaSeleccionada = oficinaSeleccionada;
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
     * Retorna el listado de estados seleccionados.
     * 
     * @return {@link #estadosSeleccionado}.
     */
    public List<String> getEstadosSeleccionado() {
        return estadosSeleccionado;
    }
    
    /**
     * Establece el listado de estados seleccionados.
     * 
     * @param estadosSeleccionado
     *        estados seleccionados.
     */
    public void setEstadosSeleccionado(List<String> estadosSeleccionado) {
        this.estadosSeleccionado = estadosSeleccionado;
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
     * <p>Retorna el RCD seleccionado por el usuario.</p>
     * 
     * @return {@link #rcdSeleccionado}.
     */
    public Rcd getRcdSeleccionado() {
        return rcdSeleccionado;
    }
    
    /**
     * <p>Establece el RCD seleccionado.</p>
     * 
     * @param rcdSeleccionado
     *        RCD seleccionado por el usuario.
     */
    public void setRcdSeleccionado(Rcd rcdSeleccionado) {
        this.rcdSeleccionado = rcdSeleccionado;
    }
    
    /**
     * <p>Retorna el RCM seleccionado por el usuario.</p>
     * 
     * @return {@link #rcmSeleccionado}.
     */
    public Rcm getRcmSeleccionado() {
        return rcmSeleccionado;
    }
    
    /**
     * <p>Establece el RCM seleccionado.</p>
     * 
     * @param rcmSeleccionado
     *        RCM seleccionado por el usuario.
     */
    public void setRcmSeleccionado(Rcm rcmSeleccionado) {
        this.rcmSeleccionado = rcmSeleccionado;
    }
    
    /**
     * <p>Retorna el RCN seleccionado por el usuario.</p>
     * 
     * @return {@link #rcnSeleccionado}.
     */
    public Rcn getRcnSeleccionado() {
        return rcnSeleccionado;
    }
    
    /**
     * <p>Establece el RCN seleccionado.</p>
     * 
     * @param rcnSeleccionado
     *        RCN seleccionado por el usuario.
     */
    public void setRcnSeleccionado(Rcn rcnSeleccionado) {
        this.rcnSeleccionado = rcnSeleccionado;
    }
    
    /**
     * <p>Retorna si el registro civil seleccionado tiene declarante jurídico o no.</p>
     * 
     * @return {@link #declaranteJuridico}.
     */
    public Boolean getDeclaranteJuridico() {
        return declaranteJuridico;
    }
    
    /**
     * <p>Retorna el listado de notas del registro civil seleccionado.</p>
     * 
     * @return {@link #notasRegistroCivil}.
     */
    public List<Notas> getNotasRegistroCivil() {
        return notasRegistroCivil;
    }
    
    /**
     * <p>Retorna un objeto {@code Mpio} usado para mostrar la información del municipio de una oficina.</p>
     * 
     * @return {@link #mpio}.
     */
    public Mpio getMpio() {
        return mpio;
    }
    
    /**
     * <p>Retorna un objeto {@code Oficina} usado para mostrar la información de una oficina.</p>
     * 
     * @return {@link oficina}.
     */
    public Oficina getOficina() {
        return oficina;
    }
    
    /**
     * <p>Retorna la hora del registro civil formateada.</p>
     * 
     * @return {@link #horaRC}.
     */
    public String getHoraRC() {
        return horaRC;
    }

    public List<Oficina> getListadoOficina() {
        return listadoOficina;
    }

    public void setListadoOficina(List<Oficina> listadoOficina) {
        this.listadoOficina = listadoOficina;
    }

    public List<String> getSelectedOficinas() {
        return selectedOficinas;
    }

    public void setSelectedOficinas(List<String> selectedOficinas) {
        this.selectedOficinas = selectedOficinas;
    }

    public List<Rcd> getLisFiltroRcd() {
        return lisFiltroRcd;
    }

    public void setLisFiltroRcd(List<Rcd> lisFiltroRcd) {
        this.lisFiltroRcd = lisFiltroRcd;
    }

    public List<Rcm> getLisFiltroRCM() {
        return lisFiltroRCM;
    }

    public void setLisFiltroRCM(List<Rcm> lisFiltroRCM) {
        this.lisFiltroRCM = lisFiltroRCM;
    }

    public List<Rcn> getLisFiltroRCN() {
        return lisFiltroRCN;
    }

    public void setLisFiltroRCN(List<Rcn> lisFiltroRCN) {
        this.lisFiltroRCN = lisFiltroRCN;
    }

    public boolean isMostrarFiltro() {
        return mostrarFiltro;
    }

    public void setMostrarFiltro(boolean mostrarFiltro) {
        this.mostrarFiltro = mostrarFiltro;
    }

    public boolean isMostrarTabla() {
        return mostrarTabla;
    }

    public void setMostrarTabla(boolean mostrarTabla) {
        this.mostrarTabla = mostrarTabla;
    }
    
    
    
    
    /**
     * Post constructor que se encarga de cargar la 
     * configuración y datos iniciales. 
     */
    @PostConstruct
    public void inicializar() {
        this.cantidadDeFilasMostrar = Integer.parseInt(PropertyGetter.getConfigProperty("tabla.filas"));
        
        JpaGenericController<Estados> daoEstado = new JpaGenericController<Estados>(Estados.class);
        
        this.estados = daoEstado.findQuery("Estados.findAll", null);
        
        String idioma = (String) super.getFromSession("language");
        
        if (idioma == null || idioma.isEmpty()) {
            idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }
        
        currentLocale = new Locale(idioma);
        
        TipoRC t;
        tiposRC = new ArrayList<TipoRC>();
        
        t = new TipoRC(Rcd.class.getSimpleName(), super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "tiporc.label.rcd"));
        tiposRC.add(t);
        
        t = new TipoRC(Rcm.class.getSimpleName(), super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "tiporc.label.rcm"));
        tiposRC.add(t);
        
        t = new TipoRC(Rcn.class.getSimpleName(), super.getMessageFormat(currentLocale, AbstractCtrl.MENSAJES_GLOBALES, "tiporc.label.rcn"));
        tiposRC.add(t);
        
        mesesArray = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "meses.listado").split(",");
        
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
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "reporte.error.sinFechasIniciales", FacesMessage.SEVERITY_ERROR);
        }
        
        //se ordenan los años de manera descendentes.
        Collections.sort(this.yearsIniciales, Collections.reverseOrder());
        Collections.sort(this.yearsFinales, Collections.reverseOrder());
        
        this.yearInicial = this.yearsIniciales.get(0);
        this.yearFinal = this.yearsFinales.get(0);
        
        this.fase1 = Boolean.TRUE;
        this.faseOficina = Boolean.FALSE;
        this.faseRegistros = Boolean.FALSE;
        
        oficinaUsuario = (Oficina) super.getFromSession("oficina");
        
        AdminValidator validador = new AdminValidator();
        this.administradorCentral = validador.isAdministradorCentral();
        
        listadoOficina = new ArrayList<Oficina>();
        selectedOficinas = new ArrayList<String>();
        lisFiltroRcd = new ArrayList<Rcd>();
        lisFiltroRCM = new ArrayList<Rcm>();
        lisFiltroRCN = new ArrayList<Rcn>();
        
        mostrarTabla = false;
        mostrarFiltro = false;
    }
    
    /**
     * Obtiene los meses del año de tal manera que genera una 
     * lista hasta el mes actual.
     * 
     * @param year
     *        año del cual se desea obtener los meses.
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
     * Retorna el primer año que se encuentra en Archivos convenio
     * para mostrar una lista de años valida.
     * 
     * @return primer año en la tabla achivosConvenio.
     */
    private int getPrimerAnio() {
        int year = Integer.MAX_VALUE;
        
        try {
            JpaGenericController dao = new JpaGenericController(null);
            
            Integer i = (Integer) dao.find("Rcd.findMinYear", null);
            
            if (i != null) {
                year = i;
            }

            i = (Integer) dao.find("Rcm.findMinYear", null);

            if (i != null && i.intValue() < year) {
                year = i;
            }

            i = (Integer) dao.find("Rcn.findMinYear", null);

            if (i != null && i.intValue() < year) {
                year = i;
            }
        } catch (Exception e) {
            year = 0;
            
            Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.SEVERE, "getPrimerAnio", e);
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
     * Cambia la lista de meses para el periodo final a partir de un año final
     * seleccionado.
     *
     * @param event 
     *        Objeto {@code ValueChangeEvent} generado al cambiar el año final.
     */
    public void cambiarYearFinal(ValueChangeEvent event) {
        this.yearFinal = (Integer) (event.getNewValue());
        this.mesesFinales = this.getListaMeses(this.yearFinal);
    }
    
    /**
     * Retorna el nombre del tipo de registro civil seleccionado.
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
     * Retorna el listado de nombres de los estados seleccionados.
     * 
     * @return Nombre de los estados seleccionados.
     */
    public String estadosAString() {
        String estadosStr = "";
        
        for (Estados e: this.estados) {
            if (this.estadosSeleccionado.contains(e.getCodEstados())) {
                estadosStr += (!estadosStr.isEmpty() ? ", " : "") + e.getDescripcion();
            }
        }
        
        return estadosStr;
    }
    
    /**
     * Retorna el periodo de consulta indicado.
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
     * Método encargado de realizar las validaciones necesarias para la 
     * realización del proceso de listado.
     */
    public void continuar() {
        int rangoMeses = Integer.parseInt(PropertyGetter.getConfigProperty("LISTADO.MESES.RANGO"));
        
        if (this.fase1) {
            this.oficinas = null;
            this.listadoRcd = null;
            this.listadoRcm = null;
            this.listadoRcn = null;
            this.listadoRcdInicial = null;
            this.listadoRcmInicial = null;
            this.listadoRcnInicial = null;
            this.oficinaSeleccionada = null;
            
            this.fechaInicio = this.getFechaSeleccionada(yearInicial, mesInicial, true);
            this.fechaFinal = this.getFechaSeleccionada(yearFinal, mesFinal, false);
            
            UtilidadesFecha u = UtilidadesFecha.getInstacia();
            
            int fechaValida = u.validarFecha(fechaInicio, fechaFinal, rangoMeses);
            
            switch (fechaValida) {
                case UtilidadesFecha.FECHA_VALIDA:
                    procesarFase1();
                    break;
                case UtilidadesFecha.FECHA_PERIDO_INVALIDO:
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "fecha.rango.consulta.meses", FacesMessage.SEVERITY_ERROR, 
                            rangoMeses);
                    break;
                case UtilidadesFecha.FECHA_POSTERIOR:
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "reporterd.error.posterior", FacesMessage.SEVERITY_ERROR);
                    break;
                default:
                    
            }
        } else if (this.faseOficina) {
            procesarFaseOficina();
        } else if (this.faseRegistros) {
            
        }
    }
    
    /**
     * Retornar el formulario presentado al formulario anterior.
     */
    public void regresar() {
        if (this.faseOficina) {
            this.fase1 = Boolean.TRUE;
            this.faseOficina = Boolean.FALSE;
            this.faseRegistros = Boolean.FALSE;
        } else if (this.faseRegistros) {
            this.fase1 = !this.administradorCentral;
            this.faseOficina = this.administradorCentral;
            this.faseRegistros = Boolean.FALSE;
            this.mostrarRCD = Boolean.FALSE;
            this.mostrarRCM = Boolean.FALSE;
            this.mostrarRCN = Boolean.FALSE;
            this.mostrarTabla = false;
            this.mostrarFiltro = false;
            listadoOficina.clear();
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
        int hora = 0;
        int minutos = 0;
        int segundos = 0;
        
        Calendar c = Calendar.getInstance();
        
        c.set(Calendar.YEAR, year);
        c.set(Calendar.MONTH, mes);
        
        UtilidadesFecha u = UtilidadesFecha.getInstacia();
        
        if (!fechaInicial) {
            dia = u.getUltimoDiaMes(mes);
            hora = 23;
            minutos = 59;
            segundos = 59;
        }
        
        c.set(Calendar.DAY_OF_MONTH, dia);
        c.set(Calendar.HOUR_OF_DAY, hora);
        c.set(Calendar.MINUTE, minutos);
        c.set(Calendar.SECOND, segundos);
        
        return c.getTime();
    }
    
    /**
     * Realiza el proceso consulta requerido de registros civiles para buscar 
     * las oficinas donde se expidieron los registros civiles producidos 
     * (usuario Administrador Central) o los listados de registros civiles en 
     * una oficina.
     */
    private void procesarFase1() {
        if (!this.administradorCentral) {
            this.oficinaSeleccionada = this.oficinaUsuario;
        }
        
        NumDocValidations n = new NumDocValidations(null);
        
        if (this.tipoRegistro.equals(Rcd.class.getSimpleName())) {
            JpaGenericController<Rcd> dao = new JpaGenericController<Rcd>(Rcd.class);
            
            if (this.administradorCentral) {
                mostrarTabla = false;
                mostrarFiltro = false;
                this.listadoRcd = dao.findQuery("Rcd.findByEstadoFechaYHoraGrabacion", 
                        new String[] { "estados", "fechaInicial", "fechaFinal" },
                        this.estadosSeleccionado, this.fechaInicio, this.fechaFinal);
            } else {
                /*this.listadoRcd = dao.findQuery("Rcd.findByOficinaEstadoFechaYHoraGrabacion", 
                        new String[] { "oficina", "estados", "fechaInicial", "fechaFinal" },
                        this.oficinaUsuario, this.estadosSeleccionado, this.fechaInicio, this.fechaFinal);*/
                mostrarFiltro = true;
                mostrarTabla = false;
                this.listadoRcd = dao.findQuery("Rcd.findByOficinaOfAuEstadoFechaYHoraGrabacion", 
                        new String[] { "oficina","oficinaAu", "estados", "fechaInicial", "fechaFinal" },
                        this.oficinaUsuario.getCodOficina(),this.oficinaUsuario.getCodOficina(), this.estadosSeleccionado, this.fechaInicio, this.fechaFinal);
            }
            
            if (this.listadoRcd != null && !this.listadoRcd.isEmpty()) {
                if (this.administradorCentral) {
                    this.oficinas = new ArrayList<Oficina>();
                    
                    for (Rcd r: this.listadoRcd) {
                        if (!this.oficinas.contains(r.getCodOficinaRCD())) {
                            this.oficinas.add(r.getCodOficinaRCD());
                        }
                    }
                    
                    Collections.sort(this.oficinas);
                    
                    this.faseOficina = Boolean.TRUE;
                    this.faseRegistros = Boolean.FALSE;
                } else {
                    this.listadoOficina.clear();
                    this.faseOficina = Boolean.FALSE;
                    this.faseRegistros = Boolean.TRUE;
                    this.mostrarRCD = Boolean.TRUE;
                    this.mostrarRCM = Boolean.FALSE;
                    this.mostrarRCN = Boolean.FALSE;
                    
                    for(Rcd r: this.listadoRcd){
                        if(!this.listadoOficina.contains(r.getCodOficinaRCD())){
                            this.listadoOficina.add(r.getCodOficinaRCD());
                        }
                    }
                }
                
                for (Rcd r: this.listadoRcd) {
                    r.setNumDocIdentidadFallecido(n.restaurarNumDoc(r.getClaseDocIdentidadFallecido() != null ? r.getClaseDocIdentidadFallecido().getClaseDoc().trim() : "", 
                            r.getNumDocIdentidadFallecido()));
                    r.setNumDocIdentidadDenunciante(n.restaurarNumDoc(r.getClaseDocIdentidadDenunciante() != null ? r.getClaseDocIdentidadDenunciante().getClaseDoc().trim() : "", 
                            r.getNumDocIdentidadDenunciante()));
                    r.setNumDocIdentidadTestigo1(n.restaurarNumDoc(r.getClaseDocIdentidadTestigo1() != null ? r.getClaseDocIdentidadTestigo1().getClaseDoc().trim() : "", 
                            r.getNumDocIdentidadTestigo1()));
                    r.setNumDocIdentidadTestigo2(n.restaurarNumDoc(r.getClaseDocIdentidadTestigo2() != null ? r.getClaseDocIdentidadTestigo2().getClaseDoc().trim() : "", 
                            r.getNumDocIdentidadTestigo2()));
                }
                
                this.fase1 = Boolean.FALSE;
                this.listadoRcdInicial = this.listadoRcd;
                
                pasarDatos();
            } else {
                this.fase1 = Boolean.TRUE;
                this.faseOficina = Boolean.FALSE;
                this.faseRegistros = Boolean.FALSE;
                
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "reporterd.info.noRegistros", FacesMessage.SEVERITY_ERROR);
            }
        } else if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
            JpaGenericController<Rcm> dao = new JpaGenericController<Rcm>(Rcm.class);
            
            if (this.administradorCentral) {
                mostrarTabla = false;
                mostrarFiltro = false;
                this.listadoRcm = dao.findQuery("Rcm.findByEstadoFechaYHoraGrabacion", 
                        new String[] { "estados", "fechaInicial", "fechaFinal" },
                        this.estadosSeleccionado, this.fechaInicio, this.fechaFinal);
            } else {
                mostrarFiltro = true;
                mostrarTabla = false;
                this.listadoRcm = dao.findQuery("Rcm.findByOficinaEstadoFechaYHoraGrabacion", 
                        new String[] { "oficina", "estados", "fechaInicial", "fechaFinal" },
                        this.oficinaUsuario, this.estadosSeleccionado, this.fechaInicio, this.fechaFinal);  
            }
            
            if (this.listadoRcm != null && !this.listadoRcm.isEmpty()) {
                if (this.administradorCentral) {
                    this.oficinas = new ArrayList<Oficina>();
                    
                    for (Rcm r: this.listadoRcm) {
                        if (!this.oficinas.contains(r.getCodOficinaRCM())) {
                            this.oficinas.add(r.getCodOficinaRCM());
                        }
                    }
                    
                    Collections.sort(this.oficinas);
                    
                    this.faseOficina = Boolean.TRUE;
                    this.faseRegistros = Boolean.FALSE;
                } else {
                    this.listadoOficina.clear();
                    this.faseOficina = Boolean.FALSE;
                    this.faseRegistros = Boolean.TRUE;
                    this.mostrarRCD = Boolean.FALSE;
                    this.mostrarRCM = Boolean.TRUE;
                    this.mostrarRCN = Boolean.FALSE;
                    
                    for(Rcm r: this.listadoRcm){
                        if(!this.listadoOficina.contains(r.getCodOficinaRCM())){
                            this.listadoOficina.add(r.getCodOficinaRCM());
                        }
                    }
                }
                
                for (Rcm r: this.listadoRcm) {
                    r.setNumDocContrayente(n.restaurarNumDoc(r.getClaseDocContrayente() != null ? r.getClaseDocContrayente().getClaseDoc().trim() : "", 
                            r.getNumDocContrayente()));
                    r.setNumDocDeLaContrayente(n.restaurarNumDoc(r.getClaseDocDeLaContrayente() != null ? r.getClaseDocDeLaContrayente().getClaseDoc().trim() : "", 
                            r.getNumDocDeLaContrayente()));
                    r.setNumDocDeclarante(n.restaurarNumDoc(r.getClaseDocDeclarante() != null ? r.getClaseDocDeclarante().getClaseDoc().trim() : "", 
                            r.getNumDocDeclarante()));
                    
                    if (r.getHijosLegitimos() != null && !r.getHijosLegitimos().isEmpty()) {
                        for (HijoLegitimo h: r.getHijosLegitimos()) {
                            h.setNumeroDocIdentidadInscrito(n.restaurarNumDoc(h.getClaseDocIdentidadInscrito() != null ? h.getClaseDocIdentidadInscrito().getClaseDoc() : "", 
                                    h.getNumeroDocIdentidadInscrito()));
                        }
                    }
                }
                
                this.fase1 = Boolean.FALSE;
                this.listadoRcmInicial = this.listadoRcm;
                
                pasarDatos();
            } else {
                this.fase1 = Boolean.TRUE;
                this.faseOficina = Boolean.FALSE;
                this.faseRegistros = Boolean.FALSE;
                
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "reporterd.info.noRegistros", FacesMessage.SEVERITY_ERROR);
            }
        } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
            JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);
            
            if (this.administradorCentral) {
                mostrarTabla = false;
                mostrarFiltro = false;
                this.listadoRcn = dao.findQuery("Rcn.findByEstadoFechaYHoraGrabacion", 
                        new String[] { "estados", "fechaInicial", "fechaFinal" },
                        this.estadosSeleccionado, this.fechaInicio, this.fechaFinal);
            } else {
                mostrarFiltro = true;
                mostrarTabla = false;
                /*this.listadoRcn = dao.findQuery("Rcn.findByOficinaEstadoFechaYHoraGrabacion", 
                        new String[] { "oficina", "estados", "fechaInicial", "fechaFinal" },
                        this.oficinaUsuario, this.estadosSeleccionado, this.fechaInicio, this.fechaFinal);  */
                this.listadoRcn = dao.findQuery("Rcn.findByOficinaAuEstadoFechaYHoraGrabacion", 
                        new String[] { "oficina","oficinaAu", "estados", "fechaInicial", "fechaFinal" },
                        this.oficinaUsuario.getCodOficina(),this.oficinaUsuario.getCodOficina(), this.estadosSeleccionado, this.fechaInicio, this.fechaFinal);  
            }
            
            if (this.listadoRcn != null && !this.listadoRcn.isEmpty()) {
                if (this.administradorCentral) {
                    this.oficinas = new ArrayList<Oficina>();
                    
                    for (Rcn r: this.listadoRcn) {
                        if (!this.oficinas.contains(r.getCodOficina())) {
                            this.oficinas.add(r.getCodOficina());
                        }
                    }
                    
                    Collections.sort(this.oficinas);
                    
                    this.faseOficina = Boolean.TRUE;
                    this.faseRegistros = Boolean.FALSE;
                } else {
                    this.listadoOficina.clear();
                    this.faseOficina = Boolean.FALSE;
                    this.faseRegistros = Boolean.TRUE;
                    this.mostrarRCD = Boolean.FALSE;
                    this.mostrarRCM = Boolean.FALSE;
                    this.mostrarRCN = Boolean.TRUE;
                    
                    for(Rcn r: this.listadoRcn){
                        if(!this.listadoOficina.contains(r.getCodOficina())){
                            this.listadoOficina.add(r.getCodOficina());
                        }
                    }
                }
                
                for (Rcn r: this.listadoRcn) {
                    r.setNumeroDocIdentidadInscrito(n.restaurarNumDoc(r.getClaseDocIdentidadInscrito() != null ? r.getClaseDocIdentidadInscrito().getClaseDoc() : "", 
                            r.getNumeroDocIdentidadInscrito()));
                    r.setNumeroDocIdentidadPadre(n.restaurarNumDoc(r.getClaseDocIdentidadPadre() != null ? r.getClaseDocIdentidadPadre().getClaseDoc() : "", 
                            r.getNumeroDocIdentidadPadre()));
                    r.setNumDocIdentidadMadre(n.restaurarNumDoc(r.getClaseDocIdentidadMadre() != null ? r.getClaseDocIdentidadMadre().getClaseDoc() : "", 
                            r.getNumDocIdentidadMadre()));
                    r.setNumDocIdentidadDeclarante(n.restaurarNumDoc(r.getClaseDocIdentidadDeclarante() != null ? r.getClaseDocIdentidadDeclarante().getClaseDoc() : "", 
                            r.getNumDocIdentidadDeclarante()));
                    r.setNumDocIdentidadTestigo1(n.restaurarNumDoc(r.getClaseDocIdentidadTestigo1() != null ? r.getClaseDocIdentidadTestigo1().getClaseDoc() : "", 
                            r.getNumDocIdentidadTestigo1()));
                    r.setNumDocIdentidadTestigo2(n.restaurarNumDoc(r.getClaseDocIdentidadTestigo2() != null ? r.getClaseDocIdentidadTestigo2().getClaseDoc() : "", 
                            r.getNumDocIdentidadTestigo2()));
                }
                
                this.fase1 = Boolean.FALSE;
                this.listadoRcnInicial = this.listadoRcn;
                
                pasarDatos();
            } else {
                this.fase1 = Boolean.TRUE;
                this.faseOficina = Boolean.FALSE;
                this.faseRegistros = Boolean.FALSE;
                
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "reporterd.info.noRegistros", FacesMessage.SEVERITY_ERROR);
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "impresion.error.rc.indefinido", FacesMessage.SEVERITY_ERROR);
        }
    }
    
    /**
     * Realiza el proceso de selección de registros civiles asociados a la oficina seleccionada o a la oficina del usuario.
     */
    private void procesarFaseOficina() {
        mostrarFiltro = true;
        if (this.oficinaSeleccionada == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "oficina.seleccion.una.error", FacesMessage.SEVERITY_ERROR);
        } else {
            boolean error = false;
            boolean sinDatos = true;
            
            if (tipoRegistro.equals(Rcd.class.getSimpleName())) {
                this.listadoRcd = this.listadoRcdInicial;
                
                List<Rcd> rcds = new ArrayList<Rcd>();
                
                for (Rcd r: this.listadoRcd) {
                    if (this.oficinaSeleccionada.equals(r.getCodOficinaRCD()) || this.oficinaSeleccionada.equals(r.getCodOficinaAutorizaRCD())) {
                        rcds.add(r);
                    }
                }
                
                if (!rcds.isEmpty()) {
                    sinDatos = false;
                    
                    this.listadoRcd = new ArrayList<Rcd>(rcds);
                    this.lisFiltroRcd = new ArrayList<Rcd>(listadoRcd);
                    this.mostrarRCD = Boolean.TRUE;
                    this.mostrarRCM = Boolean.FALSE;
                    this.mostrarRCN = Boolean.FALSE;
                    
                     for(Rcd r: this.listadoRcd){
                        if(!this.listadoOficina.contains(r.getCodOficinaRCD())){
                            this.listadoOficina.add(r.getCodOficinaRCD());
                        }
                    }
                }
            } else if (tipoRegistro.equals(Rcm.class.getSimpleName())) {
                this.listadoRcm = this.listadoRcmInicial;
                List<Rcm> rcms = new ArrayList<Rcm>();
                
                for (Rcm r: this.listadoRcm) {
                    if (this.oficinaSeleccionada.equals(r.getCodOficinaRCM())) {
                        rcms.add(r);
                    }
                }
                
                if (!rcms.isEmpty()) {
                    sinDatos = false;
                    
                    this.listadoRcm = new ArrayList<Rcm>(rcms);
                    this.lisFiltroRCM = new ArrayList<Rcm>(listadoRcm);
                    this.mostrarRCD = Boolean.FALSE;
                    this.mostrarRCM = Boolean.TRUE;
                    this.mostrarRCN = Boolean.FALSE;
                    
                    for(Rcm r: this.listadoRcm){
                        if(!this.listadoOficina.contains(r.getCodOficinaRCM())){
                            this.listadoOficina.add(r.getCodOficinaRCM());
                        }
                    }
                }
            } else if (tipoRegistro.equals(Rcn.class.getSimpleName())) {
                this.listadoRcn = this.listadoRcnInicial;
                List<Rcn> rcds = new ArrayList<Rcn>();
                
                for (Rcn r: this.listadoRcn) {
                    if (this.oficinaSeleccionada.equals(r.getCodOficina()) || this.oficinaSeleccionada.equals(r.getCodOficinaAutoriza())) {
                        rcds.add(r);
                    }
                }
                
                if (!rcds.isEmpty()) {
                    sinDatos = false;
                    
                    this.listadoRcn = new ArrayList<Rcn>(rcds);
                    this.lisFiltroRCN = new ArrayList<Rcn>(listadoRcn);
                    this.mostrarRCD = Boolean.FALSE;
                    this.mostrarRCM = Boolean.FALSE;
                    this.mostrarRCN = Boolean.TRUE;
                    
                    for(Rcn r: this.listadoRcn){
                        if(!this.listadoOficina.contains(r.getCodOficina())){
                            this.listadoOficina.add(r.getCodOficina());
                        }
                    }
                }
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "impresion.error.rc.indefinido", 
                        FacesMessage.SEVERITY_ERROR);
                
                error = true;
            }
            
            if (sinDatos) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "listado.prod.error.oficina.rcx.sindatos", FacesMessage.SEVERITY_ERROR);
            } else if (!error) {
                this.fase1 = Boolean.FALSE;
                this.faseOficina = Boolean.FALSE;
                this.faseRegistros = Boolean.TRUE;
            }
        }
    }
    
    /**
     * Evento lanzado al seleccionar un elemento en los listados de registros civiles.
     * 
     * @param event
     *        Objeto del evento capturado por el sistema.
     */
    public void onRowSelect(SelectEvent event) {
        String tipoDeclarante = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO");
        tipoDeclarante = tipoDeclarante == null ? "" : tipoDeclarante;
        
        if (tipoRegistro.equals(Rcd.class.getSimpleName())) {
            this.notasRegistroCivil = NotaParser.stringToNotas(this.rcdSeleccionado.getNotas());
            
            if (this.rcdSeleccionado.getTipoDeclarante() != null) {
                this.declaranteJuridico = !tipoDeclarante.isEmpty() && this.rcdSeleccionado.getTipoDeclarante().equals(tipoDeclarante.charAt(0));
            }
            
            this.horaRC = DateOperations.getFechaFormateada(this.rcdSeleccionado.getHoraDefuncion(), DateOperations.TIME_FORMAT_HH_MM);
        } else if (tipoRegistro.equals(Rcm.class.getSimpleName())) {
            this.notasRegistroCivil = NotaParser.stringToNotas(this.rcmSeleccionado.getNotas());
            
            if (this.rcmSeleccionado.getTipoDeclarante() != null) {
                this.declaranteJuridico = this.rcmSeleccionado.getTipoDeclarante().equals(tipoDeclarante);
            }
            
            if (this.rcmSeleccionado.getEntidadQueAcredita() != null) {
                JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
                this.oficina = daoOficina.find(this.rcmSeleccionado.getEntidadQueAcredita());
            }
            
            if (this.rcmSeleccionado.getEntidadCapitulaciones() != null) {
                JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                
                String[] params = {"pais", "depto", "mpio"};
                
                this.mpio = daoMpio.find("Mpio.findByLugar", params,
                        this.rcmSeleccionado.getEntidadCapitulaciones().getPais(),
                        this.rcmSeleccionado.getEntidadCapitulaciones().getDepto(),
                        this.rcmSeleccionado.getEntidadCapitulaciones().getMpio());
            }
        } else if (tipoRegistro.equals(Rcn.class.getSimpleName())) {
            this.notasRegistroCivil = NotaParser.stringToNotas(this.rcnSeleccionado.getNotas());
            
            if (this.rcnSeleccionado.getTipoDeclarante() != null) {
                this.declaranteJuridico = !tipoDeclarante.isEmpty() && this.rcnSeleccionado.getTipoDeclarante().equals(tipoDeclarante.charAt(0));
            }
            
            if (this.rcnSeleccionado.getHoraNacimientoInscrito() != null) {
                this.horaRC = DateOperations.getFechaFormateada(this.rcnSeleccionado.getHoraNacimientoInscrito(), DateOperations.TIME_FORMAT_HH_MM);
            } else {
                this.horaRC = "";
            }
        } else {
            
        }
    }
    
    /** 
     * <p>Usado para exportar los listados de registros civiles encontrados.</p>
     * <p>Listado de valores recibidos para la exportación:</p>
     * <ul>
     * <li>E - Exportar a Excel</li>
     * <li>P - Exportar a PDF</li>
     * </ul>
     * 
     * @param opcion
     *        indica a qué tipo de archivo se exportara.
     */
    public void exportarListado(String opcion) {
        Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.INFO, "Comienzo exportarListado con opcion:"+opcion, "Comienzo exportarListado con opcion:"+opcion);
        if (opcion == null || opcion.isEmpty()) {
            super.addMessage("mensaje-exportar", AbstractCtrl.MENSAJES_GLOBALES,
                    "error.exportar.formato.error", FacesMessage.SEVERITY_ERROR);
            
            return;
        }
        
        Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.INFO, "Comienzo seleccion reporte", "Comienzo seleccion reporte");
        String reporte = "";
        String nombreReporte = "ListadoProduccionRC";
        
        if (this.tipoRegistro.equals(Rcd.class.getSimpleName())) {
            reporte = "ListadoProduccionRCD.jasper";
            nombreReporte += "D";
        } else if (this.tipoRegistro.equals(Rcm.class.getSimpleName())) {
            reporte = "ListadoProduccionRCM.jasper";
            nombreReporte += "M";
        } else if (this.tipoRegistro.equals(Rcn.class.getSimpleName())) {
            reporte = "ListadoProduccionRCN.jasper";
            nombreReporte += "N";
        } else {
            
        }
        
        Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.INFO, "Se selecciono el reporte:"+reporte, "Se selecciono el reporte:"+reporte);
        try {
            Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.INFO, "Seteo parametros para el reporte", "Seteo parametros para el reporte");
            Map parametros = new HashMap();
            parametros.put("periodo", this.periodoConsultaAString());
            parametros.put("oficinaDesc", this.oficinaSeleccionada.getDescripcion());
            parametros.put("oficinaCod", this.oficinaSeleccionada.getCodOficina());
            parametros.put("fechaInicial", DateOperations.getFechaFormateada(this.fechaInicio, DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS));
            parametros.put("fechaFinal", DateOperations.getFechaFormateada(this.fechaFinal, DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS));
            parametros.put("estados", this.estadosSeleccionado);
            parametros.put("codigosOficina", selectedOficinas);
            
            Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.INFO, "Parametros Seteados", "Parametros Seteados");
            Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.INFO, "Obtener Object Conecction", "Obtener Object Conecction");
            
            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();
            
            Session sesion = em.unwrap(Session.class);
            
            SessionFactoryImplementor sessionFactoryImplementation = (SessionFactoryImplementor) sesion.getSessionFactory();
            org.hibernate.connection.ConnectionProvider connectionProvider = sessionFactoryImplementation.getConnectionProvider();
            
            Connection c = connectionProvider.getConnection();
            
            Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.INFO, "Se obtuvo el Object Conecction:"+c.toString(), "Se obtuvo el Object Conecction:"+c.toString());
            
            Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.INFO, "Instanciar Object Exporter", "Instanciar Object Exporter");
            Exporter e = new Exporter(reporte, parametros, null, nombreReporte);
            Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.INFO, "Se Instancio Object Exporter", "Se Instancio Object Exporter");
            
            Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.INFO, "Comienzo Exportar","Comienzo Exportar");
            if (opcion.equals("E")) {
                e.exportarAExcel(c);
            } else if (opcion.equals("P")) {
                e.exportarAPDF(c);
            }
            
            c.close();
            
            Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.INFO, "Termina Exportar","Termina Exportar");
            FacesContext.getCurrentInstance().responseComplete();
        } catch (Exception ex) {
            Logger.getLogger(CtrlListadoProduccionRCX.class.getName()).log(Level.SEVERE, null, ex);
            
            super.addMessage("mensaje-exportar", AbstractCtrl.MENSAJES_GLOBALES,
                    "error.exportar.generacion", FacesMessage.SEVERITY_ERROR, 
                    ex.getMessage() != null ? ex.getMessage().replace("'", "") : "");
        }
    }
    
    public void pasarDatos(){
        try{
            if(mostrarRCD){
                for(Rcd r: listadoRcd){
                    lisFiltroRcd.add(r);
                }
            }
            else if(mostrarRCM){
                for(Rcm r: listadoRcm){
                    lisFiltroRCM.add(r);
                }
            }
            else if(mostrarRCN){
                for(Rcn r: listadoRcn){
                    lisFiltroRCN.add(r);
                }
            }
            else{
                lisFiltroRcd = new ArrayList<Rcd>();
                lisFiltroRCM = new ArrayList<Rcm>();
                lisFiltroRCN = new ArrayList<Rcn>();
            }
        }catch(Exception e){
            lisFiltroRcd = new ArrayList<Rcd>();
            lisFiltroRCM = new ArrayList<Rcm>();
            lisFiltroRCN = new ArrayList<Rcn>();
        }
    }
    
    public void filtrar(){
        try{
            mostrarTabla = true;
            lisFiltroRcd.clear();
            lisFiltroRCM.clear();
            lisFiltroRCN.clear();
            if(mostrarRCD){
                
                for(String co: selectedOficinas){
                    for(Rcd r: listadoRcd){   
                        if(r.getCodOficinaRCD().getCodOficina().equals(co)){
                            lisFiltroRcd.add(r);
                        }
                    }
                }
            }
            else if(mostrarRCM){
                for(String co:selectedOficinas){
                    for(Rcm r: listadoRcm){
                        if(r.getCodOficinaRCM().getCodOficina().equals(co)){
                            lisFiltroRCM.add(r);
                        }
                    }
                }
            }
            else if(mostrarRCN){
                for(String co:selectedOficinas){
                    for(Rcn r: listadoRcn){
                        if(r.getCodOficina().getCodOficina().equals(co)){
                            lisFiltroRCN.add(r);
                        }
                    }
                }
            }
            else{
                lisFiltroRcd = new ArrayList<Rcd>();
                lisFiltroRCM = new ArrayList<Rcm>();
                lisFiltroRCN = new ArrayList<Rcn>();
            }
        }catch(Exception e){
            lisFiltroRcd = new ArrayList<Rcd>();
            lisFiltroRCM = new ArrayList<Rcm>();
            lisFiltroRCN = new ArrayList<Rcn>();
        }
    }
}
