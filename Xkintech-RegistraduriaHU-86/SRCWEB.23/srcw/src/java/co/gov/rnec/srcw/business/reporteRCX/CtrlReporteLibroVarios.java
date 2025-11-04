/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporteRCX;

import co.gov.rnec.srcw.business.reporte.Exporter;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.HijoLegitimadoParser;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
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
import javax.persistence.Query;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_LISTA_NULA;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;

/**
 * Clase para administrar los procesos de generación del reporte de libro de
 * varios
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se añaden los métodos: null {@link #buscarSircRcmInWebService(java.lang.String, java.util.Date) buscarSircRcmInWebService}
 * {@link #buscarSircRcnInWebService(java.lang.String, java.util.Date) buscarSircRcnInWebService}
 * {@link #buscarSircRcnNipInWebService(java.lang.String, java.util.Date) buscarSircRcnNipInWebService}
 * para realizar la integración con el webservice</li>
 * </ul>
 * <p>José Polo - 2017-11-08.</p>
 * 
 * <p>Modificación:</p>
 * <ul>
 * <li>Se cambia el tipo del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se añade la constante {@link #TIPO_GRUPO_ADMINISTRADOR_CENTRAL TIPO_GRUPO_ADMINISTRADOR_CENTRAL}</li>
 * </ul>
 * <p>José Polo - 29/10/2018</p>
 * 
 *
 * @author Leonardo Herrera Rojas - 22-08-2016
 */
@ManagedBean
@ViewScoped
public class CtrlReporteLibroVarios extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(CtrlReporteLibroVarios.class.getName());
    //Variable para definir el estado del proceso
    private String proceso;

    //usuario conectado
    private SgrUsuario usuario;
    private Oficina oficina;
    private Boolean administrador;

    //Oficinas del usuario
    private List<String> oficinaUsuario;

    //varisbles generales del proceso
    private String consulta;
    private Query query;

    //Tipo de consulta
    private String tipoConsulta;

    //Periodo de consulta
    private List<String> mesesInicio;
    private List<Integer> anosInicio;
    private String mesInicio;
    private int anoInicio;
    private Date fechaInicio;
    private Date fechaFin;
    private final String[] mesesArray = {"Enero", "Febrero", "Marzo", "Abril", "Mayo",
        "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};

    private List<LibroVarios> listaLibros;

    private List<Oficina> listaOficinas;
    private Oficina oficinasSel;

    private String serial;
    private Date fechaInscripcion;
    private String nombre1;
    private String nombre2;
    private String apellido1;
    private String apellido2;
    private List<Sexo> listaSexo;
    private Sexo sexo;
    private Date fechaActo;

    //Tipo de registro para la consulta
    private String tipoRegistro;

    //Tipo de busqueda en la base de datos
    private boolean buscaPorSerial = true;

    private List<ReporteLibroVariosDatos> listaReporte;
    private Integer totalRegistros = 0;
    //constantes
    private final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");
    private final String TIPO_REGISTRO_MATRIMONIO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");
    private final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    /**
     * Id para Administrador Central en la tabla SIRCANI.SGR_PERFIL
     */
    private final String TIPO_GRUPO_ADMINISTRADOR_CENTRAL = PropertyGetter.getConfigProperty("TIPO_GRUPO_ADMINISTRADOR_CENTRAL");

    //Inicial los JPA
    private JpaGenericController<Rcn> jpaRcn;
    private JpaGenericController<Rcd> jpaRcd;
    private JpaGenericController<Rcm> jpaRcm;

    private SircGenericController<SircRCD> jpaSircRcd;
    private SircGenericController<SircRCM> jpaSircRcm;
    private SircGenericController<SircRCNNuip> jpaSircRCNNuip;
    private SircGenericController<SircRCNNip> jpaSircRCNNip;

    Exporter exporter;

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     * 
     * <p>
     * Modificacion</p>
     * <ul>
     * <li>La informacion del usuario ahora se obtiene desde la sesion</li>
     * <li>Ahora se valida el perfil y no el grupo</li>
     * </ul>
     *
     * <p>
     * Jose Polo - 29/10/2018</p>
     * 
     */
    @PostConstruct
    public void init() {

        jpaRcn = new JpaGenericController<>(Rcn.class);
        jpaRcd = new JpaGenericController<>(Rcd.class);
        jpaRcm = new JpaGenericController<>(Rcm.class);

        //Obtener información del usuario
        usuario = (SgrUsuario) super.getFromSession("usuario");
        oficina = usuario.getIdOficina();

        /*jpaSircRcd = new SircGenericController<SircRCD>(SircRCD.class, oficina, usuario.getLogin());
        jpaSircRcm = new SircGenericController<SircRCM>(SircRCM.class, oficina, usuario.getLogin());
        jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, oficina, usuario.getLogin());
        jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, oficina, usuario.getLogin());*/

        //oficinas del usuario
        EntityManager em = jpaRcn.getEntityManager();
        oficinaUsuario = new ArrayList<String>();
        String perfil = super.getPerfil(usuario);
        if (perfil.equals(TIPO_GRUPO_ADMINISTRADOR_CENTRAL)) {
            consulta = "SELECT codOficina FROM Oficina  WHERE codOficinaAutoriza = :oficina";
            query = em.createQuery(consulta);
            query.setParameter("oficina", oficina.getCodOficina());

            oficinaUsuario = new ArrayList<>();
            oficinaUsuario = (List<String>) query.getResultList();
            oficinaUsuario.add(oficina.getCodOficina());
            administrador = false;
        } else {
            oficinaUsuario.add(oficina.getCodOficina());
            administrador = true;
        }

        tipoConsulta = "0";
        this.proceso = "VL-1";

    }

    /**
     * Determinar el formulario que se debe cargar dependiendo si el usuario
     * hace búsqueda por periodo o por registro
     *
     * Leonardo Herrera Rojas - 22-08-2016
     */
    public void validarTipoConsulta() {
        //si la consulta es por periodo
        if (tipoConsulta.equals("0")) {
            iniciarConsultaPeriodo();
        } else {
            //si el tipo de consulta es por serial y NAFS
            //PRESENTAR FORMULARIO PARA CRITERIOS
            buscaPorSerial = true;
            JpaGenericController<Sexo> jpaSexo = new JpaGenericController<Sexo>(Sexo.class);
            listaSexo = jpaSexo.findQuery("Sexo.findAll", null);
            this.proceso = "VL-4";
        }
    }

    /**
     * Establecer los datos por defecto de mes y año para consulta por periodo
     *
     * Leonardo Herrera Rojas - 22-08-2016
     *
     */
    public void iniciarConsultaPeriodo() {
        Calendar calendar = Calendar.getInstance();
        int anoDefault = calendar.get(Calendar.YEAR);
        this.mesesInicio = this.getListaMeses(anoDefault);

        this.anosInicio = new ArrayList<Integer>();

        int anoInicial = anoDefault - 2;
        int anoActual = Calendar.getInstance().get(Calendar.YEAR);

        for (int a = anoInicial; a <= anoActual; a++) {
            this.anosInicio.add(a);
        }

        //ordeno los años de manera descendentes. 
        Collections.sort(this.anosInicio, Collections.reverseOrder());
        this.proceso = "VL-2";

    }

    /**
     * Determinar las fechas inicial y final del mes sobre el que se hace la
     * consulta
     *
     * Leonardo Herrera Rojas - 22-08-2016
     */
    public void validarPeriodoConsulta() {
        //Hallar la fecha inical y final de la consulta
        Calendar calendarInicio = Calendar.getInstance();
        Calendar calendarFin = Calendar.getInstance();

        calendarInicio.set(Calendar.DAY_OF_MONTH, 1);
        calendarInicio.set(Calendar.MONTH, this.getMes(this.mesInicio));
        calendarInicio.set(Calendar.YEAR, this.anoInicio);
        calendarInicio.set(Calendar.HOUR_OF_DAY, 0);
        calendarInicio.set(Calendar.MINUTE, 0);
        calendarInicio.set(Calendar.SECOND, 0);

        calendarFin.set(Calendar.DAY_OF_MONTH, 1);
        calendarFin.set(Calendar.MONTH, this.getMes(this.mesInicio));
        calendarFin.set(Calendar.YEAR, this.anoInicio);
        calendarFin.set(Calendar.DAY_OF_MONTH, calendarFin.getActualMaximum(Calendar.DAY_OF_MONTH));
        calendarFin.set(Calendar.HOUR_OF_DAY, 23);
        calendarFin.set(Calendar.MINUTE, 59);
        calendarFin.set(Calendar.SECOND, 59);

        this.fechaInicio = calendarInicio.getTime();
        this.fechaFin = calendarFin.getTime();

        JpaGenericController<LibroVarios> jpaLibro = new JpaGenericController<LibroVarios>(LibroVarios.class);

        if (administrador) {
            listaLibros = jpaLibro.findQuery("LibroVarios.findByPeriodo", new String[]{"fechaInicio", "fechaFin"}, fechaInicio, fechaFin);
            if (listaLibros.isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "replib.error.sinlibros", FacesMessage.SEVERITY_ERROR);
                return;
            }
        } else {
            oficinasSel = oficina;
            listaLibros = jpaLibro.findQuery("LibroVarios.findByPeriodoInOficina", new String[]{"fechaInicio", "fechaFin", "oficina"}, fechaInicio, fechaFin, oficinaUsuario);
            if (listaLibros.isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "replib.error.sinlibrosofi", FacesMessage.SEVERITY_ERROR, oficina.getCodOficina(), oficina.getDescripcion());
                return;
            }
        }

        listaOficinas = new ArrayList<Oficina>();

        if (administrador) {
            for (LibroVarios libro : listaLibros) {
                Boolean existe = false;
                for (int i = 0; i < listaOficinas.size(); i++) {
                    if (libro.getOficinaExpide().getCodOficina().equals(listaOficinas.get(i).getCodOficina())) {
                        existe = true;
                        break;
                    }
                }
                if (!existe) {
                    listaOficinas.add(libro.getOficinaExpide());
                }
            }
            //Presenar lista de oficinas
            this.proceso = "VL-3";
        } else {
            reportePorPeriodo();
        }

    }

    /**
     * Permitir al administrador del nivel central filtrar la oficina por la
     * cual desea hacer la búsqueda.
     *
     * Leonardo Herrera Rojas - 23-08-2016
     */
    public void validarSeleccionOficina() {
        if (oficinasSel == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "replib.error.sinoficina", FacesMessage.SEVERITY_ERROR);
            return;
        }

        validarPeriodoConsulta();

        //Borrar el registro de los seleccionados
        Iterator<LibroVarios> recorrer = listaLibros.iterator();
        while (recorrer.hasNext()) {
            LibroVarios elemento = recorrer.next();
            if (!elemento.getOficinaExpide().getCodOficina().equals(oficinasSel.getCodOficina())) {
                recorrer.remove();
            }
        }

        if (listaLibros.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "replib.error.sinlibrosofi", FacesMessage.SEVERITY_ERROR, oficinasSel.getCodOficina(), oficinasSel.getDescripcion());
            return;
        }

        reportePorPeriodo();
    }

    /**
     * <p>Buscar las inscripciones del libro de varios en el periodo y oficina
     * seleccionados
     * <br>
     * Leonardo Herrera Rojas - 23-08-2016
     * </p>
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas
     * del sircRCM</li>
     * </ul>
     * <p>José Polo - 2017-09-19.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     */
    public void reportePorPeriodo() {
        this.listaReporte = new ArrayList<ReporteLibroVariosDatos>();
        for (LibroVarios libro : listaLibros) {
            //crear un nuevo detalle en elregistro
            ReporteLibroVariosDatos linea = new ReporteLibroVariosDatos();
            linea.setConsecutivo(libro.getNumLibro());
            linea.setActo(libro.getIdActo().getDescripcion().toUpperCase());
            linea.setFechaExp(DateOperations.getFechaFormateada(libro.getFechaGrabacion(), "dd/MM/yyyy"));
            linea.setClaseDoc(libro.getClaseDocReg());
            linea.setNumDoc(libro.getNumDocReg());
            linea.setFecDoc(DateOperations.getFechaFormateada(libro.getFecDocReg(), "dd/MM/yyyy"));
            linea.setInfAdi(libro.getDescBeneficiarios());
            linea.setOficina(libro.getOficinaRcx().getDescripcion());

            if (libro.getTipoRcx().equals(TIPO_REGISTRO_DEFUNCION)) {
                linea.setTipoRcx(TIPO_REGISTRO_DEFUNCION);
                Rcd rcd = null;
                SircRCD sircRcd = null;
                if (libro.getIdRcx() != null && libro.getIdRcx() > (int) 0) {
                    rcd = jpaRcd.find(libro.getIdRcx());
                    if (rcd == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "reglib.error.sinrcx", FacesMessage.SEVERITY_ERROR, libro.getTipoRcx(), libro.getIdRcx());
                        return;
                    }
                    if (rcd.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"))) {
                        sircRcd = jpaSircRcd.find("SircRCD.findBySerialAndFechaInscripcion", new String[]{"serial", "fechaInscripcion"}, getSerialSIRC(rcd.getSerial()), rcd.getFechaInscripcion());
                    }
                } else {
                    sircRcd = jpaSircRcd.find("SircRCD.findBySerialAndFechaInscripcion", new String[]{"serial", "fechaInscripcion"}, getSerialSIRC(libro.getSerial()), libro.getFechaInscripcion());
                    if (sircRcd == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "reglib.error.sinsirc", FacesMessage.SEVERITY_ERROR, libro.getTipoRcx(), libro.getSerial(), DateOperations.getFechaFormateada(libro.getFechaInscripcion(), "dd/MM/yyyy"));
                        return;
                    }
                }

                if (rcd != null || sircRcd != null) {
                    if (sircRcd != null) {
                        linea.setPriApe(sircRcd.getApellido1Fallecido());
                        linea.setSegApe(sircRcd.getApellido2Fallecido());
                        String nombre = sircRcd.getNombre1Fallecido() + " ";
                        nombre += sircRcd.getNombre2Fallecido() != null ? sircRcd.getNombre2Fallecido() : "";
                        linea.setNombres(nombre);
                        String numDoc = sircRcd.getClaseDocIdentidadFallecido() != null ? sircRcd.getClaseDocIdentidadFallecido().replaceAll("SI", "") + " " : "";
                        numDoc += sircRcd.getNumDocIdentidadFallecido() != null ? sircRcd.getNumDocIdentidadFallecido() : "";
                        linea.setIdentif(numDoc);
                        linea.setSerial(sircRcd.getSerial());
                        linea.setFechaInsc(DateOperations.getFechaFormateada(sircRcd.getFechaInscripcion(), "dd/MM/yyyy"));
                    } else if (rcd != null) {
                        linea.setPriApe(rcd.getApellido1Fallecido());
                        linea.setSegApe(rcd.getApellido2Fallecido());
                        String nombre = rcd.getNombre1Fallecido() + " ";
                        nombre += rcd.getNombre2Fallecido() != null ? rcd.getNombre2Fallecido() : "";
                        linea.setNombres(nombre);
                        String numDoc = rcd.getClaseDocIdentidadFallecido() != null ? rcd.getClaseDocIdentidadFallecido().getClaseDoc().replaceAll("SI", "") + " " : "";
                        numDoc += rcd.getNumDocIdentidadFallecido() != null ? rcd.getNumDocIdentidadFallecido() : "";
                        linea.setIdentif(numDoc);
                        linea.setSerial(rcd.getSerial());
                        linea.setFechaInsc(DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "dd/MM/yyyy"));

                    }
                    listaReporte.add(linea);
                    totalRegistros++;
                }
            }

            if (libro.getTipoRcx().equals(TIPO_REGISTRO_MATRIMONIO)) {
                linea.setTipoRcx(TIPO_REGISTRO_MATRIMONIO);
                Rcm rcm = null;
                SircRCM sircRcm = null;
                if (libro.getIdRcx() != null && libro.getIdRcx() > (int) 0) {
                    rcm = jpaRcm.find(libro.getIdRcx());
                    if (rcm == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "reglib.error.sinrcx", FacesMessage.SEVERITY_ERROR, libro.getTipoRcx(), libro.getIdRcx());
                        return;
                    }
                    if (rcm.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"))) {
                        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                            sircRcm = jpaSircRcm.find("SircRCM.findBySerialAndFecha", new String[]{"serial", "fechaInscripcion"},
                                    getSerialSIRC(rcm.getSerial()), rcm.getFechaInscripcion());
                        } else {
                            sircRcm = buscarSircRcmInWebService(rcm.getSerial(), rcm.getFechaInscripcion());
                        }
                    }

                } else {
                    if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                        sircRcm = jpaSircRcm.find("SircRCM.findBySerialAndFecha", new String[]{"serial", "fechaInscripcion"},
                                getSerialSIRC(libro.getSerial()), libro.getFechaInscripcion());
                    } else {
                        sircRcm = buscarSircRcmInWebService(libro.getSerial(), libro.getFechaInscripcion());
                    }
                    if (sircRcm == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "reglib.error.sinsirc", FacesMessage.SEVERITY_ERROR, libro.getTipoRcx(), libro.getSerial(), DateOperations.getFechaFormateada(libro.getFechaInscripcion(), "dd/MM/yyyy"));
                        return;
                    }

                }

                if (rcm != null || sircRcm != null) {
                    if (sircRcm != null) {
                        linea.setSerial(sircRcm.getSerial());
                        linea.setFechaInsc(DateOperations.getFechaFormateada(sircRcm.getFechaInscripcion(), "dd/MM/yyyy"));
                        if ((libro.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_RECO_HIJOS_NATURALES"))
                                || libro.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_LEGITIMACIONES")))) {

                            List<HijoLegitimo> listaHijoLegitimo = new ArrayList<HijoLegitimo>();

                            try {
                                HijoLegitimo hijo1 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados1());
                                if (hijo1 != null) {
                                    listaHijoLegitimo.add(hijo1);
                                }
                                HijoLegitimo hijo2 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados2());
                                if (hijo2 != null) {
                                    listaHijoLegitimo.add(hijo2);
                                }
                                HijoLegitimo hijo3 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados3());
                                if (hijo3 != null) {
                                    listaHijoLegitimo.add(hijo3);
                                }
                                HijoLegitimo hijo4 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados4());
                                if (hijo4 != null) {
                                    listaHijoLegitimo.add(hijo4);
                                }
                                HijoLegitimo hijo5 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados5());
                                if (hijo5 != null) {
                                    listaHijoLegitimo.add(hijo5);
                                }
                                HijoLegitimo hijo6 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados6());
                                if (hijo6 != null) {
                                    listaHijoLegitimo.add(hijo6);
                                }
                                HijoLegitimo hijo7 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados7());
                                if (hijo7 != null) {
                                    listaHijoLegitimo.add(hijo7);
                                }
                                HijoLegitimo hijo8 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados8());
                                if (hijo8 != null) {
                                    listaHijoLegitimo.add(hijo8);
                                }
                            } catch (Exception e) {
                                listaHijoLegitimo.clear();
                            }

                            //Actualizar los nombres de los afectados
                            if (!listaHijoLegitimo.isEmpty()) {
                                Boolean primero = true;
                                for (HijoLegitimo hijoLegitimo : listaHijoLegitimo) {
                                    if (primero) {
                                        primero = false;
                                    } else {
                                        linea = new ReporteLibroVariosDatos();
                                    }
                                    linea.setPriApe(hijoLegitimo.getPrimerApellido());
                                    linea.setSegApe(hijoLegitimo.getSegundoApellido());
                                    String nombre = hijoLegitimo.getPrimerNombre() + " ";
                                    nombre += hijoLegitimo.getSegundoNombre() != null ? hijoLegitimo.getSegundoNombre() : "";
                                    linea.setNombres(nombre);
                                    String numDoc = hijoLegitimo.getClaseDocIdentidadInscrito() != null ? hijoLegitimo.getClaseDocIdentidadInscrito().getClaseDoc().replaceAll("SI", "") + " " : "";
                                    numDoc += hijoLegitimo.getNumeroDocIdentidadInscrito() != null ? hijoLegitimo.getNumeroDocIdentidadInscrito() : "";
                                    linea.setIdentif(numDoc);
                                    listaReporte.add(linea);
                                }
                            } else {
                                listaReporte.add(linea);
                            }
                        } else {
                            listaReporte.add(linea);
                        }
                    } else if (rcm != null) {
                        linea.setSerial(rcm.getSerial());
                        linea.setFechaInsc(DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "dd/MM/yyyy"));

                        if ((libro.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_RECO_HIJOS_NATURALES"))
                                || libro.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_LEGITIMACIONES")))) {
                            List<HijoLegitimo> listaHijoLegitimo = new ArrayList<HijoLegitimo>();
                            listaHijoLegitimo = rcm.getHijosLegitimos();

                            //Actualizar los nombres de los afectados
                            if (!listaHijoLegitimo.isEmpty()) {
                                Boolean primero = true;
                                for (HijoLegitimo hijoLegitimo : listaHijoLegitimo) {
                                    if (primero) {
                                        primero = false;
                                    } else {
                                        linea = new ReporteLibroVariosDatos();
                                    }
                                    linea.setPriApe(hijoLegitimo.getPrimerApellido());
                                    linea.setSegApe(hijoLegitimo.getSegundoApellido());
                                    String nombre = hijoLegitimo.getPrimerNombre() + " ";
                                    nombre += hijoLegitimo.getSegundoNombre() != null ? hijoLegitimo.getSegundoNombre() : "";
                                    linea.setNombres(nombre);
                                    String numDoc = hijoLegitimo.getClaseDocIdentidadInscrito() != null ? hijoLegitimo.getClaseDocIdentidadInscrito().getClaseDoc().replaceAll("SI", "") + " " : "";
                                    numDoc += hijoLegitimo.getNumeroDocIdentidadInscrito() != null ? hijoLegitimo.getNumeroDocIdentidadInscrito() : "";
                                    linea.setIdentif(numDoc);
                                    listaReporte.add(linea);
                                }
                            } else {
                                listaReporte.add(linea);
                            }
                        } else {
                            listaReporte.add(linea);
                        }
                    }
                    totalRegistros++;
                }
            }

            if (libro.getTipoRcx().equals(TIPO_REGISTRO_NACIMIENTO)) {
                linea.setTipoRcx(TIPO_REGISTRO_NACIMIENTO);
                Rcn rcn = null;
                SircRCNNuip sircRcnNuip = null;
                SircRCNNip sircRcnNip = null;
                if (libro.getIdRcx() != null && libro.getIdRcx() > (int) 0) {
                    rcn = jpaRcn.find(libro.getIdRcx());
                    if (rcn == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "reglib.error.sinrcx", FacesMessage.SEVERITY_ERROR, libro.getTipoRcx(), libro.getIdRcx());
                        return;
                    }
                    if (rcn.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"))) {
                        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                            sircRcnNuip = jpaSircRCNNuip.find("SircRCNNuip.findBySerialAndFechaInscripcion", new String[]{"serial", "fechaInscripcion"},
                                    getSerialSIRC(rcn.getSerial()), rcn.getFechaInscripcion());
                        } else {
                            sircRcnNuip = buscarSircRcnInWebService(rcn.getSerial(), rcn.getFechaInscripcion());
                        }
                        if (sircRcnNuip == null) {
                            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                                sircRcnNip = jpaSircRCNNip.find("SircRCNNip.findBySerialAndFechaInscripcion", new String[]{"serial", "fechaInscripcion"},
                                        getSerialSIRC(rcn.getSerial()), rcn.getFechaInscripcion());
                            } else {
                                sircRcnNip = buscarSircRcnNipInWebService(rcn.getSerial(), rcn.getFechaInscripcion());
                            }
                        }
                    }
                } else {
                    if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                        sircRcnNuip = jpaSircRCNNuip.find("SircRCNNuip.findBySerialAndFechaInscripcion", new String[]{"serial", "fechaInscripcion"},
                                getSerialSIRC(libro.getSerial()), libro.getFechaInscripcion());
                    } else {
                        sircRcnNuip = buscarSircRcnInWebService(libro.getSerial(), libro.getFechaInscripcion());
                    }
                    if (sircRcnNuip == null) {
                        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                            sircRcnNip = jpaSircRCNNip.find("SircRCNNip.findBySerialAndFechaInscripcion", new String[]{"serial", "fechaInscripcion"},
                                    getSerialSIRC(libro.getSerial()), libro.getFechaInscripcion());
                        } else {
                            sircRcnNip = buscarSircRcnNipInWebService(libro.getSerial(), libro.getFechaInscripcion());
                        }
                    }
                    if (sircRcnNuip == null && sircRcnNip == null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "reglib.error.sinsirc", FacesMessage.SEVERITY_ERROR, libro.getTipoRcx(), libro.getSerial(), DateOperations.getFechaFormateada(libro.getFechaInscripcion(), "dd/MM/yyyy"));
                        return;
                    }
                }

                if (rcn != null || sircRcnNuip != null || sircRcnNip != null) {
                    if (sircRcnNuip != null) {
                        linea.setPriApe(sircRcnNuip.getApellido1());
                        linea.setSegApe(sircRcnNuip.getApellido2());
                        String nombre = sircRcnNuip.getNombre1() + " ";
                        nombre += sircRcnNuip.getNombre2() != null ? sircRcnNuip.getNombre2() : "";
                        linea.setNombres(nombre);
                        String numDoc = sircRcnNuip.getClaseDoc() != null ? sircRcnNuip.getClaseDoc().replaceAll("SI", "") + " " : "";
                        numDoc += sircRcnNuip.getNUIPNumerico() != null ? sircRcnNuip.getNUIPNumerico() : "";
                        linea.setIdentif(numDoc);
                        linea.setSerial(sircRcnNuip.getSerial());
                        linea.setFechaInsc(DateOperations.getFechaFormateada(sircRcnNuip.getFechaInscripcion(), "dd/MM/yyyy"));
                    } else if (sircRcnNip != null) {
                        linea.setPriApe(sircRcnNip.getApellido1());
                        linea.setSegApe(sircRcnNip.getApellido2());
                        String nombre = sircRcnNip.getNombre1() + " ";
                        nombre += sircRcnNip.getNombre2() != null ? sircRcnNip.getNombre2() : "";
                        linea.setNombres(nombre);
                        String numDoc = sircRcnNip.getClaseDoc() != null ? sircRcnNip.getClaseDoc().replaceAll("SI", "") + " " : "";
                        numDoc += sircRcnNip.getNip() != null ? sircRcnNip.getNip() : "";
                        linea.setIdentif(numDoc);
                        linea.setSerial(sircRcnNip.getSerial());
                        linea.setFechaInsc(DateOperations.getFechaFormateada(sircRcnNip.getFechaInscripcion(), "dd/MM/yyyy"));
                    } else if (rcn != null) {
                        linea.setPriApe(rcn.getPrimerApellidoInscrito());
                        linea.setSegApe(rcn.getSegundoApellidoInscrito());
                        String nombre = rcn.getPrimerNombreInscrito() + " ";
                        nombre += rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() : "";
                        linea.setNombres(nombre);
                        String numDoc = rcn.getClaseDocIdentidadInscrito() != null ? rcn.getClaseDocIdentidadInscrito().getClaseDoc().replaceAll("SI", "") + " " : "";
                        numDoc += rcn.getNumeroDocIdentidadInscrito() != null ? rcn.getNumeroDocIdentidadInscrito() : "";
                        linea.setIdentif(numDoc);
                        linea.setSerial(rcn.getSerial());
                        linea.setFechaInsc(DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "dd/MM/yyyy"));
                    }
                    listaReporte.add(linea);
                    totalRegistros++;
                }
            }
        }

        visualizarPDF();
        this.proceso = "VL-5";
    }

    /**
     * Obtener una vista previa del reporte en formato PDF
     *
     * Leonardo Herrera Rojas - 24-08-2016
     */
    public void visualizarPDF() {
        String reporte = "ReporteLibroVarios.jasper";
        try {
            Map parametros = new HashMap();

            if (tipoConsulta.equals("0")) {
                parametros.put("OFICINA", oficinasSel.getDescripcion());

                JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
                Mpio m = daoMpio.find("Mpio.findByLugar",
                        new String[]{"pais", "depto", "mpio"},
                        this.oficinasSel.getPais(),
                        this.oficinasSel.getDepto(),
                        this.oficinasSel.getMpio());
                oficinasSel.setMpioDescripcion(m != null ? m.getDescripcion() : "");

                parametros.put("MUNICIPIO", oficinasSel.getPais().getDescripcion() + " -  " + oficinasSel.getDepto().getDescripcion() + " - " + oficinasSel.getMpioDescripcion());
                parametros.put("CODIGO", oficinasSel.getCodOficina());
                parametros.put("ANO", String.valueOf(anoInicio));
                parametros.put("MES", String.valueOf(mesInicio));

            } else if (buscaPorSerial) {
                parametros.put("TIPO_RCX", tipoRegistro);
                parametros.put("SERIAL", serial);
                parametros.put("FECHA_INSC", DateOperations.getFechaFormateada(fechaInscripcion, "dd/MM/YYYY"));
            } else {
                parametros.put("TIPO_RCX", tipoRegistro);
                parametros.put("NOMBRE", nombre1 + " " + nombre2 + " " + apellido1 + " " + apellido2);
                parametros.put("FECHA_ACTO", DateOperations.getFechaFormateada(fechaActo, "dd/MM/YYYY"));
                parametros.put("SEXO", sexo.getDescripcion());
            }

            parametros.put("TOTAL_REG", String.valueOf(totalRegistros));
            parametros.put("ANO_EMI", DateOperations.getFechaFormateada(new Date(), "YYYY"));
            parametros.put("MES_EMI", DateOperations.getFechaFormateada(new Date(), "MM"));
            parametros.put("DIA_EMI", DateOperations.getFechaFormateada(new Date(), "dd"));
            parametros.put("TIPO_CONSULTA", tipoConsulta);

            /*ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            ServletContext servletContext = (ServletContext) externalContext.getContext();
            String reportPath = servletContext.getRealPath("/rpt/" + reporte);
            
            JasperPrint jasperPrint = JasperFillManager.fillReport(reportPath, parametros,
                    new JRBeanCollectionDataSource(this.listaReporte));
             */
            exporter = new Exporter(reporte, parametros,
                    listaReporte, "ReporteLibroVarios");

            exporter.visualizarPDF();

        } catch (Exception ex) {

            Logger.getLogger(CtrlReporteLibroVarios.class.getName()).log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "replib.error.general", FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Exportar el reporte en formato PDF o Excel según la selección del usuario
     * *
     *
     * @param modoExportar Modo de generar el archivo 1 = PDF, 2 = Excel
     *
     * Leonardo Herrera Rojas - 25-08-2016
     */
    public void exportar(Integer modoExportar) {
        if (modoExportar <= 0) {
            exporter.exportarAPDF();
        } else {
            exporter.exportarAExcel();
        }
        FacesContext.getCurrentInstance().responseComplete();
    }

    /**
     * Efectuar la consulta de inscripción en el libro de varios a partir de los
     * datos del registro (serial y Fecha o NAFS)
     *
     * Leonardo Herrera Rojas - 26-08-2016
     */
    public void reportePorRegistro() {

        if (tipoRegistro.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.notipo", FacesMessage.SEVERITY_ERROR);
            return;
        }

        if (buscaPorSerial) {
            if (serial.isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "libvar.error.sinserial", FacesMessage.SEVERITY_ERROR);
                return;
            }

        } else {

            if (apellido1.isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "libvar.error.sinapellido1", FacesMessage.SEVERITY_ERROR);
                return;
            }

            if (nombre1.isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "libvar.error.sinnombre1", FacesMessage.SEVERITY_ERROR);
                return;
            }

            if (fechaActo == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "libvar.error.sinfechaact", FacesMessage.SEVERITY_ERROR);
                return;
            }

            if (sexo == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "libvar.error.sinsexo", FacesMessage.SEVERITY_ERROR);
                return;
            }

            apellido1 = apellido1.toUpperCase();
            nombre1 = nombre1.toUpperCase();

            apellido2 = apellido2.isEmpty() ? apellido2.toUpperCase() : apellido2;
            nombre2 = nombre2.isEmpty() ? nombre2.toUpperCase() : nombre2;

        }

        this.listaReporte = new ArrayList<ReporteLibroVariosDatos>();

        if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
            consultarRCD();
        }

        if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
            consultarRCM();
        }

        if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
            consultarRCN();
        }

        if (listaReporte.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "replib.error.sinlibrosnafs", FacesMessage.SEVERITY_ERROR);
            return;
        }

        visualizarPDF();
        this.proceso = "VL-5";
    }

    /**
     * <p>Efectuar consulta por los datos del registro en los registro de defunción
     * <br>
     * Leonardo Herrera Rojas - 27-08-2016</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas
     * del sircRC</li>
     * </ul>
     * <p>José Polo - 2017-09-19.</p>
     */
    public void consultarRCD() {
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
        EntityManager em = jpaRcd.getEntityManager();

        consulta = "SELECT r FROM Rcd r WHERE 1 = 1 ";

        if (buscaPorSerial) {
            if (!serial.isEmpty()) {
                consulta += " AND r.serial = :serial";
            }

            if (fechaInscripcion != null) {
                consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
            }
        } else {
            consulta += " AND r.apellido1Fallecido = :apellido1"
                    + " AND r.nombre1Fallecido = :nombre1"
                    + " AND r.fechaDefuncion = :fechaActo"
                    + " AND r.sexo.codSexo = :sexo";

            if (!nombre2.isEmpty()) {
                consulta += " AND r.nombre2Fallecido = :nombre2";
            }

            if (!apellido2.isEmpty()) {
                consulta += " AND r.apellido2Fallecido = :apellido2";
            }
        }

        query = em.createQuery(consulta);

        if (buscaPorSerial) {
            if (!serial.isEmpty()) {
                query.setParameter("serial", serial);
            }

            if (fechaInscripcion != null) {
                query.setParameter("fechaInscripcion", fechaInscripcion);
            }
        } else {
            query.setParameter("apellido1", apellido1);
            query.setParameter("nombre1", nombre1);
            query.setParameter("fechaActo", fechaActo);
            query.setParameter("sexo", sexo.getCodSexo());
            if (!nombre2.isEmpty()) {
                query.setParameter("nombre2", nombre2);
            }

            if (!apellido2.isEmpty()) {
                query.setParameter("apellido2", apellido2);
            }
        }

        List<Rcd> listaRcd = (List<Rcd>) query.getResultList();

        for (Rcd rcd : listaRcd) {
            JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<LibroVarios>(LibroVarios.class);
            List<LibroVarios> listalibros = jpaLibroVarios.findQuery("LibroVarios.findByTipoRcxIdRcx", new String[]{"tipoRcx", "idRcx"}, TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD());
            for (LibroVarios libro : listalibros) {
                ReporteLibroVariosDatos linea = new ReporteLibroVariosDatos();
                linea.setConsecutivo(libro.getNumLibro());
                linea.setActo(libro.getIdActo().getDescripcion().toUpperCase());
                linea.setFechaExp(DateOperations.getFechaFormateada(libro.getFechaGrabacion(), "dd/MM/yyyy"));
                linea.setClaseDoc(libro.getClaseDocReg());
                linea.setNumDoc(libro.getNumDocReg());
                linea.setFecDoc(DateOperations.getFechaFormateada(libro.getFecDocReg(), "dd/MM/yyyy"));
                linea.setInfAdi(libro.getDescBeneficiarios());
                linea.setOficina(libro.getOficinaRcx().getDescripcion());
                linea.setTipoRcx(TIPO_REGISTRO_DEFUNCION);

                linea.setPriApe(rcd.getApellido1Fallecido());
                linea.setSegApe(rcd.getApellido2Fallecido());
                String nombre = rcd.getNombre1Fallecido() + " ";
                nombre += rcd.getNombre2Fallecido() != null ? rcd.getNombre2Fallecido() : "";
                linea.setNombres(nombre);
                String numDoc = rcd.getClaseDocIdentidadFallecido() != null ? rcd.getClaseDocIdentidadFallecido().getClaseDoc().replaceAll("SI", "") + " " : "";
                numDoc += rcd.getNumDocIdentidadFallecido() != null ? rcd.getNumDocIdentidadFallecido() : "";
                linea.setIdentif(numDoc);
                linea.setSerial(rcd.getSerial());
                linea.setFechaInsc(DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "dd/MM/yyyy"));
                listaReporte.add(linea);
                totalRegistros++;
            }
        }

        List<SircRCD> listaSircRCD = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCD> jpaSircRCD = new SircGenericController<SircRCD>(SircRCD.class, oficina, usuario.getLogin());
            em = jpaSircRCD.getEntityManager();

            consulta = "SELECT r FROM SircRCD r WHERE 1 = 1 ";

            if (buscaPorSerial) {
                if (!serial.isEmpty()) {
                    consulta += " AND r.serial = :serial";
                }

                if (fechaInscripcion != null) {
                    consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
                }
            } else {
                consulta += " AND r.apellido1Fallecido = :apellido1"
                        + " AND r.nombre1Fallecido = :nombre1"
                        + " AND r.fechaDefuncion = :fechaActo"
                        + " AND r.sexo = :sexo";

                if (!nombre2.isEmpty()) {
                    consulta += " AND r.nombre2Fallecido = :nombre2";
                }

                if (!apellido2.isEmpty()) {
                    consulta += " AND r.apellido2Fallecido = :apellido2";
                }
            }

            query = em.createQuery(consulta);

            if (buscaPorSerial) {
                if (!serial.isEmpty()) {
                    query.setParameter("serial", getSerialSIRC(serial));
                }

                if (fechaInscripcion != null) {
                    query.setParameter("fechaInscripcion", fechaInscripcion);
                }
            } else {
                query.setParameter("apellido1", apellido1);
                query.setParameter("nombre1", nombre1);
                query.setParameter("fechaActo", fechaActo);
                query.setParameter("sexo", sexo.getCodSexo());
                if (!nombre2.isEmpty()) {
                    query.setParameter("nombre2", nombre2);
                }

                if (!apellido2.isEmpty()) {
                    query.setParameter("apellido2", apellido2);
                }
            }

            listaSircRCD = (List<SircRCD>) query.getResultList();
        } else {
            try {
                if (buscaPorSerial) {
                    listaSircRCD = ConsultarWebServiceRCD.buscarSerialSircRCD(serial, fechaActo);
                } else {
                    listaSircRCD = ConsultarWebServiceRCD.buscarSircRCDNAF(apellido1, apellido2, nombre1, nombre2, sexo.getCodSexo().toString(),
                            fechaActo);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (listaSircRCD != null) {
            for (SircRCD sircRcd : listaSircRCD) {
                //ver si el registro esta en RCx
                Boolean existe = false;
                for (ReporteLibroVariosDatos reporte : listaReporte) {
                    if (reporte.getTipoRcx().equals(TIPO_REGISTRO_DEFUNCION) && reporte.getSerial() != null && sircRcd.getSerial() != null) {
                        if (getSerialSIRC(reporte.getSerial()).equals(sircRcd.getSerial())
                                && DateOperations.getFechaFormateada(sircRcd.getFechaInscripcion(), "dd/MM/yyyy").equals(reporte.getFechaInsc())) {
                            reporte.setPriApe(sircRcd.getApellido1Fallecido());
                            reporte.setSegApe(sircRcd.getApellido2Fallecido());
                            String nombre = sircRcd.getNombre1Fallecido() + " ";
                            nombre += sircRcd.getNombre2Fallecido() != null ? sircRcd.getNombre2Fallecido() : "";
                            reporte.setNombres(nombre);
                            String numDoc = sircRcd.getClaseDocIdentidadFallecido() != null ? sircRcd.getClaseDocIdentidadFallecido().replaceAll("SI", "") + " " : "";
                            numDoc += sircRcd.getNumDocIdentidadFallecido() != null ? sircRcd.getNumDocIdentidadFallecido() : "";
                            reporte.setIdentif(numDoc);
                            existe = true;
                            break;
                        }
                    }
                }

                if (!existe) {
                    JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<LibroVarios>(LibroVarios.class);
                    List<LibroVarios> listalibros = jpaLibroVarios.findQuery("LibroVarios.findByTipoRcxFechaSerial", new String[]{"tipoRcx", "serial", "fechaInsc"}, TIPO_REGISTRO_DEFUNCION, sircRcd.getSerial(), sircRcd.getFechaInscripcion());
                    for (LibroVarios libro : listalibros) {
                        ReporteLibroVariosDatos linea = new ReporteLibroVariosDatos();
                        linea.setConsecutivo(libro.getNumLibro());
                        linea.setActo(libro.getIdActo().getDescripcion().toUpperCase());
                        linea.setFechaExp(DateOperations.getFechaFormateada(libro.getFechaGrabacion(), "dd/MM/yyyy"));
                        linea.setClaseDoc(libro.getClaseDocReg());
                        linea.setNumDoc(libro.getNumDocReg());
                        linea.setFecDoc(DateOperations.getFechaFormateada(libro.getFecDocReg(), "dd/MM/yyyy"));
                        linea.setInfAdi(libro.getDescBeneficiarios());
                        linea.setOficina(libro.getOficinaRcx().getDescripcion());
                        linea.setTipoRcx(TIPO_REGISTRO_DEFUNCION);

                        linea.setPriApe(sircRcd.getApellido1Fallecido());
                        linea.setSegApe(sircRcd.getApellido2Fallecido());
                        String nombre = sircRcd.getNombre1Fallecido() + " ";
                        nombre += sircRcd.getNombre2Fallecido() != null ? sircRcd.getNombre2Fallecido() : "";
                        linea.setNombres(nombre);
                        String numDoc = sircRcd.getClaseDocIdentidadFallecido() != null ? sircRcd.getClaseDocIdentidadFallecido().replaceAll("SI", "") + " " : "";
                        numDoc += sircRcd.getNumDocIdentidadFallecido() != null ? sircRcd.getNumDocIdentidadFallecido() : "";
                        linea.setIdentif(numDoc);
                        linea.setSerial(sircRcd.getSerial());
                        linea.setFechaInsc(DateOperations.getFechaFormateada(sircRcd.getFechaInscripcion(), "dd/MM/yyyy"));
                        listaReporte.add(linea);
                        totalRegistros++;
                    }
                }
            }
        }
    }

    /**
     * <p>Efectuar consulta por los datos del registro en los registro de
     * matrimonio
     * <br>
     * Leonardo Herrera Rojas - 27-08-2016
     * </p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas
     * del sircRCM</li>
     * </ul>
     * <p>José Polo - 2017-09-19.</p>
     */
    public void consultarRCM() {
        JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
        EntityManager em = jpaRcm.getEntityManager();

        consulta = "SELECT r FROM Rcm r WHERE 1 = 1 ";

        if (buscaPorSerial) {
            if (!serial.isEmpty()) {
                consulta += " AND r.serial = :serial";
            }

            if (fechaInscripcion != null) {
                consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
            }
        } else {

            consulta += " AND r.fechaCelebracionMatrimonio = :fechaActo";

            consulta += " AND ((r.primerApellidoContrayente = :apellido1"
                    + " AND r.primerNombreContrayente = :nombre1";

            if (!apellido2.isEmpty()) {
                consulta += " AND r.segundoApellidoContrayente = :apellido2";
            }

            if (!nombre2.isEmpty()) {
                consulta += " AND r.segundoNombreContrayente = :nombre2";
            }

            consulta += ") OR (";

            consulta += "r.primerApellidoDeLaContrayente = :apellido1"
                    + " AND r.primerNombreDeLaContrayente = :nombre1";

            if (!apellido2.isEmpty()) {
                consulta += " AND r.segundoApellidoDeLaContrayente = :apellido2";
            }

            if (!nombre2.isEmpty()) {
                consulta += " AND r.segundoNombreDeLaContrayente = :nombre2";
            }

            consulta += "))";

        }

        query = em.createQuery(consulta);

        if (buscaPorSerial) {
            if (!serial.isEmpty()) {
                query.setParameter("serial", serial);
            }

            if (fechaInscripcion != null) {
                query.setParameter("fechaInscripcion", fechaInscripcion);
            }
        } else {
            query.setParameter("apellido1", apellido1);
            query.setParameter("nombre1", nombre1);
            query.setParameter("fechaActo", fechaActo);
            if (!nombre2.isEmpty()) {
                query.setParameter("nombre2", nombre2);
            }

            if (!apellido2.isEmpty()) {
                query.setParameter("apellido2", apellido2);
            }
        }

        List<Rcm> listaRcm = (List<Rcm>) query.getResultList();

        for (Rcm rcm : listaRcm) {
            JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<LibroVarios>(LibroVarios.class);
            List<LibroVarios> listalibros = jpaLibroVarios.findQuery("LibroVarios.findByTipoRcxIdRcx", new String[]{"tipoRcx", "idRcx"}, TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM());
            for (LibroVarios libro : listalibros) {
                ReporteLibroVariosDatos linea = new ReporteLibroVariosDatos();
                linea.setConsecutivo(libro.getNumLibro());
                linea.setActo(libro.getIdActo().getDescripcion().toUpperCase());
                linea.setFechaExp(DateOperations.getFechaFormateada(libro.getFechaGrabacion(), "dd/MM/yyyy"));
                linea.setClaseDoc(libro.getClaseDocReg());
                linea.setNumDoc(libro.getNumDocReg());
                linea.setFecDoc(DateOperations.getFechaFormateada(libro.getFecDocReg(), "dd/MM/yyyy"));
                linea.setInfAdi(libro.getDescBeneficiarios());
                linea.setOficina(libro.getOficinaRcx().getDescripcion());
                linea.setTipoRcx(TIPO_REGISTRO_MATRIMONIO);

                linea.setSerial(rcm.getSerial());
                linea.setFechaInsc(DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "dd/MM/yyyy"));

                if ((libro.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_RECO_HIJOS_NATURALES"))
                        || libro.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_LEGITIMACIONES")))) {
                    List<HijoLegitimo> listaHijoLegitimo = new ArrayList<HijoLegitimo>();
                    listaHijoLegitimo = rcm.getHijosLegitimos();

                    //Actualizar los nombres de los afectados
                    if (!listaHijoLegitimo.isEmpty()) {
                        Boolean primero = true;
                        for (HijoLegitimo hijoLegitimo : listaHijoLegitimo) {
                            if (primero) {
                                primero = false;
                            } else {
                                linea = new ReporteLibroVariosDatos();
                            }
                            linea.setPriApe(hijoLegitimo.getPrimerApellido());
                            linea.setSegApe(hijoLegitimo.getSegundoApellido());
                            String nombre = hijoLegitimo.getPrimerNombre() + " ";
                            nombre += hijoLegitimo.getSegundoNombre() != null ? hijoLegitimo.getSegundoNombre() : "";
                            linea.setNombres(nombre);
                            String numDoc = hijoLegitimo.getClaseDocIdentidadInscrito() != null ? hijoLegitimo.getClaseDocIdentidadInscrito().getClaseDoc().replaceAll("SI", "") + " " : "";
                            numDoc += hijoLegitimo.getNumeroDocIdentidadInscrito() != null ? hijoLegitimo.getNumeroDocIdentidadInscrito() : "";
                            linea.setIdentif(numDoc);
                            listaReporte.add(linea);
                        }
                    } else {
                        listaReporte.add(linea);
                    }
                } else {
                    listaReporte.add(linea);
                }
                totalRegistros++;
            }
        }

        List<SircRCM> listaSircRCM = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            SircGenericController<SircRCM> jpaSircRCM = new SircGenericController<SircRCM>(SircRCM.class, oficina, usuario.getLogin());
            em = jpaSircRCM.getEntityManager();

            consulta = "SELECT r FROM SircRCM r WHERE 1 = 1 ";

            if (buscaPorSerial) {
                if (!serial.isEmpty()) {
                    consulta += " AND r.serial = :serial";
                }

                if (fechaInscripcion != null) {
                    consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
                }
            } else {
                consulta += " AND r.fechaCelebracionMatrimonio = :fechaActo";

                consulta += " AND ((r.primerApellidoContrayente = :apellido1"
                        + " AND r.primerNombreContrayente = :nombre1";

                if (!apellido2.isEmpty()) {
                    consulta += " AND r.segundoApellidoContrayente = :apellido2";
                }

                if (!nombre2.isEmpty()) {
                    consulta += " AND r.segundoNombreContrayente = :nombre2";
                }

                consulta += ") OR (";

                consulta += " r.primerApellidoDeLaContrayente = :apellido1"
                        + " AND r.primerNombreDeLaContrayente = :nombre1";

                if (!apellido2.isEmpty()) {
                    consulta += " AND r.segundoApellidoDeLaContrayente = :apellido2";
                }

                if (!nombre2.isEmpty()) {
                    consulta += " AND r.segundoNombreDeLaContrayente = :nombre2";
                }

                consulta += "))";
            }

            query = em.createQuery(consulta);

            if (buscaPorSerial) {
                if (!serial.isEmpty()) {
                    query.setParameter("serial", getSerialSIRC(serial));
                }

                if (fechaInscripcion != null) {
                    query.setParameter("fechaInscripcion", fechaInscripcion);
                }
            } else {
                query.setParameter("apellido1", apellido1);
                query.setParameter("nombre1", nombre1);
                query.setParameter("fechaActo", fechaActo);
                if (!nombre2.isEmpty()) {
                    query.setParameter("nombre2", nombre2);
                }

                if (!apellido2.isEmpty()) {
                    query.setParameter("apellido2", apellido2);
                }
            }

            listaSircRCM = (List<SircRCM>) query.getResultList();

        } else {
            try {
                if (buscaPorSerial) {

                    listaSircRCM = ConsultarWebServiceRCM.buscarSerialSircRCM(getSerialSIRC(serial), fechaInscripcion);

                } else {
                    listaSircRCM = ConsultarWebServiceRCM.buscarNAFSircRCM(apellido1, apellido2,
                            nombre1, nombre2, fechaActo);
                }

            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (listaSircRCM != null) {
            for (SircRCM sircRcm : listaSircRCM) {

                //ver si el registro esta en RCx
                Boolean existe = false;
                for (ReporteLibroVariosDatos reporte : listaReporte) {
                    if (reporte.getTipoRcx().equals(TIPO_REGISTRO_MATRIMONIO) && reporte.getSerial() != null && sircRcm.getSerial() != null) {
                        if (getSerialSIRC(reporte.getSerial()).equals(sircRcm.getSerial())
                                && DateOperations.getFechaFormateada(sircRcm.getFechaInscripcion(), "dd/MM/yyyy").equals(reporte.getFechaInsc())) {
                            existe = true;
                            break;
                        }
                    }
                }

                if (!existe) {
                    JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<LibroVarios>(LibroVarios.class);
                    List<LibroVarios> listalibros = jpaLibroVarios.findQuery("LibroVarios.findByTipoRcxFechaSerial", new String[]{"tipoRcx", "serial", "fechaInsc"}, TIPO_REGISTRO_MATRIMONIO, sircRcm.getSerial(), sircRcm.getFechaInscripcion());
                    for (LibroVarios libro : listalibros) {
                        ReporteLibroVariosDatos linea = new ReporteLibroVariosDatos();
                        linea.setConsecutivo(libro.getNumLibro());
                        linea.setActo(libro.getIdActo().getDescripcion().toUpperCase());
                        linea.setFechaExp(DateOperations.getFechaFormateada(libro.getFechaGrabacion(), "dd/MM/yyyy"));
                        linea.setClaseDoc(libro.getClaseDocReg());
                        linea.setNumDoc(libro.getNumDocReg());
                        linea.setFecDoc(DateOperations.getFechaFormateada(libro.getFecDocReg(), "dd/MM/yyyy"));
                        linea.setInfAdi(libro.getDescBeneficiarios());
                        linea.setOficina(libro.getOficinaRcx().getDescripcion());
                        linea.setTipoRcx(TIPO_REGISTRO_MATRIMONIO);

                        linea.setTipoRcx(TIPO_REGISTRO_MATRIMONIO);
                        linea.setSerial(sircRcm.getSerial());
                        linea.setFechaInsc(DateOperations.getFechaFormateada(sircRcm.getFechaInscripcion(), "dd/MM/yyyy"));
                        if ((libro.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_RECO_HIJOS_NATURALES"))
                                || libro.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_LEGITIMACIONES")))) {

                            List<HijoLegitimo> listaHijoLegitimo = new ArrayList<HijoLegitimo>();

                            try {
                                HijoLegitimo hijo1 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados1());
                                if (hijo1 != null) {
                                    listaHijoLegitimo.add(hijo1);
                                }
                                HijoLegitimo hijo2 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados2());
                                if (hijo2 != null) {
                                    listaHijoLegitimo.add(hijo2);
                                }
                                HijoLegitimo hijo3 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados3());
                                if (hijo3 != null) {
                                    listaHijoLegitimo.add(hijo3);
                                }
                                HijoLegitimo hijo4 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados4());
                                if (hijo4 != null) {
                                    listaHijoLegitimo.add(hijo4);
                                }
                                HijoLegitimo hijo5 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados5());
                                if (hijo5 != null) {
                                    listaHijoLegitimo.add(hijo5);
                                }
                                HijoLegitimo hijo6 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados6());
                                if (hijo6 != null) {
                                    listaHijoLegitimo.add(hijo6);
                                }
                                HijoLegitimo hijo7 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados7());
                                if (hijo7 != null) {
                                    listaHijoLegitimo.add(hijo7);
                                }
                                HijoLegitimo hijo8 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados8());
                                if (hijo8 != null) {
                                    listaHijoLegitimo.add(hijo8);
                                }
                            } catch (Exception e) {
                                listaHijoLegitimo.clear();
                            }

                            //Actualizar los nombres de los afectados
                            if (!listaHijoLegitimo.isEmpty()) {
                                Boolean primero = true;
                                for (HijoLegitimo hijoLegitimo : listaHijoLegitimo) {
                                    if (primero) {
                                        primero = false;
                                    } else {
                                        linea = new ReporteLibroVariosDatos();
                                    }
                                    linea.setPriApe(hijoLegitimo.getPrimerApellido());
                                    linea.setSegApe(hijoLegitimo.getSegundoApellido());
                                    String nombre = hijoLegitimo.getPrimerNombre() + " ";
                                    nombre += hijoLegitimo.getSegundoNombre() != null ? hijoLegitimo.getSegundoNombre() : "";
                                    linea.setNombres(nombre);
                                    String numDoc = hijoLegitimo.getClaseDocIdentidadInscrito() != null ? hijoLegitimo.getClaseDocIdentidadInscrito().getClaseDoc().replaceAll("SI", "") + " " : "";
                                    numDoc += hijoLegitimo.getNumeroDocIdentidadInscrito() != null ? hijoLegitimo.getNumeroDocIdentidadInscrito() : "";
                                    linea.setIdentif(numDoc);
                                    listaReporte.add(linea);
                                }
                            } else {
                                listaReporte.add(linea);
                            }
                        } else {
                            listaReporte.add(linea);
                        }
                        totalRegistros++;
                    }
                }
            }
        } else {
            Object[] messageArguments = {"CtrlReporteLibroVarios.consultarRCM serial" + getSerialSIRC(serial) + " " + apellido1 + " " + nombre1};
            LOG.log(Level.WARNING, getMensajeConParametros(WS_LISTA_NULA, messageArguments));
        }

    }

    /**
     * <p>Efectuar consulta por los datos del registro en los registro de
     * nacimiento
     *<br>
     * Leonardo Herrera Rojas - 27-08-2016</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     */
    public void consultarRCN() {
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
        EntityManager em = jpaRcn.getEntityManager();

        consulta = "SELECT r FROM Rcn r WHERE 1 = 1 ";

        if (buscaPorSerial) {
            if (!serial.isEmpty()) {
                consulta += " AND r.serial = :serial";
            }

            if (fechaInscripcion != null) {
                consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
            }
        } else {
            consulta += " AND r.primerApellidoInscrito = :apellido1"
                    + " AND r.primerNombreInscrito = :nombre1"
                    + " AND r.fechaNacimientoInscrito = :fechaActo"
                    + " AND r.sexo.codSexo = :sexo";

            if (!nombre2.isEmpty()) {
                consulta += " AND r.segundoNombreInscrito = :nombre2";
            }

            if (!apellido2.isEmpty()) {
                consulta += " AND r.segundoApellidoInscrito  = :apellido2";
            }
        }

        query = em.createQuery(consulta);

        if (buscaPorSerial) {
            if (!serial.isEmpty()) {
                query.setParameter("serial", serial);
            }

            if (fechaInscripcion != null) {
                query.setParameter("fechaInscripcion", fechaInscripcion);
            }
        } else {
            query.setParameter("apellido1", apellido1);
            query.setParameter("nombre1", nombre1);
            query.setParameter("fechaActo", fechaActo);
            query.setParameter("sexo", sexo.getCodSexo());
            if (!nombre2.isEmpty()) {
                query.setParameter("nombre2", nombre2);
            }

            if (!apellido2.isEmpty()) {
                query.setParameter("apellido2", apellido2);
            }
        }

        List<Rcn> listaRcn = (List<Rcn>) query.getResultList();

        for (Rcn rcn : listaRcn) {
            JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<LibroVarios>(LibroVarios.class);
            List<LibroVarios> listalibros = jpaLibroVarios.findQuery("LibroVarios.findByTipoRcxIdRcx", new String[]{"tipoRcx", "idRcx"}, TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN());
            for (LibroVarios libro : listalibros) {
                ReporteLibroVariosDatos linea = new ReporteLibroVariosDatos();
                linea.setConsecutivo(libro.getNumLibro());
                linea.setActo(libro.getIdActo().getDescripcion().toUpperCase());
                linea.setFechaExp(DateOperations.getFechaFormateada(libro.getFechaGrabacion(), "dd/MM/yyyy"));
                linea.setClaseDoc(libro.getClaseDocReg());
                linea.setNumDoc(libro.getNumDocReg());
                linea.setFecDoc(DateOperations.getFechaFormateada(libro.getFecDocReg(), "dd/MM/yyyy"));
                linea.setInfAdi(libro.getDescBeneficiarios());
                linea.setOficina(libro.getOficinaRcx().getDescripcion());
                linea.setTipoRcx(TIPO_REGISTRO_NACIMIENTO);

                linea.setPriApe(rcn.getPrimerApellidoInscrito());
                linea.setSegApe(rcn.getSegundoApellidoInscrito());
                String nombre = rcn.getPrimerNombreInscrito() + " ";
                nombre += rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() : "";
                linea.setNombres(nombre);
                String numDoc = rcn.getClaseDocIdentidadInscrito() != null ? rcn.getClaseDocIdentidadInscrito().getClaseDoc().replaceAll("SI", "") + " " : "";
                numDoc += rcn.getNumeroDocIdentidadInscrito() != null ? rcn.getNumeroDocIdentidadInscrito() : "";
                linea.setIdentif(numDoc);
                linea.setSerial(rcn.getSerial());
                linea.setFechaInsc(DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "dd/MM/yyyy"));
                listaReporte.add(linea);
                totalRegistros++;
            }
        }
        List<SircRCNNuip> listaSircRCNNuip = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, oficina, usuario.getLogin());
            em = jpaSircRCNNuip.getEntityManager();

            consulta = "SELECT r FROM SircRCNNuip r WHERE 1 = 1 ";

            if (buscaPorSerial) {
                if (!serial.isEmpty()) {
                    consulta += " AND r.serial = :serial";
                }

                if (fechaInscripcion != null) {
                    consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
                }
            } else {
                consulta += " AND r.apellido1 = :apellido1"
                        + " AND r.nombre1 = :nombre1"
                        + " AND r.fechaNacimiento = :fechaActo"
                        + " AND r.sexo = :sexo";

                if (!nombre2.isEmpty()) {
                    consulta += " AND r.nombre2 = :nombre2";
                }

                if (!apellido2.isEmpty()) {
                    consulta += " AND r.apellido2 = :apellido2";
                }
            }

            query = em.createQuery(consulta);

            if (buscaPorSerial) {
                if (!serial.isEmpty()) {
                    query.setParameter("serial", getSerialSIRC(serial));
                }

                if (fechaInscripcion != null) {
                    query.setParameter("fechaInscripcion", fechaInscripcion);
                }
            } else {
                query.setParameter("apellido1", apellido1);
                query.setParameter("nombre1", nombre1);
                query.setParameter("fechaActo", fechaActo);
                query.setParameter("sexo", sexo.getCodSexo().toString());
                if (!nombre2.isEmpty()) {
                    query.setParameter("nombre2", nombre2);
                }

                if (!apellido2.isEmpty()) {
                    query.setParameter("apellido2", apellido2);
                }
            }

            listaSircRCNNuip = (List<SircRCNNuip>) query.getResultList();
        } else {
            try {
                if (buscaPorSerial) {

                    listaSircRCNNuip = ConsultarWebServiceRCN.buscarSerialSircRCN(getSerialSIRC(serial), fechaInscripcion);

                } else {
                    listaSircRCNNuip = ConsultarWebServiceRCN.buscarNAFSircRCNNuip(nombre1, nombre2, apellido1, apellido2,
                            fechaActo, sexo.getCodSexo().toString());
                }

            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (listaSircRCNNuip != null) {
            for (SircRCNNuip sircRcnNuip : listaSircRCNNuip) {
                //ver si el registro esta en RCx
                Boolean existe = false;
                for (ReporteLibroVariosDatos reporte : listaReporte) {
                    if (reporte.getTipoRcx().equals(TIPO_REGISTRO_NACIMIENTO) && reporte.getSerial() != null && sircRcnNuip.getSerial() != null) {
                        if (getSerialSIRC(reporte.getSerial()).equals(sircRcnNuip.getSerial())
                                && DateOperations.getFechaFormateada(sircRcnNuip.getFechaInscripcion(), "dd/MM/yyyy").equals(reporte.getFechaInsc())) {
                            reporte.setPriApe(sircRcnNuip.getApellido1());
                            reporte.setSegApe(sircRcnNuip.getApellido2());
                            String nombre = sircRcnNuip.getNombre1() + " ";
                            nombre += sircRcnNuip.getNombre2() != null ? sircRcnNuip.getNombre2() : "";
                            reporte.setNombres(nombre);
                            String numDoc = sircRcnNuip.getClaseDoc() != null ? sircRcnNuip.getClaseDoc().replaceAll("SI", "") + " " : "";
                            numDoc += sircRcnNuip.getNUIPNumerico() != null ? sircRcnNuip.getNUIPNumerico() : "";
                            reporte.setIdentif(numDoc);
                            reporte.setSerial(sircRcnNuip.getSerial());
                            reporte.setFechaInsc(DateOperations.getFechaFormateada(sircRcnNuip.getFechaInscripcion(), "dd/MM/yyyy"));
                            existe = true;
                            break;
                        }
                    }
                }

                if (!existe) {
                    JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<LibroVarios>(LibroVarios.class);
                    List<LibroVarios> listalibros = jpaLibroVarios.findQuery("LibroVarios.findByTipoRcxFechaSerial", new String[]{"tipoRcx", "serial", "fechaInsc"}, TIPO_REGISTRO_NACIMIENTO, sircRcnNuip.getSerial(), sircRcnNuip.getFechaInscripcion());
                    for (LibroVarios libro : listalibros) {
                        ReporteLibroVariosDatos linea = new ReporteLibroVariosDatos();
                        linea.setConsecutivo(libro.getNumLibro());
                        linea.setActo(libro.getIdActo().getDescripcion().toUpperCase());
                        linea.setFechaExp(DateOperations.getFechaFormateada(libro.getFechaGrabacion(), "dd/MM/yyyy"));
                        linea.setClaseDoc(libro.getClaseDocReg());
                        linea.setNumDoc(libro.getNumDocReg());
                        linea.setFecDoc(DateOperations.getFechaFormateada(libro.getFecDocReg(), "dd/MM/yyyy"));
                        linea.setInfAdi(libro.getDescBeneficiarios());
                        linea.setOficina(libro.getOficinaRcx().getDescripcion());
                        linea.setTipoRcx(TIPO_REGISTRO_NACIMIENTO);

                        linea.setPriApe(sircRcnNuip.getApellido1());
                        linea.setSegApe(sircRcnNuip.getApellido2());
                        String nombre = sircRcnNuip.getNombre1() + " ";
                        nombre += sircRcnNuip.getNombre2() != null ? sircRcnNuip.getNombre2() : "";
                        linea.setNombres(nombre);
                        String numDoc = sircRcnNuip.getClaseDoc() != null ? sircRcnNuip.getClaseDoc().replaceAll("SI", "") + " " : "";
                        numDoc += sircRcnNuip.getNUIPNumerico() != null ? sircRcnNuip.getNUIPNumerico() : "";
                        linea.setIdentif(numDoc);
                        linea.setSerial(sircRcnNuip.getSerial());
                        linea.setFechaInsc(DateOperations.getFechaFormateada(sircRcnNuip.getFechaInscripcion(), "dd/MM/yyyy"));
                        listaReporte.add(linea);
                        totalRegistros++;
                    }
                }
            }
        } else {
            Object[] messageArguments = {"CtrlReporteLibroVarios.consultarRCN serial" + getSerialSIRC(serial) + " " + apellido1 + " " + nombre1};
            LOG.log(Level.WARNING, getMensajeConParametros(WS_LISTA_NULA, messageArguments));
        }

        List<SircRCNNip> listaSircRCNNip = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNip> jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, oficina, usuario.getLogin());
            em = jpaSircRCNNip.getEntityManager();

            consulta = "SELECT r FROM SircRCNNip r WHERE 1 = 1 ";

            if (buscaPorSerial) {
                if (!serial.isEmpty()) {
                    consulta += " AND r.serial = :serial";
                }

                if (fechaInscripcion != null) {
                    consulta += " AND r.fechaInscripcion = :fechaInscripcion ";
                }
            } else {
                consulta += " AND r.apellido1 = :apellido1"
                        + " AND r.nombre1 = :nombre1"
                        + " AND r.fechaNacimiento = :fechaActo"
                        + " AND r.sexo = :sexo";

                if (!nombre2.isEmpty()) {
                    consulta += " AND r.nombre2 = :nombre2";
                }

                if (!apellido2.isEmpty()) {
                    consulta += " AND r.apellido2 = :apellido2";
                }
            }

            query = em.createQuery(consulta);

            if (buscaPorSerial) {
                if (!serial.isEmpty()) {
                    query.setParameter("serial", getSerialSIRC(serial));
                }

                if (fechaInscripcion != null) {
                    query.setParameter("fechaInscripcion", fechaInscripcion);
                }
            } else {
                query.setParameter("apellido1", apellido1);
                query.setParameter("nombre1", nombre1);
                query.setParameter("fechaActo", fechaActo);
                query.setParameter("sexo", sexo.getCodSexo().toString());
                if (!nombre2.isEmpty()) {
                    query.setParameter("nombre2", nombre2);
                }

                if (!apellido2.isEmpty()) {
                    query.setParameter("apellido2", apellido2);
                }
            }

            listaSircRCNNip = (List<SircRCNNip>) query.getResultList();
        } else {
            try {
                if (buscaPorSerial) {

                    listaSircRCNNip = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, fechaInscripcion);

                } else {
                    listaSircRCNNip = ConsultarWebServiceRCNNIP.buscarNAFSircRCNNip(nombre1, nombre2, apellido1, apellido2,
                            fechaActo, sexo.getCodSexo().toString());
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        for (SircRCNNip sircRcnNip : listaSircRCNNip) {
            //ver si el registro esta en RCx
            Boolean existe = false;
            for (ReporteLibroVariosDatos reporte : listaReporte) {
                if (reporte.getTipoRcx().equals(TIPO_REGISTRO_NACIMIENTO) && reporte.getSerial() != null && sircRcnNip.getSerial() != null) {
                    if (getSerialSIRC(reporte.getSerial()).equals(sircRcnNip.getSerial())
                            && DateOperations.getFechaFormateada(sircRcnNip.getFechaInscripcion(), "dd/MM/yyyy").equals(reporte.getFechaInsc())) {
                        reporte.setPriApe(sircRcnNip.getApellido1());
                        reporte.setSegApe(sircRcnNip.getApellido2());
                        String nombre = sircRcnNip.getNombre1() + " ";
                        nombre += sircRcnNip.getNombre2() != null ? sircRcnNip.getNombre2() : "";
                        reporte.setNombres(nombre);
                        String numDoc = sircRcnNip.getClaseDoc() != null ? sircRcnNip.getClaseDoc().replaceAll("SI", "") + " " : "";
                        numDoc += sircRcnNip.getNip() != null ? sircRcnNip.getNip() : "";
                        reporte.setIdentif(numDoc);
                        reporte.setSerial(sircRcnNip.getSerial());
                        reporte.setFechaInsc(DateOperations.getFechaFormateada(sircRcnNip.getFechaInscripcion(), "dd/MM/yyyy"));
                        existe = true;
                        break;
                    }
                }
            }

            if (!existe) {
                JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<LibroVarios>(LibroVarios.class);
                List<LibroVarios> listalibros = jpaLibroVarios.findQuery("LibroVarios.findByTipoRcxFechaSerial", new String[]{"tipoRcx", "serial", "fechaInsc"}, TIPO_REGISTRO_NACIMIENTO, sircRcnNip.getSerial(), sircRcnNip.getFechaInscripcion());
                for (LibroVarios libro : listalibros) {
                    ReporteLibroVariosDatos linea = new ReporteLibroVariosDatos();
                    linea.setConsecutivo(libro.getNumLibro());
                    linea.setActo(libro.getIdActo().getDescripcion().toUpperCase());
                    linea.setFechaExp(DateOperations.getFechaFormateada(libro.getFechaGrabacion(), "dd/MM/yyyy"));
                    linea.setClaseDoc(libro.getClaseDocReg());
                    linea.setNumDoc(libro.getNumDocReg());
                    linea.setFecDoc(DateOperations.getFechaFormateada(libro.getFecDocReg(), "dd/MM/yyyy"));
                    linea.setInfAdi(libro.getDescBeneficiarios());
                    linea.setOficina(libro.getOficinaRcx().getDescripcion());
                    linea.setTipoRcx(TIPO_REGISTRO_NACIMIENTO);

                    linea.setPriApe(sircRcnNip.getApellido1());
                    linea.setSegApe(sircRcnNip.getApellido2());
                    String nombre = sircRcnNip.getNombre1() + " ";
                    nombre += sircRcnNip.getNombre2() != null ? sircRcnNip.getNombre2() : "";
                    linea.setNombres(nombre);
                    String numDoc = sircRcnNip.getClaseDoc() != null ? sircRcnNip.getClaseDoc().replaceAll("SI", "") + " " : "";
                    numDoc += sircRcnNip.getNip() != null ? sircRcnNip.getNip() : "";
                    linea.setIdentif(numDoc);
                    linea.setSerial(sircRcnNip.getSerial());
                    linea.setFechaInsc(DateOperations.getFechaFormateada(sircRcnNip.getFechaInscripcion(), "dd/MM/yyyy"));
                    listaReporte.add(linea);
                    totalRegistros++;
                }
            }
        }

    }

    /**
     * <p>
     * Agrega ceros a la izquierda del serial recibido hasta tener una cantidad
     * de dígitos establecida.</p>
     *
     * @param serial Serial a evaluar.
     *
     * @return serial con ceros a la izquierda.
     */
    private String getSerialSIRC(String serial) {
        if (serial == null) {
            serial = "";
        }
        String str = "";
        int cantDigitos = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));

        if (serial.length() < cantDigitos) {
            for (int i = 1; i <= (cantDigitos - serial.length()); i++) {
                str += "0";
            }
        }

        return str + serial;
    }

    /**
     * Convierte el nombre del mes a número para trabajar de manera adecuada con
     * este.
     *
     * @param mes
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

    public String getProceso() {
        return proceso;
    }

    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    public String getTipoConsulta() {
        return tipoConsulta;
    }

    public void setTipoConsulta(String tipoConsulta) {
        this.tipoConsulta = tipoConsulta;
    }

    public List<String> getMesesInicio() {
        return mesesInicio;
    }

    public void setMesesInicio(List<String> mesesInicio) {
        this.mesesInicio = mesesInicio;
    }

    public List<Integer> getAnosInicio() {
        return anosInicio;
    }

    public void setAnosInicio(List<Integer> anosInicio) {
        this.anosInicio = anosInicio;
    }

    public String getMesInicio() {
        return mesInicio;
    }

    public void setMesInicio(String mesInicio) {
        this.mesInicio = mesInicio;
    }

    public int getAnoInicio() {
        return anoInicio;
    }

    public void setAnoInicio(int anoInicio) {
        this.anoInicio = anoInicio;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public List<Oficina> getListaOficinas() {
        return listaOficinas;
    }

    public void setListaOficinas(List<Oficina> listaOficinas) {
        this.listaOficinas = listaOficinas;
    }

    public Oficina getOficinasSel() {
        return oficinasSel;
    }

    public void setOficinasSel(Oficina oficinasSel) {
        this.oficinasSel = oficinasSel;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getNombre1() {
        return nombre1;
    }

    public void setNombre1(String nombre1) {
        this.nombre1 = nombre1;
    }

    public String getNombre2() {
        return nombre2;
    }

    public void setNombre2(String nombre2) {
        this.nombre2 = nombre2;
    }

    public String getApellido1() {
        return apellido1;
    }

    public void setApellido1(String apellido1) {
        this.apellido1 = apellido1;
    }

    public String getApellido2() {
        return apellido2;
    }

    public void setApellido2(String apellido2) {
        this.apellido2 = apellido2;
    }

    public List<Sexo> getListaSexo() {
        return listaSexo;
    }

    public void setListaSexo(List<Sexo> listaSexo) {
        this.listaSexo = listaSexo;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public Date getFechaActo() {
        return fechaActo;
    }

    public void setFechaActo(Date fechaActo) {
        this.fechaActo = fechaActo;
    }

    public String getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    public boolean isBuscaPorSerial() {
        return buscaPorSerial;
    }

    public void setBuscaPorSerial(boolean buscaPorSerial) {
        this.buscaPorSerial = buscaPorSerial;
    }

    public List<ReporteLibroVariosDatos> getListaReporte() {
        return listaReporte;
    }

    public void setListaReporte(List<ReporteLibroVariosDatos> listaReporte) {
        this.listaReporte = listaReporte;
    }

    /**
     * Busca un registro sircRCM por serial y fecha de inscripción en el web
     * service.
     *
     * @param serialSIRC
     * @param fechaInscripcion
     * @return
     */
    private SircRCM buscarSircRcmInWebService(String serialSIRC, Date fechaInscripcion) {
        SircRCM sircRCM = null;
        try {
            List<SircRCM> sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(serialSIRC, fechaInscripcion);
            if (sircRCMList != null && !sircRCMList.isEmpty()) {
                if (sircRCMList.size() > 1) {
                    Object[] messageArguments = {"CtrlReporteLibroVarios.reportePorPeriodo", serialSIRC + " " + fechaInscripcion};
                    LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                }
                sircRCM = sircRCMList.get(0);
            }
        } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        return sircRCM;
    }

    /**
     * * Busca un registro SircRCNNuip por serial y fecha de inscripción.
     *
     * @param serialSIRC
     * @param fechaInscripcion
     * @return
     */
    private SircRCNNuip buscarSircRcnInWebService(String serialSIRC, Date fechaInscripcion) {
        SircRCNNuip sircRCNNuip = null;
        try {
            List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarSerialSircRCN(serialSIRC, fechaInscripcion);

            if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                if (sircRCNNuipList.size() > 1) {
                    Object[] messageArguments = {"CtrlReporteLibroVarios.reportePorPeriodo", serialSIRC + " " + fechaInscripcion};
                    LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                }
                sircRCNNuip = sircRCNNuipList.get(0);
            }
        } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        return sircRCNNuip;
    }

    /**
     * * Busca un registro SircRCNNip por serial y fecha de inscripción.
     *
     * @param serialSIRC
     * @param fechaInscripcion
     * @return
     */
    private SircRCNNip buscarSircRcnNipInWebService(String serialSIRC, Date fechaInscripcion) {
        SircRCNNip sircRCNNip = null;
        try {
            List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serialSIRC, fechaInscripcion);

            if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                if (sircRCNNipList.size() > 1) {
                    Object[] messageArguments = {"CtrlReporteLibroVarios.reportePorPeriodo", serialSIRC + " " + fechaInscripcion};
                    LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                }
                sircRCNNip = sircRCNNipList.get(0);
            }
        } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        return sircRCNNip;
    }
}
