/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.impresion;

import co.gov.rnec.srcw.business.dto.AutOficinaImpresionDTO;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.TipoOficina;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

/**
 * Java bean para la interacción del usuario con la funcionalidad de autorización 
 *    de impresión de firma digital.
 * <p>Fecha de creación: 2016-05-06.</p>
 * 
 * <p>Modificacion</p>
 * <p>Se cambia el tipo del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}
 * </p>
 * 
 * <p>Jose Polo - 26/10/2018</p>
 * @author Leonardo Reyes.
 */
@ManagedBean(name = "autOficinaImpresionFD")
@ViewScoped
public class AutorizarOficinasImFirmaDigitalBean extends AbstractCtrl {
    /**
     * Indica que el proceso se encuentra en la primera sección de autorización.
     */
    private Boolean faseInicial;
    
    /**
     * Indica que el proceso se encuentra en la fase de autorización de oficinas.
     */
    private Boolean faseAutorizarOficina;
    
    /**
     * Indica que el proceso se encuentra en la fase de autorización de masiva.
     */
    private Boolean faseAutorizacionMasiva;
    
    /**
     * Indica que el proceso se encuentra en la fase de autorización de masiva para una oficina.
     */
    private Boolean faseAutorizacionMasivaOficina;
    
    /**
     * Indica que el proceso se encuentra en la fase de retirar autorizaciones.
     */
    private Boolean faseRetirarAutorizacion;
    
    /**
     * Indica que el proceso se encuentra en la fase de agregar autorización.
     */
    private Boolean faseAgregarAutorizacion;
    
    /**
     * Indica que el proceso se encuentra en la fase de agregar autorización masiva.
     */
    private Boolean faseAgregarAutorizacionMasiva;
    
    /**
     * Indica que el proceso se encuentra en la fase de agregar autorización masiva-masiva.
     */
    private Boolean faseAgregarAutorizacionMasivaMasiva;
    
    /**
     * Indica que el proceso se encuentra en la fase de selección de oficinas 
     * sobre las cuales se da autorización.
     */
    private Boolean faseSeleccionOficinas;
    
    /**
     * Indica que el proceso se encuentra en la fase de selección de tipos de 
     * oficinas sobre los cuales se da autorización.
     */
    private Boolean faseSeleccionTipos;
    
    /**
     * Indica que el proceso se encuentra en la fase de presentación de 
     * autorizaciones actuales.
     */
    private Boolean faseListarAutorizacion;
    
    /**
     * Indica que el proceso se encuentra en la fase de presentación de 
     * autorizaciones masivas actuales.
     */
    private Boolean faseListarAutorizacionMasiva;
    
    /**
     * Indica que tipo de autorización masiva se realiza.
     */
    private Boolean masivoSelecionTipo;
    
    /**
     * Indica si se debe solicitar el motivo de retiro de autorización.
     */
    private Boolean solicitarMotivoRetiro;
    
    /**
     * Indica si se debe solicitar el motivo de autorización.
     */
    private Boolean solicitarMotivoAutorizacion;
    
    /**
     * Indica si se muestra la selección de los tipos de oficina para autorizacón.
     */
    private Boolean solicitarTiposOficina;
    
    /**
     * Indica si se muestra el botón de cancelación.
     */
    private Boolean puedeCancelar;
    
    /**
     * Indica si se muestra el botón de continuar.
     */
    private Boolean puedeContinuar;
    
    /**
     * Indica si se muestra el botón de autorizar.
     */
    private Boolean puedeAutorizar;
    
    /**
     * Indica que el tipo de autorización masiva a crear (TOTAL o por tipo de oficina), 
     * selecionada al incio del formulario.
     */
    private String tipoAutorizacionMasivaInicial;
    
    /**
     * Indica que que tipo de autorización masiva se realiza (TOTAL o por tipo de oficina).
     */
    private String tipoAutorizacionMasiva;
    
    /**
     * Motivo de autorización.
     */
    private String motivoAutorizacion;
    
    /**
     * Motivo de retiro de autorización.
     */
    private String motivoRetiroAutorizacion;
    
    /**
     * Listado de autorizaciones actuales.
     */
    private List<AutOficinaImpresionDTO> autorizacionesActuales;
    
    /**
     * Listado de autorizaciones actuales seleccionadas.
     */
    private List<AutOficinaImpresionDTO> autorizacionesActualesSeleccionadas;
    
    /**
     * Listado de oficinas disponibles para dar autorización.
     */
    private List<Oficina> oficinasAutorizar;
    
    /**
     * Indica que el proceso se encuentra en la primera sección de autorización.
     */
    private Oficina oficinaSeleccionada;
    
    /**
     * Listado de oficinas sobre las cuales se puede dar autorización.
     */
    private List<Oficina> oficinasProduccion;
    
    /**
     * Listado de oficinas selecionadas sobre las cuales se da autorización.
     */
    private List<Oficina> oficinasSeleccionadas;
    
    /**
     * Listado de oficinas filtradas sobre las cuales se da autorización.
     */
    private List<Oficina> oficinasFiltradas;
    
    /**
     * Listado de oficinas filtradas a las cuales se da autorización.
     */
    private List<Oficina> oficinasFiltradasAutorizar;
    
    /**
     * Listado de oficinas que han sido seleccionadas.
     */
    private List<Oficina> oficinasGuardadas;
    
    /**
     * Listado de tipos de oficina disponibles sobre las cuales se da autorización.
     */
    private List<TipoOficina> tiposOficinaAutorizar;
    
    /**
     * Listado de tipos de oficina seleccinadas sobre las cuales se da autorización.
     */
    private List<TipoOficina> tiposOficinaSeleccionadas;
    
    /**
     * Tipos de oficina seleccinada para dar autorización.
     */
    private TipoOficina tipoOficinaSeleccionada;
    
    /**
     * Encargado de realizar las validaciones y consultas requeridas en la sobre 
     * la autoriación de oficinas para impresión de firma digital.
     */
    private AutorizarOficinasImpFirmaDigitalService service;
    
    /**
     * Nombre de usuario que realiza el proceso de impresión.
     */
    private SgrUsuario usuario;
    
    /**
     * Cantidad de registros civiles por página a mostrar al usuario.
     */
    private Integer cantidadDeFilasMostrar;
    
    public Boolean getFaseInicial() {
        return faseInicial;
    }
    
    public Boolean getFaseAutorizarOficina() {
        return faseAutorizarOficina;
    }
    
    public Boolean getFaseAutorizacionMasiva() {
        return faseAutorizacionMasiva;
    }
    
    public Boolean getFaseAutorizacionMasivaOficina() {
        return faseAutorizacionMasivaOficina;
    }
    
    public Boolean getFaseRetirarAutorizacion() {
        return faseRetirarAutorizacion;
    }
    
    public Boolean getFaseAgregarAutorizacion() {
        return faseAgregarAutorizacion;
    }
    
    public Boolean getFaseAgregarAutorizacionMasiva() {
        return faseAgregarAutorizacionMasiva;
    }
    
    public Boolean getFaseAgregarAutorizacionMasivaMasiva() {
        return faseAgregarAutorizacionMasivaMasiva;
    }
    
    public Boolean getFaseSeleccionOficinas() {
        return faseSeleccionOficinas;
    }
    
    public Boolean getFaseSeleccionTipos() {
        return faseSeleccionTipos;
    }
    
    public Boolean getFaseListarAutorizacion() {
        return faseListarAutorizacion;
    }
    
    public Boolean getFaseListarAutorizacionMasiva() {
        return faseListarAutorizacionMasiva;
    }
    
    public Boolean getMasivoSelecionTipo() {
        return masivoSelecionTipo;
    }
    
    public Boolean getSolicitarMotivoRetiro() {
        return solicitarMotivoRetiro;
    }
    
    public Boolean getSolicitarMotivoAutorizacion() {
        return solicitarMotivoAutorizacion;
    }
    
    public Boolean getSolicitarTiposOficina() {
        return solicitarTiposOficina;
    }
    
    public Boolean getPuedeCancelar() {
        return puedeCancelar;
    }
    
    public Boolean getPuedeContinuar() {
        return puedeContinuar;
    }
    
    public Boolean getPuedeAutorizar() {
        return puedeAutorizar;
    }
    
    public String getTipoAutorizacionMasiva() {
        return tipoAutorizacionMasiva;
    }
    
    public void setTipoAutorizacionMasiva(String tipoAutorizacionMasiva) {
        this.tipoAutorizacionMasiva = tipoAutorizacionMasiva;
    }
    
    public String getTipoAutorizacionMasivaInicial() {
        return tipoAutorizacionMasivaInicial;
    }
    
    public void setTipoAutorizacionMasivaInicial(String tipoAutorizacionMasivaInicial) {
        this.tipoAutorizacionMasivaInicial = tipoAutorizacionMasivaInicial;
    }
    
    public String getMotivoAutorizacion() {
        return motivoAutorizacion;
    }
    
    public void setMotivoAutorizacion(String motivoAutorizacion) {
        this.motivoAutorizacion = motivoAutorizacion;
    }
    
    public String getMotivoRetiroAutorizacion() {
        return motivoRetiroAutorizacion;
    }
    
    public void setMotivoRetiroAutorizacion(String motivoRetiroAutorizacion) {
        this.motivoRetiroAutorizacion = motivoRetiroAutorizacion;
    }
    
    public List<AutOficinaImpresionDTO> getAutorizacionesActuales() {
        return autorizacionesActuales;
    }
    
    public List<AutOficinaImpresionDTO> getAutorizacionesActualesSeleccionadas() {
        return autorizacionesActualesSeleccionadas;
    }
    
    public void setAutorizacionesActualesSeleccionadas(List<AutOficinaImpresionDTO> autorizacionesActualesSeleccionadas) {
        this.autorizacionesActualesSeleccionadas = autorizacionesActualesSeleccionadas;
    }
    
    public List<Oficina> getOficinasAutorizar() {
        return oficinasAutorizar;
    }
    
    public Oficina getOficinaSeleccionada() {
        return oficinaSeleccionada;
    }
    
    public void setOficinaSeleccionada(Oficina oficinaSeleccionada) {
        this.oficinaSeleccionada = oficinaSeleccionada;
    }
    
    public List<Oficina> getOficinasProduccion() {
        return oficinasProduccion;
    }
    
    public List<Oficina> getOficinasSeleccionadas() {
        return oficinasSeleccionadas;
    }
    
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
    
    public List<Oficina> getOficinasFiltradas() {
        return oficinasFiltradas;
    }
    
    public void setOficinasFiltradas(List<Oficina> oficinasFiltradas) {
        this.oficinasFiltradas = oficinasFiltradas;
    }
    
    public List<Oficina> getOficinasFiltradasAutorizar() {
        return oficinasFiltradasAutorizar;
    }
    
    public void setOficinasFiltradasAutorizar(List<Oficina> oficinasFiltradasAutorizar) {
        this.oficinasFiltradasAutorizar = oficinasFiltradasAutorizar;
    }
    
    public List<TipoOficina> getTiposOficinaAutorizar() {
        return tiposOficinaAutorizar;
    }
    
    public List<TipoOficina> getTiposOficinaSeleccionadas() {
        return tiposOficinaSeleccionadas;
    }
    
    public void setTiposOficinaSeleccionadas(List<TipoOficina> tiposOficinasSeleccionadas) {
        this.tiposOficinaSeleccionadas = tiposOficinasSeleccionadas;
    }
    
    public TipoOficina getTipoOficinaSeleccionada() {
        return tipoOficinaSeleccionada;
    }
    
    public void setTipoOficinaSeleccionada(TipoOficina tipoOficinaSeleccionada) {
        this.tipoOficinaSeleccionada = tipoOficinaSeleccionada;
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
     * <p>Modificacion</p>
     * <p>
     * Ahora se obtiene la informacion del usuario desde la sesion.</p>
     * 
     * <p>Jose Polo - 26/10/2018</p>
     */
    @PostConstruct
    public void init() {
        this.cantidadDeFilasMostrar = 10;//Integer.parseInt(PropertyGetter.getConfigProperty("tabla.filas"));
        
        usuario = (SgrUsuario)super.getFromSession("usuario");
        
        if (usuario == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "signin.error.errorValidacion", 
                    FacesMessage.SEVERITY_ERROR);
        }
        
        String idioma = (String) super.getFromSession("language");
        
        if (idioma == null || idioma.isEmpty()) {
            idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }
        
        Locale currentLocale = new Locale(idioma);
        
        this.service = new AutorizarOficinasImpFirmaDigitalService(currentLocale);
        
        this.oficinasAutorizar = this.service.buscarOficinasAutorizar();
        
        this.faseInicial = Boolean.TRUE;
        this.faseAutorizarOficina = Boolean.FALSE;
        this.faseAutorizacionMasiva = Boolean.FALSE;
        this.faseAutorizacionMasivaOficina = Boolean.FALSE;
        this.faseRetirarAutorizacion = Boolean.FALSE;
        this.faseAgregarAutorizacion = Boolean.FALSE;
        this.faseAgregarAutorizacionMasiva = Boolean.FALSE;
        this.faseAgregarAutorizacionMasivaMasiva = Boolean.FALSE;
        this.faseSeleccionOficinas = Boolean.FALSE;
        this.faseSeleccionTipos = Boolean.FALSE;
        this.faseListarAutorizacion = Boolean.FALSE;
        this.faseListarAutorizacionMasiva = Boolean.FALSE;
        this.masivoSelecionTipo = Boolean.FALSE;
        this.solicitarMotivoRetiro = Boolean.FALSE;
        this.solicitarMotivoAutorizacion = Boolean.FALSE;
        this.puedeCancelar = Boolean.FALSE;
        this.puedeContinuar = Boolean.FALSE;
        this.puedeAutorizar = Boolean.FALSE;
        
        this.tipoAutorizacionMasiva = null;
        this.tipoAutorizacionMasivaInicial = null;
        this.motivoAutorizacion = null;
        this.motivoRetiroAutorizacion = null;
        this.autorizacionesActuales = null;
        this.autorizacionesActualesSeleccionadas = null;
        
        this.oficinaSeleccionada = null;
        this.oficinasProduccion = null;
        this.oficinasSeleccionadas = null;
        this.oficinasFiltradas = null;
        this.oficinasFiltradasAutorizar = null;
        
        this.tiposOficinaAutorizar = null;
        this.tiposOficinaSeleccionadas = null;
        this.tipoOficinaSeleccionada = null;
    }
    
    /**
     * Valida la acción a seguir en el proceso de autorización.
     */
    public void continuarAccion() {
        if (this.faseInicial) {
            validarAutorizacionOficina();
        } else if (this.faseListarAutorizacion || this.faseListarAutorizacionMasiva) {
            validarRetiroAutorizacion();
        } else if (this.solicitarMotivoRetiro) {
            retirarAutorizacion();
        } else if (this.faseAgregarAutorizacion) {
            agregarAutorizacionOficina();
        } else if (this.faseAutorizacionMasivaOficina) {
            agregarAutorizacionOficinaMasiva();
        } else if (this.faseAutorizacionMasiva) {
            validarSeleccionAutorizacionMasivaInicial();
        } else if (this.faseAgregarAutorizacionMasiva) {
            agregarAutorizacionTipoOficinaMasiva();
        } else if (this.faseAgregarAutorizacionMasivaMasiva) {
            agregarAutorizacionMasivaMasiva();
        }
    }
    
    /**
     * Realiza la cancelación de los procesos.
     */
    public void cancelar() {
        try {
            FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
        } catch (IOException ex) {
            Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "cancelarOperacion", ex);
        }
    }
    
    /**
     * Valida la operación a realizar al seleccionar una oficina y dar continuar en el proceso.
     */
    private void validarAutorizacionOficina() {
        if (this.oficinaSeleccionada == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "oficina.seleccion.autorizacion.error.sin.oficina", 
                    FacesMessage.SEVERITY_ERROR);
            
            return;
        }
        
        try {
            this.autorizacionesActuales = this.service.buscarAutorizaciones(true, 
                    this.oficinaSeleccionada.getCodOficina().trim(), 
                    this.oficinaSeleccionada.getTipoOficina().getTipoOficina().trim());
            
            this.faseInicial = Boolean.FALSE;
            this.faseAutorizarOficina = Boolean.FALSE;
            this.faseListarAutorizacion = Boolean.FALSE;
            
            if (this.autorizacionesActuales == null || this.autorizacionesActuales.isEmpty()) {
                this.faseAgregarAutorizacion = Boolean.TRUE;
                
                this.oficinasProduccion = this.service.buscarOficinasProducion(this.oficinaSeleccionada.getCodOficina().trim(), 
                        this.autorizacionesActuales);
                this.oficinasFiltradas = null;
            } else {
                this.faseListarAutorizacion = Boolean.TRUE;
            }
        } catch (Exception e) {
            Logger.getLogger(AutorizarOficinasImFirmaDigitalBean.class.getName()).log(Level.SEVERE, "autorizacionOficina", e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "error.parametro", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }
    
    /**
     * Realiza la operación de retirar una o mas autorizaciones.
     * 
     * @return vacío.
     */
    private String validarRetiroAutorizacion() {
        if (this.autorizacionesActualesSeleccionadas == null || this.autorizacionesActualesSeleccionadas.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.requerido.sin.registros.retirar", 
                    FacesMessage.SEVERITY_ERROR);
            return "";
        }
        
        this.faseListarAutorizacion = Boolean.FALSE;
        this.faseListarAutorizacionMasiva = Boolean.FALSE;
        this.solicitarMotivoRetiro = Boolean.TRUE;
        this.puedeCancelar = Boolean.TRUE;
        this.puedeContinuar = Boolean.TRUE;
        
        return "";
    }
    
    /**
     * Realiza la operación de retirar una o mas autorizaciones.
     * 
     * @return vacío.
     */
    private String retirarAutorizacion() {
        if (this.motivoRetiroAutorizacion == null || this.motivoRetiroAutorizacion.trim().isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.requerido.motivo.retiro", 
                    FacesMessage.SEVERITY_ERROR);
            return "";
        }
        
        boolean hecho = false;
        String str = "";
        
        try {
            hecho = this.service.retirarAutorizacion(this.autorizacionesActualesSeleccionadas, 
                    this.usuario.getLogin(), this.motivoRetiroAutorizacion);
        } catch (Exception e) {
            str = e.getMessage() != null ? e.getMessage().replace("'", "") : "";
            Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "retirarAutorizacion", e);
        }
        
        if (hecho) {
            try {
                FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
            } catch (IOException ex) {
                Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "retirarAutorizacion", ex);
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.error.retiro.autorizacion", 
                    FacesMessage.SEVERITY_ERROR, str);
        }
        
        return "";
    }
    
    /**
     * Valida si se puede agregar autorizaciones sobre una oficina.
     * 
     * @return vacío.
     */
    public String validarAgregarAutorizacionOficina() {
        boolean valido = this.service.puedeAgregarAutorizacionTotal();
        
        if (!valido) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.tiene.autorizacion.masiva", 
                    FacesMessage.SEVERITY_INFO);
            
            return "";
        }
        
        valido = this.service.puedeAgregarAutorizacionTipo(this.oficinaSeleccionada.getTipoOficina().getTipoOficina().trim());
        
        if (!valido) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.oficina.tiene.autorizacion.masiva", 
                    FacesMessage.SEVERITY_INFO);
            
            return "";
        }
        
        valido = this.service.puedeAgregarAutorizacionOficina(this.oficinaSeleccionada);
        
        if (!valido) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.oficina.tiene.autorizacion.masiva", 
                    FacesMessage.SEVERITY_INFO);
            
            return "";
        }
        
        this.faseListarAutorizacion = Boolean.FALSE;
        this.faseAgregarAutorizacion = Boolean.TRUE;
        
        this.oficinasProduccion = this.service.buscarOficinasProducion(this.oficinaSeleccionada.getCodOficina().trim(), 
                this.autorizacionesActuales);
        this.oficinasFiltradas = null;
        
        return "";
    }
    
    /**
     * <p>Realiza el proceso de agregar a una oficina la autorización de impresión 
     *    sobre una o más oficias.</p>
     * 
     * @return vacío.
     */
    private String agregarAutorizacionOficina() {
        if (this.oficinasSeleccionadas == null || this.oficinasSeleccionadas.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.requerido.autorizar.oficinas", 
                    FacesMessage.SEVERITY_ERROR);
            
            return "";
        }
        
        if (this.motivoAutorizacion == null || this.motivoAutorizacion.trim().isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.requerido.motivo.adicion", 
                    this.solicitarMotivoAutorizacion ? FacesMessage.SEVERITY_ERROR : FacesMessage.SEVERITY_INFO);
            
            this.solicitarMotivoAutorizacion = Boolean.TRUE;
            this.puedeCancelar = Boolean.TRUE;
            this.puedeContinuar = Boolean.TRUE;
            
            return "";
        }
        
        try {
            if (this.service.agregarAutorizacionOficina(this.oficinaSeleccionada.getCodOficina().trim(), 
                    this.oficinasSeleccionadas, this.usuario.getLogin(), this.motivoAutorizacion)) {
                //Si se requiere un mensaje informando la creación de autorización, se debe agregar en la sesión
                //el texto a presentar al usuario en el atributo de sesión: mensaje.
                cancelar();
            } else {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "autorizar.oficina.imprimir.firma.digital.error.agregar.autorizacion", 
                        FacesMessage.SEVERITY_INFO, "");
            }
        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.error.agregar.autorizacion", 
                    FacesMessage.SEVERITY_ERROR, 
                    (e.getMessage() != null ? e.getMessage().replace("'", "") : ""));
        }
       
        return "";
    }
    
    /**
     * Se marco que la autorización a dar a la oficina seleccionada es masiva.
     */
    public void marcarAutorizacionMasivaOficina() {
        this.tiposOficinaAutorizar = this.service.buscarTiposOficinaProduccion(this.autorizacionesActuales);
        
        if (this.tiposOficinaAutorizar != null && !this.tiposOficinaAutorizar.isEmpty()){
            this.faseAgregarAutorizacion = Boolean.FALSE;
            this.faseAutorizacionMasivaOficina = Boolean.TRUE;
            this.puedeCancelar = Boolean.TRUE;
            this.tipoAutorizacionMasiva = "";
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.autorizar.masiva.sin.tipos", 
                    FacesMessage.SEVERITY_INFO);
        }
    }
    
    /**
     * Se marco que la autorización a crear es masiva.
     */
    public void marcarAutorizacionMasivaInicial() {
        this.faseInicial = Boolean.FALSE;
        this.faseAgregarAutorizacion = Boolean.FALSE;
        this.faseAutorizacionMasiva = Boolean.TRUE;
        this.tipoAutorizacionMasiva = "";
        this.puedeCancelar = Boolean.TRUE;
        
        this.tiposOficinaAutorizar = this.service.buscarTiposOficinaProduccion(this.autorizacionesActuales);
    }
    
    /**
     * Lanzado al seleccionar el tipo de autorización masiva a realizar.
     */
    public void seleccionTipoAutorizacionMasivaInicial() {
        this.tiposOficinaSeleccionadas = new ArrayList<TipoOficina>();
        this.puedeCancelar = Boolean.FALSE;
        this.puedeContinuar = Boolean.FALSE;
        
        if (this.tipoAutorizacionMasivaInicial.equalsIgnoreCase("T")) {
            this.solicitarTiposOficina = Boolean.TRUE;
        } else if (this.tipoAutorizacionMasivaInicial.equalsIgnoreCase("A")) {
            this.solicitarTiposOficina = Boolean.FALSE;
            this.puedeCancelar = Boolean.TRUE;
            this.puedeContinuar = Boolean.TRUE;
        }
    }
    
    /**
     * Lanzado al seleccionar el tipo de autorización masiva-masiva.
     */
    public void seleccionTipoAutorizacionMasivaMasiva() {
        this.solicitarMotivoAutorizacion = Boolean.TRUE;
        this.tiposOficinaSeleccionadas = new ArrayList<TipoOficina>();
        
        if (this.tipoAutorizacionMasiva.equalsIgnoreCase("T")) {
            this.solicitarTiposOficina = Boolean.TRUE;
        } else if (this.tipoAutorizacionMasiva.equalsIgnoreCase("A")) {
            this.solicitarTiposOficina = Boolean.FALSE;
        }
    }
    
    /**
     * Lanzado al seleccionar el tipo de autorización masiva a realizar.
     */
    public void seleccionTipoAutorizacionMasivaOficina() {
        this.tiposOficinaSeleccionadas = new ArrayList<TipoOficina>();
        this.puedeCancelar = Boolean.FALSE;
        this.puedeContinuar = Boolean.FALSE;
        
        if (this.tipoAutorizacionMasiva.equalsIgnoreCase("T")) {
            this.solicitarTiposOficina = Boolean.TRUE;
        } else if (this.tipoAutorizacionMasiva.equalsIgnoreCase("A")) {
            this.puedeCancelar = Boolean.TRUE;
            this.puedeContinuar = Boolean.TRUE;
            this.solicitarTiposOficina = Boolean.FALSE;
            this.solicitarMotivoAutorizacion = Boolean.TRUE;
        }
    }
    
    /**
     * Realiza la operación de agregar una autorización masiva a la oficina seleccionada.
     * 
     * @return vacío.
     */
    private String agregarAutorizacionOficinaMasiva() {
        if (this.tipoAutorizacionMasiva.equalsIgnoreCase("T")
                && (this.tiposOficinaSeleccionadas == null || this.tiposOficinaSeleccionadas.isEmpty())) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.requerido.autorizar.tipos", 
                    FacesMessage.SEVERITY_INFO);
            
            return "";
        }
        
        if (this.motivoAutorizacion == null || this.motivoAutorizacion.trim().isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.requerido.motivo.adicion", 
                    this.solicitarMotivoAutorizacion ? FacesMessage.SEVERITY_ERROR : FacesMessage.SEVERITY_INFO);
            this.solicitarMotivoAutorizacion = Boolean.TRUE;
            this.puedeCancelar = Boolean.TRUE;
            this.puedeContinuar = Boolean.TRUE;
            
            return "";
        }
        
        try {
            boolean hecho = false;
            
            if (this.tipoAutorizacionMasiva.equalsIgnoreCase("T")) {
                hecho = this.service.agregarAutorizacionOficina(this.oficinaSeleccionada.getCodOficina().trim(), 
                        this.usuario.getLogin(), this.motivoAutorizacion, this.tiposOficinaSeleccionadas);
            } else if (this.tipoAutorizacionMasiva.equalsIgnoreCase("A")) {
                hecho = this.service.agregarAutorizacionOficinaTotal(this.oficinaSeleccionada.getCodOficina().trim(), 
                        this.usuario.getLogin(), this.motivoAutorizacion);
            }
            
            if (hecho) {
                //Si se requiere un mensaje informando la creación de autorización, se debe agregar en la sesión
                //el texto a presentar al usuario en el atributo de sesión: mensaje.
                cancelar();
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "autorizar.oficina.imprimir.firma.digital.error.agregar.autorizacion", 
                        FacesMessage.SEVERITY_INFO, "");
            }
        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.error.agregar.autorizacion", 
                    FacesMessage.SEVERITY_INFO, 
                    (e.getMessage() != null ? e.getMessage().replace("'", "") : ""));
        }
        
        return "";
    }
    
    /**
     * Valida la selección del tipo de autorización masiva a realizar para buscar si hay autorizaciones actuales.
     * 
     * @return vacío.
     */
    private String validarSeleccionAutorizacionMasivaInicial() {
        String tipoOficina = "";
        
        if (this.tipoAutorizacionMasivaInicial.equalsIgnoreCase("T")) {
            if (this.tipoOficinaSeleccionada == null 
                    || this.tipoOficinaSeleccionada.getTipoOficina() == null
                    || this.tipoOficinaSeleccionada.getTipoOficina().trim().isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "autorizar.oficina.imprimir.firma.digital.requerido.autorizar.tipo", 
                        FacesMessage.SEVERITY_ERROR);
                
                return "";
            } else {
                tipoOficina = this.tipoOficinaSeleccionada.getTipoOficina().trim();
            }
        }
        
        this.autorizacionesActuales = this.service.buscarAutorizaciones(false, "", tipoOficina);
        this.faseAutorizacionMasiva = Boolean.FALSE;
        this.puedeCancelar = Boolean.FALSE;
        this.puedeContinuar = Boolean.FALSE;
        this.solicitarTiposOficina = Boolean.FALSE;
        
        if (this.autorizacionesActuales == null || this.autorizacionesActuales.isEmpty()) {
            this.tiposOficinaAutorizar = 
                    this.service.buscarTiposOficinaProdAutorizacionMasiva(this.tipoAutorizacionMasivaInicial.equalsIgnoreCase("T") ? this.tipoOficinaSeleccionada.getTipoOficina().trim() : "", 
                            this.autorizacionesActuales);
            
            this.faseListarAutorizacionMasiva = Boolean.FALSE;
            this.faseAgregarAutorizacionMasiva = Boolean.TRUE;
            this.tipoAutorizacionMasiva = null;
        } else {
            this.autorizacionesActualesSeleccionadas = new ArrayList<AutOficinaImpresionDTO>();
            this.faseListarAutorizacionMasiva = Boolean.TRUE;
        }
        
        return "";
    }
    
    /**
     * Valida si se puede dar una autorización masiva.
     * 
     * @return vacío.
     */
    public String validarAgregarAutorizacionMasiva() {
        boolean valido = this.service.puedeAgregarAutorizacionTotal();
        
        if (!valido) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.tiene.autorizacion.masiva", 
                    FacesMessage.SEVERITY_INFO);
            
            return "";
        }
        
        if (this.tipoAutorizacionMasivaInicial.equalsIgnoreCase("T")) {
            valido = this.service.puedeAgregarAutorizacionTipo(this.tipoOficinaSeleccionada.getTipoOficina().trim());
            
            if (!valido) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "autorizar.oficina.imprimir.firma.digital.tipo.oficina.tiene.autorizacion.masiva", 
                        FacesMessage.SEVERITY_INFO);
                
                return "";
            }
        }
        
        this.tiposOficinaAutorizar = 
                this.service.buscarTiposOficinaProdAutorizacionMasiva(this.tipoAutorizacionMasivaInicial.equalsIgnoreCase("T") ? this.tipoOficinaSeleccionada.getTipoOficina().trim() : "", 
                        this.autorizacionesActuales);
        
        this.solicitarTiposOficina = Boolean.FALSE;
        this.faseListarAutorizacionMasiva = Boolean.FALSE;
        this.faseAgregarAutorizacionMasiva = Boolean.TRUE;
        this.tipoAutorizacionMasiva = null;
        
        return "";
    }
    
    /**
     * Realiza la operación de agregar una autorización masiva-masiva.
     * 
     * @return vacío.
     */
    private String agregarAutorizacionTipoOficinaMasiva() {
        if (this.tiposOficinaSeleccionadas == null || this.tiposOficinaSeleccionadas.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.requerido.autorizar.tipos", 
                    FacesMessage.SEVERITY_INFO);
            
            return "";
        }
        
        if (this.motivoAutorizacion == null || this.motivoAutorizacion.trim().isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.requerido.motivo.adicion", 
                    this.solicitarMotivoAutorizacion ? FacesMessage.SEVERITY_ERROR : FacesMessage.SEVERITY_INFO);
            this.solicitarMotivoAutorizacion = Boolean.TRUE;
            this.puedeCancelar = Boolean.TRUE;
            this.puedeContinuar = Boolean.TRUE;
            
            return "";
        }
        
        try {
            if (this.service.agregarAutorizacionMasivo(
                    /* Si no hay una oficina seleccionada (a la cual se da autorización) la autorizacion se da a todas las oficinas. */
                    this.tipoOficinaSeleccionada != null ? this.tipoOficinaSeleccionada.getTipoOficina().trim() : PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL"), 
                    this.usuario.getLogin(), this.motivoAutorizacion, this.tiposOficinaSeleccionadas)) {
                //Si se requiere un mensaje informando la creación de autorización, se debe agregar en la sesión
                //el texto a presentar al usuario en el atributo de sesión: mensaje.
                cancelar();
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "autorizar.oficina.imprimir.firma.digital.error.agregar.autorizacion", 
                        FacesMessage.SEVERITY_INFO, "");
            }
        } catch (Exception e) {
            Logger.getLogger(AutorizarOficinasImFirmaDigitalBean.class.getName()).log(Level.SEVERE, "agregarAutorizacionTipoOficinaMasiva", e);
            
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.error.agregar.autorizacion", 
                    FacesMessage.SEVERITY_INFO, 
                    (e.getMessage() != null ? e.getMessage().replace("'", "") : ""));
        }
        
        return "";
    }
    
    /**
     * Realiza la operación de agregar una autorización masiva-masiva.
     * 
     * @return vacío.
     */
    public String agregarAutorizacionMasivaMasiva() {
        if (this.motivoAutorizacion == null || this.motivoAutorizacion.trim().isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.requerido.motivo.adicion", 
                    this.solicitarMotivoAutorizacion ? FacesMessage.SEVERITY_ERROR : FacesMessage.SEVERITY_INFO);
            this.faseAgregarAutorizacionMasiva = Boolean.FALSE;
            this.solicitarMotivoAutorizacion = Boolean.TRUE;
            this.puedeCancelar = Boolean.TRUE;
            this.puedeContinuar = Boolean.TRUE;
            this.faseAgregarAutorizacionMasivaMasiva = Boolean.TRUE;
            
            return "";
        }
        
        try {
            if (this.service.agregarAutorizacionMasivoMasivo(
                    this.tipoOficinaSeleccionada != null ? this.tipoOficinaSeleccionada.getTipoOficina().trim() : PropertyGetter.getConfigProperty("AUT_IMPRESION_FIRMA_TOTAL"), 
                    this.usuario.getLogin(), this.motivoAutorizacion)) {
                //Si se requiere un mensaje informando la creación de autorización, se debe agregar en la sesión
                //el texto a presentar al usuario en el atributo de sesión: mensaje.
                cancelar();
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "autorizar.oficina.imprimir.firma.digital.error.agregar.autorizacion", 
                        FacesMessage.SEVERITY_INFO, "");
            }
        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "autorizar.oficina.imprimir.firma.digital.error.agregar.autorizacion", 
                    FacesMessage.SEVERITY_INFO, 
                    (e.getMessage() != null ? e.getMessage().replace("'", "") : ""));
        }
        
        return "";
    }
}
