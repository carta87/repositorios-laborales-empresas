    /*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporteRCX;

import co.gov.rnec.srcw.business.reporte.Exporter;
import co.gov.rnec.srcw.business.reporte.UtilidadesFecha;
import co.gov.rnec.srcw.business.reporteRCX.produccionRCX.DepartamentoRcx;
import co.gov.rnec.srcw.business.reporteRCX.produccionRCX.MunicipioRcx;
import co.gov.rnec.srcw.business.reporteRCX.produccionRCX.OficinaRcx;
import co.gov.rnec.srcw.business.reporteRCX.produccionRCX.PaisRcx;
import co.gov.rnec.srcw.business.reporteRCX.produccionRCX.PeriodoRcx;
import co.gov.rnec.srcw.business.reporteRCX.produccionRCX.TipoOficinaRcx;
import co.gov.rnec.srcw.business.reporteRCX.produccionRCX.TipoRegistroRcx;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.AdminValidator;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.math.BigInteger;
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
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.servlet.ServletContext;

/**
 * Clase control usada para las funciones de generar reporte estadístico de
 * RCX.
 *
 * <p>Modificacion</p>
 * <ul>
 * <li>Se cambia el tipo de objeto del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * </ul>
 * <p>Jose Polo 25/10/2018</p>
 * 
 * <p>Fecha Creación: 06/03/2014.</p>
 *
 * @author Leonardo Herrera Rojas
 */
@ManagedBean
@ViewScoped
public class EstadisticoProduccionRCX extends AbstractCtrl implements Serializable {

    /** Estado del proceso */
    private String proceso;
    /** Mensajes al inicio del proceso */
    private ResourceBundle mensajes;
    /** Meses inicio */
    private List<String> mesesInicio;
    /** Meses final */
    private List<String> mesesFinal;
    /** Años inicio */
    private List<Integer> anosInicio;
    /** Años final */
    private List<Integer> anosFinal;
    /** Cadena mes inicio */
    private String mesInicio;
    /** Número año inicio */
    private int anoInicio;
    /** Cadena mes fin */
    private String mesFin;
    /** Número año fin */
    private int anoFin;
    /** Fecha inicial */
    private Date fechaInicio;
    /** Fecha final */
    private Date fechaFinal;
    /** Arreglo con meses del año */
    private final String[] mesesArray = {"Enero", "Febrero", "Marzo", "Abril", "Mayo",
        "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
    /** Determina si se desactivan los criterios de selección */
    private Boolean desactivarCriterio;
    /** Tipo de registro para reporte */
    private Integer tipoRegistro;
    /** Usuario del sistema */
    private SgrUsuario usuario;
    /** Usuario de nivel central */
    private Boolean nivelCentral;
    /** Lista de países para seleccionar */
    private List<String> paises;
    /** Lista de departamentos para seleccionar */
    private List<Depto> departamentos;
    /** Lista de municipios para seleccionar */
    private List<String> municipios;
    /** Departamento seleccionado en el proceso */
    private Depto departamentoSeleccionado;
    /** País seleccionado en el proceso */
    private String paisSeleccionado = "";
    /** Municipio seleccionado en el proceso */
    private String municipioSeleccionado = "";
    /** Mostrar municipios para seleccionar */
    private boolean mostrarMunicipios = Boolean.FALSE;
    /** Mostrar departamentos para seleccionar */
    private boolean mostrarDepartamentos = Boolean.FALSE;
    /** Mostrar país para seleccionar */
    private boolean mostrarPais = Boolean.TRUE;
    /** Texto para el campo vacío en las listas desplegables */
    private String SELECCIONE;
    /** Oficinas disponibles para selección */
    private List<Oficina> oficinasDisponibles;
    /** Oficina seleccionada para el reporte */
    private List<Oficina> oficinasSelecionadas;
    /** Oficinas resultantes en el filtro de selección */
    private List<Oficina> oficinasFiltradas;
    /** Oficinas guardadas después del filtro */
    private List<Oficina> oficinasGuardadas;
    /** Lista de oficinas en el reporte */
    private List<OficinaRcx> oficinasReporte;
    /** Oficinas mostradas en el reporte detallado */
    private OficinaRcx oficinaDetalle;
    /** Oficinas filtradas en la presentación del reporte */
    private List<OficinaRcx> oficinasReporteFiltradas;
    /** Mostrar oficinas en la selección */
    private Boolean mostrarOficinas;
    /** Administrador de consultas */
    private EntityManager em;
    /** Datos del reporte */
    private List<PaisRcx> paisRcx;

    /*
     * Operaciones iniciales para preparar el formulario para el ingreso de datos
     */
    @PostConstruct
    public void init() {

        Calendar calendar = Calendar.getInstance();
        int anoDefault = calendar.get(Calendar.YEAR);
        this.mesesInicio = this.getListaMeses(anoDefault);
        this.mesesFinal = this.getListaMeses(anoDefault);

        this.anosInicio = new ArrayList<Integer>();
        this.anosFinal = new ArrayList<Integer>();



        int anoInicial = anoDefault - 2;
        int anoActual = Calendar.getInstance().get(Calendar.YEAR);

        for (int a = anoInicial; a <= anoActual; a++) {
            this.anosInicio.add(a);
            this.anosFinal.add(a);
        }

        //ordeno los años de manera descendentes. 
        Collections.sort(this.anosInicio, Collections.reverseOrder());
        Collections.sort(this.anosFinal, Collections.reverseOrder());

        Locale currentLocale = new Locale("ES");
        this.mensajes = ResourceBundle.getBundle(
                "co.gov.rnec.srcw.languages.Mensajes", currentLocale);

        SELECCIONE = this.mensajes.getString("estrcx.label.seleccione");
        JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
        this.em = jpaOficina.getEntityManager();

        //validar si administrador
        AdminValidator adminValidator = new AdminValidator();
        if (adminValidator.isAdministradorCentral()) {
            this.nivelCentral = true;

            this.paises = new ArrayList<String>();
            this.departamentos = new ArrayList<Depto>();
            this.municipios = new ArrayList<String>();
            this.paisSeleccionado = this.SELECCIONE;
            this.municipioSeleccionado = this.SELECCIONE;
            //this.departamentoSeleccionado = this.SELECCIONE;

            if (this.cargarPaises()) {
                this.mostrarPais = Boolean.TRUE;
            } else {
                this.mostrarPais = Boolean.FALSE;
                this.desactivarCriterio = Boolean.TRUE;
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "certificacionese.error.noPaises", FacesMessage.SEVERITY_INFO);
            }
        } else {
            this.oficinasDisponibles = new ArrayList<Oficina>();
            Oficina oficinaUsuario = (Oficina) super.getFromSession("oficina");
            this.oficinasDisponibles.add(oficinaUsuario);
            this.nivelCentral = false;
            this.paisSeleccionado = oficinaUsuario.getPais().getDescripcion();
            this.departamentoSeleccionado = oficinaUsuario.getDepto();
            JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
            Mpio m = daoMpio.find("Mpio.findByLugar",
                    new String[]{"pais", "depto", "mpio"},
                    oficinaUsuario.getPais(),
                    oficinaUsuario.getDepto(),
                    oficinaUsuario.getMpio());
            String descmpio = m != null ? m.getDescripcion() : "";
            this.municipioSeleccionado = descmpio;

        }
        this.usuario = adminValidator.getUsuario();
        this.desactivarCriterio = false;
        this.mostrarOficinas = false;
        this.oficinasGuardadas = new ArrayList<Oficina>();




        this.tipoRegistro = 0;

        this.proceso = "VL-1";

    }

    /**
     * Validar la seleccion inicial
     */
    public void validarSeleccion() {
        this.formarFecha();
        int validator = UtilidadesFecha.getInstacia().validarFecha(
                this.fechaInicio, this.fechaFinal, 3);

        switch (validator) {
            case (UtilidadesFecha.FECHA_VALIDA): {
                if (this.nivelCentral) {
                    if (presentarOficinas() == true) {
                        this.proceso = "VL-2";
                        this.desactivarCriterio = true;

                    }
                } else {
                    this.desactivarCriterio = true;
                    validarOficina();
                }
            }
            break;
            case (UtilidadesFecha.FECHA_POSTERIOR): {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "estrcx.error.posterior", FacesMessage.SEVERITY_ERROR);
                break;
            }
            case (UtilidadesFecha.FECHA_PERIDO_INVALIDO): {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "estrcx.error.tresmeses", FacesMessage.SEVERITY_ERROR);
                break;
            }
        }
    }

    /**
     * validar la oficina selecccionada
     */
    public void validarOficina() {
        if (this.nivelCentral == false) {
            this.oficinasSelecionadas = new ArrayList<Oficina>();
            this.oficinasSelecionadas = this.oficinasDisponibles;
        } else {
            if (this.oficinasSelecionadas.isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "estrcx.error.faltaoficina", FacesMessage.SEVERITY_ERROR);

                return;
            }
        }


        buscarRegistros();

        //validar si no hay registros cuendo no es nivel central
        if (this.nivelCentral == false
                && this.paisRcx.get(0).getDepartamento().get(0).getMunicipio().get(0).getTipoOficina().get(0).getOficina().get(0).getTipoRegistro().isEmpty()) {
            this.desactivarCriterio = false;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "estrcx.error.sinregistros", FacesMessage.SEVERITY_ERROR);
            return;
        }
        this.proceso = "VL-3";

    }

    /**
     * Método que se encarga de generar la lista de oficinas de acuerdo al
     * filtro por periodo seleccionado por el usuario.
     */
    private boolean presentarOficinas() {

        String consulta;
        String operador = (this.anoInicio == this.anoFin) ? " AND " : " OR ";
        Map<String, String> filtroOficina = new HashMap<String, String>();
        Query query;
        //oficinas disponibles en RCD
        if (this.tipoRegistro == 1 || this.tipoRegistro == 0) {
            consulta = "SELECT e.codOficina FROM EstadisticoReportesRCD e, Oficina o, Mpio m "
                    + "WHERE e.codOficina.codOficina = o.codOficina "
                    + "AND o.mpio = m.mpio "
                    + "AND  CAST(e.anual AS integer)>=:anoinicio AND CAST(e.anual AS integer) <=:anofin "
                    + "AND ( CAST(e.mes AS integer) >=:mesinicio " + operador + " CAST(e.mes AS integer) <=:mesfin ) ";

            if (this.nivelCentral == true) {
                if (!this.paisSeleccionado.equals(this.SELECCIONE)) {
                    consulta += "AND e.codOficina.pais.descripcion = :pais ";
                }

                if (this.departamentoSeleccionado != null) {
                    consulta += "AND e.codOficina.depto.descripcion = :depto ";
                }

                if (!this.municipioSeleccionado.equals(this.SELECCIONE)) {
                    consulta += "AND m.descripcion = :mpio ";
                }
            }



            query = em.createQuery(consulta);
            query.setParameter("anoinicio", this.anoInicio);
            query.setParameter("anofin", this.anoFin);
            query.setParameter("mesinicio", this.getMes(this.mesInicio) + 1);
            query.setParameter("mesfin", this.getMes(this.mesFin) + 1);

            if (this.nivelCentral == true) {
                if (!this.paisSeleccionado.equals(this.SELECCIONE)) {
                    query.setParameter("pais", this.paisSeleccionado);
                }

                if (this.departamentoSeleccionado != null) {
                    query.setParameter("depto", this.departamentoSeleccionado.getDescripcion());
                }

                if (!this.municipioSeleccionado.equals(this.SELECCIONE)) {
                    query.setParameter("mpio", this.municipioSeleccionado);
                }
            }

            List<Oficina> oficinas = (List<Oficina>) query.getResultList();


            for (int i = 0; i < oficinas.size(); i++) {
                filtroOficina.put(oficinas.get(i).getCodOficina(), oficinas.get(i).getDescripcion());
            }

        }

        //oficinas disponibles en RCM
        if (this.tipoRegistro == 2 || this.tipoRegistro == 0) {
            consulta = "SELECT e.codOficina FROM EstadisticoReportesRCM e, Oficina o, Mpio m "
                    + "WHERE e.codOficina.codOficina = o.codOficina "
                    + "AND o.mpio = m.mpio "
                    + "AND CAST(e.anual AS integer)  >=:anoinicio AND CAST(e.anual AS integer)<=:anofin "
                    + "AND ( CAST(e.mes AS integer) >=:mesinicio " + operador + " CAST(e.mes AS integer) <=:mesfin ) ";

            if (this.nivelCentral == true) {
                if (!this.paisSeleccionado.equals(this.SELECCIONE)) {
                    consulta += "AND e.codOficina.pais.descripcion = :pais ";
                }

                if (this.departamentoSeleccionado != null) {
                    consulta += "AND e.codOficina.depto.descripcion = :depto ";
                }

                if (!this.municipioSeleccionado.equals(this.SELECCIONE)) {
                    consulta += "AND m.descripcion = :mpio ";
                }
            }


            query = em.createQuery(consulta);
            query.setParameter("anoinicio", this.anoInicio);
            query.setParameter("anofin", this.anoFin);
            query.setParameter("mesinicio", this.getMes(this.mesInicio) + 1);
            query.setParameter("mesfin", this.getMes(this.mesFin) + 1);

            if (this.nivelCentral == true) {
                if (!this.paisSeleccionado.equals(this.SELECCIONE)) {
                    query.setParameter("pais", this.paisSeleccionado);
                }

                if (this.departamentoSeleccionado != null) {
                    query.setParameter("depto", this.departamentoSeleccionado.getDescripcion());
                }

                if (!this.municipioSeleccionado.equals(this.SELECCIONE)) {
                    query.setParameter("mpio", this.municipioSeleccionado);
                }
            }

            List<Oficina> oficinas = (List<Oficina>) query.getResultList();


            for (int i = 0; i < oficinas.size(); i++) {
                filtroOficina.put(oficinas.get(i).getCodOficina(), oficinas.get(i).getDescripcion());
            }

        }

        //oficinas disponibles en RCN
        if (this.tipoRegistro == 3 || this.tipoRegistro == 0) {
            consulta = "SELECT e.codOficina FROM EstadisticoReportesRCN e, Oficina o, Mpio m "
                    + "WHERE e.codOficina.codOficina = o.codOficina "
                    + "AND o.mpio = m.mpio "
                    + "AND CAST(e.anual AS integer)>=:anoinicio AND CAST(e.anual AS integer)<=:anofin "
                    + "AND ( CAST(e.mes AS integer)>=:mesinicio " + operador + " CAST(e.mes AS integer) <=:mesfin ) ";

            if (this.nivelCentral == true) {
                if (!this.paisSeleccionado.equals(this.SELECCIONE)) {
                    consulta += "AND e.codOficina.pais.descripcion = :pais ";
                }

                if (this.departamentoSeleccionado != null) {
                    consulta += "AND e.codOficina.depto.descripcion = :depto ";
                }

                if (!this.municipioSeleccionado.equals(this.SELECCIONE)) {
                    consulta += "AND m.descripcion = :mpio ";
                }
            }


            query = em.createQuery(consulta);
            query.setParameter("anoinicio", this.anoInicio);
            query.setParameter("anofin", this.anoFin);
            query.setParameter("mesinicio", this.getMes(this.mesInicio) + 1);
            query.setParameter("mesfin", this.getMes(this.mesFin) + 1);

            if (this.nivelCentral == true) {
                if (!this.paisSeleccionado.equals(this.SELECCIONE)) {
                    query.setParameter("pais", this.paisSeleccionado);
                }

                if (this.departamentoSeleccionado != null) {
                    query.setParameter("depto", this.departamentoSeleccionado.getDescripcion());
                }

                if (!this.municipioSeleccionado.equals(this.SELECCIONE)) {
                    query.setParameter("mpio", this.municipioSeleccionado);
                }
            }

            List<Oficina> oficinas = (List<Oficina>) query.getResultList();


            for (int i = 0; i < oficinas.size(); i++) {
                filtroOficina.put(oficinas.get(i).getCodOficina(), oficinas.get(i).getDescripcion());
            }

        }

        //consulta de seriales anulados
        consulta = "SELECT e.codOficina FROM RangoSerialesAnulados e, Oficina o, Mpio m "
                + "WHERE e.codOficina.codOficina = o.codOficina "
                + "AND o.mpio = m.mpio "
                + "AND YEAR(e.fechaYHoraGrabacion)>=:anoinicio AND YEAR(e.fechaYHoraGrabacion)<=:anofin "
                + "AND ( MONTH(e.fechaYHoraGrabacion)>=:mesinicio " + operador + " MONTH(e.fechaYHoraGrabacion)<=:mesfin ) ";

        if (this.nivelCentral == true) {
            if (!this.paisSeleccionado.equals(this.SELECCIONE)) {
                consulta += "AND e.codOficina.pais.descripcion = :pais ";
            }

            if (this.departamentoSeleccionado != null) {
                consulta += "AND e.codOficina.depto.descripcion = :depto ";
            }

            if (!this.municipioSeleccionado.equals(this.SELECCIONE)) {
                consulta += "AND m.descripcion = :mpio ";
            }
        }

        consulta += "AND (1 = 1  ";
        if (this.tipoRegistro == 1 || this.tipoRegistro == 0) {
            consulta += "OR e.tipoRegistro = :tipoRcd ";
        }

        if (this.tipoRegistro == 2 || this.tipoRegistro == 0) {
            consulta += "OR e.tipoRegistro = :tipoRcm ";
        }

        if (this.tipoRegistro == 3 || this.tipoRegistro == 0) {
            consulta += "OR e.tipoRegistro = :tipoRcn ";
        }
        consulta += ") ";

        query = em.createQuery(consulta);
        query.setParameter("anoinicio", this.anoInicio);
        query.setParameter("anofin", this.anoFin);
        query.setParameter("mesinicio", (this.getMes(this.mesInicio) + 1));
        query.setParameter("mesfin", (this.getMes(this.mesFin) + 1));

        if (this.tipoRegistro == 1 || this.tipoRegistro == 0) {
            query.setParameter("tipoRcd", PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"));
        }

        if (this.tipoRegistro == 2 || this.tipoRegistro == 0) {
            query.setParameter("tipoRcm", PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
        }

        if (this.tipoRegistro == 3 || this.tipoRegistro == 0) {
            query.setParameter("tipoRcn", PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
        }
        
        if (this.nivelCentral == true) {
            if (!this.paisSeleccionado.equals(this.SELECCIONE)) {
                query.setParameter("pais", this.paisSeleccionado);
            }

            if (this.departamentoSeleccionado != null) {
                query.setParameter("depto", this.departamentoSeleccionado.getDescripcion());
            }

            if (!this.municipioSeleccionado.equals(this.SELECCIONE)) {
                query.setParameter("mpio", this.municipioSeleccionado);
            }
        }

        List<Oficina> oficinas = (List<Oficina>) query.getResultList();


        for (int i = 0; i < oficinas.size(); i++) {
            filtroOficina.put(oficinas.get(i).getCodOficina(), oficinas.get(i).getDescripcion());
        }

        //validar que todas las oficinas existan
        this.oficinasDisponibles = new ArrayList<Oficina>();
        for (Map.Entry e : filtroOficina.entrySet()) {
            Oficina oficina = null;
            JpaGenericController<Oficina> oficinaDao = new JpaGenericController<Oficina>(Oficina.class);
            String[] paramOficina = {"codOficina"};
            oficina = oficinaDao.find("Oficina.findByCodOficina", paramOficina, e.getKey());
            if (oficina != null) {
                this.oficinasDisponibles.add(oficina);
            }

        }

        if (this.oficinasDisponibles.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "estrcx.error.sinregistros", FacesMessage.SEVERITY_ERROR);
            return false;
        } else {
            return true;
        }

    }

    /*
     * Buscar los registros y llenar la clase de valores
     */
    private void buscarRegistros() {
        paisRcx = new ArrayList<PaisRcx>();
        Integer i, j, k, l, n, o, p, q, r;
        Date fecha1 = this.fechaInicio;
        Date fecha2 = this.fechaFinal;
        Calendar calendarInicio = Calendar.getInstance();
        calendarInicio.set(Calendar.DAY_OF_MONTH, 1);
        calendarInicio.set(Calendar.MONTH, this.getMes(this.mesInicio));
        calendarInicio.set(Calendar.YEAR, this.anoInicio);
        List<String> intervalo = new ArrayList<String>();
        while (fecha1.compareTo(fecha2) <= 0) {
            Integer meaAux = calendarInicio.get(Calendar.MONTH) + 1;
            intervalo.add(calendarInicio.get(Calendar.YEAR) + "," + meaAux);
            calendarInicio.add(Calendar.MONTH, 1);
            fecha1 = calendarInicio.getTime();
        }

        for (i = 0; i < this.oficinasSelecionadas.size(); i++) {
            //validar existencia de pais
            for (j = 0; j < paisRcx.size(); j++) {
                if (paisRcx.get(j).getPais().getCodPais().equals(this.oficinasSelecionadas.get(i).getPais().getCodPais())) {
                    break;
                }
            }

            if (!(j < paisRcx.size())) {
                paisRcx.add(new PaisRcx());
                paisRcx.get(j).setPais(this.oficinasSelecionadas.get(i).getPais());
                paisRcx.get(j).setDepartamento(new ArrayList<DepartamentoRcx>());

            }

            //validar existencia de departamento
            for (k = 0; k < paisRcx.get(j).getDepartamento().size(); k++) {
                if (paisRcx.get(j).getDepartamento().get(k).getDepto().getCodDepto().equals(this.oficinasSelecionadas.get(i).getDepto().getCodDepto())) {
                    break;
                }
            }
            if (!(k < paisRcx.get(j).getDepartamento().size())) {
                paisRcx.get(j).getDepartamento().add(new DepartamentoRcx());
                paisRcx.get(j).getDepartamento().get(k).setDepto(this.oficinasSelecionadas.get(i).getDepto());
                paisRcx.get(j).getDepartamento().get(k).setMunicipio(new ArrayList<MunicipioRcx>());
            }

            //validar existencia de municipio
            JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
            Mpio m = daoMpio.find("Mpio.findByLugar",
                    new String[]{"pais", "depto", "mpio"},
                    this.oficinasSelecionadas.get(i).getPais(),
                    this.oficinasSelecionadas.get(i).getDepto(),
                    this.oficinasSelecionadas.get(i).getMpio());

            for (l = 0; l < paisRcx.get(j).getDepartamento().get(k).getMunicipio().size(); l++) {
                if (paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getMpio().getCodMpio().equals(m.getCodMpio())) {
                    break;
                }
            }
            if (!(l < paisRcx.get(j).getDepartamento().get(k).getMunicipio().size())) {
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().add(new MunicipioRcx());
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setMpio(m);
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setTipoOficina(new ArrayList<TipoOficinaRcx>());
            }

            //validar existencia de tipo de oficina
            for (n = 0; n < paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().size(); n++) {
                if (paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getTipoOficina().getTipoOficina().equals(this.oficinasSelecionadas.get(i).getTipoOficina().getTipoOficina())) {
                    break;
                }
            }
            if (!(n < paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().size())) {
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().add(new TipoOficinaRcx());
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setTipoOficina(this.oficinasSelecionadas.get(i).getTipoOficina());
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setOficina(new ArrayList<OficinaRcx>());
            }

            //validar existencia de la oficina
            for (o = 0; o < paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().size(); o++) {
                if (paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getOficina().getCodOficina().equals(this.oficinasSelecionadas.get(i).getCodOficina())) {
                    break;
                }
            }
            if (!(o < paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().size())) {
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().add(new OficinaRcx());
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setOficina(this.oficinasSelecionadas.get(i));
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setDescMunicipio(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getMpio().getDescripcion());
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setTipoRegistro(new ArrayList<TipoRegistroRcx>());
            }


            //validar existencia de tipo de registro

            List<String> tiposReg = new ArrayList<String>();
            if (this.tipoRegistro == 1 || this.tipoRegistro == 0) {
                tiposReg.add("EstadisticoReportesRCD," + PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"));
            }
            if (this.tipoRegistro == 2 || this.tipoRegistro == 0) {
                tiposReg.add("EstadisticoReportesRCM," + PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
            }
            if (this.tipoRegistro == 3 || this.tipoRegistro == 0) {
                tiposReg.add("EstadisticoReportesRCN," + PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
            }

            for (p = 0; p < tiposReg.size(); p++) {
                String[] tablas = tiposReg.get(p).split(",");
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().add(new TipoRegistroRcx());
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setTipoRCX(tablas[1]);
                paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setPeriodo(new ArrayList<PeriodoRcx>());
                r = 0;
                for (q = 0; q < intervalo.size(); q++) {

                    String[] periodo = intervalo.get(q).split(",");

                    Integer registrosGrabados = consultarProducccion(intervalo.get(q), tablas[0], PropertyGetter.getConfigProperty("ESTADO_GRABADO") + "," + PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"), this.oficinasSelecionadas.get(i).getCodOficina());
                    Integer totalUtilizados = consultarProducccion(intervalo.get(q), tablas[0], PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO") + "," + PropertyGetter.getConfigProperty("ESTADO_OTORGADO") + "," + PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO") + "," + PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"), this.oficinasSelecionadas.get(i).getCodOficina());
                    Integer serialesImpresos = consultarProducccion(intervalo.get(q), tablas[0], PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO"), this.oficinasSelecionadas.get(i).getCodOficina());
                    Integer otorgamiento = consultarProducccion(intervalo.get(q), tablas[0], PropertyGetter.getConfigProperty("ESTADO_OTORGADO"), this.oficinasSelecionadas.get(i).getCodOficina());
                    Integer autorizacion = consultarProducccion(intervalo.get(q), tablas[0], PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO") + "," + PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"), this.oficinasSelecionadas.get(i).getCodOficina());
                    Integer totalAnulados = consultarAnulados(intervalo.get(q), tablas[1], PropertyGetter.getConfigProperty("ANULA_DANO_MATERIAL") + PropertyGetter.getConfigProperty("ANULA_PERDIDA") + PropertyGetter.getConfigProperty("ANULA_ROBO") + PropertyGetter.getConfigProperty("ANULA_INCURSION_VIOLENTA") + PropertyGetter.getConfigProperty("ANULA_FALLA_IMPRESION"), this.oficinasSelecionadas.get(i).getCodOficina());
                    Integer danoMaterial = consultarAnulados(intervalo.get(q), tablas[1], PropertyGetter.getConfigProperty("ANULA_DANO_MATERIAL"), this.oficinasSelecionadas.get(i).getCodOficina());
                    Integer perdida = consultarAnulados(intervalo.get(q), tablas[1], PropertyGetter.getConfigProperty("ANULA_PERDIDA"), this.oficinasSelecionadas.get(i).getCodOficina());
                    Integer robo = consultarAnulados(intervalo.get(q), tablas[1], PropertyGetter.getConfigProperty("ANULA_ROBO"), this.oficinasSelecionadas.get(i).getCodOficina());
                    Integer incursionViolenta = consultarAnulados(intervalo.get(q), tablas[1], PropertyGetter.getConfigProperty("ANULA_INCURSION_VIOLENTA"), this.oficinasSelecionadas.get(i).getCodOficina());
                    Integer fallaImpresion = consultarAnulados(intervalo.get(q), tablas[1], PropertyGetter.getConfigProperty("ANULA_FALLA_IMPRESION"), this.oficinasSelecionadas.get(i).getCodOficina());

                    if (registrosGrabados > 0
                            || totalUtilizados > 0
                            || serialesImpresos > 0
                            || otorgamiento > 0
                            || autorizacion > 0
                            || totalAnulados > 0
                            || danoMaterial > 0
                            || perdida > 0
                            || robo > 0
                            || incursionViolenta > 0
                            || fallaImpresion > 0) {

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().add(new PeriodoRcx());
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setMes(mesesArray[Integer.parseInt(periodo[1]) - 1]);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setAno(Integer.parseInt(periodo[0]));

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setRegistrosGrabados(registrosGrabados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setTotalUtilizados(totalUtilizados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setSerialesImpresos(serialesImpresos);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setOtorgamiento(otorgamiento);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setAutorizacion(autorizacion);

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setTotalAnulados(totalAnulados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setDanoMaterial(danoMaterial);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setPerdida(perdida);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setRobo(robo);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setIncursionViolenta(incursionViolenta);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getPeriodo().get(r).setFallaImpresion(fallaImpresion);
                        r++;


                        //ocumulados
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setSumaRegistrosGrabados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getSumaRegistrosGrabados() + registrosGrabados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setSumaRegistrosGrabados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getSumaRegistrosGrabados() + registrosGrabados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setSumaRegistrosGrabados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getSumaRegistrosGrabados() + registrosGrabados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setSumaRegistrosGrabados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getSumaRegistrosGrabados() + registrosGrabados);
                        paisRcx.get(j).getDepartamento().get(k).setSumaRegistrosGrabados(paisRcx.get(j).getDepartamento().get(k).getSumaRegistrosGrabados() + registrosGrabados);
                        paisRcx.get(j).setSumaRegistrosGrabados(paisRcx.get(j).getSumaRegistrosGrabados() + registrosGrabados);

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setSumaTotalUtilizados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getSumaTotalUtilizados() + totalUtilizados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setSumaTotalUtilizados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getSumaTotalUtilizados() + totalUtilizados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setSumaTotalUtilizados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getSumaTotalUtilizados() + totalUtilizados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setSumaTotalUtilizados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getSumaTotalUtilizados() + totalUtilizados);
                        paisRcx.get(j).getDepartamento().get(k).setSumaTotalUtilizados(paisRcx.get(j).getDepartamento().get(k).getSumaTotalUtilizados() + totalUtilizados);
                        paisRcx.get(j).setSumaTotalUtilizados(paisRcx.get(j).getSumaTotalUtilizados() + totalUtilizados);

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setSumaSerialesImpresos(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getSumaSerialesImpresos() + serialesImpresos);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setSumaSerialesImpresos(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getSumaSerialesImpresos() + serialesImpresos);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setSumaSerialesImpresos(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getSumaSerialesImpresos() + serialesImpresos);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setSumaSerialesImpresos(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getSumaSerialesImpresos() + serialesImpresos);
                        paisRcx.get(j).getDepartamento().get(k).setSumaSerialesImpresos(paisRcx.get(j).getDepartamento().get(k).getSumaSerialesImpresos() + serialesImpresos);
                        paisRcx.get(j).setSumaSerialesImpresos(paisRcx.get(j).getSumaSerialesImpresos() + serialesImpresos);

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setSumaOtorgamiento(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getSumaOtorgamiento() + otorgamiento);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setSumaOtorgamiento(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getSumaOtorgamiento() + otorgamiento);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setSumaOtorgamiento(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getSumaOtorgamiento() + otorgamiento);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setSumaOtorgamiento(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getSumaOtorgamiento() + otorgamiento);
                        paisRcx.get(j).getDepartamento().get(k).setSumaOtorgamiento(paisRcx.get(j).getDepartamento().get(k).getSumaOtorgamiento() + otorgamiento);
                        paisRcx.get(j).setSumaOtorgamiento(paisRcx.get(j).getSumaOtorgamiento() + otorgamiento);

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setSumaAutorizacion(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getSumaAutorizacion() + autorizacion);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setSumaAutorizacion(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getSumaAutorizacion() + autorizacion);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setSumaAutorizacion(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getSumaAutorizacion() + autorizacion);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setSumaAutorizacion(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getSumaAutorizacion() + autorizacion);
                        paisRcx.get(j).getDepartamento().get(k).setSumaAutorizacion(paisRcx.get(j).getDepartamento().get(k).getSumaAutorizacion() + autorizacion);
                        paisRcx.get(j).setSumaAutorizacion(paisRcx.get(j).getSumaAutorizacion() + autorizacion);

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setSumaTotalAnulados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getSumaTotalAnulados() + totalAnulados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setSumaTotalAnulados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getSumaTotalAnulados() + totalAnulados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setSumaTotalAnulados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getSumaTotalAnulados() + totalAnulados);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setSumaTotalAnulados(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getSumaTotalAnulados() + totalAnulados);
                        paisRcx.get(j).getDepartamento().get(k).setSumaTotalAnulados(paisRcx.get(j).getDepartamento().get(k).getSumaTotalAnulados() + totalAnulados);
                        paisRcx.get(j).setSumaTotalAnulados(paisRcx.get(j).getSumaTotalAnulados() + totalAnulados);

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setSumaDanoMaterial(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getSumaDanoMaterial() + danoMaterial);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setSumaDanoMaterial(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getSumaDanoMaterial() + danoMaterial);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setSumaDanoMaterial(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getSumaDanoMaterial() + danoMaterial);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setSumaDanoMaterial(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getSumaDanoMaterial() + danoMaterial);
                        paisRcx.get(j).getDepartamento().get(k).setSumaDanoMaterial(paisRcx.get(j).getDepartamento().get(k).getSumaDanoMaterial() + danoMaterial);
                        paisRcx.get(j).setSumaDanoMaterial(paisRcx.get(j).getSumaDanoMaterial() + danoMaterial);

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setSumaPerdida(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getSumaPerdida() + perdida);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setSumaPerdida(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getSumaPerdida() + perdida);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setSumaPerdida(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getSumaPerdida() + perdida);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setSumaPerdida(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getSumaPerdida() + perdida);
                        paisRcx.get(j).getDepartamento().get(k).setSumaPerdida(paisRcx.get(j).getDepartamento().get(k).getSumaPerdida() + perdida);
                        paisRcx.get(j).setSumaPerdida(paisRcx.get(j).getSumaPerdida() + perdida);

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setSumaRobo(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getSumaRobo() + robo);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setSumaRobo(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getSumaRobo() + robo);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setSumaRobo(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getSumaRobo() + robo);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setSumaRobo(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getSumaRobo() + robo);
                        paisRcx.get(j).getDepartamento().get(k).setSumaRobo(paisRcx.get(j).getDepartamento().get(k).getSumaRobo() + robo);
                        paisRcx.get(j).setSumaRobo(paisRcx.get(j).getSumaRobo() + robo);

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setSumaIncursionViolenta(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getSumaIncursionViolenta() + incursionViolenta);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setSumaIncursionViolenta(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getSumaIncursionViolenta() + incursionViolenta);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setSumaIncursionViolenta(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getSumaIncursionViolenta() + incursionViolenta);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setSumaIncursionViolenta(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getSumaIncursionViolenta() + incursionViolenta);
                        paisRcx.get(j).getDepartamento().get(k).setSumaIncursionViolenta(paisRcx.get(j).getDepartamento().get(k).getSumaIncursionViolenta() + incursionViolenta);
                        paisRcx.get(j).setSumaIncursionViolenta(paisRcx.get(j).getSumaIncursionViolenta() + incursionViolenta);

                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).setSumaFallaImpresion(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().get(p).getSumaFallaImpresion() + fallaImpresion);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).setSumaFallaImpresion(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getSumaFallaImpresion() + fallaImpresion);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).setSumaFallaImpresion(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getSumaFallaImpresion() + fallaImpresion);
                        paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).setSumaFallaImpresion(paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getSumaFallaImpresion() + fallaImpresion);
                        paisRcx.get(j).getDepartamento().get(k).setSumaFallaImpresion(paisRcx.get(j).getDepartamento().get(k).getSumaFallaImpresion() + fallaImpresion);
                        paisRcx.get(j).setSumaFallaImpresion(paisRcx.get(j).getSumaFallaImpresion() + fallaImpresion);
                    }
                }
            }

            Iterator<TipoRegistroRcx> recorrer = paisRcx.get(j).getDepartamento().get(k).getMunicipio().get(l).getTipoOficina().get(n).getOficina().get(o).getTipoRegistro().iterator();
            while (recorrer.hasNext()) {
                TipoRegistroRcx elemento = recorrer.next();
                if (elemento.getPeriodo().isEmpty()) {
                    recorrer.remove();
                }
            }
        }

        this.oficinasReporte = new ArrayList<OficinaRcx>();
        for (i = 0; i < this.paisRcx.size(); i++) {
            for (j = 0; j < paisRcx.get(i).getDepartamento().size(); j++) {
                for (k = 0; k < paisRcx.get(i).getDepartamento().get(j).getMunicipio().size(); k++) {
                    for (l = 0; l < paisRcx.get(i).getDepartamento().get(j).getMunicipio().get(k).getTipoOficina().size(); l++) {
                        for (n = 0; n < paisRcx.get(i).getDepartamento().get(j).getMunicipio().get(k).getTipoOficina().get(l).getOficina().size(); n++) {
                            this.oficinasReporte.add(paisRcx.get(i).getDepartamento().get(j).getMunicipio().get(k).getTipoOficina().get(l).getOficina().get(n));
                        }
                    }
                }
            }
        }

    }

    /*
     * Consulta un valor para el reporte de acuerdo a los criterios seleccionados
     */
    private Integer consultarProducccion(String intervalo, String tabla, String estado, String codOficina) {
        String consulta;
        Query query;
        BigInteger valor;
        List<String> codEstados = new ArrayList<String>();
        codEstados = Arrays.asList(estado.split(","));
        String[] periodo = intervalo.split(",");
        consulta = "SELECT sum(e.numRegistros) FROM " + tabla + " e "
                + "WHERE e.codOficina.codOficina = :codOficina "
                + "AND e.anual=:ano "
                + "AND e.mes=:mes "
                + "AND e.estado.codEstados IN(:estado)";
        query = em.createQuery(consulta);
        query.setParameter("estado", codEstados);
        query.setParameter("ano", periodo[0]);
        query.setParameter("mes", periodo[1]);
        query.setParameter("codOficina", codOficina);
        try {
            valor = (BigInteger) query.getSingleResult();

        } catch (NoResultException nre) {
            valor = new BigInteger("0");
        }
        if (valor == null) {
            valor = new BigInteger("0");
        }

        return valor.intValue();
    }

    /*
     * Consulta un valor para el reporte de acuerdo a los criterios seleccionados
     */
    private Integer consultarAnulados(String intervalo, String tabla, String motivo, String codOficina) {
        String consulta;
        Query query;
        BigInteger valor;
        List<Character> codMotivos = new ArrayList<Character>();
        for (int i = 0; i < motivo.length(); i++) {
            codMotivos.add(motivo.charAt(i));
        }
        String[] periodo = intervalo.split(",");
        consulta = "SELECT sum(((e.valorFinal - e.valorInicial)+1)) FROM RangoSerialesAnulados e "
                + "WHERE e.codOficina.codOficina = :codOficina "
                + "AND e.tipoRegistro = :tipoRegistro "
                + "AND YEAR(e.fechaYHoraGrabacion)=:ano "
                + "AND MONTH(e.fechaYHoraGrabacion)=:mes "
                + "AND e.motivoAnulacion.codMotivoAnulacionSerial IN(:motivo)";
        query = em.createQuery(consulta);
        query.setParameter("tipoRegistro", tabla);
        query.setParameter("motivo", codMotivos);
        query.setParameter("ano", Integer.parseInt(periodo[0]));
        query.setParameter("mes", Integer.parseInt(periodo[1]));
        query.setParameter("codOficina", codOficina);
        try {
            valor = (BigInteger) query.getSingleResult();
        } catch (NoResultException nre) {
            valor = new BigInteger("0");
        }
        if (valor == null) {
            valor = new BigInteger("0");
        }
        return valor.intValue();
    }

    /**
     * Genera el reporte en el formato seleccionado.
     */
    public void exportarReporte(Integer formato) {

        String reporte = "EstadisticoRcx.jasper";
        String subreport = "";;
        try {
            Map parametros = new HashMap();

            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            ServletContext servletContext = (ServletContext) externalContext.getContext();
            subreport = servletContext.getRealPath("/rpt/EstadisticoRcxPeriodo.jasper");
            parametros.put("SUBRPT_PERIODO", subreport);

            subreport = servletContext.getRealPath("/rpt/EstadisticoRcxRegistro.jasper");
            parametros.put("SUBRPT_TIPORCX", subreport);

            subreport = servletContext.getRealPath("/rpt/EstadisticoRcxOficina.jasper");
            parametros.put("SUBRPT_OFICINA", subreport);

            subreport = servletContext.getRealPath("/rpt/EstadisticoRcxTipoOficina.jasper");
            parametros.put("SUBRPT_TIPOOFICINA", subreport);

            subreport = servletContext.getRealPath("/rpt/EstadisticoRcxMunicipio.jasper");
            parametros.put("SUBRPT_MUNICIPIO", subreport);

            subreport = servletContext.getRealPath("/rpt/EstadisticoRcxDepartamento.jasper");
            parametros.put("SUBRPT_DEPARTAMENTO", subreport);

            parametros.put("fechaInicial", this.fechaInicio);
            parametros.put("fechaFinal", this.fechaFinal);
            if (this.tipoRegistro == 0) {
                parametros.put("tipo", this.mensajes.getString("estrcx.label.todos"));
            }
            if (this.tipoRegistro == 1) {
                parametros.put("tipo", this.mensajes.getString("estrcx.label.rcd"));
            }
            if (this.tipoRegistro == 2) {
                parametros.put("tipo", this.mensajes.getString("estrcx.label.rcm"));
            }
            if (this.tipoRegistro == 3) {
                parametros.put("tipo", this.mensajes.getString("estrcx.label.rcn"));
            }


            Exporter exporter = new Exporter(reporte, parametros,
                    this.paisRcx, "EstadisticoRcx");

            if (formato == 1) {
                exporter.exportarAPDF();
            } else {
                exporter.exportarAExcel();
            }
            FacesContext.getCurrentInstance().responseComplete();

        } catch (Exception ex) {

            Logger.getLogger(EstadisticoProduccionRCX.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Método que se encarga convertir las opciones de mes y año en fechas en
     * formato apropiado para el sistema.
     */
    public void formarFecha() {
        Calendar calendarInicio = Calendar.getInstance();
        Calendar calendarFin = Calendar.getInstance();

        calendarInicio.set(Calendar.DAY_OF_MONTH, 1);
        calendarInicio.set(Calendar.MONTH, this.getMes(this.mesInicio));
        calendarInicio.set(Calendar.YEAR, this.anoInicio);


        calendarFin.set(Calendar.DAY_OF_MONTH, 1);
        calendarFin.set(Calendar.MONTH, this.getMes(this.mesFin));
        calendarFin.set(Calendar.YEAR, this.anoFin);
        calendarFin.set(Calendar.DAY_OF_MONTH, calendarFin.getActualMaximum(Calendar.DAY_OF_MONTH));


        this.fechaInicio = calendarInicio.getTime();
        this.fechaFinal = calendarFin.getTime();

    }

    /**
     * Convierte el nombre del mes a número para trabajar de manera adecuada con
     * este.
     *
     * @param mes mes a convertir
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
     * Obtiene los meses del año de tal manera que genera una lista hasta el mes
     * actual.
     *
     * @return Lista con los meses hasta el actual.
     */
    private List getListaMeses(int ano) {

        Calendar calendario = Calendar.getInstance();
        int mesActual = calendario.get(Calendar.MONTH);
        ArrayList<String> meses = new ArrayList<String>();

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
     * Controlador del evento que se genera cuando se selecciona un año
     * diferente en la lista de años para el período inicial.
     *
     * @param event Evento generado por la lista de años inicial.
     */
    public void cambiarAnoInicial(ValueChangeEvent event) {

        this.anoInicio = (Integer) (event.getNewValue());
        this.mesesInicio = this.getListaMeses(this.anoInicio);
    }

    /**
     * Controlador del evento que se genera cuando se selecciona un año
     * diferente en la lista de años para el período Final.
     *
     * @param event Evento generado por la lista de años Final.
     */
    public void cambiarAnoFinal(ValueChangeEvent event) {

        this.anoFin = (Integer) (event.getNewValue());
        this.mesesFinal = this.getListaMeses(this.anoFin);
    }

    /**
     * Este método se encarga de verificar que las fechas esten dentro de un
     * perido no mayor a seis meses.
     *
     * @param inicio Fecha en la cual inicial el período a validar
     * @param final Fecha en la cual termina el período a validar
     * @return validación del período.
     */
    private int validarFecha(Date inicio, Date fin) {
        return UtilidadesFecha.getInstacia().validarFecha(inicio, fin, 6);


    }

    /**
     * Método que se encarga de cargar los países a mostrar al usuario
     */
    private boolean cargarPaises() {
        JpaGenericController<Pais> dao =
                new JpaGenericController<Pais>(Pais.class);

        List<Pais> countries = dao.findQuery("Pais.findAll", null);
        if (countries
                != null && !countries.isEmpty()) {
            this.paises.add(this.SELECCIONE);
            for (Pais p : countries) {
                this.paises.add(p.getDescripcion());
            }
        }
        return this.paises
                != null && !this.paises.isEmpty();
    }

    /**
     * Método que se encarga de actualizar la lista de Departamentos de acuerdo
     * al departamento seleccionado.
     *
     * @param event Evento producido cuando el usuario selecciona una opción del
     * menú.
     */
    public void actualizarDepartamento(ValueChangeEvent event) {
        this.paisSeleccionado = (String) (event.getNewValue());

        JpaGenericController<Pais> dao = new JpaGenericController<Pais>(Pais.class);
        List<Pais> paiss = dao.findQuery("Pais.findByDescripcion", new String[]{"descripcion"}, this.paisSeleccionado);

        if (paiss != null && !paiss.isEmpty()) {
            Pais p = paiss.get(0);
            JpaGenericController<Depto> daoDepto =
                    new JpaGenericController<Depto>(Depto.class);
            this.departamentos = new ArrayList<Depto>();


            List<Depto> deptos;
            if (p.getTieneDpto()) {
                deptos = daoDepto.findQuery("Depto.findByColombia", null);
            } else {
                deptos = daoDepto.findQuery("Depto.findByExterior", null);
            }
            if (deptos != null && !deptos.isEmpty()) {
                this.departamentos.addAll(deptos);

                if (this.departamentos != null && !this.departamentos.isEmpty()) {
                    this.mostrarDepartamentos = Boolean.TRUE;
                    this.mostrarMunicipios = Boolean.FALSE;
                }
            }
        }

    }

    /**
     * Método que se encarga de actualizar la lista de municipios de acuerdo al
     * departamento seleccionado.
     *
     * @param event Evento producido cuando el usuario selecciona una opción del
     * menú.
     */
    public void actualizarMunicipios(ValueChangeEvent event) {
        this.departamentoSeleccionado = (Depto) (event.getNewValue());
        /**
         * Se verifica que haya seleccionado un departamento.
         */
        if (this.departamentoSeleccionado != null) {

            Depto departamento = this.departamentoSeleccionado;
            JpaGenericController<Mpio> daoMunicipio =
                    new JpaGenericController<Mpio>(Mpio.class);
            JpaGenericController<Pais> paisDao =
                    new JpaGenericController<Pais>(Pais.class);

            List<Pais> p = paisDao.findQuery("Pais.findByDescripcion",
                    new String[]{"descripcion"}, this.paisSeleccionado);
            Pais pais = null;
            if (p != null && !p.isEmpty()) {
                pais = p.get(0);
            }
            /**
             * Se consultan los municipios asociados al departamento
             * seleccionado.
             */
            List<Mpio> mpios = daoMunicipio.findQuery("Mpio.findByPaisDepto",
                    new String[]{"pais", "depto"}, p, departamento);

            if (mpios != null && !mpios.isEmpty()) {
                this.municipios = new ArrayList<String>();
                this.municipios.add(this.SELECCIONE);
                this.mostrarMunicipios = Boolean.TRUE;
                for (Mpio municipio : mpios) {
                    this.municipios.add(municipio.getDescripcion());
                }
                this.municipioSeleccionado = this.SELECCIONE;

            } else {
                super.addMessage("mensajes", AbstractCtrl.MENSAJES_GLOBALES,
                        "reporterd.esadisticocotejo.noMunicipios", FacesMessage.SEVERITY_INFO);
            }
        } /**
         * Si el departamento tiene la etiqueta SELECCIONE.
         */
        else {
            this.mostrarMunicipios = Boolean.FALSE;
        }
    }

    /**
     * Getter de variable de clase del estado del proceso
     */
    public String getProceso() {
        return proceso;
    }

    /**
     * Setter de variable de clase del estado del proceso
     *
     * @param proceso Estado del proceso
     */
    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    /**
     * Getter de variable de clase de lista de meses
     */
    public List<String> getMesesInicio() {
        return mesesInicio;
    }

    /**
     * Setter de variable de clase de lista de meses
     *
     * @param mesesInicio variable de clase de lista de meses
     */
    public void setMesesInicio(List<String> mesesInicio) {
        this.mesesInicio = mesesInicio;
    }

    /**
     * Getter de variable de clase de lista de meses
     */
    public List<String> getMesesFinal() {
        return mesesFinal;
    }

    /**
     * Setter de variable de clase de lista de meses
     *
     * @param mesesFinal Lista de meses
     */
    public void setMesesFinal(List<String> mesesFinal) {
        this.mesesFinal = mesesFinal;
    }

    /**
     * Getter de variable de clase de lista de años
     */
    public List<Integer> getAnosInicio() {
        return anosInicio;
    }

    /**
     * Setter de variable de clase de lista de años
     *
     * @param anosInicio lista de años
     */
    public void setAnosInicio(List<Integer> anosInicio) {
        this.anosInicio = anosInicio;
    }

    /**
     * Getter de variable de clase de lista de años
     */
    public List<Integer> getAnosFinal() {
        return anosFinal;
    }

    /**
     * Setter de variable de clase de lista de años
     *
     * @param anosFinal Lista de años
     */
    public void setAnosFinal(List<Integer> anosFinal) {
        this.anosFinal = anosFinal;
    }

    /**
     * Getter de variable de clase de mes de inicio de filtro
     */
    public String getMesInicio() {
        return mesInicio;
    }

    /**
     * Setter de variable de clase de mes de inicio de filtro
     *
     * @param mesInicio Mes de inicio de filtro
     */
    public void setMesInicio(String mesInicio) {
        this.mesInicio = mesInicio;
    }

    /**
     * Getter de variable de clase de año de inicio de filtro
     */
    public int getAnoInicio() {
        return anoInicio;
    }

    /**
     * Setter de variable de clase de año de inicio de filtro
     *
     * @param anoInicio Ano de inicio de filtro
     */
    public void setAnoInicio(int anoInicio) {
        this.anoInicio = anoInicio;
    }

    /**
     * Getter de variable de clase de mes de fin de filtro
     */
    public String getMesFin() {
        return mesFin;
    }

    /**
     * Setter de variable de clase de mes de fin de filtro
     *
     * @param mesFin Mes de fin de filtro
     */
    public void setMesFin(String mesFin) {
        this.mesFin = mesFin;
    }

    /**
     * Getter de variable de clase de año de fin de filtro
     */
    public int getAnoFin() {
        return anoFin;
    }

    /**
     * Setter de variable de clase de año de fin de filtro
     *
     * @param anoFin Año de fin de filtro
     */
    public void setAnoFin(int anoFin) {
        this.anoFin = anoFin;
    }

    /**
     * Getter de variable de clase de fecha de inicio de filtro
     */
    public Date getFechaInicio() {
        return fechaInicio;
    }

    /**
     * Setter de variable de clase de fecha de inicio de filtro
     *
     * @param fechaInicio Fecha de inicio de filtro
     */
    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    /**
     * Getter de variable de clase de fecha final de filtro
     */
    public Date getFechaFinal() {
        return fechaFinal;
    }

    /**
     * Setter de variable de clase de fecha final de filtro
     *
     * @param fechaFinal Fecha final de filtro
     */
    public void setFechaFinal(Date fechaFinal) {
        this.fechaFinal = fechaFinal;
    }

    /**
     * Getter de variable de clase para desactivar los criterios de selección
     */
    public Boolean getDesactivarCriterio() {
        return desactivarCriterio;
    }

    /**
     * Setter de variable de clase para desactivar los criterios de selección
     *
     * @param desactivarCriterio variable para desactivar los criterios de
     * selección
     */
    public void setDesactivarCriterio(Boolean desactivarCriterio) {
        this.desactivarCriterio = desactivarCriterio;
    }

    /**
     * Getter de variable de clase de tipo de registro para mostrar
     */
    public Integer getTipoRegistro() {
        return tipoRegistro;
    }

    /**
     * Setter de variable de clase de tipo de registro para mostrar
     *
     * @param tipoRegistro variable tipo de registro para mostrar
     */
    public void setTipoRegistro(Integer tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    /**
     * Getter de variable de clase de mensajes del sistema
     */
    public ResourceBundle getMensajes() {
        return mensajes;
    }

    /**
     * Setter de variable de clase de mensajes del sistema
     *
     * @param mensajes variable de mensajes del sistema
     */
    public void setMensajes(ResourceBundle mensajes) {
        this.mensajes = mensajes;
    }

    /**
     * Getter de variable de clase con información del usuario
     */
    public SgrUsuario getUsuario() {
        return usuario;
    }

    /**
     * Setter de variable de clase con información del usuario
     *
     * @param usuario variable con información del usuario
     */
    public void setUsuario(SgrUsuario usuario) {
        this.usuario = usuario;
    }

    /**
     * Getter de variable de clase que indica el nivel central
     */
    public Boolean getNivelCentral() {
        return nivelCentral;
    }

    /**
     * Setter de variable de clase que indica el nivel central
     *
     * @param nivelCentral variable que indica el nivel central
     */
    public void setNivelCentral(Boolean nivelCentral) {
        this.nivelCentral = nivelCentral;
    }

    /**
     * Getter de variable de clase de lista de países
     */
    public List<String> getPaises() {
        return paises;
    }

    /**
     * Setter de variable de clase de lista de países
     *
     * @param paises variable de de lista de países
     */
    public void setPaises(List<String> paises) {
        this.paises = paises;
    }

    /**
     * Getter de variable de clase de lista de departamentos
     */
    public List<Depto> getDepartamentos() {
        return departamentos;
    }

    /**
     * Setter de variable de clase de lista de departamentos
     *
     * @param departamentos variable de lista de departamentos
     */
    public void setDepartamentos(List<Depto> departamentos) {
        this.departamentos = departamentos;
    }

    /**
     * Getter de variable de clase de lista de municipios
     */
    public List<String> getMunicipios() {
        return municipios;
    }

    /**
     * Setter de variable de clase de lista de municipios
     *
     * @param municipios variable de lista de municipios
     */
    public void setMunicipios(List<String> municipios) {
        this.municipios = municipios;
    }

    /**
     * Getter de variable de clase de departamento seleccionado
     */
    public Depto getDepartamentoSeleccionado() {
        return departamentoSeleccionado;
    }

    /**
     * Setter de variable de clase de departamento seleccionado
     *
     * @param departamentoSeleccionado variable de departamento seleccionado
     */
    public void setDepartamentoSeleccionado(Depto departamentoSeleccionado) {
        this.departamentoSeleccionado = departamentoSeleccionado;
    }

    /**
     * Getter de variable de clase de país seleccionado
     */
    public String getPaisSeleccionado() {
        return paisSeleccionado;
    }

    /**
     * Setter de variable de clase de país seleccionado
     *
     * @param paisSeleccionado variable de país seleccionado
     */
    public void setPaisSeleccionado(String paisSeleccionado) {
        this.paisSeleccionado = paisSeleccionado;
    }

    /**
     * Getter de variable de clase de municipio seleccionado
     */
    public String getMunicipioSeleccionado() {
        return municipioSeleccionado;
    }

    /**
     * Setter de variable de clase de municipio seleccionado
     *
     * @param municipioSeleccionado variable de municipio seleccionado
     */
    public void setMunicipioSeleccionado(String municipioSeleccionado) {
        this.municipioSeleccionado = municipioSeleccionado;
    }

    /**
     * Getter de variable de clase para mostrar municipios
     */
    public boolean isMostrarMunicipios() {
        return mostrarMunicipios;
    }

    /**
     * Setter de variable de clase para mostrar municipios
     *
     * @param mostrarMunicipios variable para mostrar municipios
     */
    public void setMostrarMunicipios(boolean mostrarMunicipios) {
        this.mostrarMunicipios = mostrarMunicipios;
    }

    /**
     * Getter de variable de clase para mostrar departamentos
     */
    public boolean isMostrarDepartamentos() {
        return mostrarDepartamentos;
    }

    /**
     * Setter de variable de clase para mostrar departamentos
     *
     * @param mostrarDepartamentos variable para mostrar departamentos
     */
    public void setMostrarDepartamentos(boolean mostrarDepartamentos) {
        this.mostrarDepartamentos = mostrarDepartamentos;
    }

    /**
     * Getter de variable de clase para mostrar país
     */
    public boolean isMostrarPais() {
        return mostrarPais;
    }

    /**
     * Setter de variable de clase para mostrar país
     *
     * @param mostrarPais variable para mostrar país
     */
    public void setMostrarPais(boolean mostrarPais) {
        this.mostrarPais = mostrarPais;
    }

    /**
     * Getter de variable de clase de lista de oficinas disponibles
     */
    public List<Oficina> getOficinasDisponibles() {
        return oficinasDisponibles;
    }

    /**
     * Setter de variable de clase de lista de oficinas disponibles
     *
     * @param oficinasDisponibles variable de lista de oficinas disponibles
     */
    public void setOficinasDisponibles(List<Oficina> oficinasDisponibles) {
        this.oficinasDisponibles = oficinasDisponibles;
    }

    /**
     * Getter de variable de clase de lista de oficinas seleccionadas
     */
    public List<Oficina> getOficinasSelecionadas() {
        return oficinasSelecionadas;
    }

    /**
     * Setter de variable de clase de lista de oficinas seleccionadas
     *
     * @param oficinasSelecionadas variable de oficinas seleccionadas
     */
    public void setOficinasSelecionadas(List<Oficina> oficinasSelecionadas) {

        Boolean existe;
        this.oficinasSelecionadas = oficinasSelecionadas;

        for (int i = 0; i < this.oficinasGuardadas.size(); i++) {
            existe = false;
            for (int j = 0; j < this.oficinasFiltradas.size(); j++) {
                if (this.oficinasGuardadas.get(i).getCodOficina().equals(this.oficinasFiltradas.get(j).getCodOficina())) {
                    existe = true;
                    break;
                }
            }
            if (existe == false) {
                this.oficinasSelecionadas.add(this.oficinasGuardadas.get(i));
            }

        }

        this.oficinasGuardadas.clear();
        for (int i = 0; i < this.oficinasSelecionadas.size(); i++) {
            this.oficinasGuardadas.add(this.oficinasSelecionadas.get(i));
        }
    }

    /**
     * Getter de variable de clase para mostrar oficinas
     */
    public Boolean getMostrarOficinas() {
        return mostrarOficinas;
    }

    /**
     * Setter de variable de clase para mostrar oficinas
     *
     * @param mostrarOficinas variable para mostrar oficinas
     */
    public void setMostrarOficinas(Boolean mostrarOficinas) {
        this.mostrarOficinas = mostrarOficinas;
    }

    /**
     * Getter de variable de clase de oficinas filtradas
     */
    public List<Oficina> getOficinasFiltradas() {
        return oficinasFiltradas;
    }

    /**
     * Setter de variable de clase de oficinas filtradas
     *
     * @param oficinasFiltradas variable de oficinas filtradas
     */
    public void setOficinasFiltradas(List<Oficina> oficinasFiltradas) {
        this.oficinasFiltradas = oficinasFiltradas;
    }

    /**
     * Getter de variable de clase de país de Rcx
     */
    public List<PaisRcx> getPaisRcx() {
        return paisRcx;
    }

    /**
     * Setter de variable de clase de país de Rcx
     *
     * @param paisRcx variable de país de Rcx
     */
    public void setPaisRcx(List<PaisRcx> paisRcx) {
        this.paisRcx = paisRcx;
    }

    /**
     * Getter de variable de oficinas para mostrar en reporte
     */
    public List<OficinaRcx> getOficinasReporte() {
        return oficinasReporte;
    }

    /**
     * Setter de variable de oficinas para mostrar en reporte
     *
     * @param oficinasReporte variable para mostrar en reporte
     */
    public void setOficinasReporte(List<OficinaRcx> oficinasReporte) {
        this.oficinasReporte = oficinasReporte;
    }

    /**
     * Getter de variable para mostrar detalle de registros
     */
    public OficinaRcx getOficinaDetalle() {
        return oficinaDetalle;
    }

    /**
     * Setter de variable para mostrar detalle de registros
     *
     * @param oficinaDetalle variable para mostrar detalle de registros
     */
    public void setOficinaDetalle(OficinaRcx oficinaDetalle) {
        this.oficinaDetalle = oficinaDetalle;
    }

    /**
     * Getter de variable para filtro de oficinas en el reporte
     */
    public List<OficinaRcx> getOficinasReporteFiltradas() {
        return oficinasReporteFiltradas;
    }

    /**
     * Setter de variable para filtro de oficinas en el reporte
     *
     * @param oficinasReporteFiltradas variable para filtro de oficinas en el
     * reporte
     */
    public void setOficinasReporteFiltradas(List<OficinaRcx> oficinasReporteFiltradas) {
        this.oficinasReporteFiltradas = oficinasReporteFiltradas;
    }
}
