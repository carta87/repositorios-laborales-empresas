/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.vinculacion;

import co.gov.rnec.srcw.business.dto.EstadoProcesoSircVCCDTO;
import co.gov.rnec.srcw.clientesrcw.ConsultarEstadoWebService;
import co.gov.rnec.srcw.clientesrcw.VinculacionWebService;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.TextoCorreo;
import co.gov.rnec.srcw.model.Vinculacion;
import co.gov.rnec.srcw.model.sgr.SgrCatalogo;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.EnvioCorreo;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase control con la lógica de:
 * <ul>
 * <li>Consulta de estado de vinculaciones enviadas</li>
 * <li>Reenvío de vinculacions que presentaron errores en el envio.</li>
 * </ul>
 * 
 * @author ljreyes
 */
public class CtrlVinculacionConsultaEstadoReenvio {
    private static final Logger LOG = Logger.getLogger(CtrlVinculacionConsultaEstadoReenvio.class.getName());
    
    /** Código de catalogo padre de estados de petición. */
    private final String WS_PROCESO_ESTADO = PropertyGetter.getConfigProperty("WS_PROCESO_ESTADO");
    /** Código de catalogo padre de resultados de petición. */
    private final String WS_PROCESO_RESULTADO = PropertyGetter.getConfigProperty("WS_PROCESO_RESULTADO");
    
    /** Código de estado de una vinculación enviadas a web service de vinculación. */
    private final String PETICION_ENVIADO = PropertyGetter.getConfigProperty("WS_PET_ESTADO_ENVIADA");
    /** Código de estado de vinculaciones que deben ser reenviadas. */
    private final String PETICION_REENVIAR = PropertyGetter.getConfigProperty("WS_PET_ESTADO_PROCESO");
    /** Código de estado a usar cuando la petición de fue enviada pero el webs ervice retorno error. */
    private final String PETICION_ENVIADA_ERROR = PropertyGetter.getConfigProperty("WS_PET_ESTADO_ENVIADA_ERROR");
    
    /** Código de estado ingresado a web service. */
    private final String PETICION_INGRESADA = PropertyGetter.getConfigProperty("WS_PROC_INGRESADO");
    /** Código de estado en proceso en web service. */
    private final String PETICION_EN_PROCESO = PropertyGetter.getConfigProperty("WS_PROC_PROCESO");
    /** Código de estado finalizado en web service. */
    private final String PETICION_FINALIZADA = PropertyGetter.getConfigProperty("WS_PROC_FINALIZADO");
    /** Código de estado error de solicitud en web service. */
    private final String PETICION_ERROR = PropertyGetter.getConfigProperty("WS_PROC_ERROR");
    
    /** Código de estado a usar cuando la vinculacion fue exitosa. */
    private final String VINCULACION_REALIZADA = PropertyGetter.getConfigProperty("WS_PROC_RESULTADO_VINCULADO");
    /** Código de estado a usar cuando la vinculacion no fue exitosa. */
    private final String VINCULACION_NO_REALIZADA = PropertyGetter.getConfigProperty("WS_PROC_RESULTADO_RECHAZADO");
    /** Código de estado a usar cuando la vinculacion no fue exitosa. */
    private final String VINCULACION_ERROR = PropertyGetter.getConfigProperty("WS_PROC_RESULTADO_NULL");
    
    /** Solicitud recibida. */
    private final String SIRC_VCC_ESTADO_INGRESADO = PropertyGetter.getClienteWSproperty("SIRC_CONSULTA_ESTADO_ESTADO_INGRESADO");
    /** Solicitud en proceso de tratamiento.*/
    private final String SIRC_VCC_ESTADO_EN_PROGRESO = PropertyGetter.getClienteWSproperty("SIRC_CONSULTA_ESTADO_ESTADO_ENPROGRESO");
    /** Solicitud procesada satisfactoriamente. */
    private final String SIRC_VCC_ESTADO_FINALIZADO = PropertyGetter.getClienteWSproperty("SIRC_CONSULTA_ESTADO_ESTADO_FINALIZADO");
    /** Solicitud con error. */
    private final String SIRC_VCC_ESTADO_ERROR = PropertyGetter.getClienteWSproperty("SIRC_CONSULTA_ESTADO_ESTADO_ERROR");
    
    /** Registro vinculado satisfactoriamente. */
    private final String SIRC_VCC_RESULTADO_VINCULADO = PropertyGetter.getClienteWSproperty("SIRC_CONSULTA_ESTADO_RESULTADO_VINCULADO");
    /** Solicitud rechazada. */
    private final String SIRC_VCC_RESULTADO_RECHAZADO = PropertyGetter.getClienteWSproperty("SIRC_CONSULTA_ESTADO_RESULTADO_RECHAZADO");
    /** Error en la solicitud. */
    private final String SIRC_VCC_RESULTADO_NULL = PropertyGetter.getClienteWSproperty("SIRC_CONSULTA_ESTADO_RESULTADO_NULL");
    
    /** Código de correo de vinculación realizada. */
    private final String CODIGO_CORREO_VINCULACION_REALIZADA = PropertyGetter.getConfigProperty("CODIGO_CORREO_VINCULACION_REALIZADA");
    /** Código de correo de vinculación no realizada. */
    private final String CODIGO_CORREO_VINCULACION_NO_REALIZADA = PropertyGetter.getConfigProperty("CODIGO_CORREO_VINCULACION_NO_REALIZADA");
    
    /** DAO para realizar consultas de las vinculaciones realizas y actualizaciones de sus estados.  */
    private JpaGenericController<Vinculacion> daoVinculacion;
    
    /**
     * Ejecuta los procesos:
     * <ul>
     * <li>Consulta de estado de vinculaciones enviadas a IRG</li>
     * <li>Reenvío de vinculacions a IRG que presentaron errores en el envío.</li>
     * </ul>
     */
    public void ejecutarProceso() {
        daoVinculacion = new JpaGenericController<>(Vinculacion.class);
        
        try {
            validarEstadoVinculacion();
            reenviarPeticionesConError();
        } finally {
            daoVinculacion = null;
        }
    }
    
    /**
     * Busca las vinculaciones enviadas a IRG cuyo proceso no ha finalizado, 
     * actualiza el estado y envía correo del resultado de la vinculación.
     */
    private void validarEstadoVinculacion() {
        List<Vinculacion> vinculaciones;
        EstadoProcesoSircVCCDTO dto;
        String estado;
        
        JpaGenericController<SgrCatalogo> daoCatalogo;
        List<SgrCatalogo> listaCatalogo;
        Map<String, SgrCatalogo> catalogos;
        
        try {
            vinculaciones = daoVinculacion.findEntities(
                    "Vinculacion.findByEstados", 
                    new String[] {"codEstados"}, 
                    Arrays.asList(PETICION_ENVIADO, PETICION_INGRESADA, PETICION_EN_PROCESO)
            );
            
            if (vinculaciones != null) {
                daoCatalogo = new JpaGenericController<>(SgrCatalogo.class);
                
                catalogos = new HashMap<>();
                listaCatalogo = daoCatalogo.findEntities(
                        "SgrCatalogo.findByCodigosPadre", 
                        new String[] {"codigosPadre"}, 
                        Arrays.asList(WS_PROCESO_ESTADO, WS_PROCESO_RESULTADO)
                );
                
                for (SgrCatalogo c: listaCatalogo) {
                    catalogos.put(c.getCodigo(), c);
                }
                
                for (Vinculacion vinculacion: vinculaciones) {
                    dto = ConsultarEstadoWebService.consultarEstado(vinculacion.getNUT());
                    boolean enviarCorreo = false;
                    boolean vinculada = false;
                    estado = null;
                    
                    if (dto != null) {
                        if (dto.getEstadoIRG().equalsIgnoreCase(SIRC_VCC_ESTADO_INGRESADO)) {
                            vinculacion.setIdEstado(catalogos.get(PETICION_INGRESADA));
                        } else if (dto.getEstadoIRG().equalsIgnoreCase(SIRC_VCC_ESTADO_EN_PROGRESO)) {
                            vinculacion.setIdEstado(catalogos.get(PETICION_EN_PROCESO));
                        } else if (dto.getEstadoIRG().equalsIgnoreCase(SIRC_VCC_ESTADO_FINALIZADO)) {
                            enviarCorreo = true;
                            
                            if (dto.getResultadoIRG().equalsIgnoreCase(SIRC_VCC_RESULTADO_VINCULADO)) {
                                vinculacion.setIdEstado(catalogos.get(VINCULACION_REALIZADA));
                                vinculacion.setFechaVinculacion(new Date());
                                vinculada = true;
                                estado = null;
                            } else if (dto.getResultadoIRG().equalsIgnoreCase(SIRC_VCC_RESULTADO_RECHAZADO)){
                                vinculacion.setIdEstado(catalogos.get(VINCULACION_NO_REALIZADA));
                                estado = (dto.getCodigoErrorIRG() != null ? dto.getCodigoErrorIRG() : "") 
                                        + (dto.getCodigoErrorIRG() != null && dto.getDescripcionErrorIRG() != null ? " - " : "")
                                        + (dto.getDescripcionErrorIRG() != null ? dto.getDescripcionErrorIRG() : "");
                            } else if (dto.getResultadoIRG().equalsIgnoreCase(SIRC_VCC_RESULTADO_NULL)){
                                vinculacion.setIdEstado(catalogos.get(VINCULACION_ERROR));
                                estado = dto.getCodigoErrorIRG() + " - " + dto.getDescripcionErrorIRG();
                            } else {
                                vinculacion.setIdEstado(catalogos.get(PETICION_FINALIZADA));
                            }
                        } else if (dto.getEstadoIRG().equalsIgnoreCase(SIRC_VCC_ESTADO_ERROR)) {
                            enviarCorreo = true;
                            vinculacion.setIdEstado(catalogos.get(PETICION_ERROR));
                            estado = dto.getCodigoErrorIRG() + " - " + dto.getDescripcionErrorIRG();
                        }
                    }
                    
                    vinculacion.setEstadoPeticionWS(estado);
                    vinculacion.setFechaActualizacion(new Date());
                    daoVinculacion.edit(vinculacion);
                    
                    if (enviarCorreo) {
                        enviarCorreoVinculacion(
                                vinculada ? CODIGO_CORREO_VINCULACION_REALIZADA : CODIGO_CORREO_VINCULACION_NO_REALIZADA, 
                                vinculacion
                        );
                    }
                    
                    dto = null;
                }
            }
        } catch (WebServiceInvocationException ex) {
            LOG.log(Level.SEVERE, null, ex);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        } finally {
            catalogos = null;
            listaCatalogo = null;
            daoCatalogo = null;
            
            estado = null;
            dto = null;
            vinculaciones = null;
        }
    }
    
    /**
     * Realiza el envío de correo de aviso de estado de vinculación.
     * 
     * @param codigoTextoCorreo
     *        código de textos de correo a enviar.
     * 
     * @param vinculacion
     *        datos de la vinculación realizada.
     * 
     * @throws Exception 
     */
    private void enviarCorreoVinculacion(String codigoTextoCorreo, Vinculacion vinculacion) throws Exception {
        JpaGenericController<TextoCorreo> daoTextoCorreo = new JpaGenericController<>(TextoCorreo.class);
        TextoCorreo textoCorreo;
        String texto;
        
        EnvioCorreo correo = new EnvioCorreo();
        List<String> listadoCorreos;
        String principal = "";
        String [] correos;
        
        try {
            textoCorreo = daoTextoCorreo.findEntity(
                    "TextoCorreo.findByCodCorreo", 
                    new String[] {"codCorreo"}, 
                    codigoTextoCorreo
            );
            
            texto = textoCorreo.getTextoCorreo();
            texto = texto.replaceAll("@fechaVinculacion", DateOperations.getFechaFormateada(vinculacion.getFechaActualizacion(), "dd/MM/yyyy"));
            texto = texto.replaceAll("@fechaActual", DateOperations.getFechaFormateada(new Date(), "dd/MM/yyyy"));
            texto = texto.replaceAll("@CC", String.valueOf(vinculacion.getCiudNuip()));
            texto = texto.replaceAll("@NIP", vinculacion.getRcnNIP());
            texto = texto.replaceAll(
                    "@nombreCompletoCiudadano", 
                    vinculacion.getCiudNombre1() 
                            + (vinculacion.getCiudNombre2() != null && !vinculacion.getCiudNombre2().trim().isEmpty() ? " " + vinculacion.getCiudNombre2() : "")
                            + " " + vinculacion.getCiudApellido1() 
                            + (vinculacion.getCiudApellido2() != null && !vinculacion.getCiudApellido2().trim().isEmpty() ? " " + vinculacion.getCiudApellido2() : "")
            );

            correo.setText(texto);
            
            correos = vinculacion.getIdOficina().getCorreoOperaciones().split(";");
            listadoCorreos = new ArrayList<>();
            
            for (int i = 0; i < correos.length; i++) {
                if (i == 0) {
                    principal = correos[i];
                } else {
                    listadoCorreos.add(correos[i]);
                }
            }
            
            correo.prepararCorreo(principal, listadoCorreos, textoCorreo.getAsuntoCorreo());
            correo.enviarCorreo();
        } finally {
            principal = null;
            correos = null;
            correo = null;
        
            texto = null;
            textoCorreo = null;
            daoTextoCorreo = null;
        }
    }
    
    /**
     * Busca los registros de vinculación que deben ser reenviados al web services de vinculación y realiza su reenvio.
     * 
     * <p>Al final actualiza la columna de fecha de actualización de cada registro.</p>
     */
    private void reenviarPeticionesConError() {
        JpaGenericController<SgrCatalogo> daoCatalogo;
        List<Vinculacion> vinculaciones;
        String mensaje;
        String catalogo;
        
        try {
            vinculaciones = daoVinculacion.findEntities("Vinculacion.findByEstado", new String[] {"codEstado"}, PETICION_REENVIAR);
            
            if (vinculaciones != null) {
                daoCatalogo = new JpaGenericController<>(SgrCatalogo.class);
                
                for (Vinculacion vinculacion: vinculaciones) {
                    try {
                        long nut = 0;
                        boolean reenviar = false;
                        mensaje = null;
                        catalogo = null;

                        try {
                            nut = VinculacionWebService.vincularNuip(vinculacion);
                            mensaje = "";
                        } catch (WebServiceInvocationException ex) {
                            mensaje = ex.getMessage();
                            LOG.log(Level.SEVERE, null, ex);
                        } catch (Exception ex) {
                            mensaje = ex.getMessage();
                            LOG.log(Level.SEVERE, null, ex);
                            reenviar = true;
                        }

                        if (nut > 0) {
                            vinculacion.setNUT(nut);
                            catalogo = PETICION_ENVIADO;
                        } else if (reenviar) {
                            catalogo = PETICION_REENVIAR;
                        } else {
                            catalogo = PETICION_ENVIADA_ERROR;
                        }
                        
                        vinculacion.setIdEstado(daoCatalogo.findEntity("SgrCatalogo.findByCodigo", new String[] {"codigo"}, catalogo));
                        vinculacion.setEstadoPeticionWS(mensaje);
                        vinculacion.setFechaActualizacion(new Date());
                        
                        daoVinculacion.edit(vinculacion);
                    } catch (Exception ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    }
                }
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "", e);
        } finally {
            catalogo = null;
            mensaje = null;
            vinculaciones = null;
            daoCatalogo = null;
        }
    }
}
