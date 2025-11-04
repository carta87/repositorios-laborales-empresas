/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.config.AuditoriaCtrl;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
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

/**
 * Clase parea administrar los procesos de anulación de RCx
 *
 * @author LEONARDO HERRERA 09-15-2018
 */
@ManagedBean
@ViewScoped
public class CtrlAnaularRcx extends AbstractCtrl implements Serializable {
    
    private static final Logger LOG = Logger.getLogger(CtrlAnaularRcx.class.getName());
    
    /** Identificador de tabla RCD en el modelo {@code SIRCANI:AUD_TABLA}. */
    private static final long ID_TABLA_RCD = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCD"));
    
    /** Identificador de tabla RCM en el modelo {@code SIRCANI:AUD_TABLA}. */
    private static final long ID_TABLA_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCM"));
    
    /** Identificador de tabla RCN en el modelo {@code SIRCANI:AUD_TABLA}. */
    private static final long ID_TABLA_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCN"));
    
    /** Identificador de la columna estado RCD en el modelo {@code SIRCANI:AUD_COLUMNA}. */
    private static final long ID_COLUMNA_ESTADO_RCD = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCD"));
    
    /** Identificador de la columna estado RCM en el modelo {@code SIRCANI:AUD_COLUMNA}. */
    private static final long ID_COLUMNA_ESTADO_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCM"));
    
    /** Identificador de la columna estado RCN en el modelo {@code SIRCANI:AUD_COLUMNA}. */
    private static final long ID_COLUMNA_ESTADO_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCN"));
    
    /**
     * Estado del proceso
     */
    private String proceso;

    /**
     * Tipo de registro a anular
     */
    private String tipoRegistro;

    /**
     * Tipo de consulta de registros 1 por usuario, 0 por oficina
     */
    private String tipoConsulta = "1";

    /**
     * Usuario de consulta
     */
    private String usuario;

    /**
     * Nombre del usuario de consulta
     */
    private String nombreUsuario;

    /**
     * Oficina de consulta
     */
    private Oficina oficina;

    /**
     * Lista de registros disponibles para anular
     */
    private List<CtrlAnaularRcxConsulta> listaRcx;

    /**
     * Lista de registros seleccionados para anular
     */
    private List<CtrlAnaularRcxConsulta> listaRcxSeleccion;

    /**
     * Constamnte de RCD
     */
    private static final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");

    /**
     * Constamnte de RCM
     */
    private static final String TIPO_REGISTRO_MATRIMONIO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");

    /**
     * Constamnte de RCN
     */
    private static final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");

    /**
     * constante de borrador impreso
     */
    private static final String ESTADO_BORRADOR_IMPRESO = PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO");

    /**
     * constante de borrador impreso
     */
    private static final String ESTADO_CONFIRMACION_GRABADO = PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO");

    /**
     * Constante de estado grabado
     */
    private static final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");

    /**
     * Constante de estado invalido
     */
    private static final String ESTADO_INVALIDO = PropertyGetter.getConfigProperty("ESTADO_INVALIDO");

    //otras variables de control interno
    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     *
     * Leonardo Herrera Rojas -09-15-2018
     */
    @PostConstruct
    public void init() {
        listaRcxSeleccion = new ArrayList<>();
        usuario = (String) super.getFromSession("login");
        nombreUsuario = (String) super.getFromSession("nombrecompleto");
        oficina = (Oficina) super.getFromSession("oficina");
        this.proceso = "VL-1";
    }

    /**
     * consultar los registros disponibles para anular de acuerdo a las
     * condiciones de entrada especificadas por el usuario.
     *
     * Leonardo Herrera Rojas - 20-09-2018
     */
    public void consultarRegistros() {
        try {
            this.proceso = "VL-1";
            listaRcxSeleccion = null;

            if (tipoRegistro == null || tipoRegistro.isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "anureg.error.sintipreg", FacesMessage.SEVERITY_ERROR);
                return;
            }

            listaRcx = new ArrayList<CtrlAnaularRcxConsulta>();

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
                if (tipoConsulta.equals("1")) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "anureg.error.sinregusu", FacesMessage.SEVERITY_ERROR, tipoRegistro, nombreUsuario);
                } else {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "anureg.error.sinregofi", FacesMessage.SEVERITY_ERROR, tipoRegistro, oficina.getDescripcion());
                }
                return;
            }

            this.proceso = "VL-2";

        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, e.getMessage());
            LOG.log(Level.SEVERE, "Error consultando registros para anulación", e);
        }
    }

    /**
     * Validar la selección de registros hecha por el usuario y presentar
     * mensajes de confirmación antes de anular.
     *
     * Leonardo Herrera Rojas - 20-09-2018
     */
    public void validarSeleccion() {
        if (listaRcxSeleccion == null || listaRcxSeleccion.size() == 0) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "anureg.error.sinseleccion", FacesMessage.SEVERITY_ERROR);
            return;
        }

        this.proceso = "VL-3";

    }

    /**
     * efectuar las acciones descritas en la FAEsobre la base de datos para
     * anular los registros civiles seleccionados.
     *
     * Leonardo Herrera Rojas - 20-09-2018
     */
    public void anular() {
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
        JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

        try {
            for (CtrlAnaularRcxConsulta registro : listaRcxSeleccion) {
                AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();
                String valorAnterior = null;
                
                long idTabla = 0;
                long idColumna = 0;
                long idRCx = 0;
                
                if (registro.getTabla().equals(TIPO_REGISTRO_DEFUNCION)) {
                    Rcd rcd = registro.getRcd();
                    
                    idTabla = ID_TABLA_RCD;
                    idColumna = ID_COLUMNA_ESTADO_RCD;
                    valorAnterior = rcd.getEstadoProceso().getCodEstados();
                    idRCx = rcd.getIdRCD();
                    
                    rcd.setEstadoProceso(new Estados(ESTADO_INVALIDO));
                    rcd.setFechaActualizacion(new Date());
                    rcd.setUsuarioActualizacion(usuario);
                    rcd.setFechaAnulacion(new Date());
                    rcd.setUsuarioAnulacion(usuario);
                    LOG.log(Level.INFO, "anulacion RCx - anular RCD inicio  {0}", super.getUserLogin());
                    jpaRcd.update(rcd, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion", "fechaAnulacion", "usuarioAnulacion"},
                            rcd.getEstadoProceso(), rcd.getFechaActualizacion(), rcd.getUsuarioActualizacion(), rcd.getFechaAnulacion(), rcd.getUsuarioAnulacion());
                    //jpaRcd.edit(rcd);
                    LOG.log(Level.INFO, "anulacion RCx - anular RCD fin  {0}", super.getUserLogin());
                }

                else if (registro.getTabla().equals(TIPO_REGISTRO_MATRIMONIO)) {
                    Rcm rcm = registro.getRcm();
                    
                    idTabla = ID_TABLA_RCM;
                    idColumna = ID_COLUMNA_ESTADO_RCM;
                    valorAnterior = rcm.getEstadoProceso().getCodEstados();
                    idRCx = rcm.getIdRCM();
                    
                    rcm.setEstadoProceso(new Estados(ESTADO_INVALIDO));
                    rcm.setFechaActualizacion(new Date());
                    rcm.setUsuarioActualizacion(usuario);
                    rcm.setFechaAnulacion(new Date());
                    rcm.setUsuarioAnulacion(usuario);
                    LOG.log(Level.INFO, "anulacion RCx - anular RCM inicio  {0}", super.getUserLogin());
                    jpaRcm.update(rcm, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion", "fechaAnulacion", "usuarioAnulacion"},
                            rcm.getEstadoProceso(), rcm.getFechaActualizacion(), rcm.getUsuarioActualizacion(), rcm.getFechaAnulacion(), rcm.getUsuarioAnulacion());
                    //jpaRcm.edit(rcm);
                    LOG.log(Level.INFO, "anulacion RCx - anular RCN fin  {0}", super.getUserLogin());
                }

                else if (registro.getTabla().equals(TIPO_REGISTRO_NACIMIENTO)) {
                    Rcn rcn = registro.getRcn();
                    
                    idTabla = ID_TABLA_RCN;
                    idColumna = ID_COLUMNA_ESTADO_RCN;
                    valorAnterior = rcn.getEstadoProceso().getCodEstados();
                    idRCx = rcn.getIdRCN();
                    
                    rcn.setEstadoProceso(new Estados(ESTADO_INVALIDO));
                    rcn.setFechaActualizacion(new Date());
                    rcn.setUsuarioActualizacion(usuario);
                    rcn.setFechaAnulacion(new Date());
                    rcn.setUsuarioAnulacion(usuario);
                    LOG.log(Level.INFO, "anulacion RCx - anular RCN inicio  {0}", super.getUserLogin());
                    jpaRcn.update(rcn, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion", "fechaAnulacion", "usuarioAnulacion"},
                            rcn.getEstadoProceso(), rcn.getFechaActualizacion(), rcn.getUsuarioActualizacion(), rcn.getFechaAnulacion(), rcn.getUsuarioAnulacion());
                    //jpaRcn.edit(rcn);
                    LOG.log(Level.INFO, "anulacion RCx - anular RCN fin  {0}", super.getUserLogin());
                }
                
                if (valorAnterior != null && idTabla > 0 && idColumna > 0 && idRCx > 0) {
                    auditoriaCtrl.crearAuditoria(
                            (SgrUsuario) super.getFromSession("usuario"), 
                            valorAnterior, 
                            ESTADO_INVALIDO, 
                            idTabla, 
                            idColumna, 
                            idRCx
                    );
                }
            }
            
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "anureg.label.ok", FacesMessage.SEVERITY_INFO);
            
            proceso = "VL-1";
            consultarRegistros();
        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL, e.getMessage());
            LOG.log(Level.SEVERE, "Error grabando información para anulación", e);
        }
    }

    /**
     * cancelar los cambios y regresar a la pantalla principal de la opción .
     *
     * Leonardo Herrera Rojas - 20-09-2018
     */
    public void cancelar() {
        this.proceso = "VL-2";
    }

    /**
     * consultar los registros de defunción disponibles para anular
     *
     * Leonardo Herrera Rojas - 20-09-2018
     */
    public void consultarRCD() {
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);

        List<Rcd> listaRcd = null;
        if (tipoConsulta.equals("1")) {
            listaRcd = jpaRcd.findQuery("Rcd.findByUsuarioEstado",
                    new String[]{"usuario", "estadoProceso"},
                    usuario,
                    Arrays.asList(new Estados(ESTADO_BORRADOR_IMPRESO), new Estados(ESTADO_GRABADO), new Estados(ESTADO_CONFIRMACION_GRABADO)));
        } else {
            listaRcd = jpaRcd.findQuery("Rcd.findByOficinaEstado",
                    new String[]{"estadoProceso", "oficina"},
                    Arrays.asList(new Estados(ESTADO_BORRADOR_IMPRESO), new Estados(ESTADO_GRABADO), new Estados(ESTADO_CONFIRMACION_GRABADO)),
                    oficina);
        }

        if (listaRcd != null) {
            for (Rcd rcx : listaRcd) {
                CtrlAnaularRcxConsulta registro = new CtrlAnaularRcxConsulta();
                registro.setId(listaRcx.size() + 1);
                registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
                registro.setEstado(rcx.getEstadoProceso().getDescripcion());
                registro.setFechaActo(rcx.getFechaDefuncion());
                registro.setFechaInscripcion(rcx.getFechaInscripcion());
                registro.setIdRcx(rcx.getIdRCD());
                registro.setInscrito(rcx.getNombre1Fallecido() + " " + rcx.getNombre2Fallecido() + " " + rcx.getApellido1Fallecido() + " " + rcx.getApellido2Fallecido());
                registro.setOficina(rcx.getCodOficinaRCD());
                registro.setTabla("RCD");
                registro.setRcd(rcx);
                registro.setIdInscrito(rcx.getClaseDocIdentidadFallecido().getClaseDoc() + " - " + rcx.getNumDocIdentidadFallecido());
                listaRcx.add(registro);
            }
        }
    }

    /**
     * consultar los registros de matrimonio disponibles para anular
     *
     * Leonardo Herrera Rojas - 20-09-2018
     */
    public void consultarRCM() {
        JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);

        List<Rcm> listaRcm = null;
        if (tipoConsulta.equals("1")) {
            listaRcm = jpaRcm.findQuery("Rcm.findByUsuarioEstado",
                    new String[]{"usuario", "estadoProceso"},
                    usuario,
                    Arrays.asList(new Estados(ESTADO_BORRADOR_IMPRESO), new Estados(ESTADO_GRABADO), new Estados(ESTADO_CONFIRMACION_GRABADO)));
        } else {
            listaRcm = jpaRcm.findQuery("Rcm.findByOficinaEstado",
                    new String[]{"estadoProceso", "oficina"},
                    Arrays.asList(new Estados(ESTADO_BORRADOR_IMPRESO), new Estados(ESTADO_GRABADO), new Estados(ESTADO_CONFIRMACION_GRABADO)),
                    oficina);
        }

        if (listaRcm != null) {
            for (Rcm rcx : listaRcm) {
                CtrlAnaularRcxConsulta registro = new CtrlAnaularRcxConsulta();
                registro.setId(listaRcx.size() + 1);
                registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
                registro.setEstado(rcx.getEstadoProceso().getDescripcion());
                registro.setFechaActo(rcx.getFechaCelebracionMatrimonio());
                registro.setFechaInscripcion(rcx.getFechaInscripcion());
                registro.setIdRcx(rcx.getIdRCM());
                registro.setInscrito((rcx.getPrimerNombreContrayente() + " " + rcx.getSegundoNombreContrayente() + " " + rcx.getPrimerApellidoContrayente() + " " + rcx.getSegundoApellidoContrayente() + " - "
                        + rcx.getPrimerNombreDeLaContrayente() + " " + rcx.getSegundoNombreDeLaContrayente() + " " + rcx.getPrimerApellidoDeLaContrayente() + " " + rcx.getSegundoApellidoDeLaContrayente()).replaceAll("null", ""));
                registro.setOficina(rcx.getCodOficinaRCM());
                registro.setTabla("RCM");
                registro.setRcm(rcx);
                listaRcx.add(registro);
            }
        }
    }

    /**
     * consultar los registros de nacimiento disponibles para anular
     *
     * Leonardo Herrera Rojas - 20-09-2018
     */
    public void consultarRCN() {
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

        List<Rcn> listaRcn = null;
        if (tipoConsulta.equals("1")) {
            listaRcn = jpaRcn.findQuery("Rcn.findByUsuarioEstado",
                    new String[]{"usuario", "estadoProceso"},
                    usuario,
                    Arrays.asList(new Estados(ESTADO_BORRADOR_IMPRESO), new Estados(ESTADO_GRABADO), new Estados(ESTADO_CONFIRMACION_GRABADO)));
        } else {
            listaRcn = jpaRcn.findQuery("Rcn.findByOficinaEstado",
                    new String[]{"estadoProceso", "oficina"},
                    Arrays.asList(new Estados(ESTADO_BORRADOR_IMPRESO), new Estados(ESTADO_GRABADO), new Estados(ESTADO_CONFIRMACION_GRABADO)),
                    oficina);
        }

        if (listaRcn != null) {
            for (Rcn rcx : listaRcn) {
                CtrlAnaularRcxConsulta registro = new CtrlAnaularRcxConsulta();
                registro.setId(listaRcx.size() + 1);
                registro.setEvento(rcx.getTipoEventoRCx().getDescripcion());
                registro.setEstado(rcx.getEstadoProceso().getDescripcion());
                registro.setFechaActo(rcx.getFechaNacimientoInscrito());
                registro.setFechaInscripcion(rcx.getFechaInscripcion());
                registro.setIdRcx(rcx.getIdRCN());
                registro.setInscrito((rcx.getPrimerNombreInscrito() + " " + rcx.getSegundoNombreInscrito() + " " + rcx.getPrimerApellidoInscrito() + " " + rcx.getSegundoApellidoInscrito()).replaceAll("null", ""));
                registro.setOficina(rcx.getCodOficina());
                registro.setTabla("RCN");
                registro.setRcn(rcx);
                registro.setIdInscrito(rcx.getNumeroDocIdentidadInscrito());
                listaRcx.add(registro);
            }
        }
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

    public String getTipoConsulta() {
        return tipoConsulta;
    }

    public void setTipoConsulta(String tipoConsulta) {
        this.tipoConsulta = tipoConsulta;
    }

    public List<CtrlAnaularRcxConsulta> getListaRcx() {
        return listaRcx;
    }

    public void setListaRcx(ArrayList<CtrlAnaularRcxConsulta> listaRcx) {
        this.listaRcx = listaRcx;
    }

    public List<CtrlAnaularRcxConsulta> getListaRcxSeleccion() {
        return listaRcxSeleccion;
    }

    public void setListaRcxSeleccion(ArrayList<CtrlAnaularRcxConsulta> listaRcxSeleccion) {
        this.listaRcxSeleccion = listaRcxSeleccion;
    }

}
