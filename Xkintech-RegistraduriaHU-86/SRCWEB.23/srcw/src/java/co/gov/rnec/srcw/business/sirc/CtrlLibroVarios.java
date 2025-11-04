/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ActoLibroVarios;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.web.AbstractCtrl;

import java.io.Serializable;
import java.util.ArrayList;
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
import javax.servlet.http.HttpSession;

/**
 * Clase que contiene los métodos para llevar a cabo la grabación e impresión
 * del libro de varios
 *
 * <p>
 * Modificación:
 * </p>
 * <ul>
 * <li>Se agregan los atributos: {@link #LIBRO_VARIOS LIBRO_VARIOS}, {@link #NOTA_LIBRO_VARIOS NOTA_LIBRO_VARIOS}
 * y {@link #NOTA_DESCR_LIBRO_VARIOS NOTA_DESCR_LIBRO_VARIOS}</li>
 * </ul>
 * <p>José Polo 2018-03-02</p>
 * 
 * <p>Modificacion</p>
 * <ul>
 * <li>Se cambia el tipo de objeto del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se añaden los atributos {@link #TIPO_PERFIL_FUNCIONARIOS_RCX TIPO_PERFIL_FUNCIONARIOS_RCX}, 
 * {@link #TIPO_PERFIL_FUNCIONARIOS_CLINICAS_HOSPITALES TIPO_PERFIL_FUNCIONARIOS_CLINICAS_HOSPITALES}</li>
 * </ul>
 * <p>Jose Polo 24/10/2018</p>
 * 
 * @author LEONARDO HERRERA ROJAS
 *
 * Fecha Creación: 16-04-2016
 *
 */
@ManagedBean
@ViewScoped
public class CtrlLibroVarios extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(CtrlLibroVarios.class.getName());
    //Variable para definir el estado del proceso
    private String proceso;

    //Tipo de registro para la consulta
    private String tipoRegistro;

    //usuario conectado
    private SgrUsuario usuario;
    private Oficina oficina;

    //Oficinas del usuario
    private List<String> oficinaUsuario;

    //Registros civiles disponibles
    private List<Rcd> listaRcd;
    private List<Rcm> listaRcm;
    private List<Rcn> listaRcn;

    //registro seleccionado para procesar
    private Rcd rcdSeleccionado;
    private Rcm rcmSeleccionado;
    private Rcn rcnSeleccionado;

    //actos del libro de varios
    private List<ActoLibroVarios> listaActos;
    private ActoLibroVarios actoSeleccionado;

    //Información del declarante
    private String tipoDeclarante;
    private ClaseDoc claseDocDeclarante;
    private String numDocDeclarante;
    private String primerApellidoDeclarante;
    private String segundoApellidoDeclarante;
    private String primerNombreDeclarante;
    private String segundoNombreDeclarante;
    private String particulaDeclarante;
    private String nombreDeclarante;
    private String inscrito;
    private String declaranteJuridico;

    //datos adicionales del libro de varios
    private List<HijoLegitimo> listaHijoLegitimo;
    private String descBefeniciarios;
    private String infoAdicional;
    private Oficina oficinaRxc;
    private Integer registro;
    private Integer periodo;
    private Boolean cancelarProceso = false;
    private Boolean presentarHijos = false;

    //varisbles generales del proceso
    private String consulta;
    private Query query;

    private String claseDocReg;
    private String numDocReg;
    private Date fecDocReg;
    private String ofiDocReg;
    
    /**
     * Constante con el id del tipo de perfil funcionarios rcx en la tabla {@code SIRCANI.SGR_PERFIL}
     */
    private static final String TIPO_PERFIL_FUNCIONARIOS_RCX = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_RCX");
    
    /**
     * Constante con el id del tipo de perfil funcionarios clinicas y hospitales
     * en la tabla {@code SIRCANI.SGR_PERFIL}
     */
    private static final String TIPO_PERFIL_FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");
    
    public void mensajeInicio() {
        String mensajeExterno = (String) super.getFromSession("MensajeLibroVarios");

        if (mensajeExterno != null && !mensajeExterno.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    mensajeExterno, FacesMessage.SEVERITY_INFO);
            HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
            sesion.removeAttribute("MensajeLibroVarios");
        }
    }
    
    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     * 
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora la Informacion del usuario se obtiene desde la sesion</li>
     * <li>Ahora se valida el perfil asociado rol y no el grupo</li>
     * </ul>
     * 
     * <p>Jose Polo - 24/10/2018</p>
     * 
     */
    @PostConstruct
    public void init() {

        this.proceso = "VL-1";

        //Obtener información del usuario
        usuario = (SgrUsuario)super.getFromSession("usuario");
        oficina = usuario.getIdOficina();
        String perfil = super.getPerfil(usuario);
        //oficinas del usuario
        oficinaUsuario = new ArrayList<>();
        if (perfil.equals(TIPO_PERFIL_FUNCIONARIOS_RCX)
                || perfil.equals(TIPO_PERFIL_FUNCIONARIOS_CLINICAS_HOSPITALES)) {
            oficinaUsuario.add(oficina.getCodOficina());
        } 

        //verificar si hay datos precargados
        Integer idRegistro = (Integer) super.getFromSession("libroVariosRegistro");
        if (idRegistro != null) {
            tipoRegistro = (String) super.getFromSession("libroVariosTipoRegistro");
            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
                rcdSeleccionado = jpaRcd.find(idRegistro);
            }

            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
                rcmSeleccionado = jpaRcm.find(idRegistro);
            }
            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
                rcnSeleccionado = jpaRcn.find(idRegistro);
            }

            HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
            sesion.removeAttribute("libroVariosTipoRegistro");
            sesion.removeAttribute("libroVariosRegistro");

            presentarActos();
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

        if (oficinaUsuario.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.permiso", FacesMessage.SEVERITY_ERROR);
            return;
        }

        this.listaRcd = new ArrayList<Rcd>();
        this.listaRcm = new ArrayList<Rcm>();
        this.listaRcn = new ArrayList<Rcn>();

        if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            EntityManager em = jpaRcd.getEntityManager();

            consulta = "SELECT r FROM Rcd r "
                    + " WHERE r.estadoProceso.codEstados = :estado"
                    + " AND r.codOficinaRCD.codOficina IN (:codOficina)"
                    + " ORDER BY r.codOficinaRCD.codOficina, r.fechaInscripcion";

            query = em.createQuery(consulta);
            query.setParameter("estado", PropertyGetter.getConfigProperty("ESTADO_PENDIENTE"));
            query.setParameter("codOficina", oficinaUsuario);

            listaRcd = (List<Rcd>) query.getResultList();
        }

        if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            EntityManager em = jpaRcd.getEntityManager();

            consulta = "SELECT r FROM Rcm r "
                    + " WHERE r.estadoProceso.codEstados = :estado"
                    + " AND r.codOficinaRCM.codOficina IN (:codOficina)"
                    + " ORDER BY r.codOficinaRCM.codOficina, r.fechaInscripcion";

            query = em.createQuery(consulta);
            query.setParameter("estado", PropertyGetter.getConfigProperty("ESTADO_PENDIENTE"));
            query.setParameter("codOficina", oficinaUsuario);

            listaRcm = (List<Rcm>) query.getResultList();
        }

        if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            EntityManager em = jpaRcd.getEntityManager();

            consulta = "SELECT r FROM Rcn r "
                    + " WHERE r.estadoProceso.codEstados = :estado"
                    + " AND r.codOficina.codOficina IN (:codOficina) "
                    + " ORDER BY r.codOficina.codOficina, r.fechaInscripcion";

            query = em.createQuery(consulta);
            query.setParameter("estado", PropertyGetter.getConfigProperty("ESTADO_PENDIENTE"));
            query.setParameter("codOficina", oficinaUsuario);

            listaRcn = (List<Rcn>) query.getResultList();
        }

        if (listaRcd.isEmpty() && listaRcm.isEmpty() && listaRcn.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.noregistro", FacesMessage.SEVERITY_ERROR);
            return;
        }

        this.proceso = "VL-2";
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
        if ((tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION")) && rcdSeleccionado == null)
                || (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO")) && rcmSeleccionado == null)
                || (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO")) && rcnSeleccionado == null)) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "libvar.error.norcx", FacesMessage.SEVERITY_ERROR);
            return;
        }

        //consultar los tipos de acto disponibles
        JpaGenericController<ActoLibroVarios> jpaActoLibroVarios = new JpaGenericController<ActoLibroVarios>(ActoLibroVarios.class);
        listaActos = (List<ActoLibroVarios>) jpaActoLibroVarios.findQuery("ActoLibroVarios.findAll", null, null);

        this.proceso = "VL-3";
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

        if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
            oficinaRxc = rcdSeleccionado.getCodOficinaRCD();
            registro = rcdSeleccionado.getIdRCD();
            periodo = Integer.parseInt(DateOperations.getFechaFormateada(new Date(), "yyyy"));
            tipoDeclarante = rcdSeleccionado.getTipoDeclarante().toString();
            if (tipoDeclarante.equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                claseDocDeclarante = rcdSeleccionado.getClaseDocIdentidadDenunciante();
                numDocDeclarante = rcdSeleccionado.getNumDocIdentidadDenunciante();
                String particula = rcdSeleccionado.getParticulaDenunciante() != null && !rcdSeleccionado.getParticulaDenunciante().isEmpty() ? buscarDescParticula(Integer.parseInt(rcdSeleccionado.getParticulaDenunciante())) : "";
                nombreDeclarante = rcdSeleccionado.getNombre1Denunciante() + " " + rcdSeleccionado.getNombre2Denunciante() + " " + rcdSeleccionado.getApellido1Denunciante() + " " + particula + " " + rcdSeleccionado.getApellido2Denunciante();
                primerNombreDeclarante = rcdSeleccionado.getNombre1Denunciante();
                segundoNombreDeclarante = rcdSeleccionado.getNombre2Denunciante();
                primerApellidoDeclarante = rcdSeleccionado.getApellido1Denunciante();
                particulaDeclarante = particula;
                segundoApellidoDeclarante = rcdSeleccionado.getApellido2Denunciante();
            } else {
                declaranteJuridico = rcdSeleccionado.getTipoDeclaranteJuridico().getDescripcion();
            }
        }

        if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
            oficinaRxc = rcmSeleccionado.getCodOficinaRCM();
            registro = rcmSeleccionado.getIdRCM();
            periodo = Integer.parseInt(DateOperations.getFechaFormateada(new Date(), "yyyy"));
            tipoDeclarante = rcmSeleccionado.getTipoDeclarante();
            if (tipoDeclarante.equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                claseDocDeclarante = rcmSeleccionado.getClaseDocDeclarante();
                numDocDeclarante = rcmSeleccionado.getNumDocDeclarante();
                nombreDeclarante = rcmSeleccionado.getPrimerNombreDenunciante() + " " + rcmSeleccionado.getSegundoNombreDenunciante() + " " + rcmSeleccionado.getPrimerApellidoDenunciante() + " " + rcmSeleccionado.getSegundoApellidoDenunciante();
                primerNombreDeclarante = rcmSeleccionado.getPrimerNombreDenunciante();
                segundoNombreDeclarante = rcmSeleccionado.getSegundoNombreDenunciante();
                primerApellidoDeclarante = rcmSeleccionado.getPrimerApellidoDenunciante();
                particulaDeclarante = "";
                segundoApellidoDeclarante = rcmSeleccionado.getSegundoApellidoDenunciante();
            } else {
                declaranteJuridico = rcmSeleccionado.getTipoDeclaranteJuridico().getDescripcion();
            }
        }

        if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
            oficinaRxc = rcnSeleccionado.getCodOficina();
            registro = rcnSeleccionado.getIdRCN();
            periodo = Integer.parseInt(DateOperations.getFechaFormateada(new Date(), "yyyy"));
            tipoDeclarante = rcnSeleccionado.getTipoDeclarante().toString();
            if (tipoDeclarante.equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                claseDocDeclarante = rcnSeleccionado.getClaseDocIdentidadDeclarante();
                numDocDeclarante = rcnSeleccionado.getNumDocIdentidadDeclarante();
                String particula = rcnSeleccionado.getParticulaDeclarante() != null && !rcnSeleccionado.getParticulaDeclarante().isEmpty() ? buscarDescParticula(Integer.parseInt(rcnSeleccionado.getParticulaDeclarante())) : "";
                nombreDeclarante = rcnSeleccionado.getPrimerNombreDeclarante() + " " + rcnSeleccionado.getSegundoNombreDeclarante() + " " + rcnSeleccionado.getPrimerApellidoDeclarante() + " " + particula + " " + rcnSeleccionado.getSegundoApellidoDeclarante();
                primerNombreDeclarante = rcnSeleccionado.getPrimerNombreDeclarante();
                segundoNombreDeclarante = rcnSeleccionado.getSegundoNombreDeclarante();
                primerApellidoDeclarante = rcnSeleccionado.getPrimerApellidoDeclarante();
                particulaDeclarante = particula;
                segundoApellidoDeclarante = rcnSeleccionado.getSegundoApellidoDeclarante();
            } else {
                declaranteJuridico = rcnSeleccionado.getTipoDeclaranteJuridico().getDescripcion();
            }
        }

        //hallar un municipio de la oficina
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio m = daoMpio.find("Mpio.findByLugar",
                new String[]{"pais", "depto", "mpio"},
                this.oficina.getPais(),
                this.oficina.getDepto(),
                this.oficina.getMpio());
        oficina.setMpioDescripcion(m != null ? m.getDescripcion() : "");

        //validar la informacion de hijos lejitimos
        if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))
                && (actoSeleccionado.getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_RECO_HIJOS_NATURALES"))
                || actoSeleccionado.getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_LEGITIMACIONES")))) {

            for (int i = 0; i < rcmSeleccionado.getHijosLegitimos().size(); i++) {
                if (!validarHijoLegitimo(rcmSeleccionado.getHijosLegitimos().get(i))) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "libvar.error.malhijo", FacesMessage.SEVERITY_ERROR);
                    return;
                }
            }

            listaHijoLegitimo = new ArrayList<HijoLegitimo>();
            listaHijoLegitimo = rcmSeleccionado.getHijosLegitimos();
            presentarHijos = true;
        } else {
            presentarHijos = false;
        }

        this.proceso = "VL-4";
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
     * Leonardo Herrera Rojas - 16-04-2016
     *
     */
    private Boolean validarHijoLegitimo(HijoLegitimo hijo) {
        return Validaciones.validarHijoLegitimo(hijo, this.oficina, this.usuario);
    }

    /**
     * Validar la información ingresada y presentar los mensajes adecuados en
     * caso de ser una clínica u hospital
     *
     * Leonardo Herrera Rojas - 16-04-2016
     *
     */
    public void validarDatos() {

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
     * Grabar la información del libro de varios y cambiar el estado del
     * registro expedido a grabado
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se modifica la nota en todos los registros civiles para que se incluye 
     * el numero del libro de varios generado cuando el tipo de nota es Libro de
     * Varios (La nota incluye la cadena 232=FOLIO).</li>
     * </ul>
     * 2018-02-27<br>
     * José Polo.
     * </p>
     *
     *
     * Leonardo Herrera Rojas - 16-04-2016
     *
     */
    private void grabar() {
        try {
            LibroVarios libro = new LibroVarios();

            libro.setTipoRcx(tipoRegistro);
            libro.setDescBeneficiarios(descBefeniciarios);
            libro.setFechaGrabacion(new Date());
            libro.setIdActo(actoSeleccionado);
            libro.setIdRcx(registro);
            libro.setObservaciones(infoAdicional);
            libro.setOficinaRcx(oficinaRxc);
            libro.setOficinaExpide(oficina);
            libro.setPeriodo(periodo);
            libro.setOrigenLibro("Emisión RCX");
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

            JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<LibroVarios>(LibroVarios.class);
            jpaLibroVarios.create(libro);

            //actualizar el estado del registro
            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
                rcdSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
                jpaRcd.edit(rcdSeleccionado);
            }

            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
                rcmSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
                jpaRcm.edit(rcmSeleccionado);
            }

            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
                rcnSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
                jpaRcn.edit(rcnSeleccionado);
            }

            this.proceso = "VL-6";

        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, e.getMessage());
            LOG.log(Level.SEVERE, "Error grabando datos: " + e.getMessage());
        }
    }

    /**
     * Eliminar la nota de libro de varios del registro que se expido y
     * actualizar el estado a grabado
     *
     * Leonardo Herrera Rojas - 16-04-2016
     *
     */
    public void cancelar() {
        try {
            cancelarProceso = false;

            if ((tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION")) && rcdSeleccionado == null)
                    || (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO")) && rcmSeleccionado == null)
                    || (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO")) && rcnSeleccionado == null)) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "libvar.error.norcxcan", FacesMessage.SEVERITY_ERROR);
                return;
            }

            List<Notas> listadoNotas = new ArrayList<Notas>();

            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                listadoNotas = NotaParser.stringToNotas(rcdSeleccionado.getNotas());
            }

            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                listadoNotas = NotaParser.stringToNotas(rcmSeleccionado.getNotas());
            }

            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                listadoNotas = NotaParser.stringToNotas(rcnSeleccionado.getNotas());
            }

            //Quitar la nota de libro de varios
            for (Notas nota : listadoNotas) {
                if (nota.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                    listadoNotas.remove(nota);
                    break;
                }
            }

            //actualizar el estado del registro
            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
                rcdSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
                rcdSeleccionado.setNotas(NotaParser.notaToString(listadoNotas));
                rcdSeleccionado.setNotasIRG(NotaParser.notaToStringIRG(listadoNotas));
                jpaRcd.edit(rcdSeleccionado);
            }

            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
                rcmSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
                rcmSeleccionado.setNotas(NotaParser.notaToString(listadoNotas));
                rcmSeleccionado.setNotasIRG(NotaParser.notaToStringIRG(listadoNotas));
                jpaRcm.edit(rcmSeleccionado);
            }

            if (tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
                rcnSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
                rcnSeleccionado.setNotas(NotaParser.notaToString(listadoNotas));
                rcnSeleccionado.setNotasIRG(NotaParser.notaToStringIRG(listadoNotas));
                jpaRcn.edit(rcnSeleccionado);
            }

            this.proceso = "VL-6";

        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, e.getMessage());
            LOG.log(Level.SEVERE, "Error cancelando nota de libro de varios: {0}", e.getMessage());

        }
    }

    /**
     * <p>
     * Método encargado de buscar la descripción de la partícula mediante su
     * código.</p>
     *
     * @param PARId Código del tipo de partícula a consultar.
     * @return Integer con el código de la partícula
     */
    public String buscarDescParticula(Integer PARId) {
        String PARDescr;
        ANIGenericController<Particula> daoPart = new ANIGenericController<Particula>(Particula.class);
        Particula p = daoPart.find("Particula.findByPARId",
                new String[]{"pARId"},
                PARId);
        if (p == null) {
            PARDescr = " ";
        } else {
            PARDescr = p.getPARDescr();
        }
        return PARDescr;
    }

    public String getProceso() {
        return proceso;
    }

    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    public String getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(String tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    public List<Rcd> getListaRcd() {
        return listaRcd;
    }

    public void setListaRcd(List<Rcd> listaRcd) {
        this.listaRcd = listaRcd;
    }

    public List<Rcm> getListaRcm() {
        return listaRcm;
    }

    public void setListaRcm(List<Rcm> listaRcm) {
        this.listaRcm = listaRcm;
    }

    public List<Rcn> getListaRcn() {
        return listaRcn;
    }

    public void setListaRcn(List<Rcn> listaRcn) {
        this.listaRcn = listaRcn;
    }

    public Rcd getRcdSeleccionado() {
        return rcdSeleccionado;
    }

    public void setRcdSeleccionado(Rcd rcdSeleccionado) {
        this.rcdSeleccionado = rcdSeleccionado;
    }

    public Rcm getRcmSeleccionado() {
        return rcmSeleccionado;
    }

    public void setRcmSeleccionado(Rcm rcmSeleccionado) {
        this.rcmSeleccionado = rcmSeleccionado;
    }

    public Rcn getRcnSeleccionado() {
        return rcnSeleccionado;
    }

    public void setRcnSeleccionado(Rcn rcnSeleccionado) {
        this.rcnSeleccionado = rcnSeleccionado;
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

    public Boolean getCancelarProceso() {
        return cancelarProceso;
    }

    public void setCancelarProceso(Boolean cancelar) {
        this.cancelarProceso = cancelar;
    }

    public Oficina getOficinaRxc() {
        return oficinaRxc;
    }

    public void setOficinaRxc(Oficina oficinaRxc) {
        this.oficinaRxc = oficinaRxc;
    }

    public String getTipoDeclarante() {
        return tipoDeclarante;
    }

    public void setTipoDeclarante(String tipoDeclarante) {
        this.tipoDeclarante = tipoDeclarante;
    }

    public String getNumDocDeclarante() {
        return numDocDeclarante;
    }

    public void setNumDocDeclarante(String numDocDeclarante) {
        this.numDocDeclarante = numDocDeclarante;
    }

    public String getNombreDeclarante() {
        return nombreDeclarante;
    }

    public void setNombreDeclarante(String nombreDeclarante) {
        this.nombreDeclarante = nombreDeclarante;
    }

    public String getDeclaranteJuridico() {
        return declaranteJuridico;
    }

    public void setDeclaranteJuridico(String declaranteJuridico) {
        this.declaranteJuridico = declaranteJuridico;
    }

    public Boolean getPresentarHijos() {
        return presentarHijos;
    }

    public void setPresentarHijos(Boolean presentarHijos) {
        this.presentarHijos = presentarHijos;
    }

    public List<HijoLegitimo> getListaHijoLegitimo() {
        return listaHijoLegitimo;
    }

    public void setListaHijoLegitimo(List<HijoLegitimo> listaHijoLegitimo) {
        this.listaHijoLegitimo = listaHijoLegitimo;
    }

    public ClaseDoc getClaseDocDeclarante() {
        return claseDocDeclarante;
    }

    public void setClaseDocDeclarante(ClaseDoc claseDocDeclarante) {
        this.claseDocDeclarante = claseDocDeclarante;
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

    public String getInscrito() {
        return inscrito;
    }

    public void setInscrito(String inscrito) {
        this.inscrito = inscrito;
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
