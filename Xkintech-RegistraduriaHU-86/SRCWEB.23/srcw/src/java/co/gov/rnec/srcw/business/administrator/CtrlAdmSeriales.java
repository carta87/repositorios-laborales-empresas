/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.administrator;

import co.gov.rnec.srcw.business.sirc.LibroVariosService;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.CodLibroVarios;
import co.gov.rnec.srcw.model.ConsultaSeriales;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.RangosNUIP;
import co.gov.rnec.srcw.model.Serialrcxdigital;
import co.gov.rnec.srcw.model.SircSerial;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;

/**
 * Clase para administrar los rangos de seriales para las oficinas
 * 
 * <p>Modificado
 * <br>MANUEL FERNANDO SOTO REY 29-08-2017
 * <br>Se crean variables
 * serialNuipFolio, listaGeneralConsulta con sus respectivos metodos get y set.
 * Se crea metodo consultaSerialNuipFolio() para manejar toda la logica de
 * consulta de admConsultaSeriales.xhtml.
 * <br>Se incluyen validaciones en metodo
 * guardar() para validar rangos de seriales. Se crean metodos
 * getOpcionesTipoRegistro(), getOpcionesTipoProceso(), getEstadoSerial() para
 * componentes p:selectOneMenu de admConsultaSeriales.xhtml.</p>
 * 
 * <p>Modificacion<p>
 * 
 * <p>Se añadio el metodo {@link #regresar() regresar}<p>
 * 
 * <p>Jose Polo - 04-02-2019</p>
 * 
 * @author LEONARDO HERRERA ROJAS - 19-06-2017
 */
@ManagedBean
@ViewScoped
public class CtrlAdmSeriales extends AbstractCtrl implements Serializable {
    
    private static final Logger LOG = Logger.getLogger(CtrlAdmSeriales.class.getName());

    //Variable para definir el estado del proceso
    private String proceso;

    //Tipo de solicitud 
    private String tipoProceso;

    //Serial Nuip o Folio para consulta
    private BigInteger serialNuipFolio;

    //lista de oficinas a las que tienen acceso los usuarios de SIRC
    private List<Oficina> oficinaLista;

    //Ofifina seleccionada en el proceso
    private Oficina oficinaSelecionada;
    private List<Oficina> oficinasGuardadas;
    private List<Oficina> oficinasFiltradas;

    //Listado de seriales impresos
    private List<SircSerial> sircSerialLista;
    private SircSerial sircSerialSeleccionado;

    //Listado de seriales digitales
    private List<Serialrcxdigital> serialDigitalLista;
    private Serialrcxdigital serialDigitalSeleccionado;

    //Listado de rangos de NUIP
    private List<RangosNUIP> rangosNUIPLista;
    private RangosNUIP rangosNUIPSeleccionado;

    //Listado de folios para libro de varios
    private List<CodLibroVarios> codLibroVariosLista;
    private CodLibroVarios codLibroVariosSeleccionado;

    //Listado de seriales (union para consulta)
    private List<ConsultaSeriales> listaGeneralConsulta;

    private boolean accion;
    // Adición por HU-47, Nitolo Inicia
    // Atributo para permitir editar o no el campo tomo
    private boolean editarTomo;
    // Adición por HU-47, Nitolo Finaliza

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     */
    @PostConstruct
    public void init() {
        this.tipoProceso = "1";
        this.proceso = "VL-1";
        consultaSerialNuipFolio("inicio");
        // Adición por HU-47, Nitolo Inicia
        editarTomo = false;
        // Adición por HU-47, Nitolo Finaliza
    }

    /**
     * presentar la lista de oficinas sobre las cuales se puede administrar los
     * seriales
     *
     * Leonardo Herrera Rojas - 20-06-2017
     */
    public void presentarOficinas() {
        JpaGenericController<Oficina> jpaOficina = new JpaGenericController<>(Oficina.class);
        oficinaLista = jpaOficina.findQuery("Oficina.findAll", null);
        this.proceso = "VL-2";
    }

    /**
     * Validar que el usuario haya seleccionado una oficina y buscar los
     * seriales ya creados para la misma
     *
     * Leonardo Herrera Rojas - 20-06-2017
     */
    public void validarOficina() {
        if (oficinaSelecionada == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "admser.error.sinofi", FacesMessage.SEVERITY_ERROR);
            return;
        }

        //validar el tipo de proceso para presentar el formulario
        //Consultar rangos de seriales de la oficina
        if (tipoProceso.equals("1")) {
            JpaGenericController<SircSerial> jpaSircSerial = new JpaGenericController<>(SircSerial.class);
            sircSerialLista = jpaSircSerial.findQuery("SircSerial.findByCodOficina", new String[]{"codOficina"}, oficinaSelecionada.getCodOficina());
            this.proceso = "VL-3";
        }

        //Consultar rangos de seriales digitales de la oficina
        if (tipoProceso.equals("2")) {
            JpaGenericController<Serialrcxdigital> jpaSerialrcxdigital = new JpaGenericController<>(Serialrcxdigital.class);
            serialDigitalLista = jpaSerialrcxdigital.findQuery("Serialrcxdigital.findByCodOficina", new String[]{"codOficina"}, oficinaSelecionada.getCodOficina());
            this.proceso = "VL-4";
        }

        //Consultar rangos de nuips
        if (tipoProceso.equals("3")) {
            JpaGenericController<RangosNUIP> jpaRangosNUIP = new JpaGenericController<>(RangosNUIP.class);
            rangosNUIPLista = jpaRangosNUIP.findQuery("RangosNUIP.findByCodOficina", new String[]{"codOficina"}, oficinaSelecionada.getCodOficina());
            this.proceso = "VL-5";
        }

        //Consultar folio para libro de varios
        if (tipoProceso.equals("4")) {
            JpaGenericController<CodLibroVarios> jpaCodLibroVarios = new JpaGenericController<>(CodLibroVarios.class);
            codLibroVariosLista = jpaCodLibroVarios.findQuery("CodLibroVarios.findByCodOficina", new String[]{"codOficina"}, oficinaSelecionada);
            this.proceso = "VL-6";
        }
    }

    /**
     * Presentar un formulario en blanco para ingresar un nuevo rango de
     * seriales
     *
     * Leonardo Herrera Rojas - 20-06-2017
     */
    public void presentarNuevo() {
        if (tipoProceso.equals("1")) {
            sircSerialSeleccionado = new SircSerial();
            this.proceso = "VL-7";
        }

        if (tipoProceso.equals("2")) {
            serialDigitalSeleccionado = new Serialrcxdigital();
            this.proceso = "VL-8";
        }

        if (tipoProceso.equals("3")) {
            rangosNUIPSeleccionado = new RangosNUIP();
            this.proceso = "VL-9";
        }

        if (tipoProceso.equals("4")) {
            codLibroVariosSeleccionado = new CodLibroVarios();
            codLibroVariosSeleccionado.setPeriodo(anioActual());
            codLibroVariosSeleccionado.setCodOficina(oficinaSelecionada);
            this.proceso = "VL-10";
            // Adición por HU-47, Nitolo Inicia
            editarTomo = false;
            // Adición por HU-47, Nitolo Finaliza
        }
    }

    /**
     * Presentar un formulario con los datos del rango seleccionado para
     * editarlos
     *
     * Leonardo Herrera Rojas - 20-06-2017
     *
     */
    public void presentarEditar() {
        Boolean seleccionado = false;
        if (tipoProceso.equals("1")) {
            if (sircSerialSeleccionado != null) {
                seleccionado = true;
                this.proceso = "VL-7";
            }

        }

        if (tipoProceso.equals("2")) {
            if (serialDigitalSeleccionado != null) {
                seleccionado = true;
                this.proceso = "VL-8";

            }
        }

        if (tipoProceso.equals("3")) {
            if (rangosNUIPSeleccionado != null) {
                this.proceso = "VL-9";
                seleccionado = true;
            }
        }

        if (tipoProceso.equals("4")) {
            if (codLibroVariosSeleccionado != null) {
                seleccionado = true;
                this.proceso = "VL-10";
            }
            // Adición por HU-47, Nitolo Inicia
            editarTomo = true;
            // Adición por HU-47, Nitolo Finaliza
        }

        if (seleccionado == false) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "admser.error.selec", FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * <p>Validar la información ingresada y guardar el nuevo rango o la
     * actualización del rango seleccionado
     *<br>
     * Leonardo Herrera Rojas - 20-06-2017</p>
     *
     * <p>Modificado
     * <br>MANUEL FERNANDO SOTO REY 29-08-2017.
     * <br>Se incluyen validaciones en metodo para validar rangos de seriales.</p>
     */
    public void guardar() {
        try {
            //Guardar rangos de seriales de la oficina
            if (tipoProceso.equals("1")) {
                
                if (sircSerialSeleccionado.getTipoRegistro().trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.tiporeg", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (sircSerialSeleccionado.getValorInicial() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.valini", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (sircSerialSeleccionado.getValorFinal() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.valfin", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (sircSerialSeleccionado.getValorInicial().compareTo(sircSerialSeleccionado.getValorFinal()) > 0) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.mayor", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (sircSerialSeleccionado.getEstadoRango().trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.estado", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (sircSerialSeleccionado.getTipoRegistro().trim().equals("RCM") && oficinaSelecionada.getCodOficinaAutoriza() != null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.ofircm", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                JpaGenericController<SircSerial> jpaSircSerial = new JpaGenericController<SircSerial>(SircSerial.class);
                JpaGenericController<Serialrcxdigital> jpaSerialrcxdigital = new JpaGenericController<Serialrcxdigital>(Serialrcxdigital.class);

                sircSerialSeleccionado.setFechaYHoraGrabacion(new Date());
                sircSerialSeleccionado.setUsuario(this.getUserLogin());

                if (sircSerialSeleccionado.getIdSIRCSerial() == null) {

                    sircSerialSeleccionado.setCodOficina(oficinaSelecionada);
                    sircSerialSeleccionado.setCantSerialesUtilizados(BigInteger.ZERO);

                    if (sircSerialSeleccionado.getEstadoRango().equals("CERRADO")) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.creacer", FacesMessage.SEVERITY_ERROR);
                        return;
                    } else if (sircSerialSeleccionado.getEstadoRango().equals("EN USO")) {

                        String codigoOfic = "";

                        if (sircSerialSeleccionado.getCodOficina() != null) {
                            codigoOfic = sircSerialSeleccionado.getCodOficina().getCodOficina();
                        }

                        if (jpaSircSerial.find("SircSerial.findByOficinaRegistroEstado", new String[]{"estadoRango", "codOficina", "tipoRegistro"}, sircSerialSeleccionado.getEstadoRango(), codigoOfic, sircSerialSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.rangoEstado", FacesMessage.SEVERITY_ERROR, sircSerialSeleccionado.getTipoRegistro(), codigoOfic);
                            return;
                        }
                    }

                    if (jpaSircSerial.find("SircSerial.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, sircSerialSeleccionado.getValorInicial(), sircSerialSeleccionado.getTipoRegistro()) != null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranserImpresosVal", FacesMessage.SEVERITY_ERROR, "Inicial", sircSerialSeleccionado.getValorInicial().toString(), sircSerialSeleccionado.getTipoRegistro());
                        return;
                    }

                    if (jpaSircSerial.find("SircSerial.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, sircSerialSeleccionado.getValorFinal(), sircSerialSeleccionado.getTipoRegistro()) != null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranserImpresosVal", FacesMessage.SEVERITY_ERROR, "Final", sircSerialSeleccionado.getValorFinal().toString(), sircSerialSeleccionado.getTipoRegistro());
                        return;
                    }

                    if (jpaSircSerial.find("SircSerial.findByRangoNuevoCont", new String[]{"valor1", "valor2", "tipoRegistro"}, sircSerialSeleccionado.getValorInicial(), sircSerialSeleccionado.getValorFinal(), sircSerialSeleccionado.getTipoRegistro()) != null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranserImpresos", FacesMessage.SEVERITY_ERROR, sircSerialSeleccionado.getValorInicial().toString(), sircSerialSeleccionado.getValorFinal().toString(), sircSerialSeleccionado.getTipoRegistro());
                        return;
                    }

                    if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, sircSerialSeleccionado.getValorInicial(), sircSerialSeleccionado.getTipoRegistro()) != null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranserDigitalVal", FacesMessage.SEVERITY_ERROR, "Inicial", sircSerialSeleccionado.getValorInicial().toString(), sircSerialSeleccionado.getTipoRegistro());
                        return;
                    }

                    if (sircSerialSeleccionado.getValorFinal() != null) {

                        BigInteger valorFinal = sircSerialSeleccionado.getValorFinal();
                        String valorFinalT = sircSerialSeleccionado.getValorFinal().toString();

                        if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, valorFinal, sircSerialSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserDigitalVal", FacesMessage.SEVERITY_ERROR, "Final", valorFinalT, sircSerialSeleccionado.getTipoRegistro());
                            return;
                        }

                        if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoNuevoCont", new String[]{"valor1", "valor2", "tipoRegistro"}, sircSerialSeleccionado.getValorInicial(), valorFinal, sircSerialSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserDigital", FacesMessage.SEVERITY_ERROR, sircSerialSeleccionado.getValorInicial().toString(), valorFinalT, sircSerialSeleccionado.getTipoRegistro());
                            return;
                        }

                    }
                    
                    jpaSircSerial.create(sircSerialSeleccionado);
                    
                } else {
                    if (sircSerialSeleccionado.getEstadoRango().equals("EN USO")) {
                        if (jpaSircSerial.find("SircSerial.findByRangoEditar", new String[]{"valor", "id", "tipoRegistro"}, sircSerialSeleccionado.getValorInicial(), sircSerialSeleccionado.getIdSIRCSerial(), sircSerialSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserImpresosVal", FacesMessage.SEVERITY_ERROR, "Inicial", sircSerialSeleccionado.getValorInicial().toString(), sircSerialSeleccionado.getTipoRegistro());
                            return;
                        }

                        if (jpaSircSerial.find("SircSerial.findByRangoEditar", new String[]{"valor", "id", "tipoRegistro"}, sircSerialSeleccionado.getValorFinal(), sircSerialSeleccionado.getIdSIRCSerial(), sircSerialSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserImpresosVal", FacesMessage.SEVERITY_ERROR, "Final", sircSerialSeleccionado.getValorFinal().toString(), sircSerialSeleccionado.getTipoRegistro());
                            return;
                        }

                        if (jpaSircSerial.find("SircSerial.findByRangoEditarCont", new String[]{"valor1", "valor2", "id", "tipoRegistro"}, sircSerialSeleccionado.getValorInicial(), sircSerialSeleccionado.getValorFinal(), sircSerialSeleccionado.getIdSIRCSerial(), sircSerialSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserImpresos", FacesMessage.SEVERITY_ERROR, sircSerialSeleccionado.getValorInicial().toString(), sircSerialSeleccionado.getValorFinal().toString(), sircSerialSeleccionado.getTipoRegistro());
                            return;
                        }

                        String codigoOfic = "";

                        if (sircSerialSeleccionado.getCodOficina() != null) {
                            codigoOfic = sircSerialSeleccionado.getCodOficina().getCodOficina();
                        }

                        if (jpaSircSerial.find("SircSerial.findByEstadoEditar", new String[]{"estadoRango", "codOficina", "tipoRegistro", "id"}, sircSerialSeleccionado.getEstadoRango(), codigoOfic, sircSerialSeleccionado.getTipoRegistro(), sircSerialSeleccionado.getIdSIRCSerial()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.rangoEstado", FacesMessage.SEVERITY_ERROR, sircSerialSeleccionado.getTipoRegistro(), codigoOfic);
                            return;
                        }

                        if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, sircSerialSeleccionado.getValorInicial(), sircSerialSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserDigitalVal", FacesMessage.SEVERITY_ERROR, "inicial", sircSerialSeleccionado.getValorInicial().toString(), sircSerialSeleccionado.getTipoRegistro());
                            return;
                        }

                        if (sircSerialSeleccionado.getValorFinal() != null) {

                            Long valorFinal = sircSerialSeleccionado.getValorFinal().longValue();
                            String valorFinalT = sircSerialSeleccionado.getValorFinal().toString();

                            if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, valorFinal, sircSerialSeleccionado.getTipoRegistro()) != null) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                        "admser.error.ranserDigital", FacesMessage.SEVERITY_ERROR, "Final", valorFinal, sircSerialSeleccionado.getTipoRegistro());
                                return;
                            }

                            if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoNuevoCont", new String[]{"valor1", "valor2", "tipoRegistro"}, sircSerialSeleccionado.getValorInicial(), valorFinal, sircSerialSeleccionado.getTipoRegistro()) != null) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                        "admser.error.ranserDigital", FacesMessage.SEVERITY_ERROR, sircSerialSeleccionado.getValorInicial().toString(), valorFinalT, sircSerialSeleccionado.getTipoRegistro());
                                return;
                            }
                        }

                    } else if (sircSerialSeleccionado.getEstadoRango().equals("CERRADO")) {

                        SircSerial datosEstadoCerrado = jpaSircSerial.find("SircSerial.findByIdSIRCSerial", new String[]{"idSIRCSerial"}, sircSerialSeleccionado.getIdSIRCSerial());
                        BigInteger valorInicialAnt = datosEstadoCerrado.getValorInicial();
                        BigInteger valorFinalAnt = datosEstadoCerrado.getValorFinal();
                        BigInteger valorInicial = sircSerialSeleccionado.getValorInicial();
                        BigInteger valorFinal = sircSerialSeleccionado.getValorFinal();

                        if (valorInicialAnt.compareTo(valorInicial) != 0 || valorFinalAnt.compareTo(valorFinal) != 0) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "admser.error.estadoCerrado", FacesMessage.SEVERITY_ERROR);
                            return;
                        }

                    }
                    jpaSircSerial.edit(sircSerialSeleccionado);
                }
            }

            //Guardar rangos de seriales digitales de la oficina
            if (tipoProceso.equals("2")) {

                if (serialDigitalSeleccionado.getTipoRegistro().trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.tiporeg", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (serialDigitalSeleccionado.getValorInicial() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.valini", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (serialDigitalSeleccionado.getValorFinal() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.valfin", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (serialDigitalSeleccionado.getUltimoSerialUtilizado() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.ultser", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (serialDigitalSeleccionado.getValorInicial().compareTo(serialDigitalSeleccionado.getValorFinal()) > 9) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.mayor", FacesMessage.SEVERITY_ERROR);
                    return;
                } else {
                }

                if (serialDigitalSeleccionado.getEstadoRango().trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.estado", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (serialDigitalSeleccionado.getTipoRegistro().trim().equals("RCM") && oficinaSelecionada.getCodOficinaAutoriza() != null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.ofircm", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                JpaGenericController<Serialrcxdigital> jpaSerialrcxdigital = new JpaGenericController<Serialrcxdigital>(Serialrcxdigital.class);
                JpaGenericController<SircSerial> jpaSircSerial = new JpaGenericController<SircSerial>(SircSerial.class);

                serialDigitalSeleccionado.setFechaHoraGrabacion(new Date());
                serialDigitalSeleccionado.setUsuario(this.getUserLogin());

                if (serialDigitalSeleccionado.getIdSerialRcxDigital() == null) {

                    serialDigitalSeleccionado.setCodOficina(oficinaSelecionada.getCodOficina());

                    if (serialDigitalSeleccionado.getEstadoRango().equals("CERRADO")) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.creacer", FacesMessage.SEVERITY_ERROR);
                        return;
                    } else if (serialDigitalSeleccionado.getEstadoRango().equals("EN USO")) {
                        if (jpaSerialrcxdigital.find("Serialrcxdigital.findByEstadoRangoYTipoRegistroOficina", new String[]{"estadoRango", "tipoRegistro", "codOficina"}, serialDigitalSeleccionado.getEstadoRango(), serialDigitalSeleccionado.getTipoRegistro(), serialDigitalSeleccionado.getCodOficina()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.rangoEstado", FacesMessage.SEVERITY_ERROR, serialDigitalSeleccionado.getTipoRegistro(), serialDigitalSeleccionado.getCodOficina());
                            return;
                        }
                    }

                    if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, serialDigitalSeleccionado.getValorInicial(), serialDigitalSeleccionado.getTipoRegistro()) != null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranserDigitalVal", FacesMessage.SEVERITY_ERROR, "Inicial", serialDigitalSeleccionado.getValorInicial().toString(), serialDigitalSeleccionado.getTipoRegistro());
                        return;
                    }

                    if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, serialDigitalSeleccionado.getValorFinal(), serialDigitalSeleccionado.getTipoRegistro()) != null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranserDigitalVal", FacesMessage.SEVERITY_ERROR, "Final", serialDigitalSeleccionado.getValorFinal().toString(), serialDigitalSeleccionado.getTipoRegistro());
                        return;
                    }

                    if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoNuevoCont", new String[]{"valor1", "valor2", "tipoRegistro"}, serialDigitalSeleccionado.getValorInicial(), serialDigitalSeleccionado.getValorFinal(), serialDigitalSeleccionado.getTipoRegistro()) != null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranserDigital", FacesMessage.SEVERITY_ERROR, serialDigitalSeleccionado.getValorInicial().toString(), serialDigitalSeleccionado.getValorFinal().toString(), serialDigitalSeleccionado.getTipoRegistro());
                        return;
                    }

                    if (jpaSircSerial.find("SircSerial.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, serialDigitalSeleccionado.getValorInicial(), serialDigitalSeleccionado.getTipoRegistro()) != null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranserImpresosVal", FacesMessage.SEVERITY_ERROR, "Inicial", serialDigitalSeleccionado.getValorInicial().toString(), serialDigitalSeleccionado.getTipoRegistro());
                        return;
                    }

                    if (serialDigitalSeleccionado.getValorFinal() != null) {
                        BigInteger valorFinal = new BigInteger(String.valueOf(serialDigitalSeleccionado.getValorFinal()));
                        if (jpaSircSerial.find("SircSerial.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, valorFinal, serialDigitalSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserImpresosVal", FacesMessage.SEVERITY_ERROR, "Final", serialDigitalSeleccionado.getValorFinal().toString(), serialDigitalSeleccionado.getTipoRegistro());
                            return;
                        }

                        if (jpaSircSerial.find("SircSerial.findByRangoNuevoCont", new String[]{"valor1", "valor2", "tipoRegistro"}, serialDigitalSeleccionado.getValorInicial(), valorFinal, serialDigitalSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserImpresos", FacesMessage.SEVERITY_ERROR, serialDigitalSeleccionado.getValorInicial().toString(), serialDigitalSeleccionado.getValorFinal().toString(), serialDigitalSeleccionado.getTipoRegistro());
                            return;
                        }
                    }

                    jpaSerialrcxdigital.create(serialDigitalSeleccionado);

                } else {

                    if (serialDigitalSeleccionado.getEstadoRango().equals("EN USO")) {

                        if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoEditar", new String[]{"valor", "id", "tipoRegistro"}, serialDigitalSeleccionado.getValorInicial(), serialDigitalSeleccionado.getIdSerialRcxDigital(), serialDigitalSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserDigitalVal", FacesMessage.SEVERITY_ERROR, "Inicial", serialDigitalSeleccionado.getValorInicial().toString(), serialDigitalSeleccionado.getTipoRegistro());
                            return;
                        }

                        if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoEditar", new String[]{"valor", "id", "tipoRegistro"}, serialDigitalSeleccionado.getValorFinal(), serialDigitalSeleccionado.getIdSerialRcxDigital(), serialDigitalSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserDigitalVal", FacesMessage.SEVERITY_ERROR, "Final", serialDigitalSeleccionado.getValorFinal().toString(), serialDigitalSeleccionado.getTipoRegistro());
                            return;
                        }

                        if (jpaSerialrcxdigital.find("Serialrcxdigital.findByRangoEditarCont", new String[]{"valor1", "valor2", "id", "tipoRegistro"}, serialDigitalSeleccionado.getValorFinal(), serialDigitalSeleccionado.getIdSerialRcxDigital(), serialDigitalSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserDigital", FacesMessage.SEVERITY_ERROR, serialDigitalSeleccionado.getValorInicial().toString(), serialDigitalSeleccionado.getValorFinal().toString(), serialDigitalSeleccionado.getTipoRegistro());
                            return;
                        }

                        if (jpaSerialrcxdigital.find("Serialrcxdigital.findByEstadoEditar", new String[]{"estadoRango", "tipoRegistro", "codOficina", "id"}, serialDigitalSeleccionado.getEstadoRango(), serialDigitalSeleccionado.getTipoRegistro(), serialDigitalSeleccionado.getCodOficina(), serialDigitalSeleccionado.getIdSerialRcxDigital()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.rangoEstado", FacesMessage.SEVERITY_ERROR, serialDigitalSeleccionado.getTipoRegistro(), serialDigitalSeleccionado.getCodOficina());
                            return;
                        }

                        if (jpaSircSerial.find("SircSerial.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, serialDigitalSeleccionado.getValorInicial(), serialDigitalSeleccionado.getTipoRegistro()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranserImpresosVal", FacesMessage.SEVERITY_ERROR, "Inicial", serialDigitalSeleccionado.getValorInicial().toString(), serialDigitalSeleccionado.getTipoRegistro());
                            return;
                        }

                        if (serialDigitalSeleccionado.getValorFinal() != null) {
                            BigInteger valorFinal = new BigInteger(String.valueOf(serialDigitalSeleccionado.getValorFinal()));

                            if (jpaSircSerial.find("SircSerial.findByRangoNuevo", new String[]{"valor", "tipoRegistro"}, valorFinal, serialDigitalSeleccionado.getTipoRegistro()) != null) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                        "admser.error.ranserImpresosVal", FacesMessage.SEVERITY_ERROR, "Final", valorFinal, serialDigitalSeleccionado.getTipoRegistro());
                                return;
                            }

                            if (jpaSircSerial.find("SircSerial.findByRangoNuevoCont", new String[]{"valor1", "valor2", "tipoRegistro"}, serialDigitalSeleccionado.getValorInicial(), valorFinal, serialDigitalSeleccionado.getTipoRegistro()) != null) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                        "admser.error.ranserImpresos", FacesMessage.SEVERITY_ERROR, serialDigitalSeleccionado.getValorInicial().toString(), serialDigitalSeleccionado.getValorFinal().toString(), serialDigitalSeleccionado.getTipoRegistro());
                                return;
                            }
                        }
                    } else if (serialDigitalSeleccionado.getEstadoRango().equals("CERRADO")) {

                        Serialrcxdigital datosEstadoCerrado = jpaSerialrcxdigital.find("Serialrcxdigital.findByIdSerialRcxDigital", new String[]{"idSerialRcxDigital"}, serialDigitalSeleccionado.getIdSerialRcxDigital());
                        BigInteger valorInicialAnt = datosEstadoCerrado.getValorInicial();
                        BigInteger valorFinalAnt = datosEstadoCerrado.getValorFinal();
                        BigInteger ultimoUtilizadoAnt =datosEstadoCerrado.getUltimoSerialUtilizado();
                        BigInteger valorInicial = serialDigitalSeleccionado.getValorInicial();
                        BigInteger valorFinal = serialDigitalSeleccionado.getValorFinal();
                        BigInteger ultimoUtilizado =serialDigitalSeleccionado.getUltimoSerialUtilizado();

                        if (valorInicialAnt.compareTo(valorInicial) != 0 || valorFinalAnt.compareTo(valorFinal) != 0 || ultimoUtilizadoAnt.compareTo(ultimoUtilizado) != 0) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "admser.error.estadoCerrado", FacesMessage.SEVERITY_ERROR);
                            return;
                        }

                    }
                    jpaSerialrcxdigital.edit(serialDigitalSeleccionado);
                }
            }

            //Guardar rangos de NUIP
            if (tipoProceso.equals("3")) {

                if (rangosNUIPSeleccionado.getValorInicial() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.valini", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (rangosNUIPSeleccionado.getValorFinal() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.valfin", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (rangosNUIPSeleccionado.getUltimoNUIPUtilizado() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.ultser", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (rangosNUIPSeleccionado.getValorInicial().compareTo(rangosNUIPSeleccionado.getValorFinal()) > 0) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.mayor", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (rangosNUIPSeleccionado.getEstadoRango().trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.estado", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                JpaGenericController<RangosNUIP> jpaRangosNUIP = new JpaGenericController<RangosNUIP>(RangosNUIP.class);
                rangosNUIPSeleccionado.setFechaYHoraGrabacion(new Date());
                rangosNUIPSeleccionado.setUsuario(this.getUserLogin());
                if (rangosNUIPSeleccionado.getIdRangosNUIP() == null) {

                    rangosNUIPSeleccionado.setCodOficina(oficinaSelecionada);

                    if (rangosNUIPSeleccionado.getEstadoRango().equals("CERRADO")) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.creacer", FacesMessage.SEVERITY_ERROR);
                        return;
                    } else if (rangosNUIPSeleccionado.getEstadoRango().equals("EN USO")) {

                        String codigoOfic = "";

                        if (rangosNUIPSeleccionado.getCodOficina() != null) {
                            codigoOfic = rangosNUIPSeleccionado.getCodOficina().getCodOficina();
                        }

                        if (jpaRangosNUIP.find("RangosNUIP.findByOficinaEstadoRango", new String[]{"estadoRango", "codigoOficina"}, rangosNUIPSeleccionado.getEstadoRango(), codigoOfic) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.rangoEstadoNUIP", FacesMessage.SEVERITY_ERROR, codigoOfic);
                            return;
                        }

                    }

                    if (jpaRangosNUIP.find("RangosNUIP.findByRangoNuevo", new String[]{"valor"}, rangosNUIPSeleccionado.getValorInicial()) != null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranser", FacesMessage.SEVERITY_ERROR);
                        return;
                    }

                    if (jpaRangosNUIP.find("RangosNUIP.findByRangoNuevo", new String[]{"valor"}, rangosNUIPSeleccionado.getValorFinal()) != null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranser", FacesMessage.SEVERITY_ERROR);
                        return;
                    }

                    if (jpaRangosNUIP.find("RangosNUIP.findByRangoNuevoCont", new String[]{"valor1", "valor2"}, rangosNUIPSeleccionado.getValorInicial(), rangosNUIPSeleccionado.getValorFinal()) != null) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranser", FacesMessage.SEVERITY_ERROR);
                        return;
                    }

                    jpaRangosNUIP.create(rangosNUIPSeleccionado);
                } else {

                    if (rangosNUIPSeleccionado.getEstadoRango().equals("EN USO")) {

                        if (jpaRangosNUIP.find("RangosNUIP.findByRangoEditar", new String[]{"valor", "id"}, rangosNUIPSeleccionado.getValorInicial(), rangosNUIPSeleccionado.getIdRangosNUIP()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranser", FacesMessage.SEVERITY_ERROR);
                            return;
                        }

                        if (jpaRangosNUIP.find("RangosNUIP.findByRangoEditar", new String[]{"valor", "id"}, rangosNUIPSeleccionado.getValorFinal(), rangosNUIPSeleccionado.getIdRangosNUIP()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranser", FacesMessage.SEVERITY_ERROR);
                            return;
                        }

                        if (jpaRangosNUIP.find("RangosNUIP.findByRangoEditarCont", new String[]{"valor1", "valor2", "id"}, rangosNUIPSeleccionado.getValorInicial(), rangosNUIPSeleccionado.getValorFinal(), rangosNUIPSeleccionado.getIdRangosNUIP()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.ranser", FacesMessage.SEVERITY_ERROR);
                            return;
                        }

                        String codigoOfic = "";

                        if (rangosNUIPSeleccionado.getCodOficina() != null) {
                            codigoOfic = rangosNUIPSeleccionado.getCodOficina().getCodOficina();
                        }

                        if (jpaRangosNUIP.find("RangosNUIP.findByEstadoEditar", new String[]{"estadoRango", "codigoOficina", "id"}, rangosNUIPSeleccionado.getEstadoRango(), codigoOfic, rangosNUIPSeleccionado.getIdRangosNUIP()) != null) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "admser.error.rangoEstadoNUIP", FacesMessage.SEVERITY_ERROR, codigoOfic);
                            return;
                        }

                    } else if (rangosNUIPSeleccionado.getEstadoRango().equals("CERRADO")) {

                        RangosNUIP datosEstadoCerrado = jpaRangosNUIP.find("RangosNUIP.findByIdRangosNUIP", new String[]{"idRangosNUIP"}, rangosNUIPSeleccionado.getIdRangosNUIP());
                        BigInteger valorInicialAnt = datosEstadoCerrado.getValorInicial();
                        BigInteger valorFinalAnt = datosEstadoCerrado.getValorFinal();
                        BigInteger ultimoUtilizadoAnt = datosEstadoCerrado.getUltimoNUIPUtilizado();
                        BigInteger valorInicial = rangosNUIPSeleccionado.getValorInicial();
                        BigInteger valorFinal = rangosNUIPSeleccionado.getValorFinal();
                        BigInteger ultimoUtilizado = rangosNUIPSeleccionado.getUltimoNUIPUtilizado();

                        if (valorInicialAnt.compareTo(valorInicial) != 0 || valorFinalAnt.compareTo(valorFinal) != 0 || ultimoUtilizadoAnt.compareTo(ultimoUtilizado) != 0) {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "admser.error.estadoCerrado", FacesMessage.SEVERITY_ERROR);
                            return;
                        }

                    }
                    jpaRangosNUIP.edit(rangosNUIPSeleccionado);
                }
            }

            //Guardar rangos de folio de libro de varios
            if (tipoProceso.equals("4")) {
                if (codLibroVariosSeleccionado.getPeriodo() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.valini", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (codLibroVariosSeleccionado.getNumLibro() == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.ultfolio", FacesMessage.SEVERITY_ERROR);
                    return;
                }
                
                JpaGenericController<CodLibroVarios> jpaCodLibroVarios = new JpaGenericController<CodLibroVarios>(CodLibroVarios.class);
                codLibroVariosSeleccionado.setFechaYHoraGrabacion(new Date());
                codLibroVariosSeleccionado.setUsuario(this.getUserLogin());
                LibroVariosService libroVService=new LibroVariosService();
                    
                List<Parametro> parametros=libroVService.consultarParametroNroDeFolios();
                int limite=Integer.parseInt(parametros.get(0).getValor());
                if (codLibroVariosSeleccionado.getNumLibro()>limite) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "admser.error.ranpert", FacesMessage.SEVERITY_ERROR);
                    return;
                }
                if (codLibroVariosSeleccionado.getId() == null) {
                    codLibroVariosSeleccionado.setCodOficina(oficinaSelecionada);

//                    if (jpaCodLibroVarios.find("CodLibroVarios.findByPeriodoCodOficinaNuevo", new String[]{"periodo", "codOficina"}, codLibroVariosSeleccionado.getPeriodo(), codLibroVariosSeleccionado.getCodOficina()) != null) {
//                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
//                                "admser.error.ranper", FacesMessage.SEVERITY_ERROR);
//                        return;
//                    }
                    // Modificación por HU-47, Nitolo Inicia
                    if(consultarTomoOficina()){
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "admser.error.ranpertexiste", FacesMessage.SEVERITY_ERROR, codLibroVariosSeleccionado.getTomo(), codLibroVariosSeleccionado.getCodOficina().getCodOficina());
                        // Modificación por HU-47, Nitolo Finaliza
                        return;
                    }

                    jpaCodLibroVarios.create(codLibroVariosSeleccionado);
                } else {
                    
                   
//                    if (jpaCodLibroVarios.find("CodLibroVarios.findByPeriodoCodOficinaEditar", new String[]{"periodo", "codOficina", "id"}, codLibroVariosSeleccionado.getPeriodo(), codLibroVariosSeleccionado.getCodOficina(), codLibroVariosSeleccionado.getId()) != null) {
//                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
//                                "admser.error.ranper", FacesMessage.SEVERITY_ERROR);
//                        return;
//                    }
                    jpaCodLibroVarios.edit(codLibroVariosSeleccionado);
                }
            }

            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "admser.label.ok", FacesMessage.SEVERITY_INFO);
            validarOficina();
        } catch (Exception e) {
            Logger.getLogger(CtrlAdmSeriales.class.getName()).log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "admser.error.gene", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }

    }

    /**
     * <p>Consulta por Serial - Nuip y/o Folio por filtros especificos de
     * admConsultaSeriales.xhtml
     * <br>Creado Manuel Fernando Soto Rey - 29-08-2017</p>
     * 
     * @param llamado
     */
    public void consultaSerialNuipFolio(String llamado) {
        LOG.log(Level.INFO, "Administrar rangos - consulta inicio - {0}", super.getUserLogin());
        listaGeneralConsulta = new ArrayList<>();

        JpaGenericController<Serialrcxdigital> jpaListaCivilDigital = new JpaGenericController<>(Serialrcxdigital.class);
        JpaGenericController<SircSerial> jpaListaCivilImpreso = new JpaGenericController<>(SircSerial.class);
        JpaGenericController<RangosNUIP> jpaRangosNUIP = new JpaGenericController<>(RangosNUIP.class);
        JpaGenericController<CodLibroVarios> jpaCodLibroVarios = new JpaGenericController<>(CodLibroVarios.class);

        List<SircSerial> listaCivilImpreso;
        List<Serialrcxdigital> listaCivilDigital;
        List<RangosNUIP> listaRangosNUIP;
        List<CodLibroVarios> listaLibrosVarios;

        if (getSerialNuipFolio() == null) {
            LOG.log(Level.INFO, "Administrar rangos - consulta SircSerial.findAll - {0}", super.getUserLogin());
            listaCivilImpreso = jpaListaCivilImpreso.findQuery("SircSerial.findAll", null);
        } else {
            LOG.log(Level.INFO, "Administrar rangos - consulta SSircSerial.findByRangoValorInTipoRegistro- {0}", super.getUserLogin());
            listaCivilImpreso = jpaListaCivilImpreso.findQuery("SircSerial.findByRangoValorInTipoRegistro", new String[]{"valor"}, getSerialNuipFolio());
        }

        Iterator<SircSerial> itLCI = listaCivilImpreso.iterator();

        while (itLCI.hasNext()) {
            SircSerial sircSerial = itLCI.next();
            ConsultaSeriales consul = new ConsultaSeriales();
            consul.setTipoProceso("Registro Civil Impreso");
            consul.setTipoRegistro(sircSerial.getTipoRegistro());
            consul.setValorInicial(sircSerial.getValorInicial());
            consul.setValorFinal(sircSerial.getValorFinal());

            if (sircSerial.getCodOficina() != null) {
                consul.setCodOficina(sircSerial.getCodOficina().getCodOficina());
            } else {
                consul.setCodOficina("");
            }

            consul.setEstadoRango(sircSerial.getEstadoRango());
            consul.setComentario(sircSerial.getComentario());
            getListaGeneralConsulta().add(consul);
        }

        if (getSerialNuipFolio() == null) {
            LOG.log(Level.INFO, "Administrar rangos - consulta Serialrcxdigital.findAll {0}", super.getUserLogin());
            listaCivilDigital = jpaListaCivilDigital.findQuery("Serialrcxdigital.findAll", null);
        } else {
            LOG.log(Level.INFO, "Administrar rangos - consulta Serialrcxdigital.findByRangoValorInTipoRegistro {0}", super.getUserLogin());
            listaCivilDigital = jpaListaCivilDigital.findQuery("Serialrcxdigital.findByRangoValorInTipoRegistro", new String[]{"valor"}, getSerialNuipFolio());
        }

        Iterator<Serialrcxdigital> itLCD = listaCivilDigital.iterator();

        while (itLCD.hasNext()) {
            Serialrcxdigital sircRcxSerial = itLCD.next();
            ConsultaSeriales consul = new ConsultaSeriales();
            consul.setTipoProceso("Registro Civil Digital");
            consul.setTipoRegistro(sircRcxSerial.getTipoRegistro());
            consul.setValorInicial(sircRcxSerial.getValorInicial());
            consul.setValorFinal(sircRcxSerial.getValorFinal());
            consul.setCodOficina(sircRcxSerial.getCodOficina());
            consul.setEstadoRango(sircRcxSerial.getEstadoRango());
            consul.setComentario(sircRcxSerial.getComentario());
            getListaGeneralConsulta().add(consul);
        }

        if (getSerialNuipFolio() == null) {
            LOG.log(Level.INFO, "Administrar rangos - RangosNUIP.findAll {0}", super.getUserLogin());
            listaRangosNUIP = jpaRangosNUIP.findQuery("RangosNUIP.findAll", null);
        } else {
            LOG.log(Level.INFO, "Administrar rangos - RangosNUIP.findByRangoNuevo {0}", super.getUserLogin());
            listaRangosNUIP = jpaRangosNUIP.findQuery("RangosNUIP.findByRangoNuevo", new String[]{"valor"}, getSerialNuipFolio());
        }

        Iterator<RangosNUIP> itRN = listaRangosNUIP.iterator();

        while (itRN.hasNext()) {
            RangosNUIP rnuip = itRN.next();
            ConsultaSeriales consul = new ConsultaSeriales();
            consul.setTipoProceso("NUIP");
            consul.setValorInicial(rnuip.getValorInicial());
            consul.setValorFinal(rnuip.getValorFinal());

            if (rnuip.getCodOficina() != null) {
                consul.setCodOficina(rnuip.getCodOficina().getCodOficina());
            } else {
                consul.setCodOficina("");
            }

            consul.setEstadoRango(rnuip.getEstadoRango());
            consul.setComentario(rnuip.getComentario());
            getListaGeneralConsulta().add(consul);
        }

        if (getSerialNuipFolio() == null) {
            LOG.log(Level.INFO, "Administrar rangos - odLibroVarios.findAll {0}", super.getUserLogin());
            listaLibrosVarios = jpaCodLibroVarios.findQuery("CodLibroVarios.findAll", null);
        } else {
            LOG.log(Level.INFO, "Administrar rangos - CodLibroVarios.findByNumLibro {0}", super.getUserLogin());
            listaLibrosVarios = jpaCodLibroVarios.findQuery("CodLibroVarios.findByNumLibro", new String[]{"numLibro"}, getSerialNuipFolio().intValue());
        }

        Iterator<CodLibroVarios> itLB = listaLibrosVarios.iterator();

        while (itLB.hasNext()) {
            CodLibroVarios libro = itLB.next();
            ConsultaSeriales consul = new ConsultaSeriales();
            consul.setTipoProceso("Libro de Varios");

            if (libro.getCodOficina() != null) {
                consul.setCodOficina(libro.getCodOficina().getCodOficina());
            } else {
                consul.setCodOficina("");
            }

            consul.setNumLibro(libro.getNumLibro());
            consul.setPeriodo(libro.getPeriodo());
            consul.setComentario(libro.getComentario());
            getListaGeneralConsulta().add(consul);
        }

        if (llamado.equalsIgnoreCase("inicio")) {
            this.accion = false;
        } else if (llamado.equalsIgnoreCase("pantalla")) {
            setSerialNuipFolio(null);
            this.accion = true;
        }
        
        LOG.log(Level.INFO, "Administrar rangos - consulta fin - {0}", super.getUserLogin());

    }

    public void redirigirInicio() {

        try {
            this.accion = true;
            FacesContext.getCurrentInstance().getExternalContext().redirect("admConsultaSeriales.xhtml");
        } catch (IOException ex) {
            Logger.getLogger(CtrlAdmSeriales.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    public String getProceso() {
        return proceso;
    }

    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    public String getTipoProceso() {
        return tipoProceso;
    }

    public void setTipoProceso(String tipoProceso) {
        this.tipoProceso = tipoProceso;
    }

    public BigInteger getSerialNuipFolio() {
        return serialNuipFolio;
    }

    public void setSerialNuipFolio(BigInteger serialNuipFolio) {
        this.serialNuipFolio = serialNuipFolio;
    }

    public List<Oficina> getOficinaLista() {
        return oficinaLista;
    }

    public void setOficinaLista(List<Oficina> oficinaLista) {
        this.oficinaLista = oficinaLista;
    }

    public Oficina getOficinaSelecionada() {
        return oficinaSelecionada;
    }

    public void setOficinaSelecionada(Oficina oficinaSelecionada) {
        this.oficinaSelecionada = oficinaSelecionada;
    }

    public List<Oficina> getOficinasGuardadas() {
        return oficinasGuardadas;
    }

    public void setOficinasGuardadas(List<Oficina> oficinasGuardadas) {
        this.oficinasGuardadas = oficinasGuardadas;
    }

    public List<Oficina> getOficinasFiltradas() {
        return oficinasFiltradas;
    }

    public void setOficinasFiltradas(List<Oficina> oficinasFiltradas) {
        this.oficinasFiltradas = oficinasFiltradas;
    }

    public List<SircSerial> getSircSerialLista() {
        return sircSerialLista;
    }

    public void setSircSerialLista(List<SircSerial> sircSerialLista) {
        this.sircSerialLista = sircSerialLista;
    }

    public SircSerial getSircSerialSeleccionado() {
        return sircSerialSeleccionado;
    }

    public void setSircSerialSeleccionado(SircSerial sircSerialSeleccionado) {
        this.sircSerialSeleccionado = sircSerialSeleccionado;
    }

    public List<Serialrcxdigital> getSerialDigitalLista() {
        return serialDigitalLista;
    }

    public void setSerialDigitalLista(List<Serialrcxdigital> serialDigitalLista) {
        this.serialDigitalLista = serialDigitalLista;
    }

    public Serialrcxdigital getSerialDigitalSeleccionado() {
        return serialDigitalSeleccionado;
    }

    public void setSerialDigitalSeleccionado(Serialrcxdigital serialDigitalSeleccionado) {
        this.serialDigitalSeleccionado = serialDigitalSeleccionado;
    }

    public List<RangosNUIP> getRangosNUIPLista() {
        return rangosNUIPLista;
    }

    public void setRangosNUIPLista(List<RangosNUIP> rangosNUIPLista) {
        this.rangosNUIPLista = rangosNUIPLista;
    }

    public RangosNUIP getRangosNUIPSeleccionado() {
        return rangosNUIPSeleccionado;
    }

    public void setRangosNUIPSeleccionado(RangosNUIP rangosNUIPSeleccionado) {
        this.rangosNUIPSeleccionado = rangosNUIPSeleccionado;
    }

    public List<CodLibroVarios> getCodLibroVariosLista() {
        return codLibroVariosLista;
    }

    public void setCodLibroVariosLista(List<CodLibroVarios> codLibroVariosLista) {
        this.codLibroVariosLista = codLibroVariosLista;
    }

    public CodLibroVarios getCodLibroVariosSeleccionado() {
        return codLibroVariosSeleccionado;
    }

    public void setCodLibroVariosSeleccionado(CodLibroVarios codLibroVariosSeleccionado) {
        this.codLibroVariosSeleccionado = codLibroVariosSeleccionado;
    }

    public List<ConsultaSeriales> getListaGeneralConsulta() {
        return listaGeneralConsulta;
    }

    public void setListaGeneralConsulta(List<ConsultaSeriales> listaGeneralConsulta) {
        this.listaGeneralConsulta = listaGeneralConsulta;
    }

    public boolean isAccion() {
        return accion;
    }

    public void setAccion(boolean accion) {
        this.accion = accion;
    }

    private SelectItem[] opcionesTipoRegistro;
    private SelectItem[] opcionesTipoProceso;
    private SelectItem[] estadoSerial;

    public SelectItem[] getOpcionesTipoRegistro() {

        opcionesTipoRegistro = new SelectItem[4];
        opcionesTipoRegistro[0] = new SelectItem("", "Seleccione");
        opcionesTipoRegistro[1] = new SelectItem("RCN", "RCN");
        opcionesTipoRegistro[2] = new SelectItem("RCD", "RCD");
        opcionesTipoRegistro[3] = new SelectItem("RCM", "RCM");

        return opcionesTipoRegistro;
    }

    public SelectItem[] getOpcionesTipoProceso() {

        opcionesTipoProceso = new SelectItem[5];
        opcionesTipoProceso[0] = new SelectItem("", "Seleccione");
        opcionesTipoProceso[1] = new SelectItem("Registro Civil Impreso", "Registro Civil Impreso");
        opcionesTipoProceso[2] = new SelectItem("Registro Civil Digital", "Registro Civil Digital");
        opcionesTipoProceso[3] = new SelectItem("NUIP", "NUIP");
        opcionesTipoProceso[4] = new SelectItem("Libro de Varios", "Libro de Varios");

        return opcionesTipoProceso;
    }

    public SelectItem[] getEstadoSerial() {

        estadoSerial = new SelectItem[4];
        estadoSerial[0] = new SelectItem("", "Seleccione");
        estadoSerial[1] = new SelectItem("DISPONIBLE", "DISPONIBLE");
        estadoSerial[2] = new SelectItem("EN USO", "EN USO");
        estadoSerial[3] = new SelectItem("CERRADO", "CERRADO");

        return estadoSerial;
    }

    /**
     * Año actual para validacion de pantalla
     *
     * Manuel Fernando Soto - 27-09-2017
     *
     * @return año actual
     */
    public int anioActual() {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        return year;
    }
    
    /**
     * Método encargado de realizar la redirección al menu principal.
     */
    public void regresar(){
        try {
            String item = (String)super.getRequestParameterMap().get("item");
            FacesContext.getCurrentInstance().getExternalContext().redirect("admSeriales.xhtml?item=" + item);
        } catch (IOException ex) {
            Logger.getLogger(CtrlAdmSeriales.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    /**
     * HU-47
	 * Método para editar/leer el tomo
     *
     * Maria Camila Herrera - Nitolo - 20221224
     *
     * @return mostrar
     */
    public Boolean mostrarTomo(){
        JpaGenericController<CodLibroVarios> jpaCodLibroVarios = new JpaGenericController<>(CodLibroVarios.class);
        return jpaCodLibroVarios.find("CodLibroVarios.findByTomoOficina", new String[]{"codOficina"}, codLibroVariosSeleccionado.getCodOficina()) != null;
    }
    // Adición por HU-47, Nitolo Inicia
    /**
     * Método que valida si existe un
     * mismo tomo en una oficina
     *
     * Harold Andrés Alzate Betancur - 07/03/2023
     *
     * @return true si existe tomo, false si no
     */
    public Boolean consultarTomoOficina(){
        JpaGenericController<CodLibroVarios> jpaCodLibroVarios = new JpaGenericController<>(CodLibroVarios.class);
        return jpaCodLibroVarios.find("CodLibroVarios.findByCodOficinaTomo"
                , new String[]{"codOficina", "tomo"}, codLibroVariosSeleccionado.getCodOficina(), codLibroVariosSeleccionado.getTomo()) != null;
    }

    public boolean isEditarTomo() {
        return editarTomo;
    }

    public void setEditarTomo(boolean editarTomo) {
        this.editarTomo = editarTomo;
    }
    // Adición por HU-47, Nitolo Finaliza
}
