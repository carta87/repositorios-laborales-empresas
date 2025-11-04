/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.business.dto.NotasRCNDTO;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.ActoLibroVarios;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.CodLibroVarios;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_LISTA_NULA;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.HijoLegitimadoParser;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import co.gov.rnec.srcw.utilities.NotaParser;

/**
 * Clase que contiene los métodos para llevar a cabo la grabación e impresión
 * del libro de varios
 * 
 * <p>Modificacion</p>
 * <p>Se cambia el tipo de objeto del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</p>
 * <p>Jose Polo 24/10/2018</p>
 * 
 * @author LEONARDO HERRERA ROJAS
 *
 * Fecha Creación: 16-04-2016
 */
@ManagedBean
@ViewScoped
public class CtrlLibroVariosNota extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(CtrlLibroVariosNota.class.getName());
    private static final String ESTADO_AUTORIZADO = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
    private static final String ESTADO_INTERFACE_IRG = PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG");
    private static final String ESTADO_CONFIRMACION_GRABADO = PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO");
    private static final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
    private static final String SIRC_ESTADO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
    private static final String SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
    private static final String TIPO_PERFIL_FUNCIONARIOS_RCX = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_RCX");
    private static final String TIPO_PERFIL_FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");
    private static final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");
    private static final String TIPO_REGISTRO_MATRIMONIO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");
    private static final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    private static final String TIPO_DOCUMENTO_CEDULA = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA");
    private static final String TARJETA_DE_IDENTIDAD = PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD");

    //Variable para definir el estado del proceso
    private String proceso;

    //Tipo de libro de varios que se va a generar
    private String tipoProceso;

    //Tipo de registro para la consulta
    private String tipoRegistro;

    //Tipo de busqueda en la base de datos
    private boolean buscaPorSerial = true;
    private String serial;
    private Date fechaInscripcion;
    private String nombre1;
    private String nombre2;
    private String apellido1;
    private String apellido2;
    private List<Sexo> listaSexo;
    private Sexo sexo;
    private Date fechaActo;

    //actos del libro de varios
    private List<ActoLibroVarios> listaActos;
    private ActoLibroVarios actoSeleccionado;

    private List<CtrlLibroVariosConsulta> listaRcx;
    private CtrlLibroVariosConsulta rcxSeleccionado;

    //usuario conectado
    private SgrUsuario usuario;
    private Oficina oficina;

    //Oficinas del usuario
    private List<String> oficinaUsuario;

    //varisbles generales del proceso
    private String consulta;
    private Query query;

    //datos adicionales del libro de varios
    private List<HijoLegitimo> listaHijoLegitimo;
    private String descBefeniciarios;
    private String infoAdicional;
    private Integer numLibro;
    private Long numTomo;
    private Oficina oficinaRcx;
    private Integer registro;
    private Integer periodo;
    private Boolean cancelarProceso = false;
    private Boolean presentarHijos = false;

    //Información del declarante
    private List<Particula> listaParticula;
    private List<ClaseDoc> listaClaseDoc;
    private ClaseDoc claseDocDeclarante;
    private String numDocDeclarante;
    private String primerApellidoDeclarante;
    private String segundoApellidoDeclarante;
    private String primerNombreDeclarante;
    private String segundoNombreDeclarante;
    private String particulaDeclarante;

    private String claseDocReg;
    private String numDocReg;
    private Date fecDocReg;
    private String ofiDocReg;
    
    /**
     * Codigo del tipo de evento inscripcion "IN" tabla {@code tipoEventowRCx}
     */
    public static final String COD_TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");
    // Ajustes por HU-47 Nitolo Inicia 
    /**
     * Objeto para manejar la persistencia del libro de varios
     */
    JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<>(LibroVarios.class);
    
    /**
     * Atributo para el manejo específico de errores en el log
     */
    private String logString;
    
    /**
     * Atributo de entidad de LibroVarios
     */
    LibroVarios libro;
    
    private final String LIBVAR_ERROR_ESTADO_SIRC = "libvar.error.estadoSIRC";
    // Ajustes por HU-47 Nitolo Finaliza
    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     * 
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora la Informacion del usuario se obtiene desde la sesion</li>
     * <li>Ahora se valida el perfil asociado al rol y no el grupo</li>
     * </ul>
     * 
     * <p>Jose Polo - 24/10/2018</p>
     */
    @PostConstruct
    public void init() {

        //Obtener información del usuario
        
        usuario = (SgrUsuario)super.getFromSession("usuario");
        oficina = usuario.getIdOficina();
        String perfil = super.getPerfil(usuario);
        //oficinas del usuario
        oficinaUsuario = new ArrayList<>();
        if (perfil.equals(TIPO_PERFIL_FUNCIONARIOS_RCX)) {
            oficinaUsuario.add(oficina.getCodOficina());
            this.proceso = "VL-1";
        } else if (perfil.equals(TIPO_PERFIL_FUNCIONARIOS_CLINICAS_HOSPITALES)) {
            tipoProceso = "1";
            validarTipoProceso();
        }
    }

    /**
     * Validar la forma en que se va a grabar el libro de varios
     *
     * Leonardo Herrera Rojas - 16-04-2016
     */
    public void validarTipoProceso() {
        try {
            if (tipoProceso.isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "libvar.error.nopro", FacesMessage.SEVERITY_ERROR);
                return;
            }

            if (Integer.parseInt(tipoProceso) > 0) {
                String modulo = (String) super.getRequestParameterMap().get("modulo");
                String item = (String) super.getRequestParameterMap().get("item");

                FacesContext.getCurrentInstance().getExternalContext()
                        .redirect("libroVariosEmision.xhtml?modulo=" + modulo + "&item=" + item);

                return;
            }

            JpaGenericController<Sexo> jpaSexo = new JpaGenericController<Sexo>(Sexo.class);
            listaSexo = jpaSexo.findQuery("Sexo.findAll", null);

            this.proceso = "VL-2";

        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, e.getMessage());
            System.out.println("Error cancelando nota de libro de varios: " + e.getMessage());
        }
    }

    /**
     * Presentar los registros pendientes de generar libro de varios
     *
     * Leonardo Herrera Rojas - 16-04-2016
     */
    public void presentarRegistros() {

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

        if (oficinaUsuario.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.permiso", FacesMessage.SEVERITY_ERROR);
            return;
        }

        listaRcx = new ArrayList<CtrlLibroVariosConsulta>();

        if (tipoRegistro.equals(TIPO_REGISTRO_DEFUNCION)) {
            consultarRCD();
        }

        if (tipoRegistro.equals(TIPO_REGISTRO_MATRIMONIO)) {
            consultarRCM();
        }

        if (tipoRegistro.equals(TIPO_REGISTRO_NACIMIENTO)) {
            consultarRCN();
        }

        if (listaRcx.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.sinreg", FacesMessage.SEVERITY_ERROR);
            return;
        }
        this.proceso = "VL-3";
    }

    /**
     * Consultar y presentar el listado de actos disponibles para el libro de
     * varios
     *
     * Leonardo Herrera Rojas - 16-04-2016
     *
     */
    public void presentarActos() {
        //validar si se selecciono un registro para procesar
        if (rcxSeleccionado == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.norcx", FacesMessage.SEVERITY_ERROR);
            return;
        }

        //consultar los tipos de acto disponibles
        JpaGenericController<ActoLibroVarios> jpaActoLibroVarios = new JpaGenericController<ActoLibroVarios>(ActoLibroVarios.class);
        listaActos = (List<ActoLibroVarios>) jpaActoLibroVarios.findQuery("ActoLibroVarios.findAll", null, null);

        this.proceso = "VL-4";
    }

    /**
     * Consultar la información del registro y personas beneficiadas para
     * presentar en el formulario de registro.
     *
     * Leonardo Herrera Rojas - 16-04-2016
     *
     */
    public void consultarDatos() {
        if (actoSeleccionado == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.sinacto", FacesMessage.SEVERITY_ERROR);
            return;
        }

        listaClaseDoc = new ArrayList<ClaseDoc>();
        JpaGenericController<ClaseDoc> jpaClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
        listaClaseDoc.add(jpaClaseDoc.find(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA")));
        listaClaseDoc.add(jpaClaseDoc.find(PropertyGetter.getConfigProperty("CEDULA_EXTRANJERA")));
        listaClaseDoc.add(jpaClaseDoc.find(PropertyGetter.getConfigProperty("DOCUMENTO_EXTRANJERO")));
        listaClaseDoc.add(jpaClaseDoc.find(PropertyGetter.getConfigProperty("PASAPORTE")));
        listaClaseDoc.add(jpaClaseDoc.find(TARJETA_DE_IDENTIDAD));

        //hallar lista de particulas
        JpaGenericController<Particula> jpaParticula = new JpaGenericController<Particula>(Particula.class);
        listaParticula = jpaParticula.findQuery("Particula.findAll", null);

        //hallar un municipio de la oficina
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio m = daoMpio.find("Mpio.findByLugar",
                new String[]{"pais", "depto", "mpio"},
                this.oficina.getPais(),
                this.oficina.getDepto(),
                this.oficina.getMpio());
        oficina.setMpioDescripcion(m != null ? m.getDescripcion() : "");

        oficinaRcx = rcxSeleccionado.getOficina();
        registro = rcxSeleccionado.getIdRcx();
        periodo = Integer.parseInt(DateOperations.getFechaFormateada(new Date(), "yyyy"));

        //validar la informacion de hijos lejitimos
        if (tipoRegistro.equals(TIPO_REGISTRO_MATRIMONIO)
                && (actoSeleccionado.getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_RECO_HIJOS_NATURALES"))
                || actoSeleccionado.getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_LEGITIMACIONES")))) {

            listaHijoLegitimo = new ArrayList<HijoLegitimo>();
            if (rcxSeleccionado.getTabla().equals("RCM")) {
                for (int i = 0; i < rcxSeleccionado.getRcm().getHijosLegitimos().size(); i++) {
                    if (!validarHijoLegitimo(rcxSeleccionado.getRcm().getHijosLegitimos().get(i))) {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "libvar.error.malhijo", FacesMessage.SEVERITY_ERROR);
                        return;
                    }
                }
                listaHijoLegitimo = rcxSeleccionado.getRcm().getHijosLegitimos();
            }

            if (rcxSeleccionado.getTabla().equals("SircRCM")) {
                try {
                    HijoLegitimo hijo1 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados1());
                    if (hijo1 != null) {
                        listaHijoLegitimo.add(hijo1);
                    }
                    HijoLegitimo hijo2 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados2());
                    if (hijo2 != null) {
                        listaHijoLegitimo.add(hijo2);
                    }
                    HijoLegitimo hijo3 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados3());
                    if (hijo3 != null) {
                        listaHijoLegitimo.add(hijo3);
                    }
                    HijoLegitimo hijo4 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados4());
                    if (hijo4 != null) {
                        listaHijoLegitimo.add(hijo4);
                    }
                    HijoLegitimo hijo5 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados5());
                    if (hijo5 != null) {
                        listaHijoLegitimo.add(hijo5);
                    }
                    HijoLegitimo hijo6 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados6());
                    if (hijo6 != null) {
                        listaHijoLegitimo.add(hijo6);
                    }
                    HijoLegitimo hijo7 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados7());
                    if (hijo7 != null) {
                        listaHijoLegitimo.add(hijo7);
                    }
                    HijoLegitimo hijo8 = HijoLegitimadoParser.stringToHijo(rcxSeleccionado.getSircRCM().getDatosHijosLegitimados8());
                    if (hijo8 != null) {
                        listaHijoLegitimo.add(hijo8);
                    }
                } catch (Exception e) {
                    listaHijoLegitimo.clear();
                }
            }
            presentarHijos = true;
        } else {
            presentarHijos = false;
        }
        this.proceso = "VL-5";
    }

    /**
     * Validar la información ingresada y presentar los mensajes adecuados en
     * caso de ser una clínica u hospital
     *
     * Leonardo Herrera Rojas - 16-04-2016
     *
     */
    public void validarDatos() {
        if (claseDocDeclarante == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.faltaclasedoc", FacesMessage.SEVERITY_ERROR);
            return;
        }

        if (numDocDeclarante.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.faltanumdoc", FacesMessage.SEVERITY_ERROR);
            return;
        }

        if (primerApellidoDeclarante == null || primerApellidoDeclarante.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.faltapriape", FacesMessage.SEVERITY_ERROR);
            return;
        }

        if (primerNombreDeclarante == null || primerNombreDeclarante.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.faltaprinom", FacesMessage.SEVERITY_ERROR);
            return;
        }

        if (!claseDocReg.isEmpty() && (numDocReg.isEmpty() || ofiDocReg.isEmpty() || fecDocReg == null)) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.sindocreg", FacesMessage.SEVERITY_ERROR);
            return;
        }

        if (claseDocReg.isEmpty() && (!numDocReg.isEmpty() || !ofiDocReg.isEmpty() || fecDocReg != null)) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.sincladocreg", FacesMessage.SEVERITY_ERROR);
            return;
        }
        grabar();
    }

    /**
     * Consultar el consecutivo del libro para la oficina y el año que se
     * procesa
     *
     * Leonardo Herrera Rojas - 16-04-2016
     * 
     * <p>Modificacion</p>
     * <p>Se hacen ajustes para que se consulte el consecutivo del folio 
     * y se valida para que su máximo sea lo parametrizado en el sistema</p>
     * <p>Harold Andres Alzate Betancur 9/03/2023</p>
     *
     */
    public void consultarConsecutivo() {
       try {
            JpaGenericController<CodLibroVarios> jpaCodLibroVarios = new JpaGenericController<CodLibroVarios>(CodLibroVarios.class);
            EntityManager em = jpaCodLibroVarios.getEntityManager();

            consulta = "SELECT r FROM CodLibroVarios r "
                    + " WHERE r.codOficina.codOficina = :codOficina"
                    + " order by r.periodo desc, r.tomo desc, r.numLibro desc";

            query = em.createQuery(consulta);
            query.setParameter("codOficina", oficina.getCodOficina());
            
            LibroVariosService libroVService = new LibroVariosService();
            List<Parametro> parametros = libroVService.consultarParametroNroDeFolios();
            int NRO_FOLIOS_PARAM = Integer.parseInt(parametros.get(0).getValor());

            if (!query.getResultList().isEmpty()) {
                CodLibroVarios codLibro = (CodLibroVarios) query.getResultList().get(0);
                Integer periodoActual = Integer.parseInt(DateOperations.getFechaFormateada(new Date(), "yyyy"));
                if (codLibro != null) {
                    if(codLibro.getNumLibro() + 1 <= NRO_FOLIOS_PARAM){
                        numLibro = codLibro.getNumLibro() + 1;
                        numTomo = codLibro.getTomo();
                    } else {
                        numTomo = codLibro.getTomo() + 1;
                        codLibro.setTomo(numTomo);
                        numLibro = 1;
                    }
                    CodLibroVarios codLibroNew = new CodLibroVarios();
                    codLibroNew.setCodOficina(codLibro.getCodOficina());
                    codLibroNew.setPeriodo(periodoActual);
                    codLibroNew.setTomo(numTomo);
                    codLibroNew.setNumLibro(numLibro);
                    codLibroNew.setComentario(codLibro.getComentario());
                    codLibroNew.setUsuario(this.getUserLogin());
                    codLibroNew.setFechaYHoraGrabacion(new Date());
                    if(!numLibro.equals(1) || codLibro.getNumLibro().equals(0)){
                        codLibroNew.setId(codLibro.getId());
                    }
                    jpaCodLibroVarios.edit(codLibroNew);
                } 
            } else {
                numLibro = 1;
                numTomo = 1L;
                CodLibroVarios codLibro = new CodLibroVarios();
                codLibro.setCodOficina(oficina);
                codLibro.setTomo(numTomo);
                codLibro.setNumLibro(numLibro);
                codLibro.setPeriodo(periodo);
                jpaCodLibroVarios.create(codLibro);
            }
        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, e.getMessage());
            System.out.println("Error grabando consecutivo de libro de varios: " + e.getMessage());
        }
    }
    
    // Ajustes por HU-47 Nitolo Inicia
    /**
     * Método encargado de lanzar error cuando el estado en SIRC
     * no es válido
     * 
     * @author Harold Andrés Alzate Betancur, Fecha 16-03-2023
     * @throws java.lang.Exception
     */
    private void lanzarErrorEstadoSIRC() throws Exception{
        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
            LIBVAR_ERROR_ESTADO_SIRC, FacesMessage.SEVERITY_FATAL, rcxSeleccionado.getSircRCNNuip().getEstado());
        logString = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, LIBVAR_ERROR_ESTADO_SIRC, rcxSeleccionado.getSircRCNNuip().getEstado());
        throw new Exception();
    }
    
    /**
     * Grabar la información del libro de varios y cambiar el estado del
     * registro expedido a grabado
     *
     * Leonardo Herrera Rojas - 16-04-2016
     *
     * <p>Modificacion</p>
     * <p>Se hacen ajustes para que se asigne el tomo y el folio en la nota
     * a libro de varios de registros con estado valido en SIRC</p>
     * <p>Harold Andres Alzate Betancur - 9/03/2023</p>
     * 
     */
    private void grabar() {
        logString = "";
        libro = new LibroVarios();
        try {
            libro.setTipoRcx(tipoRegistro);
            libro.setDescBeneficiarios(descBefeniciarios);
            libro.setFechaGrabacion(new Date());
            libro.setIdActo(actoSeleccionado);
            libro.setIdRcx(registro);
            libro.setSerial(rcxSeleccionado.getSerial());
            libro.setFechaInscripcion(rcxSeleccionado.getFechaInscripcion());
            libro.setObservaciones(infoAdicional);
            libro.setOficinaRcx(oficinaRcx);
            libro.setOficinaExpide(oficina);
            libro.setPeriodo(periodo);
            libro.setOrigenLibro("Nota Posterior RCX"); 
            libro.setUsuario(usuario.getLogin());
            libro.setClaseDocDeclarante(claseDocDeclarante);
            libro.setNumDocDeclarante(numDocDeclarante);
            libro.setNombre1Declarante(primerNombreDeclarante);
            libro.setNombre2Declarante(segundoNombreDeclarante);
            libro.setApellido1Declarante(primerApellidoDeclarante);
            libro.setApellido2Declarante(segundoApellidoDeclarante);
            libro.setClaseDocReg(claseDocReg);
            libro.setNumDocReg(numDocReg);
            libro.setFecDocReg(fecDocReg);
            libro.setOfiDocReg(ofiDocReg);
            
            if (tipoRegistro.equals(TIPO_REGISTRO_NACIMIENTO)) {
                if(rcxSeleccionado.getSircRCNNuip() == null && rcxSeleccionado.getSircRCNNip() == null){
                    final String LIBVAR_ERROR_SIRC_RCN_NULL = "libvar.error.sircRcnNULL";
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        LIBVAR_ERROR_SIRC_RCN_NULL, FacesMessage.SEVERITY_FATAL, rcxSeleccionado.getSerial());
                    logString = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, LIBVAR_ERROR_SIRC_RCN_NULL, rcxSeleccionado.getSerial());
                    throw new Exception();
                } else {
                    if(rcxSeleccionado.getSircRCNNuip() != null){
                        if(rcxSeleccionado.getSircRCNNuip().getEstado().equals(SIRC_ESTADO_VALIDO)
                            || rcxSeleccionado.getSircRCNNuip().getEstado().equals(SIRC_ESTADO_ANOMALO_VALIDO)
                            || rcxSeleccionado.getSircRCNNuip().getEstado().equals(SIRC_ESTADO_REEMPLAZADO_VALIDO)
                            || rcxSeleccionado.getSircRCNNuip().getEstado().equals(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO)){
                            procesarLibroVariosRCN();
                        } else {
                            lanzarErrorEstadoSIRC();
                        }
                    } else {
                        if(rcxSeleccionado.getSircRCNNip().getEstado().equals(SIRC_ESTADO_VALIDO)
                            || rcxSeleccionado.getSircRCNNip().getEstado().equals(SIRC_ESTADO_ANOMALO_VALIDO)
                            || rcxSeleccionado.getSircRCNNip().getEstado().equals(SIRC_ESTADO_REEMPLAZADO_VALIDO)
                            || rcxSeleccionado.getSircRCNNip().getEstado().equals(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO)){
                            procesarLibroVariosRCN();
                        } else {
                            lanzarErrorEstadoSIRC();
                        }
                    }
                }
            }

            if (tipoRegistro.equals(TIPO_REGISTRO_MATRIMONIO)) {
                if(rcxSeleccionado.getSircRCM() != null){
                    if(rcxSeleccionado.getSircRCM().getEstado().equals(SIRC_ESTADO_VALIDO)
                        || rcxSeleccionado.getSircRCM().getEstado().equals(SIRC_ESTADO_ANOMALO_VALIDO)
                        || rcxSeleccionado.getSircRCM().getEstado().equals(SIRC_ESTADO_REEMPLAZADO_VALIDO)
                        || rcxSeleccionado.getSircRCM().getEstado().equals(SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO)){
                        if(rcxSeleccionado.getSerial() != null && !rcxSeleccionado.getSerial().isEmpty()){
                            consultarConsecutivo();
                            libro.setTomo(numTomo);
                            libro.setNumLibro(numLibro);
                            jpaLibroVarios.create(libro);
                        } else {
                            final String LIBVAR_ERROR_SERIAL_RCM_NULL = "libvar.error.serialRcmNULL";
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                LIBVAR_ERROR_SERIAL_RCM_NULL, FacesMessage.SEVERITY_FATAL);
                            logString = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, LIBVAR_ERROR_SERIAL_RCM_NULL);
                            throw new Exception();
                        }
                    } else {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            LIBVAR_ERROR_ESTADO_SIRC, FacesMessage.SEVERITY_FATAL, rcxSeleccionado.getSircRCM().getEstado());
                        logString = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, LIBVAR_ERROR_ESTADO_SIRC, rcxSeleccionado.getSircRCM().getEstado());
                        throw new Exception();
                    }
                } else {
                    final String LIBVAR_ERROR_SIRC_RCM_NULL = "libvar.error.sircRcmNULL";
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        LIBVAR_ERROR_SIRC_RCM_NULL, FacesMessage.SEVERITY_FATAL, rcxSeleccionado.getSerial());
                    logString = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, LIBVAR_ERROR_SIRC_RCM_NULL, rcxSeleccionado.getSerial());
                    throw new Exception();
                }
            }
            
            if (tipoRegistro.equals(TIPO_REGISTRO_DEFUNCION)) {
                if(rcxSeleccionado.getSircRCD() != null){
                    if(rcxSeleccionado.getSircRCD().getEstado().equals(PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO"))){
                        if(rcxSeleccionado.getSerial() != null && !rcxSeleccionado.getSerial().isEmpty()){
                            consultarConsecutivo();
                            libro.setTomo(numTomo);
                            libro.setNumLibro(numLibro);
                            jpaLibroVarios.create(libro);
                        } else {
                            final String LIBVAR_ERROR_SERIAL_RCD_NULL = "libvar.error.serialRcdNULL";
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                LIBVAR_ERROR_SERIAL_RCD_NULL, FacesMessage.SEVERITY_FATAL);
                            logString = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, LIBVAR_ERROR_SERIAL_RCD_NULL);
                            throw new Exception();
                        }
                    } else {
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            LIBVAR_ERROR_ESTADO_SIRC, FacesMessage.SEVERITY_FATAL, rcxSeleccionado.getSircRCD().getEstado());
                        logString = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, LIBVAR_ERROR_ESTADO_SIRC, rcxSeleccionado.getSircRCD().getEstado());
                        throw new Exception();
                    }
                } else {
                    final String LIBVAR_ERROR_SIRC_RCD_NULL = "libvar.error.sircRcdNULL";
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        LIBVAR_ERROR_SIRC_RCD_NULL, FacesMessage.SEVERITY_FATAL, rcxSeleccionado.getSerial());
                    logString = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, LIBVAR_ERROR_SIRC_RCD_NULL, rcxSeleccionado.getSerial());
                    throw new Exception();
                }
            }
            this.proceso = "VL-6";

        } catch (Exception e) {
            LOG.info(logString);
        }
    }
    
    /**
     * Método encargado de procesar el libro de varios del RCN
     * 
     * @author Harold Andrés Alzate Betancur, Fecha 16-03-2023
     * @throws java.lang.Exception
     */
    private void procesarLibroVariosRCN() throws Exception{
        if(rcxSeleccionado.getSerial() != null && !rcxSeleccionado.getSerial().isEmpty()){
            consultarConsecutivo();
            libro.setTomo(numTomo);
            libro.setNumLibro(numLibro);
            jpaLibroVarios.create(libro);
       } else {
            final String LIBVAR_ERROR_SERIAL_RCN_NULL = "libvar.error.serialRcnNULL";
           super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
               LIBVAR_ERROR_SERIAL_RCN_NULL, FacesMessage.SEVERITY_FATAL);
           logString = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, LIBVAR_ERROR_SERIAL_RCN_NULL);
           throw new Exception();
       }
    }
    // Ajustes por HU-47 Nitolo Finaliza
    
    /**
     * Método en cargado de consultar las notas filtrando 
     * con el tipo de RCx y el código antecedente
     * @param codTipoRegistro el tipo de registro
     * 
     * @param codigoAntecedente el código antecedente
     * 
     * @author Harold Andrés Alzate Betancur, Fecha 10-01-2023
     * @return lista con resultados de notas
     * @throws java.lang.Exception
     */
    public List<TipoAntecedenteNotaRCx> consultarNotas(String codTipoRegistro, String codigoAntecedente) throws Exception {
        try {
            JpaGenericController<TipoAntecedenteNotaRCx> daoDeclarantes;
            daoDeclarantes = new JpaGenericController<>(TipoAntecedenteNotaRCx.class, JpaGenericController.SRCW);

            List<TipoAntecedenteNotaRCx> notas;
            notas = daoDeclarantes.findQuery("TipoAntecedenteNotaRCx.findByAntecedenteAndRCAndEvento", new String[]{"tipoRC", "tipoEventoRCx", "codTipoDocAntecedente", "aplica"},
                  codTipoRegistro, COD_TIPO_EVENTO_INSCRIPCION, codigoAntecedente, true);
            return notas;
        } catch (Exception ex) {
            throw new Exception(ex);
        }
    }

    /**
     * Actualizar los datos del declarante (cuando el tipo de declarante es
     * persona natural) en el formulario si se encuentra en las tablas de Ani,
     * RCN o Sirc
     *
     * @author Leonardo Herrera Rojas Fecha 28-05-2015
     */
    public void actualizarDatosDeclarante() {
        if (claseDocDeclarante.getClaseDoc().equals(TIPO_DOCUMENTO_CEDULA)
                || claseDocDeclarante.getClaseDoc().equals(TARJETA_DE_IDENTIDAD)) {
            primerApellidoDeclarante = null;
            segundoApellidoDeclarante = null;
            primerNombreDeclarante = null;
            segundoNombreDeclarante = null;
            particulaDeclarante = null;
        }
        if (claseDocDeclarante != null) {
            if (claseDocDeclarante.getClaseDoc().equals(TIPO_DOCUMENTO_CEDULA)) {
                Ani ani = buscarDocumentoAni(numDocDeclarante);
                if (ani != null) {
                    primerApellidoDeclarante = ani.getANIApellido1();
                    segundoApellidoDeclarante = ani.getANIApellido2();
                    primerNombreDeclarante = ani.getANINombre1();
                    segundoNombreDeclarante = ani.getANINombre2();
                    if (ani.getPARId() != null) {
                        particulaDeclarante = ani.getPARId().toString();
                    }
                }
            } else if (claseDocDeclarante.getClaseDoc().equals(TARJETA_DE_IDENTIDAD)) {
                SircTI sircti = buscarDocumentoSircTI(numDocDeclarante);
                if (sircti != null) {
                    primerApellidoDeclarante = sircti.getApellido1();
                    segundoApellidoDeclarante = sircti.getApellido2();
                    primerNombreDeclarante = sircti.getNombre1();
                    segundoNombreDeclarante = sircti.getNombre2();
                }
            }
        }
    }

    /**
     * Buscar registros en la tabla ANI por numero de documento (nuip) que
     * coincidan con unos codigos de vigencia
     *
     * @param numDoc El numero de documento a comparar comparar
     * @return El registro ANI encontrado
     *
     * @author Leonardo Herrera Rojas Fecha 24-02-2015
     */
    public Ani buscarDocumentoAni(String numDoc) {
        Ani ani = null;
        try {
            Long.parseLong(numDoc);
        } catch (NumberFormatException nfe) {
            return ani;
        }

        JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
        List<Integer> codigosVigencia = new ArrayList<Integer>();
        codigosVigencia.add(Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_VIGENTE")));
        codigosVigencia.add(Integer.parseInt(PropertyGetter.getConfigProperty("VIGENCIA_BAJA_POR_PERDIDA_O_SUSPENSION_DE_LOS_DERECHOS_POLITICOS")));

        String namedQuery = "Ani.findByNuip_CodigosVIGId";
        String[] parametros = {"aNINuip", "vIGIdCodigos"};
        Object[] valores = {Long.parseLong(numDoc), codigosVigencia};
        List<Ani> aniEncontrados = daoAni.findQuery(namedQuery, parametros, valores);
        if (aniEncontrados != null && !aniEncontrados.isEmpty()) {
            Ani aniEncontrado = aniEncontrados.get(0);
            return aniEncontrado;
        }
        return null;
    }

    /**
     * Buscar un registro en SircTI a partir del documento
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     *
     * @param numDocIdentidad
     * @return
     */
    public SircTI buscarDocumentoSircTI(String numDocIdentidad) {
        SircTI sircTI = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircTI> sircTIDao = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario.getLogin());
            sircTI = sircTIDao.find("SircTI.findByNumDocIdentidad",
                    new String[]{"numDocIdentidad"}, numDocIdentidad);
        } else {
            try {
                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numDocIdentidad);
                if (sircTIList != null && !sircTIList.isEmpty()) {
                    if (sircTIList.size() > 1) {
                        Object[] messageArguments = {"CtrlLibroVariosNota.buscarDocumentoSircTI", numDocIdentidad};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircTI = sircTIList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircTI;
    }

    /**
     * validar la información obtenida de los hijos legítimos en un RCM
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se crea una nueva clase Validaciones con el metodo
     * validarHijoLegitimo para evitar la duplicación de codigo dentro del
     * paquete</li>
     * </ul>
     * 2017-09-25<br>
     * José Polo.
     * </p>
     *
     *
     * Leonardo Herrera Rojas - 16-04-2016
     *
     */
    private Boolean validarHijoLegitimo(HijoLegitimo hijo) {
        return Validaciones.validarHijoLegitimo(hijo, this.oficina, this.usuario);
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-10-02.</p>
     *
     */
    public void consultarRCD() {
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
        EntityManager em = jpaRcd.getEntityManager();

        consulta = "SELECT r FROM Rcd r WHERE r.estadoProceso.codEstados IN (:estadoProceso) ";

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

        query.setParameter("estadoProceso", Arrays.asList(ESTADO_AUTORIZADO, ESTADO_INTERFACE_IRG, ESTADO_CONFIRMACION_GRABADO));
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

        for (Rcd rcx : listaRcd) {
            if (rcx.getEstadoProceso().getCodEstados().equals(ESTADO_INTERFACE_IRG)
                    || rcx.getEstadoProceso().getCodEstados().equals(ESTADO_CONFIRMACION_GRABADO)) {
                SircRCD sircRCD = buscarSerialSIRCRCD(rcx.getSerial(), rcx.getFechaInscripcion());
                if (sircRCD == null) {
                    CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                    registro.setId(listaRcx.size() + 1);
                    registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
                    registro.setFechaActo(rcx.getFechaDefuncion());
                    registro.setFechaInscripcion(rcx.getFechaInscripcion());
                    registro.setIdRcx(rcx.getIdRCD());
                    registro.setInscrito((rcx.getNombre1Fallecido() + " " + rcx.getNombre2Fallecido() + " " + rcx.getApellido1Fallecido() + " " + rcx.getApellido2Fallecido()).replaceAll("null", ""));
                    registro.setOficina(rcx.getCodOficinaRCD());
                    registro.setSerial(rcx.getSerial());
                    registro.setTabla("RCD");
                    registro.setRcd(rcx);
                    registro.setIdInscrito(rcx.getClaseDocIdentidadFallecido().getClaseDoc() + " - " + rcx.getNumDocIdentidadFallecido());
                    listaRcx.add(registro);
                }
            } else {
                CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                registro.setId(listaRcx.size() + 1);
                registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
                registro.setFechaActo(rcx.getFechaDefuncion());
                registro.setFechaInscripcion(rcx.getFechaInscripcion());
                registro.setIdRcx(rcx.getIdRCD());
                registro.setInscrito(rcx.getNombre1Fallecido() + " " + rcx.getNombre2Fallecido() + " " + rcx.getApellido1Fallecido() + " " + rcx.getApellido2Fallecido());
                registro.setOficina(rcx.getCodOficinaRCD());
                registro.setSerial(rcx.getSerial());
                registro.setTabla("RCD");
                registro.setRcd(rcx);
                registro.setIdInscrito(rcx.getClaseDocIdentidadFallecido().getClaseDoc() + " - " + rcx.getNumDocIdentidadFallecido());
                listaRcx.add(registro);
            }
        }

        List<SircRCD> listaSircRCD = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCD> jpaSircRCD = new SircGenericController<SircRCD>(SircRCD.class, oficina, usuario.getLogin());
            em = jpaSircRCD.getEntityManager();

            consulta = "SELECT r FROM SircRCD r WHERE r.estado IN (:estadoProceso) ";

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

            query.setParameter("estadoProceso", Arrays.asList(SIRC_ESTADO_VALIDO,
                    SIRC_ESTADO_ANOMALO_VALIDO,
                    SIRC_ESTADO_REEMPLAZADO_VALIDO,
                    SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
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
                    listaSircRCD = ConsultarWebServiceRCD.buscarSerialSircRCD(serial, fechaInscripcion, ClienteWSUtilities.getListaEstadosValidosWS());
                } else {
                    listaSircRCD = ConsultarWebServiceRCD.buscarSircRCDNAF(apellido1, apellido2, nombre1, nombre2, sexo.getCodSexo().toString(),
                            fechaActo, ClienteWSUtilities.getListaEstadosValidosWS());
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (listaSircRCD != null) {
            for (SircRCD rcx : listaSircRCD) {
                CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                registro.setId(listaRcx.size() + 1);
                registro.setEvento("");
                registro.setFechaActo(rcx.getFechaDefuncion());
                registro.setFechaInscripcion(rcx.getFechaInscripcion());
                registro.setIdRcx(0);
                registro.setInscrito((rcx.getNombre1Fallecido() + " " + rcx.getNombre2Fallecido() + " " + rcx.getApellido1Fallecido() + " " + rcx.getApellido2Fallecido()).replaceAll("null", ""));
                JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
                registro.setOficina(jpaOficina.find(rcx.getCodOficina()));
                registro.setSerial(rcx.getSerial());
                registro.setTabla("SircRCD");
                registro.setSircRCD(rcx);
                registro.setIdInscrito(rcx.getClaseDocIdentidadFallecido() + " - " + rcx.getNumDocIdentidadFallecido());
                listaRcx.add(registro);
            }
        }

    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCM</li>
     * </ul>
     * <p>José Polo -- 2017-09-19.</p>
     */
    public void consultarRCM() {
        JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
        EntityManager em = jpaRcm.getEntityManager();

        consulta = "SELECT r FROM Rcm r WHERE r.estadoProceso.codEstados IN (:estadoProceso) ";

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

        query.setParameter("estadoProceso", Arrays.asList(ESTADO_AUTORIZADO, ESTADO_INTERFACE_IRG, ESTADO_CONFIRMACION_GRABADO));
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

        for (Rcm rcx : listaRcm) {
            if (rcx.getEstadoProceso().getCodEstados().equals(ESTADO_INTERFACE_IRG)
                    || rcx.getEstadoProceso().getCodEstados().equals(ESTADO_CONFIRMACION_GRABADO)) {
                SircRCM sircRCM = buscarSerialSIRCRCM(rcx.getSerial(), rcx.getFechaInscripcion());
                if (sircRCM == null) {
                    CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                    registro.setId(listaRcx.size() + 1);
                    registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
                    registro.setFechaActo(rcx.getFechaCelebracionMatrimonio());
                    registro.setFechaInscripcion(rcx.getFechaInscripcion());
                    registro.setIdRcx(rcx.getIdRCM());
                    registro.setInscrito((rcx.getPrimerNombreContrayente() + " " + rcx.getSegundoNombreContrayente() + " " + rcx.getPrimerApellidoContrayente() + " " + rcx.getSegundoApellidoContrayente() + " - "
                            + rcx.getPrimerNombreDeLaContrayente() + " " + rcx.getSegundoNombreDeLaContrayente() + " " + rcx.getPrimerApellidoDeLaContrayente() + " " + rcx.getSegundoApellidoDeLaContrayente()).replaceAll("null", ""));
                    registro.setOficina(rcx.getCodOficinaRCM());
                    registro.setSerial(rcx.getSerial());
                    registro.setTabla("RCM");
                    registro.setRcm(rcx);
                    listaRcx.add(registro);
                }
            } else {
                CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                registro.setId(listaRcx.size() + 1);
                registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
                registro.setFechaActo(rcx.getFechaCelebracionMatrimonio());
                registro.setFechaInscripcion(rcx.getFechaInscripcion());
                registro.setIdRcx(rcx.getIdRCM());
                registro.setInscrito((rcx.getPrimerNombreContrayente() + " " + rcx.getSegundoNombreContrayente() + " " + rcx.getPrimerApellidoContrayente() + " " + rcx.getSegundoApellidoContrayente() + " - "
                        + rcx.getPrimerNombreDeLaContrayente() + " " + rcx.getSegundoNombreDeLaContrayente() + " " + rcx.getPrimerApellidoDeLaContrayente() + " " + rcx.getSegundoApellidoDeLaContrayente()).replaceAll("null", ""));
                registro.setOficina(rcx.getCodOficinaRCM());
                registro.setSerial(rcx.getSerial());
                registro.setTabla("RCM");
                registro.setRcm(rcx);
                listaRcx.add(registro);
            }
        }
        List<SircRCM> listaSircRCM = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            SircGenericController<SircRCM> jpaSircRCM = new SircGenericController<SircRCM>(SircRCM.class, oficina, usuario.getLogin());
            em = jpaSircRCM.getEntityManager();

            consulta = "SELECT r FROM SircRCM r WHERE r.estado IN (:estadoProceso) ";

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

            query.setParameter("estadoProceso", Arrays.asList(SIRC_ESTADO_VALIDO,
                    SIRC_ESTADO_ANOMALO_VALIDO,
                    SIRC_ESTADO_REEMPLAZADO_VALIDO,
                    SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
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

                    listaSircRCM = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, fechaInscripcion,
                            ClienteWSUtilities.getListaEstadosValidosWS());

                } else {
                    listaSircRCM = ConsultarWebServiceRCM.buscarNAFSircRCM(apellido1, apellido2,
                            nombre1, nombre2, fechaActo, ClienteWSUtilities.getListaEstadosValidosWS());
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (listaSircRCM != null) {
            for (SircRCM rcx : listaSircRCM) {
                CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                registro.setId(listaRcx.size() + 1);
                registro.setEvento("");
                registro.setFechaActo(rcx.getFechaCelebracionMatrimonio());
                registro.setFechaInscripcion(rcx.getFechaInscripcion());
                registro.setIdRcx(0);
                registro.setInscrito((rcx.getPrimerNombreContrayente() + " " + rcx.getSegundoNombreContrayente() + " " + rcx.getPrimerApellidoContrayente() + " " + rcx.getSegundoApellidoContrayente() + " - "
                        + rcx.getPrimerNombreDeLaContrayente() + " " + rcx.getSegundoNombreDeLaContrayente() + " " + rcx.getPrimerApellidoDeLaContrayente() + " " + rcx.getSegundoApellidoDeLaContrayente()).replaceAll("null", ""));
                JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
                registro.setOficina(jpaOficina.find(rcx.getCodOficina()));
                registro.setSerial(rcx.getSerial());
                registro.setTabla("SircRCM");
                registro.setSircRCM(rcx);
                listaRcx.add(registro);
            }
        } else {
            Object[] messageArguments = {"CtrlLibroVariosNota.consultarRCM serial " + serial + " " + apellido1 + " " + nombre1};
            LOG.log(Level.WARNING, getMensajeConParametros(WS_LISTA_NULA, messageArguments));
        }
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     */
    public void consultarRCN() {
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
        EntityManager em = jpaRcn.getEntityManager();

        consulta = "SELECT r FROM Rcn r WHERE r.estadoProceso.codEstados IN (:estadoProceso) ";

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

        query.setParameter("estadoProceso", Arrays.asList(ESTADO_AUTORIZADO, ESTADO_INTERFACE_IRG, ESTADO_CONFIRMACION_GRABADO));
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

        for (Rcn rcx : listaRcn) {
            if (rcx.getEstadoProceso().getCodEstados().equals(ESTADO_INTERFACE_IRG)
                    || rcx.getEstadoProceso().getCodEstados().equals(ESTADO_CONFIRMACION_GRABADO)) {
                SircRCNNip sircRCNNip = buscarSerialSircRCNNip(rcx.getSerial(), rcx.getFechaInscripcion());
                SircRCNNuip sircRCNNuip = buscarSerialSircRCNNuip(rcx.getSerial(), rcx.getFechaInscripcion());
                if (sircRCNNip == null && sircRCNNuip == null) {
                    CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                    registro.setId(listaRcx.size() + 1);
                    registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
                    registro.setFechaActo(rcx.getFechaNacimientoInscrito());
                    registro.setFechaInscripcion(rcx.getFechaInscripcion());
                    registro.setIdRcx(rcx.getIdRCN());
                    registro.setInscrito((rcx.getPrimerNombreInscrito() + " " + rcx.getSegundoNombreInscrito() + " " + rcx.getPrimerApellidoInscrito() + " " + rcx.getSegundoApellidoInscrito()).replaceAll("null", ""));
                    registro.setOficina(rcx.getCodOficina());
                    registro.setSerial(rcx.getSerial());
                    registro.setTabla("RCN");
                    registro.setRcn(rcx);
                    registro.setIdInscrito(rcx.getNumeroDocIdentidadInscrito());
                    listaRcx.add(registro);
                }
            } else {
                CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                registro.setId(listaRcx.size() + 1);
                registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
                registro.setFechaActo(rcx.getFechaNacimientoInscrito());
                registro.setFechaInscripcion(rcx.getFechaInscripcion());
                registro.setIdRcx(rcx.getIdRCN());
                registro.setInscrito((rcx.getPrimerNombreInscrito() + " " + rcx.getSegundoNombreInscrito() + " " + rcx.getPrimerApellidoInscrito() + " " + rcx.getSegundoApellidoInscrito()).replaceAll("null", ""));
                registro.setOficina(rcx.getCodOficina());
                registro.setSerial(rcx.getSerial());
                registro.setTabla("RCN");
                registro.setRcn(rcx);
                registro.setIdInscrito(rcx.getNumeroDocIdentidadInscrito());
                listaRcx.add(registro);
            }
        }

        List<SircRCNNuip> listaSircRCNNuip = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> jpaSircRCNNuip = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, oficina, usuario.getLogin());
            em = jpaSircRCNNuip.getEntityManager();

            consulta = "SELECT r FROM SircRCNNuip r WHERE r.estado IN (:estadoProceso) ";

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

            query.setParameter("estadoProceso", Arrays.asList(SIRC_ESTADO_VALIDO,
                    SIRC_ESTADO_ANOMALO_VALIDO,
                    SIRC_ESTADO_REEMPLAZADO_VALIDO,
                    SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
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

                    listaSircRCNNuip = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, fechaInscripcion,
                            ClienteWSUtilities.getListaEstadosValidosWS());

                } else {
                    listaSircRCNNuip = ConsultarWebServiceRCN.buscarNAFSircRCNNuip(nombre1, nombre2, apellido1, apellido2,
                            fechaActo, sexo.getCodSexo().toString(),
                            ClienteWSUtilities.getListaEstadosValidosWS());
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (listaSircRCNNuip != null) {
            for (SircRCNNuip rcx : listaSircRCNNuip) {
                CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                registro.setId(listaRcx.size() + 1);
                registro.setEvento("");
                registro.setFechaActo(rcx.getFechaNacimiento());
                registro.setFechaInscripcion(rcx.getFechaInscripcion());
                registro.setIdRcx(0);
                registro.setInscrito((rcx.getNombre1() + " " + rcx.getNombre2() + " " + rcx.getApellido1() + " " + rcx.getApellido2()).replaceAll("null", ""));
                JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
                registro.setOficina(jpaOficina.find(rcx.getCodOficina()));
                registro.setSerial(rcx.getSerial());
                registro.setTabla("SircRCNNuip");
                registro.setSircRCNNuip(rcx);
                registro.setIdInscrito(rcx.getNUIPNumerico());
                listaRcx.add(registro);
            }
        } else {
            Object[] messageArguments = {"CtrlLibroVariosNota.consultarRCN serial " + serial + " " + apellido1 + " " + nombre1};
            LOG.log(Level.WARNING, getMensajeConParametros(WS_LISTA_NULA, messageArguments));
        }

        List<SircRCNNip> listaSircRCNNip = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNip> jpaSircRCNNip = new SircGenericController<SircRCNNip>(SircRCNNip.class, oficina, usuario.getLogin());
            em = jpaSircRCNNip.getEntityManager();

            consulta = "SELECT r FROM SircRCNNip r WHERE r.estado IN (:estadoProceso) ";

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

            query.setParameter("estadoProceso", Arrays.asList(SIRC_ESTADO_VALIDO,
                    SIRC_ESTADO_ANOMALO_VALIDO,
                    SIRC_ESTADO_REEMPLAZADO_VALIDO,
                    SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO));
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

                    listaSircRCNNip = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, fechaInscripcion,
                            ClienteWSUtilities.getListaEstadosValidosWS());

                } else {
                    listaSircRCNNip = ConsultarWebServiceRCNNIP.buscarNAFSircRCNNip(nombre1, nombre2, apellido1, apellido2,
                            fechaActo, sexo.getCodSexo().toString(), ClienteWSUtilities.getListaEstadosValidosWS());
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        
        if(listaSircRCNNip != null){
            for (SircRCNNip rcx : listaSircRCNNip) {
                CtrlLibroVariosConsulta registro = new CtrlLibroVariosConsulta();
                registro.setId(listaRcx.size() + 1);
                registro.setEvento("");
                registro.setFechaActo(rcx.getFechaNacimiento());
                registro.setFechaInscripcion(rcx.getFechaInscripcion());
                registro.setIdRcx(0);
                registro.setInscrito((rcx.getNombre1() + " " + rcx.getNombre2() + " " + rcx.getApellido1() + " " + rcx.getApellido2()).replaceAll("null", ""));
                JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
                registro.setOficina(jpaOficina.find(rcx.getCodOficina()));
                registro.setSerial(rcx.getSerial());
                registro.setTabla("SircRCNNip");
                registro.setSircRCNNip(rcx);
                registro.setIdInscrito(rcx.getNip());
                listaRcx.add(registro);
            }
        }
    }

    /**
     * Valida si existe el serial en la tabla SIRCRCD
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en la validación de
     * RCD</li>
     * </ul>
     * <p>José Polo - 2017-10-02.</p>
     *
     * @param serial Número del serial a buscar.
     *
     * @param fechaInscripcion fecha de inscripcion del registro a buscar.
     *
     * @return El objeto SIRCRCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCD buscarSerialSIRCRCD(String serial, Date fechaInscripcion) {
        SircRCD sircrcd = null;
        List<SircRCD> res = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCD> rcdDao = new SircGenericController<SircRCD>(SircRCD.class, this.oficina, usuario.getLogin());
            String[] params = {"serial", "fechaInscripcion"};
            res = rcdDao.findQuery("SircRCD.findBySerialFechaEstadoInvalido",
                    params,
                    getSerialSIRC(serial), fechaInscripcion);

        } else {
            try {
                res = ConsultarWebServiceRCD.buscarSerialSircRCD(serial, fechaInscripcion, ClienteWSUtilities.getListaEstadosInvalidosWS());
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (res != null && !res.isEmpty()) {
            if (res.size() > 1) {
                Object[] messageArguments = {"CtrlLibroVariosNota.buscarSerialSIRCRCD", serial
                    + " " + fechaInscripcion};
                LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
            }
            sircrcd = res.get(0);
        }
        return sircrcd;
    }

    /**
     * Valida si existe el serial en la tabla SIRCRCM
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCM</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * @param serial Número del serial a buscar.
     *
     * @param fechaInscripcion fecha de inscripcion del registro a buscar.
     *
     * @return El objeto SIRCRCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCM buscarSerialSIRCRCM(String serial, Date fechaInscripcion) {
        SircRCM sircrcm = null;
        List<SircRCM> res = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCM> rcmDao = new SircGenericController<SircRCM>(SircRCM.class, this.oficina, usuario.getLogin());
            String[] params = {"serial", "fechaInscripcion"};
            res = rcmDao.findQuery("SircRCM.findBySerialFechaEstadoInvalido",
                    params,
                    getSerialSIRC(serial), fechaInscripcion);
        } else {
            try {
                res = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, fechaInscripcion, ClienteWSUtilities.getListaEstadosInvalidosWS());
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (res != null && !res.isEmpty()) {
            if (res.size() > 1) {
                Object[] messageArguments = {"CtrlLibroVariosNota.buscarSerialSIRCRCM", serial + " " + fechaInscripcion};
                LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
            }
            sircrcm = res.get(0);
        }

        return sircrcm;
    }

    /**
     * Valida si existe el serial en la tabla SIRCRCNNip
     * 
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     *
     * @param serial Número del serial a buscar.
     *
     * @param fechaInscripcion fecha de inscripcion del registro a buscar.
     *
     * @return El objeto SIRCRCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNip buscarSerialSircRCNNip(String serial, Date fechaInscripcion) {
        SircRCNNip sircRCNNip = null;
        List<SircRCNNip> res = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNip> sircRCNNipDao = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, usuario.getLogin());
            String[] params = {"serial", "fechaInscripcion"};
            res = sircRCNNipDao.findQuery("SircRCNNip.findBySerialFechaEstadoInvalido",
                    params, getSerialSIRC(serial), fechaInscripcion);
        } else {
            try {
                res = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, fechaInscripcion, ClienteWSUtilities.getListaEstadosInvalidosWS());
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (res != null && !res.isEmpty()) {
            if (res.size() > 1) {
                Object[] messageArguments = {"CtrlLibroVariosNota.buscarSerialSircRCNNip", serial + " " + fechaInscripcion};
                LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
            }
            sircRCNNip = res.get(0);
        }
        return sircRCNNip;
    }

    /**
     * Valida si existe el serial en la tabla SIRCRCD
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * </ul>
     * <p>José Polo - 2017-09-25.</p>
     *
     * @param serial Número del serial a buscar.
     *
     * @param fechaInscripcion fecha de inscripcion del registro a buscar.
     *
     * @return El objeto SIRCRCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNuip buscarSerialSircRCNNuip(String serial, Date fechaInscripcion) {
        SircRCNNuip sircRCNNuip = null;
        List<SircRCNNuip> res = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> sircRCNNuipDao = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, usuario.getLogin());
            String[] params = {"serial", "fechaInscripcion"};
            res = sircRCNNuipDao.findQuery("SircRCNNuip.findBySerialFechaEstadoInvalido",
                    params,
                    getSerialSIRC(serial), fechaInscripcion);
        } else {
            try {
                res = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, fechaInscripcion, ClienteWSUtilities.getListaEstadosInvalidosWS());
                if (res.size() > 1) {
                    Object[] messageArguments = {"CtrlLibroVariosNota.buscarSerialSircRCNNuip", serial + " " + fechaInscripcion};
                    LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (res != null && !res.isEmpty()) {
            sircRCNNuip = res.get(0);
        }

        return sircRCNNuip;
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
        String str = "";
        int cantDigitos = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));

        if (serial.length() < cantDigitos) {
            for (int i = 1; i <= (cantDigitos - serial.length()); i++) {
                str += "0";
            }
        }

        return str + serial;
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

    public List<ActoLibroVarios> getListaActos() {
        return listaActos;
    }

    public void setListaActos(List<ActoLibroVarios> listaActos) {
        this.listaActos = listaActos;
    }

    public ActoLibroVarios getActoSeleccionado() {
        return actoSeleccionado;
    }

    public void setActoSeleccionado(ActoLibroVarios actoSeleccionado) {
        this.actoSeleccionado = actoSeleccionado;
    }

    public List<CtrlLibroVariosConsulta> getListaRcx() {
        return listaRcx;
    }

    public void setListaRcx(List<CtrlLibroVariosConsulta> listaRcx) {
        this.listaRcx = listaRcx;
    }

    public CtrlLibroVariosConsulta getRcxSeleccionado() {
        return rcxSeleccionado;
    }

    public void setRcxSeleccionado(CtrlLibroVariosConsulta rcxSeleccionado) {
        this.rcxSeleccionado = rcxSeleccionado;
    }

    public List<HijoLegitimo> getListaHijoLegitimo() {
        return listaHijoLegitimo;
    }

    public void setListaHijoLegitimo(List<HijoLegitimo> listaHijoLegitimo) {
        this.listaHijoLegitimo = listaHijoLegitimo;
    }

    public String getDescBefeniciarios() {
        return descBefeniciarios;
    }

    public void setDescBefeniciarios(String descBefeniciarios) {
        this.descBefeniciarios = descBefeniciarios;
    }

    public String getInfoAdicional() {
        return infoAdicional;
    }

    public void setInfoAdicional(String infoAdicional) {
        this.infoAdicional = infoAdicional;
    }

    public Oficina getOficinaRcx() {
        return oficinaRcx;
    }

    public void setOficinaRcx(Oficina oficinaRcx) {
        this.oficinaRcx = oficinaRcx;
    }

    public Boolean getPresentarHijos() {
        return presentarHijos;
    }

    public void setPresentarHijos(Boolean presentarHijos) {
        this.presentarHijos = presentarHijos;
    }

    public List<Particula> getListaParticula() {
        return listaParticula;
    }

    public void setListaParticula(List<Particula> listaParticula) {
        this.listaParticula = listaParticula;
    }

    public List<ClaseDoc> getListaClaseDoc() {
        return listaClaseDoc;
    }

    public void setListaClaseDoc(List<ClaseDoc> listaClaseDoc) {
        this.listaClaseDoc = listaClaseDoc;
    }

    public ClaseDoc getClaseDocDeclarante() {
        return claseDocDeclarante;
    }

    public void setClaseDocDeclarante(ClaseDoc claseDocDeclarante) {
        this.claseDocDeclarante = claseDocDeclarante;
    }

    public String getNumDocDeclarante() {
        return numDocDeclarante;
    }

    public void setNumDocDeclarante(String numDocDeclarante) {
        this.numDocDeclarante = numDocDeclarante;
    }

    public String getPrimerApellidoDeclarante() {
        return primerApellidoDeclarante;
    }

    public void setPrimerApellidoDeclarante(String primerApellidoDeclarante) {
        this.primerApellidoDeclarante = primerApellidoDeclarante;
    }

    public String getSegundoApellidoDeclarante() {
        return segundoApellidoDeclarante;
    }

    public void setSegundoApellidoDeclarante(String segundoApellidoDeclarante) {
        this.segundoApellidoDeclarante = segundoApellidoDeclarante;
    }

    public String getPrimerNombreDeclarante() {
        return primerNombreDeclarante;
    }

    public void setPrimerNombreDeclarante(String primerNombreDeclarante) {
        this.primerNombreDeclarante = primerNombreDeclarante;
    }

    public String getSegundoNombreDeclarante() {
        return segundoNombreDeclarante;
    }

    public void setSegundoNombreDeclarante(String segundoNombreDeclarante) {
        this.segundoNombreDeclarante = segundoNombreDeclarante;
    }

    public String getParticulaDeclarante() {
        return particulaDeclarante;
    }

    public void setParticulaDeclarante(String particulaDeclarante) {
        this.particulaDeclarante = particulaDeclarante;
    }

    public Oficina getOficina() {
        return oficina;
    }

    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    public String getClaseDocReg() {
        return claseDocReg;
    }

    public void setClaseDocReg(String claseDocReg) {
        this.claseDocReg = claseDocReg;
    }

    public String getNumDocReg() {
        return numDocReg;
    }

    public void setNumDocReg(String numDocReg) {
        this.numDocReg = numDocReg;
    }

    public Date getFecDocReg() {
        return fecDocReg;
    }

    public void setFecDocReg(Date fecDocReg) {
        this.fecDocReg = fecDocReg;
    }

    public String getOfiDocReg() {
        return ofiDocReg;
    }

    public void setOfiDocReg(String ofiDocReg) {
        this.ofiDocReg = ofiDocReg;
    }

}
