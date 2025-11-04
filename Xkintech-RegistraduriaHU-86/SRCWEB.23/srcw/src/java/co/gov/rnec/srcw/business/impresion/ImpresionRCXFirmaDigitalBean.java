/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.impresion;

import co.gov.rnec.srcw.business.dto.ImprimirRCXFirmaDigitalDTO;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Banco;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.InformacionPago;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.TipoRC;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.DecimalValidator;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.faces.validator.ValidatorException;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

/**
 * Java bean para la interacción del usuario con la funcionalidad de impresión 
 *    de firma digital.
 * <p>Fecha de creación: 2016-04-22.</p>
 * 
 * <p>Modificación:</p>
 * <ul>
 * <li>Se cambia el tipo de objeto del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se añaden las constantes {@link #TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES}, 
 * {@link #TIPO_ROL_FUNCIONARIOS_RCX TIPO_ROL_FUNCIONARIOS_RCX} y {@link #TIPO_ROL_FIRMA_DIGITAL TIPO_ROL_FIRMA_DIGITAL}</li>
 * </ul>
 * <p>José Polo - 24/10/2018</p>
 * 
 * 
 * @author Leonardo Reyes.
 */
@ManagedBean(name = "impresionFirmaDigital")
@ViewScoped
public class ImpresionRCXFirmaDigitalBean extends AbstractCtrl {
    /**
     * Indica si se muestra al usuario la opción.
     */
    private Boolean opcional;
    
    /**
     * Indica que se muestra la sección de consulta de registro civil para imprimir.
     */
    private Boolean consultaRegistro;
    
    /**
     * Indica que se muestra el listado de registros civiles aptos para impresión por primera vez.
     */
    private Boolean listarRegistros;
    
    /**
     * Indica si el perfil del usuario es de clínicas y hospitales o no.
     */
    private Boolean perfilClinica;
    
    /**
     * Indica si el perfil del usuario es de clínicas y hospitales o no.
     */
    private Boolean perfilFirmaDigital;
    
    /**
     * Indica si el registro a imprimir es de primera vez o no.
     */
    private Boolean primeraVez;
    
    /**
     * Indica si el solicitante es persona natural o no.
     */
    private Boolean personaNatural;
    
    /**
     * Indica si se presentan al usuario los botónes de continuar o cancelar.
     */
    private Boolean mostrarBotones;
    
    /**
     * Indica si se esta en la fase de consulta.
     */
    private Boolean faseConsulta;
    
    /**
     * Indica si se esta en la fase de selección de un unico registro civil.
     */
    private Boolean faseSeleccionInvidual;
    
    /**
     * Indica si se esta en la fase de validación individual de registros seleccionados a imprimir.
     */
    private Boolean faseValidacion;
    
    /**
     * Indica si se esta en la fase de solicitud de datos.
     */
    private Boolean faseSolicitud;
    
    /**
     * Indica si se esta en la fase de ingreso de solicitud de información de pago.
     */
    private Boolean faseInformacionPago;
    
    /**
     * Indica si se muestra el campo de adhesivo o no.
     */
    private Boolean mostrarAdhesivo;
    
    /**
     * Indica si se muestra en la sección de impresión el campo de adhesivo o no.
     */
    private Boolean mostrarAdhesivoImpresion;
    
    /**
     * Indica si la impresión es excenta o no.
     */
    private Boolean excenta;
    
    /**
     * Indica si se esta en la fase de resultado de impresión.
     */
    private Boolean faseResultado;
    
    /**
     * Indica si se habilita el botón de impresión.
     */
    private Boolean imprimir;
    
    /**
     * Indica si se habilita el botón de continuar.
     */
    private Boolean continuar;
    
    /**
     * Indica si se habilita el botón de cancelacion.
     */
    private Boolean puedeCancelar;
    
    /**
     * Indica si se muestra o no el panel de generación de pdf.
     */
    private Boolean renderedPanelVisualizarPDF;
    
    /**
     * Indica si se habilita el campo del motivo del fallo de la impresión.
     */
    private Boolean mostrarMotivo;
    
    /**
     * Indica si el solicitante es natural o no.
     */
    private Boolean solicitanteNatural;
    
    /**
     * Opción de consulta seleccionada por el usuario.
     */
    private String opcion;
    
    /**
     * Motivo dado por el usuario del porque la impresión no fue exitosa.
     */
    private String motivoFalloImpresion;
    
    /**
     * Listado de tipos de registros civiles a usar en el proceso.
     */
    private List<TipoRC> tiposRC;
    
    /**
     * Tipo de registro civil seleccionado por el usuario para buscar.
     */
    private String tipoRegistroCivil;
    
    /**
     * Fecha de inscripción a buscar.
     */
    private Date fechaInscripcion;
    
    /**
     * Número de serial a buscar.
     */
    private String serial;
    
    /**
     * Primer apellido del inscrito o de el/la contrayente.
     */
    private String apellido1;
    
    /**
     * Segundo apellido del inscrito o de el/la contrayente.
     */
    private String apellido2;
    
    /**
     * Primer nombre del inscrito o de el/la contrayente.
     */
    private String nombre1;
    
    /**
     * Segundo nombre del inscrito o de el/la contrayente.
     */
    private String nombre2;
    
    /**
     * Fecha del acto o hecho: nacimiento, matrimonio o defunción.
     */
    private Date fechaActo;
    
    /**
     * Sexo del inscrito o de el/la contrayente.
     */
    private String sexo;
    
    /**
     * Listado de sexos a mostrar al usuario.
     */
    private List<Sexo> sexos;
    
    /**
     * Listado de registros civiles aptos para imprimir.
     */
    private List<ImprimirRCXFirmaDigitalDTO> registros;
    
    /**
     * Listado de registros civiles filtrados.
     */
    private List<ImprimirRCXFirmaDigitalDTO> registrosFiltrados;
    
    /**
     * Listado de registros civiles seleccionados para imprimir.
     */
    private List<ImprimirRCXFirmaDigitalDTO> registrosImprimir;
    
    /**
     * Listado de registros civiles seleccionados por el usuario.
     */
    private List<ImprimirRCXFirmaDigitalDTO> registrosSeleccionados;
    
    /**
     * Información del registro a imprimir.
     */
    private ImprimirRCXFirmaDigitalDTO registroAImprimir;
    
    /**
     * Posición del registro que se esta mostrando al usuario.
     */
    private Integer indiceRegistroImprimir;
    
    /**
     * Listado de clases de documento de identidad aptas la impresión de firma digital.
     */
    private List<ClaseDoc> clasesDoc;
    
    /** Tipo de solicitante. */
    private String tipoSolicitante;
    
    /** Clase de documento de identidad del solicitante. */
    private String claseDocSolitante;
    
    /** Número de documento de identidad del solicitante. */
    private String numDocSolicitante;
    
    /** Primer apellido del solicitante. */
    private String apellido1Solicitante;
    
    /** Segundo apellido del solicitante. */
    private String apellido2Solicitante;
    
    /** Primer nombre del solicitante. */
    private String nombre1Solicitante;
    
    /** Segundo nombre del solicitante. */
    private String nombre2Solicitante;
    
    /** Nombre de la empresa solicitante. */
    private String empresaSolicitante;
    
    /** Motivo de la solicitud. */
    private String motivoSolicitud;
    
    /**
     * Encargado de realizar las validaciones y consultas requeridas en la impresión de firma digital.
     */
    private ImpresionRCXFirmaDigitalService validador;
    
    /**
     * Objeto {@link co.gov.rnec.srcw.model.Oficina Oficina} con la información
     * de la oficinal a la cual pertenece el usuario.
     */
    private Oficina oficina;
    
    /**
     * Nombre de usuario que realiza el proceso de impresión.
     */
    private SgrUsuario usuario;
    
    /**
     * Cantidad de registros civiles por página a mostrar al usuario.
     */
    private Integer cantidadDeFilasMostrar;
    
    /** 
     * Objeto {@code ImpresionRCXFirmaDigitalService} encargado de realizar consultas y 
     * validaciones sobre las operaciones realizadas en la impresión de firma digital.
     */
    private ImpresionRCXFirmaDigitalService servicio;
    
    /** Indica si la impresión del borrador fue realizada de forma exitosa o no. */
    private String impresionExitoza;
    
    /** Indica el costo de la impresión. */
    private String costo;
    /** Primer tipo de pago (E-Efectivo, O-Otro). */
    private String tipoPago1;
    /** Segundo tipo de pago (E-Efectivo, O-Otro). */
    private String tipoPago2;
    /** Tercer tipo de pago (E-Efectivo, O-Otro). */
    private String tipoPago3;
    /** Listado de bancos. */
    private List<Banco> bancos;
    /** Primer banco para pago. */
    private Banco banco1;
    /** Segundo banco para pago. */
    private Banco banco2;
    /** Tercer banco para pago. */
    private Banco banco3;
    /** Primer número de PIN para pago. */
    private BigInteger pin1;
    /** Segundo número de PIN para pago. */
    private BigInteger pin2;
    /** Tercer número de PIN para pago. */
    private BigInteger pin3;
    /** Primera sucursal para pago. */
    private String sucursal1;
    /** Segunda sucursal para pago. */
    private String sucursal2;
    /** Tercera sucursal para pago. */
    private String sucursal3;
    /** Indica si solo sehabilita el primer tipo de pago. */
    private Boolean soloUnPago;
    /** Indica si se habilitan los campos correspondientes para el primer pago por medio de banco. */
    private Boolean habilitarBanco1;
    /** Indica si se habilitan los campos correspondientes para el segundo pago por medio de banco. */
    private Boolean habilitarBanco2;
    /** Indica si se habilitan los campos correspondientes para el tercer pago por medio de banco. */
    private Boolean habilitarBanco3;
    /** Primera fecha de pago. */
    private Date fechaPago1;
    /** Segunda fecha de pago. */
    private Date fechaPago2;
    /** Tercera fecha de pago. */
    private Date fechaPago3;
    /** String con el primer valor de pago. */
    private String valorPago1Str;
    /** String con el segundo valor de pago. */
    private String valorPago2Str;
    /** String con el tercer valor de pago. */
    private String valorPago3Str;
    /** Primer valor de pago. */
    private BigDecimal valorPago1;
    /** Segundo valor de pago. */
    private BigDecimal valorPago2;
    /** Tercer valor de pago. */
    private BigDecimal valorPago3;
    /** Número de adhesivo. */
    private BigInteger adhesivo;
    /** Total de pago. */
    private BigDecimal totalPago;
    /** Mínima cantidad de dígitos para el adhesivo. */
    private Integer minDigAdhesivo;
    /** Máxima cantidad de dígitos para el adhesivo. */
    private Integer maxDigAdhesivo;
    /** Indica si se habilita el campo de adhesivo o no en el formulario de registro de información de pago. */
    private Boolean habilitarAdhesivo;
    /** Información del pago realizado por la impresión. */
    private InformacionPago informacionPago;
    
    /**
     * Constante con el id del tipo de perfil funcionarios rcx en la tabla {@code SIRCANI.SGR_PERFIL}
     */
    private static final String TIPO_ROL_FUNCIONARIOS_RCX = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_RCX");
    /**
     * Constante con el id del tipo de perfil firma digital en la tabla {@code SIRCANI.SGR_PERFIL}
     */
    private static final String TIPO_ROL_FIRMA_DIGITAL = PropertyGetter.getConfigProperty("TIPO_GRUPO_FIRMA_DIGITAL");
    /**
     * Constante con el id del tipo de perfil funcionarios clinicas hospitales
     * en la tabla {@code SIRCANI.SGR_PERFIL}
     */
    private static final String TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");
    
    
    
    public Boolean getOpcional() {
        return opcional;
    }
    
    public Boolean getConsultaRegistro() {
        return consultaRegistro;
    }
    
    public Boolean getListarRegistros() {
        return listarRegistros;
    }
    
    public Boolean getPerfilClinica() {
        return perfilClinica;
    }

    public Boolean getPerfilFirmaDigital() {
        return perfilFirmaDigital;
    }
    
    public Boolean getPrimeraVez() {
        return primeraVez;
    }
    
    public Boolean getPersonaNatural() {
        return personaNatural;
    }
    
    public Boolean getMostrarBotones() {
        return mostrarBotones;
    }
    
    public Boolean getFaseConsulta() {
        return faseConsulta;
    }
    
    public Boolean getFaseSeleccionInvidual() {
        return faseSeleccionInvidual;
    }
    
    public Boolean getFaseValidacion() {
        return faseValidacion;
    }
    
    public Boolean getFaseSolicitud() {
        return faseSolicitud;
    }
    
    public Boolean getFaseInformacionPago() {
        return faseInformacionPago;
    }
    
    public Boolean getMostrarAdhesivo() {
        return mostrarAdhesivo;
    }
    
    public Boolean getMostrarAdhesivoImpresion() {
        return mostrarAdhesivoImpresion;
    }
    
    public Boolean getExcenta() {
        return excenta;
    }
    
    public Boolean getFaseResultado() {
        return faseResultado;
    }
    
    public Boolean getImprimir() {
        return imprimir;
    }
    
    public Boolean getContinuar() {
        return continuar;
    }
    
    public Boolean getPuedeCancelar() {
        return puedeCancelar;
    }
    
    public Boolean getRenderedPanelVisualizarPDF() {
        return renderedPanelVisualizarPDF;
    }
    
    public Boolean getMostrarMotivo() {
        return mostrarMotivo;
    }
    
    public Boolean getSolicitanteNatural() {
        return solicitanteNatural;
    }
    
    public String getOpcion() {
        return opcion;
    }
    
    public String getMotivoFalloImpresion() {
        return motivoFalloImpresion;
    }
    
    public void setMotivoFalloImpresion(String motivoFalloImpresion) {
        this.motivoFalloImpresion = motivoFalloImpresion;
    }
    
    public void setOpcion(String opcion) {
        this.opcion = opcion;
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
     * <p>Retorna el tipo de registro civil a imprimir.</p>
     * 
     * @return {@link #tipoRegistroCivil}
     */
    public String getTipoRegistroCivil() {
        return tipoRegistroCivil;
    }
    
    /**
     * <p>Establece el tipo de registro civil a imprimir.</p>
     * 
     * @param tipoRegistroCivil
     *        tipo de registro civil seleccionado por el usuario.
     */
    public void setTipoRegistroCivil(String tipoRegistroCivil) {
        this.tipoRegistroCivil = tipoRegistroCivil;
    }
    
    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }
    
    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }
    
    public String getSerial() {
        return serial;
    }
    
    public void setSerial(String serial) {
        this.serial = serial;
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
    
    public Date getFechaActo() {
        return fechaActo;
    }
    
    public void setFechaActo(Date fechaActo) {
        this.fechaActo = fechaActo;
    }
    
    public String getSexo() {
        return sexo;
    }
    
    public void setSexo(String sexo) {
        this.sexo = sexo;
    }
    
    public List<Sexo> getSexos() {
        return sexos;
    }
    
    public List<ClaseDoc> getClasesDoc() {
        return clasesDoc;
    }
    
    public List<ImprimirRCXFirmaDigitalDTO> getRegistros() {
        return registros;
    }
    
    public List<ImprimirRCXFirmaDigitalDTO> getRegistrosFiltrados() {
        return registrosFiltrados;
    }
    
    public void setRegistrosFiltrados(List<ImprimirRCXFirmaDigitalDTO> registrosFiltrados) {
        this.registrosFiltrados = registrosFiltrados;
    }
    
    public List<ImprimirRCXFirmaDigitalDTO> getRegistrosImprimir() {
        return registrosImprimir;
    }
    
    public void setRegistrosImprimir(List<ImprimirRCXFirmaDigitalDTO> registrosImprimir) {
        this.registrosImprimir = registrosImprimir;
    }
    
    public List<ImprimirRCXFirmaDigitalDTO> getRegistrosSeleccionados() {
        return registrosSeleccionados;
    }
    
    public void setRegistrosSeleccionados(List<ImprimirRCXFirmaDigitalDTO> registrosSeleccionados) {
        this.registrosSeleccionados = registrosSeleccionados != null ? registrosSeleccionados : new ArrayList<ImprimirRCXFirmaDigitalDTO>();
        
        if (this.registrosFiltrados != null) {
            for (ImprimirRCXFirmaDigitalDTO i: this.registrosImprimir) {
                if (!this.registrosFiltrados.contains(i)) {
                    this.registrosSeleccionados.add(i);
                }
            }
        }
        
        if (this.registrosSeleccionados != null) {
            this.registrosImprimir = new ArrayList<ImprimirRCXFirmaDigitalDTO>(this.registrosSeleccionados);
        }
    }
    
    public ImprimirRCXFirmaDigitalDTO getRegistroAImprimir() {
        return registroAImprimir;
    }
    
    public void setRegistroAImprimir(ImprimirRCXFirmaDigitalDTO registroAImprimir) {
        this.registroAImprimir = registroAImprimir;
    }
    
    public String getTipoSolicitante() {
        return tipoSolicitante;
    }
    
    public void setTipoSolicitante(String tipoSolicitante) {
        this.tipoSolicitante = tipoSolicitante;
    }
    
    public String getClaseDocSolitante() {
        return claseDocSolitante;
    }
    
    public void setClaseDocSolitante(String claseDocSolitante) {
        //this.claseDocSolitante = claseDocSolitante;
    }
    
    public String getNumDocSolicitante() {
        return numDocSolicitante;
    }
    
    public void setNumDocSolicitante(String numDocSolicitante) {
        //this.numDocSolicitante = numDocSolicitante;
    }
    
    public String getApellido1Solicitante() {
        return apellido1Solicitante;
    }
    
    public void setApellido1Solicitante(String apellido1Solicitante) {
        this.apellido1Solicitante = apellido1Solicitante;
    }
    
    public String getApellido2Solicitante() {
        return apellido2Solicitante;
    }
    
    public void setApellido2Solicitante(String apellido2Solicitante) {
        this.apellido2Solicitante = apellido2Solicitante;
    }
    
    public String getNombre1Solicitante() {
        return nombre1Solicitante;
    }
    
    public void setNombre1Solicitante(String nombre1Solicitante) {
        this.nombre1Solicitante = nombre1Solicitante;
    }
    
    public String getNombre2Solicitante() {
        return nombre2Solicitante;
    }
    
    public void setNombre2Solicitante(String nombre2Solicitante) {
        this.nombre2Solicitante = nombre2Solicitante;
    }
    
    public String getEmpresaSolicitante() {
        return empresaSolicitante;
    }
    
    public void setEmpresaSolicitante(String empresaSolicitante) {
        this.empresaSolicitante = empresaSolicitante;
    }
    
    public String getMotivoSolicitud() {
        return motivoSolicitud;
    }
    
    public void setMotivoSolicitud(String motivoSolicitud) {
        this.motivoSolicitud = motivoSolicitud;
    }
    
    public ImpresionRCXFirmaDigitalService getValidador() {
        return validador;
    }
    
    public void setValidador(ImpresionRCXFirmaDigitalService validador) {
        this.validador = validador;
    }
    
    /**
     * <p>Retorna si la impresión se realizo de forma exitosa o no.</p>
     * 
     * @return {@link #impresionExitoza}.
     */
    public String getImpresionExitoza() {
        return impresionExitoza;
    }
    
    /**
     * <p>Establece si la impresión se realizo de forma exitosa o no.</p>
     * 
     * @param impresionExitoza
     *        S para indicar que la impresión fue exitosa, N en caso contrario.
     */
    public void setImpresionExitoza(String impresionExitoza) {
        this.impresionExitoza = impresionExitoza;
    }
    
    /**
     * <p>Retorna la cantidad de registros civiles a mostrar por página.</p>
     * 
     * @return {@link #cantidadDeFilasMostrar}.
     */
    public Integer getCantidadDeFilasMostrar() {
        return cantidadDeFilasMostrar;
    }
    
    public String getCosto() {
        return costo;
    }
    
    /**
     * <p>Establece el costo de la operación.</p>
     * 
     * @param costo
     *        C-Con costo, G-Gratuito.
     */
    public void setCosto(String costo) {
        this.costo = costo;
    }
    
    public List<Banco> getBancos() {
        return bancos;
    }
    
    public String getTipoPago1() {
        return tipoPago1;
    }
    
    public void setTipoPago1(String tipoPago1) {
        this.tipoPago1 = tipoPago1;
    }
    
    public String getTipoPago2() {
        return tipoPago2;
    }
    
    public void setTipoPago2(String tipoPago2) {
        this.tipoPago2 = tipoPago2;
    }
    
    public String getTipoPago3() {
        return tipoPago3;
    }
    
    public void setTipoPago3(String tipoPago3) {
        this.tipoPago3 = tipoPago3;
    }
    
    public Banco getBanco1() {
        return banco1;
    }
    
    public void setBanco1(Banco banco1) {
        this.banco1 = banco1;
    }
    
    public Banco getBanco2() {
        return banco2;
    }
    
    public void setBanco2(Banco banco2) {
        this.banco2 = banco2;
    }
    
    public Banco getBanco3() {
        return banco3;
    }
    
    public void setBanco3(Banco banco3) {
        this.banco3 = banco3;
    }
    
    public BigInteger getPin1() {
        return pin1;
    }
    
    public void setPin1(BigInteger pin1) {
        this.pin1 = pin1;
    }
    
    public BigInteger getPin2() {
        return pin2;
    }
    
    public void setPin2(BigInteger pin2) {
        this.pin2 = pin2;
    }
    
    public BigInteger getPin3() {
        return pin3;
    }
    
    public void setPin3(BigInteger pin3) {
        this.pin3 = pin3;
    }
    
    public String getSucursal1() {
        return sucursal1;
    }
    
    public void setSucursal1(String sucursal1) {
        this.sucursal1 = sucursal1;
    }
    
    public String getSucursal2() {
        return sucursal2;
    }
    
    public void setSucursal2(String sucursal2) {
        this.sucursal2 = sucursal2;
    }
    
    public String getSucursal3() {
        return sucursal3;
    }
    
    public void setSucursal3(String sucursal3) {
        this.sucursal3 = sucursal3;
    }
    
    public Boolean getSoloUnPago() {
        return soloUnPago;
    }
    
    public Boolean getHabilitarBanco1() {
        return habilitarBanco1;
    }
    
    public Boolean getHabilitarBanco2() {
        return habilitarBanco2;
    }
    
    public Boolean getHabilitarBanco3() {
        return habilitarBanco3;
    }
    
    public Date getFechaPago1() {
        return fechaPago1;
    }
    
    public void setFechaPago1(Date fechaPago1) {
        this.fechaPago1 = fechaPago1;
    }
    
    public Date getFechaPago2() {
        return fechaPago2;
    }
    
    public void setFechaPago2(Date fechaPago2) {
        this.fechaPago2 = fechaPago2;
    }
    
    public Date getFechaPago3() {
        return fechaPago3;
    }
    
    public void setFechaPago3(Date fechaPago3) {
        this.fechaPago3 = fechaPago3;
    }
    
    public String getValorPago1Str() {
        return valorPago1Str;
    }
    
    public void setValorPago1Str(String valorPago1) {
        this.valorPago1Str = valorPago1;
    }
    
    public String getValorPago2Str() {
        return valorPago2Str;
    }
    
    public void setValorPago2Str(String valorPago2) {
        this.valorPago2Str = valorPago2;
    }
    
    public String getValorPago3Str() {
        return valorPago3Str;
    }
    
    public void setValorPago3Str(String valorPago3) {
        this.valorPago3Str = valorPago3;
    }
    
    public BigInteger getAdhesivo() {
        return adhesivo;
    }
    
    public void setAdhesivo(BigInteger adhesivo) {
        this.adhesivo = adhesivo;
    }
    
    public BigDecimal getTotalPago() {
        return totalPago;
    }
    
    private void setTotalPago() {
        this.totalPago = this.valorPago1 != null ? this.valorPago1 : new BigDecimal("0");
        this.totalPago = this.totalPago.add(this.valorPago2 != null ? this.valorPago2 : new BigDecimal("0"));
        this.totalPago = this.totalPago.add(this.valorPago3 != null ? this.valorPago3 : new BigDecimal("0"));
    }
    
    public Integer getMinDigAdhesivo() {
        return minDigAdhesivo;
    }
    
    public Integer getMaxDigAdhesivo() {
        return maxDigAdhesivo;
    }
    
    public Boolean getHabilitarAdhesivo() {
        return habilitarAdhesivo;
    }
    
    /**
     * Método para inicializar los atributos del bean para su cargue en el 
     * formulario de impresión de firma digital.
     * 
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora la Informacion del usuario se obtiene desde la sesion</li>
     * </ul>
     * 
     * <p>Jose Polo - 24/10/2018</p>
     */
    @PostConstruct
    public void init() {
        this.cantidadDeFilasMostrar = Integer.parseInt(PropertyGetter.getConfigProperty("tabla.filas"));
        usuario = (SgrUsuario) super.getFromSession("usuario");
        oficina = usuario.getIdOficina();
        this.servicio = new ImpresionRCXFirmaDigitalService(this.oficina, this.usuario.getLogin());
        
        restablecerFormulario();
    }
    
    /**
     * Reinicia los atributos al carge inicial de formulario.
     * 
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora se valida el perfil asociado al rol y no el grupo</li>
     * </ul>
     * 
     * <p>Jose Polo - 24/10/2018</p>
     * 
     */
    private void restablecerFormulario() {
        this.opcional = Boolean.FALSE;
        this.consultaRegistro = Boolean.FALSE;
        this.listarRegistros = Boolean.FALSE;
        this.perfilClinica = Boolean.FALSE;
        this.perfilFirmaDigital = Boolean.FALSE;
        this.mostrarBotones = Boolean.FALSE;
        this.faseConsulta = Boolean.FALSE;
        this.faseSeleccionInvidual = Boolean.FALSE;
        this.faseValidacion = Boolean.FALSE;
        this.faseSolicitud = Boolean.FALSE;
        this.faseResultado = Boolean.FALSE;
        this.faseInformacionPago = Boolean.FALSE;
        this.imprimir = Boolean.FALSE;
        this.continuar = Boolean.FALSE;
        this.puedeCancelar = Boolean.FALSE;
        this.renderedPanelVisualizarPDF = Boolean.FALSE;
        this.mostrarAdhesivo = Boolean.FALSE;
        this.mostrarAdhesivoImpresion = Boolean.FALSE;
        this.opcion = null;
        
        this.registros = null;
        this.registrosSeleccionados = null;
        this.registrosFiltrados = null;
        this.registrosImprimir = null;
        this.registroAImprimir = null;
        
        this.tipoRegistroCivil = null;
        this.serial = null;
        this.fechaInscripcion = null;
        this.nombre1 = null;
        this.nombre2 = null;
        this.apellido1 = null;
        this.apellido2 = null;
        this.sexo = null;
        this.fechaActo = null;
        
        this.tipoSolicitante = null;
        this.claseDocSolitante = null;
        this.numDocSolicitante = null;
        this.nombre1Solicitante = null;
        this.nombre2Solicitante = null;
        this.apellido1Solicitante = null;
        this.apellido2Solicitante = null;
        this.empresaSolicitante = null;
        this.motivoSolicitud = null;
        
        this.impresionExitoza = null;
        this.motivoFalloImpresion = null;
        
        this.costo = null;
        this.tipoPago1 = null;
        this.banco1 = null;
        this.pin1 = null;
        this.fechaPago1 = null;
        this.sucursal1 = null;
        this.valorPago1Str = null;
        this.tipoPago2 = null;
        this.banco2 = null;
        this.pin2 = null;
        this.fechaPago2 = null;
        this.sucursal2 = null;
        this.valorPago2Str = null;
        this.tipoPago3 = null;
        this.banco3 = null;
        this.pin3 = null;
        this.fechaPago3 = null;
        this.sucursal3 = null;
        this.valorPago3Str = null;
        this.totalPago = null;
        this.adhesivo = null;
        String perfil = super.getPerfil(usuario);
        if (perfil.equals(TIPO_ROL_FIRMA_DIGITAL)
                || perfil.equals(TIPO_ROL_FUNCIONARIOS_RCX)) {
            this.opcional = Boolean.TRUE;
            if (perfil.equals(TIPO_ROL_FIRMA_DIGITAL)) {
                this.perfilFirmaDigital = Boolean.TRUE;
            }
        } else if (perfil.equals(TIPO_ROL_FUNCIONARIOS_CLINICAS_HOSPITALES)) {
            this.perfilClinica = Boolean.TRUE;
            this.listarRegistros = Boolean.TRUE;
        } 
        
        //Si el perfil es perfil de clínica se buscan los registros aptos para imprimir.
        if (this.perfilClinica) {
            this.registros = this.servicio.buscarRegistrosCiviles(Boolean.TRUE);
            this.faseConsulta = Boolean.TRUE;
            this.mostrarBotones = Boolean.TRUE;
            this.primeraVez = Boolean.TRUE;
        } else {
            TipoRC t;
            this.tiposRC = new ArrayList<>();
            
            t = new TipoRC(Rcd.class.getSimpleName(), super.getMessageFormat(ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "tiporc.label.rcd"));
            this.tiposRC.add(t);
            
            t = new TipoRC(Rcm.class.getSimpleName(), super.getMessageFormat(ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "tiporc.label.rcm"));
            this.tiposRC.add(t);
            
            t = new TipoRC(Rcn.class.getSimpleName(), super.getMessageFormat(ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "tiporc.label.rcn"));
            tiposRC.add(t);
            
            JpaGenericController<Sexo> daoSexo = new JpaGenericController<>(Sexo.class);
            this.sexos = new ArrayList<>();
            this.sexos.add(daoSexo.find("Sexo.findByCodSexo", new String[] {"codSexo"}, PropertyGetter.getConfigProperty("SEXO_FEMENINO")));
            this.sexos.add(daoSexo.find("Sexo.findByCodSexo", new String[] {"codSexo"}, PropertyGetter.getConfigProperty("SEXO_MASCULINO")));
        }
        
        JpaGenericController<Banco> dao = new JpaGenericController<>(Banco.class);
        this.bancos = dao.findEntities();
        
        this.minDigAdhesivo = new Integer(PropertyGetter.getConfigProperty("MIN_DIGITOS_ADHESIVO"));
        this.maxDigAdhesivo = new Integer(PropertyGetter.getConfigProperty("MAX_DIGITOS_ADHESIVO"));
        
        this.soloUnPago = this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                || this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"));
        
        this.habilitarAdhesivo = !this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                && !this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"));
        
        this.habilitarBanco1 = !this.soloUnPago;
        
        this.excenta = this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"))
                && this.oficina.getCodOficinaAutoriza() != null && !this.oficina.getCodOficinaAutoriza().trim().isEmpty();
    }
    
    /**
     * Lanzado al seleccionar la forma de consulta de registros civiles.
     */
    public void seleccionTipoConsulta() {
        this.registros = null;
        this.registrosImprimir = null;
        this.registrosFiltrados = null;
        this.registrosSeleccionados = null;
        this.tipoSolicitante = null;
        this.claseDocSolitante = null;
        this.numDocSolicitante = null;
        this.apellido1Solicitante = null;
        this.apellido2Solicitante = null;
        this.nombre1Solicitante = null;
        this.nombre2Solicitante = null;
        this.empresaSolicitante = null;
        this.motivoSolicitud = null;
        this.motivoFalloImpresion = null;
        this.listarRegistros = Boolean.FALSE;
        this.consultaRegistro = Boolean.FALSE;
        this.faseSeleccionInvidual = Boolean.FALSE;
        this.faseResultado = Boolean.FALSE;
        this.faseValidacion = Boolean.FALSE;
        this.imprimir = Boolean.FALSE;
        this.continuar = Boolean.FALSE;
        this.puedeCancelar = Boolean.TRUE;
        this.faseConsulta = Boolean.TRUE;
        this.mostrarBotones = Boolean.TRUE;
        this.opcional = Boolean.FALSE;
        this.solicitanteNatural = Boolean.FALSE;
        this.mostrarAdhesivo = Boolean.FALSE;
        
        if (this.opcion.equalsIgnoreCase("L")) {
            this.registros = this.servicio.buscarRegistrosCiviles(Boolean.FALSE);
            
            this.listarRegistros = Boolean.TRUE;
            this.continuar = Boolean.FALSE;
            this.puedeCancelar = Boolean.FALSE;
            this.primeraVez = Boolean.TRUE;
        } else if (this.opcion.equalsIgnoreCase("C") || this.opcion.equalsIgnoreCase("R")) {
            this.consultaRegistro = Boolean.TRUE;
        }
    }
    
    /**
     * Valida la siguiente operación a realizar.
     */
    public void continuarAccion() {
        if (this.faseConsulta) {
            //Si la consulta es de selección de uno o más registros.
            if (this.listarRegistros) {
                if (this.registrosImprimir == null || this.registrosImprimir.isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "error.sin.registros.seleccionados", FacesMessage.SEVERITY_ERROR);
                } else {
                    //Se validan los registros encontrados.
                    int invalidos = 0;
                    
                    for (ImprimirRCXFirmaDigitalDTO i: this.registrosImprimir) {
                        i.setValidoImpresion(servicio.validarSirc(i));
                        
                        if (!i.getValidoImpresion()) {
                            i.setResultado(super.getMessageFormat(ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "impresion.firma.digital.error.irg.estado.invalido"));
                            ++invalidos;
                        } else if (i.getOficinaAdscritaAutorizada()) {
                            i.setResultado(super.getMessageFormat(ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "impresion.firma.digital.alerta.oficina.autorizada"));
                        }
                    }
                    
                    this.faseConsulta = Boolean.FALSE;
                    this.faseValidacion = Boolean.FALSE;
                    this.faseResultado = Boolean.FALSE;
                    this.listarRegistros = Boolean.FALSE;
                    this.continuar = Boolean.FALSE;
                    this.habilitarAdhesivo = Boolean.FALSE;
                    this.puedeCancelar = Boolean.TRUE;
                    
                    //Si hay registros validos para impresión, se carga el primer registro encontrado.
                    if (invalidos < this.registrosImprimir.size()) {
                        this.motivoFalloImpresion = null;
                        this.indiceRegistroImprimir = 0;
                        this.registroAImprimir = this.registrosImprimir.get(this.indiceRegistroImprimir);
                        this.registroAImprimir.setPrimeraVez(Boolean.TRUE);
                        this.imprimir = this.registroAImprimir.getValidoImpresion();
                        
                        if (!this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                                && !this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))) {
                            this.mostrarAdhesivoImpresion = Boolean.TRUE;
                        }
                        
                        if (this.registroAImprimir.getResultado() != null && !this.registroAImprimir.getResultado().trim().isEmpty()) {
                            FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_INFO, this.registroAImprimir.getResultado(), null);
                            FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                        }
                        
                        this.faseValidacion = Boolean.TRUE;
                        
                    //Si no hay registros validos para impresión, se redirecciona a la sección de resultato.
                    } else {
                        this.faseResultado = Boolean.TRUE;
                        this.continuar = Boolean.TRUE;
                    }
                }
            }
        //Si la consulta es de un solo registro.
        } else if (this.faseSeleccionInvidual) {
            if (this.registroAImprimir == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.requerido.seleccion.registro", FacesMessage.SEVERITY_ERROR);
                return;
            }
            
            this.registrosImprimir = new ArrayList<ImprimirRCXFirmaDigitalDTO>();
            this.registrosImprimir.add(this.registroAImprimir);
            this.indiceRegistroImprimir = 0;
            
            this.faseSeleccionInvidual = Boolean.FALSE;
            this.faseSolicitud = Boolean.FALSE;
            this.faseValidacion = Boolean.FALSE;
            this.faseResultado = Boolean.FALSE;
            this.continuar = Boolean.TRUE;
            this.puedeCancelar = Boolean.TRUE;

            String idioma = (String) super.getFromSession("language");

            if (idioma == null || idioma.isEmpty()) {
                idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
            }

            Locale currentLocale = new Locale(idioma);

            
            
            if (!this.servicio.validarRegistro(this.opcion.equals("R"), this.registroAImprimir, currentLocale)) {
                this.faseResultado = Boolean.TRUE;
            } else if (!this.registroAImprimir.getPrimeraVez() && !this.opcion.equals("R")) {
                
                this.faseSolicitud = Boolean.TRUE;
                this.continuar = Boolean.TRUE;
                this.primeraVez = this.registroAImprimir.getPrimeraVez();
                
                JpaGenericController<ClaseDoc> dao = new JpaGenericController<ClaseDoc> (ClaseDoc.class);
                
                this.clasesDoc = dao.findQuery("ClaseDoc.findByClases", 
                        new String[] {"clases"}, 
                        Arrays.asList(PropertyGetter.getConfigProperty("IMPRESION_FIRMA_DIGITAL_CLASE_DOC").split(",")));
            } else {
                
                if (this.opcion.equals("R") ) {
                    this.registroAImprimir.setPrimeraVez(Boolean.TRUE);
                }
                
                this.continuar = Boolean.FALSE;
                this.consultaRegistro = Boolean.FALSE;
                this.faseValidacion = Boolean.TRUE;
                this.imprimir = Boolean.TRUE;
                this.primeraVez = this.registroAImprimir.getPrimeraVez();
                
                if (this.primeraVez 
                        && !this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                        && !this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))) {
                    this.mostrarAdhesivoImpresion = Boolean.TRUE;
                }
                
                if (this.primeraVez && this.opcion.equals("R") ) {
                    this.mostrarAdhesivoImpresion = Boolean.FALSE;
                }
                
                if (this.registroAImprimir.getResultado() != null && !this.registroAImprimir.getResultado().trim().isEmpty()) {
                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_INFO, this.registroAImprimir.getResultado(), null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                }
            }
        } else if (this.faseSolicitud) {
            boolean error = false;
            
            if (this.tipoSolicitante == null || this.tipoSolicitante.trim().isEmpty()) {
                super.addMessage(null, ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "solicitante.requerido.tipo", FacesMessage.SEVERITY_ERROR);
                error = true;
            } else if (this.tipoSolicitante.equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                if (this.empresaSolicitante == null || this.empresaSolicitante.trim().isEmpty()) {
                    super.addMessage(null, ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "requerido.empresa.nombre", FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
            } else if (this.tipoSolicitante.equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                if (this.claseDocSolitante == null || this.claseDocSolitante.trim().isEmpty()) {
                    super.addMessage(null, ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "solicitante.requerido.clasedoc", FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
                if (this.numDocSolicitante == null || this.numDocSolicitante.trim().isEmpty()) {
                    super.addMessage(null, ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "solicitante.requerido.numdoc", FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
                if (this.nombre1Solicitante == null || this.nombre1Solicitante.trim().isEmpty()) {
                    super.addMessage(null, ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "requerido.nombre1", FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
                if (this.apellido1Solicitante == null || this.apellido1Solicitante.trim().isEmpty()) {
                    super.addMessage(null, ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "requerido.apellido1", FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
            }
            
            if (this.motivoSolicitud == null || this.motivoSolicitud.trim().isEmpty()) {
                super.addMessage(null, ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "solicitud.requerido.motivo", FacesMessage.SEVERITY_ERROR);
                error = true;
            }
            
            if (this.costo == null || this.costo.isEmpty()) {
                super.addMessage(null, ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "info.pago.error.sin.costo", FacesMessage.SEVERITY_ERROR);
                error = true;
            }
            
            if (!error) {
                this.motivoFalloImpresion = null;
                this.indiceRegistroImprimir = 0;
                this.faseSolicitud = Boolean.FALSE;
                this.faseInformacionPago = Boolean.FALSE;
                this.mostrarAdhesivo = Boolean.FALSE;
                this.mostrarAdhesivoImpresion = Boolean.FALSE;
                this.continuar = Boolean.FALSE;
                
                if (this.costo.equals("C")) {
                    this.faseInformacionPago = Boolean.TRUE;
                    this.valorPago1 = null;
                    this.valorPago2 = null;
                    this.valorPago3 = null;
                    
                    this.continuar = Boolean.TRUE;
                } else if (this.costo.equals("G")) {
                    if (this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                            || this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))) {
                        this.imprimir = this.registroAImprimir.getValidoImpresion();
                        this.faseValidacion = Boolean.TRUE;
                    } else {
                        this.mostrarAdhesivo = Boolean.TRUE;
                        this.continuar = Boolean.TRUE;
                    }
                }
                
                if (this.registroAImprimir.getResultado() != null && !this.registroAImprimir.getResultado().trim().isEmpty()) {
                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_INFO, this.registroAImprimir.getResultado(), null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                }
            }
        } else if (this.faseInformacionPago) {
            agregarInformacionPago();
        } else if (this.mostrarAdhesivo) {
            if (this.adhesivo == null || this.adhesivo.longValue() <= 0) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.adhesivo", FacesMessage.SEVERITY_ERROR);
            } else if (this.adhesivo.toString().length() < this.minDigAdhesivo || this.adhesivo.toString().length() > this.maxDigAdhesivo) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.adhesivo.lenght", FacesMessage.SEVERITY_ERROR, 
                        this.minDigAdhesivo, this.maxDigAdhesivo);
            } else {
                this.continuar = Boolean.FALSE;
                this.mostrarAdhesivo = Boolean.FALSE;
                this.imprimir = this.registroAImprimir.getValidoImpresion();
                this.faseValidacion = Boolean.TRUE;
            }
        } else if (this.faseValidacion) {
            siguienteRegistro();
        } else if (this.renderedPanelVisualizarPDF) {
            finalizarImpresion();
        } else if (this.faseResultado) {
            restablecerFormulario();
        }
    }
    
    /**
     * Realiza la operación de cancelar la impresión de un registro civil.
     */
    public void cancelar() {
        if (this.faseInformacionPago) {
            this.tipoPago1 = null;
            this.banco1 = null;
            this.pin1 = null;
            this.fechaPago1 = null;
            this.sucursal1 = null;
            this.valorPago1Str = null;
            this.tipoPago2 = null;
            this.banco2 = null;
            this.pin2 = null;
            this.fechaPago2 = null;
            this.sucursal2 = null;
            this.valorPago2Str = null;
            this.tipoPago3 = null;
            this.banco3 = null;
            this.pin3 = null;
            this.fechaPago3 = null;
            this.sucursal3 = null;
            this.valorPago3Str = null;
            this.totalPago = null;
            this.adhesivo = null;
            
            this.faseInformacionPago = Boolean.FALSE;
            this.faseSolicitud = Boolean.TRUE;
        } else if (this.faseValidacion || this.faseSolicitud || this.mostrarAdhesivo) {
            //Si la consulta es de selección de uno o mas registros
            if (this.registrosImprimir.get(this.indiceRegistroImprimir).getValidoImpresion()) {
                this.registrosImprimir.get(this.indiceRegistroImprimir).setResultado(super.getMessageFormat(ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "impresion.firma.digital.alerta.cancelacion.impresion.registro"));
            }
            
            siguienteRegistro();
        } else if (this.faseConsulta || this.faseSeleccionInvidual || this.faseResultado) {
            try {
                FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
            } catch (IOException ex) {
                Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "cancelarOperacion", ex);
            }
        }
    }
    
    /**
     * <p>Selecciona el siguiente registro a mostrar para impresión.</p>
     * 
     * <p>Si no hay más registros a imprimir redirecciona a la sección de resultado.</p>
     */
    private void siguienteRegistro() {
        this.motivoFalloImpresion = null;
        this.faseConsulta = Boolean.FALSE;
        this.faseValidacion = Boolean.FALSE;
        this.faseSolicitud = Boolean.FALSE;
        this.faseResultado = Boolean.FALSE;
        this.faseInformacionPago = Boolean.FALSE;
        this.continuar = Boolean.FALSE;
        this.imprimir = Boolean.FALSE;
        this.puedeCancelar = Boolean.TRUE;
        this.mostrarMotivo = Boolean.FALSE;
        this.renderedPanelVisualizarPDF = Boolean.FALSE;
        this.adhesivo = null;
        this.informacionPago = null;
        this.mostrarAdhesivo = Boolean.FALSE;
        
        if (this.indiceRegistroImprimir < (this.registrosImprimir.size() - 1)) {
            this.registroAImprimir = this.registrosImprimir.get(++this.indiceRegistroImprimir);
            this.imprimir = this.registroAImprimir.getValidoImpresion();
            this.continuar = !this.imprimir;
            
            if (this.registroAImprimir.getPrimeraVez() 
                    && !this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                    && !this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))) {
                this.mostrarAdhesivoImpresion = Boolean.TRUE;
            }
            
            if (this.registroAImprimir.getResultado() != null && !this.registroAImprimir.getResultado().trim().isEmpty()) {
                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_INFO, this.registroAImprimir.getResultado(), null);
                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
            }
            
            this.faseValidacion = Boolean.TRUE;
        } else {
            this.faseResultado = Boolean.TRUE;
            this.continuar = Boolean.TRUE;
        }
    }
    
    /**
     * Usado para realizar las validaciones sobre el registro a consultar.
     * 
     * @return vacío.
     */
    public String consultarRegistroCivil() {
        boolean error = false;
        
        //Se valida la selección del tipo de serial.
        if (this.tipoRegistroCivil == null || this.tipoRegistroCivil.trim().isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "impresion.requerido.tipoRC", 
                    FacesMessage.SEVERITY_ERROR);
            error = true;
        }
        
        //Se valida que este seleccionado al menos un parametro de consulta.
        if ((this.serial == null || this.serial.trim().isEmpty())
                && this.fechaInscripcion == null
                && (this.apellido1 == null || this.apellido1.trim().isEmpty())
                && (this.apellido2 == null || this.apellido2.trim().isEmpty())
                && (this.nombre1 == null || this.nombre1.trim().isEmpty())
                && (this.nombre2 == null || this.nombre2.trim().isEmpty())
                && this.fechaActo == null
                && (this.sexo == null || this.sexo.trim().isEmpty())) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "impresion.error.sin.datos", 
                    FacesMessage.SEVERITY_ERROR);
            error = true;
        }
        
        if (error) {
            return "";
        }
        
        error = false;
        
        //Se valida si la consulta es por nasf.
        if ((this.serial == null || this.serial.trim().isEmpty())
                && this.fechaInscripcion == null) {
            if (this.apellido1 != null && !this.apellido1.trim().isEmpty()) {
                if (this.nombre1 == null || this.nombre1.trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.nombre1", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
                
                if (this.fechaActo == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.fecha.acto.hecho", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
                
                if (this.sexo == null || this.sexo.trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.sexo", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
            } else if (this.nombre1 != null && !this.nombre1.trim().isEmpty()) {
                if (this.apellido1 == null || this.apellido1.trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.apellido1", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
                
                if (this.fechaActo == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.fecha.acto.hecho", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
                
                if (this.sexo == null || this.sexo.trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.sexo", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
            } else if (this.fechaActo != null) {
                if (this.apellido1 == null || this.apellido1.trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.apellido1", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
                
                if (this.nombre1 == null || this.nombre1.trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.nombre1", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
                
                if (this.sexo == null || this.sexo.trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.sexo", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
            } else if (this.sexo != null && !this.sexo.trim().isEmpty()) {
                if (this.apellido1 == null || this.apellido1.trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.apellido1", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
                
                if (this.nombre1 == null || this.nombre1.trim().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.nombre1", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
                
                if (this.fechaActo == null) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                            "requerido.fecha.acto.hecho", 
                            FacesMessage.SEVERITY_ERROR);
                    error = true;
                }
            }
        }
        
        if (error) {
            return "";
        }
        
        //Si no falta ningun valor requerido
        this.registros = servicio.buscarRegistroCivil(this.tipoRegistroCivil, this.serial, this.fechaInscripcion, 
                this.apellido1, this.apellido2, this.nombre1, this.nombre2, this.sexo, this.fechaActo);
        
        if (this.registros == null || this.registros.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "busqueda.sin.resultados", 
                    FacesMessage.SEVERITY_INFO);
            
            return "";
        }
        
        this.continuar = Boolean.FALSE;
        this.puedeCancelar = Boolean.FALSE;
        this.faseConsulta= Boolean.FALSE;
        this.consultaRegistro = Boolean.FALSE;
        this.faseSeleccionInvidual = Boolean.TRUE;
        
        return "";
    }
    
    /**
     * Listener cuando cambia el valor del tipo de solicitante.
     *
     * @param e
     *        Evento de cambio de valor JSF
     */
    public void tipoSolicitanteValueChange(ValueChangeEvent e) {
        this.tipoSolicitante = (String) e.getNewValue();
        
        if (PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL").equalsIgnoreCase(this.tipoSolicitante)) {
            this.solicitanteNatural = Boolean.TRUE;
            this.empresaSolicitante = null;
        } else if (PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO").equalsIgnoreCase(this.tipoSolicitante)) {
            this.solicitanteNatural = Boolean.FALSE;
            this.apellido1Solicitante = null;
            this.apellido2Solicitante = null;
            this.nombre1Solicitante = null;
            this.nombre2Solicitante = null;
            this.numDocSolicitante = null;
            this.claseDocSolitante = null;
        }
    }
    
    /**
     * Listener cuando cambia el valor para la clase documento del solicitante.
     *
     * @param e
     *        Evento de cambio de valor JSF
     */
    public void claseDocSolicitanteValueChange(ValueChangeEvent e) {
        this.claseDocSolitante = (String) e.getNewValue();
        
        validarDatosSolicitante();
    }

    /**
     * Listener cuando cambia el valor para el número de doocumento de identidad del solicitante.
     *
     * @param e
     *        Evento de cambio de valor JSF
     */
    public void numDocSolicitanteValueChange(ValueChangeEvent e) {
        this.numDocSolicitante = (String) e.getNewValue();
        
        validarDatosSolicitante();
    }
    
    /**
     * Valida el número y la clase de documento de identidad del solicitante.
     */
    private void validarDatosSolicitante() {
        if (this.claseDocSolitante != null && !this.claseDocSolitante.trim().isEmpty()
                && this.numDocSolicitante != null && !this.numDocSolicitante.trim().isEmpty()) {
            try {
                String idioma = (String) super.getFromSession("language");
                
                if (idioma == null || idioma.isEmpty()) {
                    idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
                }
                
                Locale currentLocale = new Locale(idioma);
                
                String resultado = this.servicio.buscarDatosSolicitante(this.claseDocSolitante, this.numDocSolicitante, currentLocale);
                
                //Si es nulo, la clase de documento no aplica a consulta.
                if (resultado == null) {
                    this.nombre1Solicitante = null;
                    this.nombre2Solicitante = null;
                    this.apellido1Solicitante = null;
                    this.apellido2Solicitante = null;
                } else {
                    String datos [] = resultado.split(";", -1);
                    
                    this.nombre1Solicitante = datos[2];
                    this.nombre2Solicitante = datos[3];
                    this.apellido1Solicitante = datos[0];
                    this.apellido2Solicitante = datos[1];
                }
            } catch (NumberFormatException n) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "num.doc.error.numerico", 
                        FacesMessage.SEVERITY_ERROR);
                
                this.numDocSolicitante = null;
                this.nombre1Solicitante = null;
                this.nombre2Solicitante = null;
                this.apellido1Solicitante = null;
                this.apellido2Solicitante = null;
            } catch (Exception e) {
                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null);
                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                
                this.claseDocSolitante = null;
                this.numDocSolicitante = null;
                this.nombre1Solicitante = null;
                this.nombre2Solicitante = null;
                this.apellido1Solicitante = null;
                this.apellido2Solicitante = null;
            }
        }
    }
    
    /**
     * Usado para validar a que sección se debe redireccionar.
     * 
     * <p>Leonardo Reyes - 2016-07.</p>
     */
    public void validarRegistrarSolicitud() {
        if (this.costo.equals("C")) {
            this.faseInformacionPago = Boolean.TRUE;
            this.mostrarAdhesivo = Boolean.FALSE;
        } else {
            this.faseInformacionPago = Boolean.FALSE;
            this.mostrarAdhesivo = Boolean.TRUE;
        }
    }
    
    /**
     * Valida la selección del primer tipo de pago.
     * 
     * <p>Leonardo Reyes - 2016-07.</p>
     */
    public void tipoPago1OnChange() {
        if (this.tipoPago1.equalsIgnoreCase("E")) {
            this.habilitarBanco1 = Boolean.FALSE;
            
            if (!this.soloUnPago) {
                if ((this.tipoPago2 != null && this.tipoPago2.equalsIgnoreCase("E"))
                        || (this.tipoPago3 != null && this.tipoPago3.equalsIgnoreCase("E"))) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.solo.un.efectivo", FacesMessage.SEVERITY_ERROR);
                    this.tipoPago1 = "";
                }
            }
        } else if (this.tipoPago1.equalsIgnoreCase("O")) {
            this.habilitarBanco1 = Boolean.TRUE;
        }
    }
    
    /**
     * Valida la selección del segundo tipo de pago.
     * 
     * <p>Leonardo Reyes - 2016-07.</p>
     */
    public void tipoPago2OnChange() {
        if (this.tipoPago2.equalsIgnoreCase("E")) {
            this.habilitarBanco2 = Boolean.FALSE;
            
            if ((this.tipoPago1 != null && this.tipoPago1.equalsIgnoreCase("E"))
                    || (this.tipoPago3 != null && this.tipoPago3.equalsIgnoreCase("E"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.solo.un.efectivo", FacesMessage.SEVERITY_ERROR);
                this.tipoPago2 = "";
            }
        } else if (this.tipoPago2.equalsIgnoreCase("O")) {
            this.habilitarBanco2 = Boolean.TRUE;
        }
    }
    
    /**
     * Valida la selección del tercer tipo de pago.
     * 
     * <p>Leonardo Reyes - 2016-07.</p>
     */
    public void tipoPago3OnChange() {
        if (this.tipoPago3.equalsIgnoreCase("E")) {
            this.habilitarBanco3 = Boolean.FALSE;
            
            if ((this.tipoPago1 != null && this.tipoPago1.equalsIgnoreCase("E"))
                    || (this.tipoPago2 != null && this.tipoPago2.equalsIgnoreCase("E"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.solo.un.efectivo", FacesMessage.SEVERITY_ERROR);
                this.tipoPago3 = "";
            }
        } else if (this.tipoPago3.equalsIgnoreCase("O")) {
            this.habilitarBanco3 = Boolean.TRUE;
        }
    }
    
    /**
     * <p>Valida la longitud del número pin del primer pago.</p>
     * 
     * <p>Leonardo Reyes - 2016-07.</p>
     * 
     * @return {@code true} si el pin ingresado es valido.
     */
    public boolean validarPIN1() {
        String stringPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "primer");
        
        if (this.banco1 != null) {
            if (this.pin1.toString().length() < this.banco1.getDigPINMin()
                    || this.pin1.toString().length() > this.banco1.getDigPINMax()) {
                this.pin1 = null;
                
                if (this.banco1.getDigPINMin() == this.banco1.getDigPINMax()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.uno", 
                            FacesMessage.SEVERITY_ERROR, 
                            stringPago, this.banco1.getDigPINMin());
                } else {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.dos", 
                            FacesMessage.SEVERITY_ERROR, 
                            stringPago, this.banco1.getDigPINMin(), this.banco1.getDigPINMax());
                }
                
                return false;
            } else {
                return true;
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco", 
                    FacesMessage.SEVERITY_ERROR, 
                    stringPago);
            
            return false;
        }
    }
    
    /**
     * <p>Valida la longitud del número pin del segundo pago.</p>
     * 
     * <p>Leonardo Reyes - 2016-07.</p>
     * 
     * @return {@code true} si el pin ingresado es valido.
     */
    public boolean validarPIN2() {
        String stringPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "segundo");
        
        if (this.banco2 != null) {
            if (this.pin2.toString().length() < this.banco2.getDigPINMin()
                    || this.pin2.toString().length() > this.banco2.getDigPINMax()) {
                this.pin2 = null;
                
                if (this.banco2.getDigPINMin() == this.banco2.getDigPINMax()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.uno", 
                            FacesMessage.SEVERITY_ERROR, 
                            stringPago, this.banco2.getDigPINMin());
                } else {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.dos", 
                            FacesMessage.SEVERITY_ERROR, 
                            stringPago, this.banco2.getDigPINMin(), this.banco2.getDigPINMax());
                }
                
                return false;
            } else {
                return true;
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco", 
                    FacesMessage.SEVERITY_ERROR, 
                    stringPago);
            
            return false;
        }
    }
    
    /**
     * <p>Valida la longitud del número pin del tercer pago.</p>
     * 
     * <p>Leonardo Reyes - 2016-07.</p>
     * 
     * @return {@code true} si el pin ingresado es valido.
     */
    public boolean validarPIN3() {
        String stringPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "tercer");
        
        if (this.banco3 != null) {
            if (this.pin3.toString().length() < this.banco3.getDigPINMin()
                    || this.pin3.toString().length() > this.banco3.getDigPINMax()) {
                this.pin3 = null;
                
                if (this.banco3.getDigPINMin() == this.banco3.getDigPINMax()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.uno", 
                            FacesMessage.SEVERITY_ERROR, 
                            stringPago, this.banco3.getDigPINMin());
                } else {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.pin.lenght.digito.dos", 
                            FacesMessage.SEVERITY_ERROR, 
                            stringPago, this.banco3.getDigPINMin(), this.banco3.getDigPINMax());
                }
                
                return false;
            } else {
                return true;
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco", 
                    FacesMessage.SEVERITY_ERROR, 
                    stringPago);
            
            return false;
        }
    }
    
    /**
     * Valida la selección del primer tipo de pago.
     * 
     * <p>Leonardo Reyes - 2016-07.</p>
     */
    public void validarPago1OnChange() {
        if (this.valorPago1Str != null && !this.valorPago1Str.trim().isEmpty()) {
            DecimalValidator validator = new DecimalValidator();
            
            try {
                validator.validate(null, null, this.valorPago1Str);
                
                if (!this.valorPago1Str.contains(".") && this.valorPago1Str.length() > 10) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "error.num.max.digito", FacesMessage.SEVERITY_ERROR, 10);
                    this.valorPago1Str = null;
                    this.valorPago1 = null;
                    return;
                }
                
                this.valorPago1 = new BigDecimal(this.valorPago1Str);
            } catch (ValidatorException e) {
                this.valorPago1Str = null;
                this.valorPago1 = null;
                
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "error.num.decimal.invalido", FacesMessage.SEVERITY_ERROR);
            }
            
            this.setTotalPago();
        }
    }
    
    /**
     * Valida la selección del segundo tipo de pago.
     * 
     * <p>Leonardo Reyes - 2016-07.</p>
     */
    public void validarPago2OnChange() {
        if (this.valorPago2Str != null && !this.valorPago2Str.trim().isEmpty()) {
            DecimalValidator validator = new DecimalValidator();
            
            try {
                validator.validate(null, null, this.valorPago2Str);
                
                if (!this.valorPago2Str.contains(".") && this.valorPago2Str.length() > 10) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "error.num.max.digito", FacesMessage.SEVERITY_ERROR, 10);
                    this.valorPago2Str = null;
                    this.valorPago2 = null;
                    return;
                }
                
                this.valorPago2 = new BigDecimal(this.valorPago2Str);
            } catch (ValidatorException e) {
                this.valorPago2Str = null;
                this.valorPago2 = null;
                
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "error.num.decimal.invalido", FacesMessage.SEVERITY_ERROR);
            }
            
            this.setTotalPago();
        }
    }
    
    /**
     * Valida la selección del tercer tipo de pago.
     * 
     * <p>Leonardo Reyes - 2016-07.</p>
     */
    public void validarPago3OnChange() {
        if (this.valorPago3Str != null && !this.valorPago3Str.trim().isEmpty()) {
            DecimalValidator validator = new DecimalValidator();
            
            try {
                validator.validate(null, null, this.valorPago3Str);
                
                if (!this.valorPago1Str.contains(".") && this.valorPago1Str.length() > 10) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "error.num.max.digito", FacesMessage.SEVERITY_ERROR, 10);
                    this.valorPago3Str = null;
                    this.valorPago3 = null;
                    return;
                }
                
                this.valorPago3 = new BigDecimal(this.valorPago3Str);
            } catch (ValidatorException e) {
                this.valorPago3Str = null;
                this.valorPago3 = null;
                
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "error.num.decimal.invalido", FacesMessage.SEVERITY_ERROR);
            }
            
            this.setTotalPago();
        }
    }
    
    /**
     * Realiza las validaciones sobre los pagos a realizar por cada copia.
     * 
     * <p>Leonardo Reyes - 2016-07.</p>
     */
    public void agregarInformacionPago() {
        if (this.soloUnPago) {
            if (this.tipoPago1 == null | this.tipoPago1.isEmpty()) {
                super.addMessageDetails(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.tipo.pago", FacesMessage.SEVERITY_ERROR, "primer");
                
                return;
            }
        } else {
            if ((this.tipoPago1 == null | this.tipoPago1.isEmpty())
                    && (this.tipoPago2 == null | this.tipoPago2.isEmpty())
                    && (this.tipoPago3 == null | this.tipoPago3.isEmpty())) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.tipo", FacesMessage.SEVERITY_ERROR);
                
                return;
            }
        }
        
        boolean error = false;
        
        String textoPago;
        
        if (this.tipoPago1 != null && !this.tipoPago1.isEmpty()) {
            textoPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "primer");
            
            if (this.tipoPago1.equals("O") && this.banco1 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
            if (this.tipoPago1.equals("O") && this.pin1 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pin.consignacion", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            } else if (this.tipoPago1.equals("O") && !this.validarPIN1()) {
                error = true;
            }
            if (this.tipoPago1.equals("O") && this.sucursal1 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.sucursal", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
            if (this.fechaPago1 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.fecha.pago", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
            if (this.valorPago1Str == null || this.valorPago1Str.trim().isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pago", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            } else if (!this.valorPago1Str.matches(DecimalValidator.DECIMAL_PATTERN)) {
                textoPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "info.pago.form.label.pago1");
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "error.num.decimal.invalido", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
        }
        
        if (!this.soloUnPago && this.tipoPago2 != null && !this.tipoPago2.isEmpty()) {
            textoPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "segundo");
            
            if (this.tipoPago2.equals("O") && this.banco2 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
            if (this.tipoPago2.equals("O") && this.pin2 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pin.consignacion", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            } else if (this.tipoPago2.equals("O") && !this.validarPIN2()) {
                error = true;
            }
            if (this.tipoPago2.equals("O") && this.sucursal2 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.sucursal", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
            if (this.fechaPago2 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.fecha.pago", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
            if (this.valorPago2Str == null || this.valorPago2Str.trim().isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pago", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            } else if (!this.valorPago2Str.matches(DecimalValidator.DECIMAL_PATTERN)) {
                textoPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "info.pago.form.label.pago2");
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "error.num.decimal.invalido", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
        }
        
        if (!this.soloUnPago && this.tipoPago3 != null && !this.tipoPago3.isEmpty()) {
            textoPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "tercer");
            
            if (this.tipoPago3.equals("O") && this.banco3 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.banco", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
            if (this.tipoPago3.equals("O") && this.pin3 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pin.consignacion", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            } else if (this.tipoPago3.equals("O") && !this.validarPIN3()) {
                error = true;
            }
            if (this.tipoPago3.equals("O") && this.sucursal3 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.sucursal", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
            if (this.fechaPago3 == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.fecha.pago", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
            if (this.valorPago3Str == null || this.valorPago3Str.trim().isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.pago", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            } else if (!this.valorPago3Str.matches(DecimalValidator.DECIMAL_PATTERN)) {
                textoPago = super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "info.pago.form.label.pago3");
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "error.num.decimal.invalido", FacesMessage.SEVERITY_ERROR, textoPago);
                
                error = true;
            }
        }
        
        if (!this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                && !this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))
                && (this.adhesivo == null || this.adhesivo.longValue() <= 0)) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.adhesivo", FacesMessage.SEVERITY_ERROR);
            
            error = true;
        }
        
        if (error) {
            return;
        }
        
        Short tipo1 = this.tipoPago1 != null && !this.tipoPago1.isEmpty()
                ? (this.tipoPago1.equals("E") 
                    ? new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_EFECTIVO")) 
                : new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_OTRO")))
                : null
        ;
        
        Short tipo2 = this.tipoPago2 != null && !this.tipoPago2.isEmpty()
                ? (this.tipoPago2.equals("E") 
                    ? new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_EFECTIVO")) 
                : new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_OTRO")))
                : null
        ;
        
        Short tipo3 = this.tipoPago3 != null && !this.tipoPago3.isEmpty()
                ? (this.tipoPago3.equals("E") 
                    ? new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_EFECTIVO")) 
                : new Short(PropertyGetter.getConfigProperty("TIPO_PAGO_OTRO")))
                : null
        ;
        
        informacionPago = new InformacionPago(new Short(PropertyGetter.getConfigProperty("TIPO_SOLICITUD_COPIA")), null, 
                tipo1, (this.banco1 != null ? this.banco1.getId() : null), this.pin1, this.fechaPago1, this.sucursal1, this.valorPago1, 
                tipo2, (this.banco2 != null ? this.banco2.getId() : null), this.pin2, this.fechaPago2, this.sucursal2, this.valorPago2, 
                tipo3, (this.banco3 != null ? this.banco3.getId() : null), this.pin3, this.fechaPago3, this.sucursal3, this.valorPago3, 
                this.adhesivo
        );
        
        this.continuar = Boolean.FALSE;
        this.mostrarAdhesivo = Boolean.FALSE;
        this.imprimir = this.registroAImprimir.getValidoImpresion();
        this.faseInformacionPago = Boolean.FALSE;
        this.faseValidacion = Boolean.TRUE;
    }
    
    /**
     * Carga el archivo pdf del registro seleccionado para impresión.
     * 
     * @return vacío.
     */
    public String impresion() {
        if (this.opcion == null) {
            this.opcion = "";
        }
        if (this.registroAImprimir.getPrimeraVez() && !this.opcion.equals("R")
                && !this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                && !this.oficina.getTipoOficina().getTipoOficina().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))) {
            if (this.adhesivo == null || this.adhesivo.longValue() <= 0) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.sin.adhesivo", FacesMessage.SEVERITY_ERROR);
                
                return "";
            } else if (this.adhesivo.toString().length() < this.minDigAdhesivo || this.adhesivo.toString().length() > this.maxDigAdhesivo) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "info.pago.error.adhesivo.lenght", FacesMessage.SEVERITY_ERROR, 
                        this.minDigAdhesivo, this.maxDigAdhesivo);
                
                return "";
            }
            
            this.informacionPago = new InformacionPago();
            this.informacionPago.setTipoSolicitud(new Short(PropertyGetter.getConfigProperty("TIPO_SOLICITUD_COPIA")));
            this.informacionPago.setFechaPago1(new Date());
            this.informacionPago.setAdhesivo(this.adhesivo);
        } else if (this.costo != null && !this.costo.isEmpty() && this.costo.equals("G") 
                && this.adhesivo != null && this.adhesivo.longValue() > 0) {
            this.informacionPago = new InformacionPago();
            this.informacionPago.setTipoSolicitud(new Short(PropertyGetter.getConfigProperty("TIPO_SOLICITUD_COPIA")));
            this.informacionPago.setFechaPago1(new Date());
            this.informacionPago.setAdhesivo(this.adhesivo);
        }
        
        InputStream in = null;
        
        try {
            String nombreArchivo = this.registroAImprimir.getSerial() + "_"
                    + DateOperations.getFechaFormateada(this.registroAImprimir.getFechaInscripcion(), DateOperations.DATE_FORMAT_YYYYMMDD)
                    + ".pdf";
            String ruta = PropertyGetter.getConfigProperty("RUTA_PDF_FIRMADO")
                    + this.registroAImprimir.getCodOficinaRegistro().toUpperCase() + "/"
                    + this.registroAImprimir.getTipoRegistro().toUpperCase() + "/";
            
            File f = new File(ruta, nombreArchivo);
            
            if (!f.exists()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                        "archivo.error.no.existe", 
                        FacesMessage.SEVERITY_ERROR, nombreArchivo);
                return "";
            }
            
            in = FileUtils.openInputStream(f);
            byte[] bytesPdfGenerado = IOUtils.toByteArray(in);
            super.setObjectInSession(PropertyGetter.getConfigProperty("ATRIBUTO_SESION_BYTES_PDF"), bytesPdfGenerado);
            
            this.motivoFalloImpresion = null;
            this.renderedPanelVisualizarPDF = Boolean.TRUE;
            this.faseValidacion = Boolean.FALSE;
            this.faseInformacionPago = Boolean.FALSE;
            this.imprimir = Boolean.FALSE;
            this.continuar = Boolean.TRUE;
            this.puedeCancelar = Boolean.FALSE;
        } catch (IOException ex) {
            this.renderedPanelVisualizarPDF = Boolean.FALSE;
            Logger.getLogger(ImpresionRCXFirmaDigitalBean.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (IOException ex) {
                Logger.getLogger(ImpresionRCXFirmaDigitalBean.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        
        return "";
    }
    
    /**
     * Evento lanzando al seleccionar si la impresión fue satisfactoria o no.
     */
    public void impresionSatisfactoria() {
       if (this.impresionExitoza.equalsIgnoreCase("N") 
                && (this.motivoFalloImpresion == null || this.motivoFalloImpresion.trim().isEmpty())) {
            this.mostrarMotivo = Boolean.TRUE;
            
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "impresion.error.sin.motivo", 
                    FacesMessage.SEVERITY_ERROR);
        } else {
           this.mostrarMotivo = Boolean.FALSE;
       }
    }
    
    /**
     * Finaliza el proceso de impresión de un registro, validando los campos requeridos 
     * y almacenando en la base de datos la información de la impresión.
     * 
     * @return vacío.
     */
    public String finalizarImpresion() {
        if (this.opcion.equals("R")) {
           this.impresionExitoza = "S";
       } 
        if (this.impresionExitoza == null || this.impresionExitoza.trim().isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "impresion.error.no.satisfactoria", 
                    FacesMessage.SEVERITY_ERROR);
        } else if (this.impresionExitoza.equalsIgnoreCase("N") 
                && (this.motivoFalloImpresion == null || this.motivoFalloImpresion.trim().isEmpty())) {
            this.mostrarMotivo = Boolean.TRUE;
            
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, 
                    "impresion.error.sin.motivo", 
                    FacesMessage.SEVERITY_ERROR);
        } else {
            try {
                if (this.impresionExitoza.equalsIgnoreCase("N")) {
                    this.registrosImprimir.get(this.indiceRegistroImprimir).setResultado(this.motivoFalloImpresion);
                }
                
                if (!this.opcion.equals("R")) {
                    this.servicio.grabarImpresion(this.registroAImprimir.getTipoRegistro(), this.registroAImprimir.getCodOficinaRegistro(),
                            this.registroAImprimir.getSerial(), this.registroAImprimir.getFechaInscripcion(),
                            this.tipoSolicitante != null && !this.tipoSolicitante.trim().isEmpty() ? this.tipoSolicitante.charAt(0) : null,
                            this.claseDocSolitante, this.numDocSolicitante,
                            this.apellido1Solicitante, this.apellido2Solicitante,
                            this.nombre1Solicitante, this.nombre2Solicitante,
                            this.empresaSolicitante, this.motivoSolicitud, this.primeraVez,
                            this.impresionExitoza.equalsIgnoreCase("S"), this.motivoFalloImpresion,
                            this.usuario.getLogin(), this.oficina.getCodOficina(), this.informacionPago);
                }
                this.faseValidacion = Boolean.TRUE;
                
                if (this.impresionExitoza.equalsIgnoreCase("N")) {
                    this.registrosImprimir.get(this.indiceRegistroImprimir).setResultado(super.getMessageFormat(ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "impresion.firma.digital.resultado.impreso.no.satisfactorio"));
                } else {
                    this.registrosImprimir.get(this.indiceRegistroImprimir).setResultado(super.getMessageFormat(ImpresionRCXFirmaDigitalBean.MENSAJES_GLOBALES, "impresion.firma.digital.resultado.impreso"));
                }
                
                siguienteRegistro();
            } catch (Exception ex) {
                Logger.getLogger(ImpresionRCXFirmaDigitalBean.class.getName()).log(Level.SEVERE, null, ex);
                
                FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null);
                FacesContext.getCurrentInstance().addMessage(null, facesMessage);
            }
        }
        
        return "";
    }
}
