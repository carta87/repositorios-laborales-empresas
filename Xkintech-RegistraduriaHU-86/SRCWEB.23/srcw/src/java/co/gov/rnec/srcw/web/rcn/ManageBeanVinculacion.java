/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.web.rcn;

import co.gov.rnec.srcw.business.dto.vinculacion.AniVinculacionDTO;
import co.gov.rnec.srcw.business.dto.vinculacion.RcnVincularDTO;
import co.gov.rnec.srcw.business.vinculacion.CtrlVinculacionRCN;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.primefaces.context.RequestContext;

/**
 * Manage Bean utilizado para controlar la logica de la vista del formulario de
 * vinculación.
 * <p>
 * Fecha de creación: 2021-04-09</p>
 *
 * @author ljreyes
 */
@ViewScoped
@ManagedBean(name = "ManageBeanVinculacion")
public class ManageBeanVinculacion extends AbstractCtrl {

    private static final Logger LOG = Logger.getLogger(ManageBeanVinculacion.class.getName());

    /**
     * Número de documento de identidad a consultar.
     */
    private Long nuipConsultar;
    /**
     * Información de la cédula a vincular almacenada en ANI.
     */
    private List<AniVinculacionDTO> datosANI;
    /**
     * Datos de RCN encontrados al consultar si la cédula esta vinculada, o al
     * consultar NAFS.
     */
    private List<RcnVincularDTO> datosRCN;
    /**
     * Indica si el segundo apellido es editable en el formulario inical.
     */
    private Boolean apellido2Editable;
    /**
     * Indica si el boton continuar esta habilitado o no.
     */
    private Boolean botonContinuarHabilitado;
    /**
     * Indica si el boton continuar esta habilitado o no.
     */
    private Boolean botonVincularMostrar;
    /**
     * Indica que se encuentra en la fase de consulta de cédula.
     */
    private Boolean faseVincular;
    /**
     * Mensaje presentado en el proceso.
     */
    private String mensaje;
    
    /**
     * Objeto para llamado al servicio
     */
    private CtrlVinculacionRCN vinculacionRCNServicio;
    
    /**
     * Mensaje de información de vinculación registrada.
     */
    private final String MENSAJE_VINCULACION = PropertyGetter.getLanguegeProperty("vinculacion.msg.finalizacion");
    
    /**
     * Postconstruccion del Managebean para inicializar las variables.
     */
    @PostConstruct
    public void init() {
        vinculacionRCNServicio = new CtrlVinculacionRCN(
                (SgrUsuario) super.getFromSession("usuario"),
                (Oficina) super.getFromSession("oficina")
        );
        establecerValoresIniciales();
    }
    
    /**
     * Esteblece los valores por defecto del inicio del formulario.
     */
    public void establecerValoresIniciales() {
        faseVincular = false;
        nuipConsultar = null;
        apellido2Editable = false;
        botonContinuarHabilitado = false;
        botonVincularMostrar = false;
        datosANI = null;
        datosRCN = null;
        mensaje = null;
    }

    /**
     * Consulta una cédula en ANI y valida si es apta para vincular.
     */
    public void consultarNuip() {
        faseVincular = false;
        botonVincularMostrar = false;
        apellido2Editable = false;
        botonContinuarHabilitado = false;
        datosANI = new ArrayList<>();

        try {
            datosANI.add(vinculacionRCNServicio.consultarNuipVIncular(nuipConsultar));

            if (vinculacionRCNServicio.isAlertaParticula()) {
                apellido2Editable = true;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, vinculacionRCNServicio.getMensaje(), null));
            }
            
            botonContinuarHabilitado = true;
        } catch (NonexistentEntityException ex) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null));
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(
                    null,
                    AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema",
                    FacesMessage.SEVERITY_ERROR,
                    e.getLocalizedMessage()
            );
        }
    }

    /**
     * Valida si una cédula de ciudadania esta apta o no para vincular.
     */
    public void validarVinculacion() {
        datosRCN = new ArrayList<>();
        botonVincularMostrar = false;
        faseVincular = true;
        RcnVincularDTO dto;
        
        try {
            boolean valido = vinculacionRCNServicio.validarVinculacion(datosANI.get(0));
            dto = vinculacionRCNServicio.getDatosRCN();
            
            if (dto != null) {
                datosRCN.add(dto);
            }
            
            if (!valido) {
                if (datosRCN.isEmpty()) {
                    faseVincular = false;
                }
                
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, vinculacionRCNServicio.getMensaje(), null));
            } else {
                botonVincularMostrar = true;
            }
        } catch (Exception e) {
            faseVincular = false;
            
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(
                    null,
                    AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema",
                    FacesMessage.SEVERITY_ERROR,
                    e.getLocalizedMessage()
            );
        } finally {

        }
    }
    
    /**
     * Registra la petición de vinculación.
     */
    public void vincular() {
        Object[] argumentosMensaje;
        RequestContext contexto;
        
        try {
            vinculacionRCNServicio.vincular(datosANI.get(0), datosRCN.get(0));
            
            argumentosMensaje = new Object[]{
                datosRCN.get(0).getNip(), 
                datosANI.get(0).getAni().getANINuip(), 
                datosANI.get(0).getNombreCompleto(),
                ((Oficina) super.getFromSession("oficina")).getCorreoOperaciones()
            };
            mensaje = PropertyGetter.getMensajeConParametros(MENSAJE_VINCULACION, argumentosMensaje);
            
            contexto = RequestContext.getCurrentInstance();
            contexto.execute("PF('cdFin').show();");
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(
                    null,
                    AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema",
                    FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage()
            );
        } finally {
            contexto = null;
            argumentosMensaje = null;
        }
    }

    public Long getNuipConsultar() {
        return nuipConsultar;
    }

    public void setNuipConsultar(Long nuipConsultar) {
        this.nuipConsultar = nuipConsultar;
    }

    public AniVinculacionDTO getDatosANI() {
        return datosANI != null && datosANI.size() > 0 ? datosANI.get(0) : null;
    }

    public RcnVincularDTO getDatosRCN() {
        return datosRCN != null && datosRCN.size() > 0  ? datosRCN.get(0) : null;
    }

    public List<AniVinculacionDTO> getListaANI() {
        return datosANI;
    }

    public List<RcnVincularDTO> getListaRCN() {
        return datosRCN;
    }

    public Boolean getApellido2Editable() {
        return apellido2Editable;
    }

    public Boolean getBotonContinuarHabilitado() {
        return botonContinuarHabilitado;
    }

    public Boolean getBotonVincularMostrar() {
        return botonVincularMostrar;
    }

    public Boolean getFaseVincular() {
        return faseVincular;
    }
    
    public String getMensaje() {
        return mensaje;
    }
}
