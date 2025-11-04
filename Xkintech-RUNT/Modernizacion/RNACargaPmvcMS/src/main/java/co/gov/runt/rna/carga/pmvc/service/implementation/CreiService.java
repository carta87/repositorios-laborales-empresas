package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudModernizacionEntity;
import co.gov.runt.rna.carga.pmvc.dto.ValidacionModernizacionOut;
import co.gov.runt.rna.carga.pmvc.enums.CodigoRespuestaEnum;
import co.gov.runt.rna.carga.pmvc.enums.EstadosCodigosModernizacionEnum;
import co.gov.runt.rna.carga.pmvc.library.dto.CambioEstadoPMVCIn;
import co.gov.runt.rna.carga.pmvc.library.service.ICambiarEstadoService;
import co.gov.runt.rna.carga.pmvc.library.service.INotificacionModernizacionService;
import co.gov.runt.rna.carga.pmvc.library.utilities.ConstantesPMVCLibrary;
import co.gov.runt.rna.carga.pmvc.service.ICambioEstadoSolicitudService;
import co.gov.runt.rna.carga.pmvc.service.ICreiService;
import co.gov.runt.rna.carga.pmvc.service.IOpcionFinRegistroPmvcService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.enums.SubtiposProcesoPmvcEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.MensajesValidacionRepository;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudPmvcRepository;
import co.gov.runt.rna.carga.utilidades.service.IComConstanteService;
import co.gov.runt.rna.carga.validador.api.service.IValidacionPmvcService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.codec.binary.Base64;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Date;

/**
 * Interfaz con los metodos para gestionar el proceso de iva crei.
 *
 * @author Carlos Tafur
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreiService implements ICreiService {

    private final InformacionUsuario informacionUsuario;
    private final IComConstanteService iComConstanteService;
    private final IValidacionPmvcService iValidacionPmvcService;
    private final SolicitudPmvcRepository solicitudPmvcRepository;
    private final MensajesValidacionRepository mensajesValidacionRepository;
    private final ICambioEstadoSolicitudService iCambioEstadoSolicitudService;
    private final IOpcionFinRegistroPmvcService iOpcionFinRegistroPmvcService;
    private final INotificacionModernizacionService iNotificacionModernizacionService;

    @Override
    public boolean validarFechaActivacionCrei() {
        // obtenciòn de la fecha de inicio de vigencia de IVA CREI
        try {
            Date fechaInicioConstante = FechaUtilidad.convertirStringToDate(
                    iComConstanteService.consultarConstanteValor(
                            ConstantesPMVCLibrary.CONSTANTES_GRUPO_MODERNIZACION,
                            ConstantesPMVCLibrary.IVA_CREI_FECHA_INICIO));
            Date fechaFinConstante = FechaUtilidad.convertirStringToDate(
                    iComConstanteService.consultarConstanteValor(
                            ConstantesPMVCLibrary.CONSTANTES_GRUPO_MODERNIZACION,
                            ConstantesPMVCLibrary.IVA_CREI_FECHA_FIN));
            Date fechaActual = new Date();

            if ((fechaActual.equals(fechaInicioConstante) || fechaActual.after(fechaInicioConstante))
                    && (fechaActual.equals(fechaFinConstante) || fechaActual.before(fechaFinConstante))) {
                return true;
            }
        } catch (Exception ex) {
            return false;
        }
        return false;
    }

    @Override
    public ValidacionModernizacionOut rtaIvaCrei(Long idSolicitudCiudadano, boolean marcaCREI, String tipoModernCodigo) {
        informacionUsuario.setIdTransaccion(null);

        ValidacionModernizacionOut mensajeOut = new ValidacionModernizacionOut();
        mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());

        if (informacionUsuario.getNumDocUsuario() == null || informacionUsuario.getTipoDocUsuario() == null) {
            mensajeOut.setExitoso(true);
            mensajeOut.setMensaje(ConstantesPmvc.MJS_VAL_SOLICITANTE);
            return mensajeOut;
        }
        if (idSolicitudCiudadano == null || tipoModernCodigo == null) {
            mensajeOut.setExitoso(true);
            mensajeOut.setMensaje("Error.  No se recibieron campos obligatorios.");
            return mensajeOut;
        }

        try {
            ValidacionModernizacionOut validacionModernizacionOut = gestionarSolicitudCreiOK(idSolicitudCiudadano, marcaCREI, tipoModernCodigo, mensajeOut);
            if (validacionModernizacionOut != null) return validacionModernizacionOut;
        } catch (Exception e) {
            mensajeOut.setExitoso(Boolean.FALSE);
            mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
            mensajeOut.setMensaje(ConstantesPmvc.MJS_ERROR_CREAR_SOLICITUD);
            log.info("Error rtaIvaCrei {0}", e);
        }
        return mensajeOut;
    }

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    private ValidacionModernizacionOut gestionarSolicitudCreiOK(Long idSolicitudCiudadano, boolean marcaCREI, String tipoModernCodigo, ValidacionModernizacionOut mensajeOut) throws ElementoNoEncontradoException, ErrorGeneralException {
        EstadosCodigosModernizacionEnum estado = null;
        String msgRta = null;
        Long marcaCrei = 0L;
        if (marcaCREI) {
            marcaCrei = ConstantesPmvc.MARCA_CREI;
            estado = validarRUTDIAN(idSolicitudCiudadano, mensajeOut, tipoModernCodigo);
            msgRta = mensajesValidacionRepository.buscarPorCodigo(ConstantesPmvc.PMVC_MJS_REGSOLI_ACEPTADO_CREI).getMensajesvalMsj();
        } else {
            if (SubtiposProcesoPmvcEnum.DESINTF_REPOSC_RECON.getId().equals(tipoModernCodigo)) {
                estado = EstadosCodigosModernizacionEnum.DISPONIBILIDAD_PENDIENTE;
            } else {
                estado = EstadosCodigosModernizacionEnum.ACEPTADA;
            }
            msgRta = mensajesValidacionRepository.buscarPorCodigo(ConstantesPmvc.PMVC_MJS_REGSOLI_ACEPTADO).getMensajesvalMsj();
        }
        MensajeCargaOUT rtaCambiarEstado = iCambioEstadoSolicitudService.cambiarEstadoSolicitud(idSolicitudCiudadano, estado.getCodigo(), null);
        if (rtaCambiarEstado.getCodigoRespuesta().equals(CodigoRespuestaEnum.FALLIDO.toString())) {
            mensajeOut.setMensaje(ConstantesPmvc.MJS_ERROR_CREAR_SOLICITUD);
            return mensajeOut;
        }
        SolicitudModernizacionEntity solicitudModernizacion = solicitudPmvcRepository.consultarSolicitud(idSolicitudCiudadano);
        solicitudModernizacion.setIdMarcaCrei(marcaCrei);
        solicitudPmvcRepository.save(solicitudModernizacion);

        if (estado != EstadosCodigosModernizacionEnum.RECHAZADA) {
            mensajeOut.setMensaje(MessageFormat.format(msgRta, idSolicitudCiudadano.toString(), estado.name()));
        }
        iOpcionFinRegistroPmvcService.opcionFinRegistroModern(solicitudModernizacion.getSolicitudProcesoCiudadano(), estado.getCodigo(), solicitudModernizacion);
        mensajeOut.setExitoso(Boolean.TRUE);
        mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
        return null;
    }

    @Override
    public ValidacionModernizacionOut cancelarIvaCreiError(Long idSolicitudCiudadano) {
        informacionUsuario.setIdTransaccion(null);

        ValidacionModernizacionOut mensajeOut = new ValidacionModernizacionOut();
        mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());

        if (informacionUsuario.getNumDocUsuario() == null || informacionUsuario.getTipoDocUsuario() == null) {
            mensajeOut.setExitoso(true);
            mensajeOut.setMensaje(ConstantesPmvc.MJS_VAL_SOLICITANTE);
            return mensajeOut;
        }
        if (idSolicitudCiudadano == null) {
            mensajeOut.setExitoso(true);
            mensajeOut.setMensaje("El número de solicitud es un campo obligatorio.");
            return mensajeOut;
        }
        try {
            ValidacionModernizacionOut validacionModernizacionOut = gestionarSolicitudCreiError(idSolicitudCiudadano, mensajeOut);
            if (validacionModernizacionOut != null) return validacionModernizacionOut;
        } catch (Exception e) {
            log.info("ErrorcancelarIvaCreiError {0}", e);
            mensajeOut.setExitoso(Boolean.FALSE);
            mensajeOut.setMensaje(ConstantesPmvc.MJS_ERROR_CREAR_SOLICITUD);
            mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
        }
        return mensajeOut;
    }

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    private ValidacionModernizacionOut gestionarSolicitudCreiError(Long idSolicitudCiudadano, ValidacionModernizacionOut mensajeOut) throws ErrorGeneralException {
        MensajeCargaOUT rtaCambiarEstado = iCambioEstadoSolicitudService.cambiarEstadoSolicitud(idSolicitudCiudadano,
                EstadosCodigosModernizacionEnum.DESISTIDA.getCodigo(), null);
        if (rtaCambiarEstado.getCodigoRespuesta().equals(CodigoRespuestaEnum.FALLIDO.toString())) {
            mensajeOut.setMensaje(ConstantesPmvc.MJS_ERROR_CREAR_SOLICITUD);
            return mensajeOut;
        }
        SolicitudModernizacionEntity solicitudModernizacion = solicitudPmvcRepository.consultarSolicitud(idSolicitudCiudadano);
        solicitudModernizacion.setIdMarcaCrei(0L);
        solicitudPmvcRepository.save(solicitudModernizacion);
        mensajeOut.setMensaje(ConstantesPmvc.MJS_OK_DESISTIR_IVA_CREI);
        mensajeOut.setExitoso(Boolean.TRUE);
        mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
        enviarNotificacion(idSolicitudCiudadano);
        return null;
    }

    private void enviarNotificacion(Long idSolicitudCiudadano) {
        try {
            iNotificacionModernizacionService.enviarCorreoNotificacion(idSolicitudCiudadano,null);
        } catch (Exception e) {
            log.info("Error al enviar la notificacion de correo electronico, error {}", e.getMessage());
        }
    }

    private EstadosCodigosModernizacionEnum validarRUTDIAN(Long idSolicitudCiudadano, ValidacionModernizacionOut validacionModernizacionOut, String tipoModernCodigo) throws ElementoNoEncontradoException {
        EstadosCodigosModernizacionEnum estado;

        String constante = iComConstanteService.consultarConstanteValor(ConstantesPmvc.GRUPO_PMVC_CON_CONSTANTE, "VALIDAR_RUT_DIAN");
        if (constante == null || "N".equals(constante)) {
            if (SubtiposProcesoPmvcEnum.DESINTF_REPOSC_RECON.getId().equals(tipoModernCodigo)) {
                estado = EstadosCodigosModernizacionEnum.DISPONIBILIDAD_PENDIENTE;
            } else {
                estado = EstadosCodigosModernizacionEnum.ACEPTADA;
            }
            return estado;
        }
        MensajeCargaOUT rtaValidarRut = iValidacionPmvcService.validarRutDian(idSolicitudCiudadano);
        if (rtaValidarRut == null || "Errada".equals(rtaValidarRut.getCodigoRespuesta()) || "HTTP 404 Not Found".equals(rtaValidarRut.getMensaje())) {
            estado = EstadosCodigosModernizacionEnum.PENDIENTE_VALIDAR_RUT;
        } else if (rtaValidarRut.isExitoso()) {
            if (SubtiposProcesoPmvcEnum.DESINTF_REPOSC_RECON.getId().equals(tipoModernCodigo)) {
                estado = EstadosCodigosModernizacionEnum.DISPONIBILIDAD_PENDIENTE;
            } else {
                estado = EstadosCodigosModernizacionEnum.ACEPTADA;
            }
        } else {
            estado = EstadosCodigosModernizacionEnum.RECHAZADA;
            validacionModernizacionOut.setMensaje(rtaValidarRut.getMensaje());
        }
        return estado;
    }
}
