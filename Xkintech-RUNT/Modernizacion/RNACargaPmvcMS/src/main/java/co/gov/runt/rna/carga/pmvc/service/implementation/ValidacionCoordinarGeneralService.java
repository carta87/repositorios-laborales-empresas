package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudModernizacionEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.pmvc.dto.ValidacionModernizacionOut;
import co.gov.runt.rna.carga.pmvc.library.jpa.repository.SolicitudModernizacionRepository;
import co.gov.runt.rna.carga.pmvc.library.service.INotificacionModernizacionService;
import co.gov.runt.rna.carga.pmvc.library.utilities.ConstantesPMVCLibrary;
import co.gov.runt.rna.carga.pmvc.service.*;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.enums.*;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudProcesoCiudadanoRepository;
import co.gov.runt.rna.carga.utilidades.service.IMensajesValidacionService;
import co.gov.runt.rna.carga.validador.api.dto.RespuestaValidacion;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.model.enums.CodigoRespuestaEnum;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.text.MessageFormat;
import java.util.List;
import java.util.Optional;

/**
 * Clase que implementa las funcionalidades de la interfaz IvalidacionCoordinarGeneralService
 *
 * @author Carlos Tafur
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ValidacionCoordinarGeneralService implements IvalidacionCoordinarGeneralService  {

    private final ICreiService iCreiService;
    private final InformacionUsuario informacionUsuario;
    private final IMensajesValidacionService iMensajesValidacionService;
    private final ICambioEstadoCoordinarService iCambioEstadoCoordinarService;
    private final ICambioEstadoSolicitudService iCambioEstadoSolicitudService;
    private final ICoordinarModernizacionService iCoordinarModernizacionService;
    private final SolicitudModernizacionRepository solicitudModernizacionRepository;
    private final INotificacionModernizacionService iNotificacionModernizacionService;
    private final SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;

    @Override
    public ValidacionModernizacionOut validacionesRegistroSolicitud(Long idSolicitudCiudadano, boolean esModificacion) throws ElementoNoEncontradoException, ErrorGeneralException {
        ValidacionModernizacionOut mensajeOut = new ValidacionModernizacionOut();
        mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.FALLIDO.toString());
        if (idSolicitudCiudadano == null || idSolicitudCiudadano == 0L) {
            mensajeOut.setExitoso(Boolean.FALSE);
            mensajeOut.setMensaje("Error al continuar el registro de la solicitud.");
            return mensajeOut;
        }
        SolicitudModernizacionEntity solicitudModernizacion = solicitudModernizacionRepository
                .consultarSolicitud(idSolicitudCiudadano);
        SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano = solicitudModernizacion.getSolicitudProcesoCiudadano();
        informacionUsuario.setIdTransaccion(
                solicitudProcesoCiudadano.getId() == null
                        ? null
                        : solicitudProcesoCiudadano.getId().toString());
        log.info("comienzo de ejecutarCoordinarSegunTipoProceso con los siguientes datos: solicitud proceso cuiddano " +
                solicitudModernizacion.getSmodercargId().intValue() + "es modificacion " + esModificacion +
                " id de solicitud modernizacion " +solicitudModernizacion.getSmodercargId().intValue());
        EstadosCodigoDescripcionPmvcEnum estadoNuevo = null;

        if (!ejecutarCoordinarSegunTipoProceso(
                solicitudProcesoCiudadano, mensajeOut, esModificacion, solicitudModernizacion)
                .isExitoso()) {
            return validarIsExitoso(mensajeOut);
        } else {
            estadoNuevo = (EstadosCodigoDescripcionPmvcEnum) mensajeOut.getContenido();
        }

        iCambioEstadoCoordinarService.cambiarEstadoCoordinar(solicitudProcesoCiudadano, estadoNuevo, idSolicitudCiudadano,
                solicitudModernizacion, mensajeOut, esModificacion);
        return mensajeOut;
    }

    private ValidacionModernizacionOut ejecutarCoordinarSegunTipoProceso(
            SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano,
            ValidacionModernizacionOut mensajeOut,
            boolean esModificacion,
            SolicitudModernizacionEntity solicitudModernizacion)
            throws ElementoNoEncontradoException, ErrorGeneralException {
        List<RespuestaValidacion> listaValidaciones =
                iCoordinarModernizacionService.coordinarValidacionesTransversales(
                        solicitudProcesoCiudadano.getId());
        if (!procesarRespuestasValidador(
                solicitudProcesoCiudadano.getId(),
                listaValidaciones,
                mensajeOut)
                .isExitoso()) {
            return mensajeOut;
        }

        String tipoModernizacion = solicitudProcesoCiudadano.getSubTipoProceso().getCodigo();
        mensajeOut.setValidacionIvaCrei(null);

        if (SubtiposProcesoPmvcEnum.RECON_ECO_CON_TRM_SOAT.getId().equals(tipoModernizacion)
                && !getValidacioReconEcoConTrmSoat(solicitudProcesoCiudadano, mensajeOut).isExitoso()) {
            return mensajeOut;
        } else if (SubtiposProcesoPmvcEnum.DESINTF_REPOSC_RECON.getId().equals(tipoModernizacion)
                && !getValidacionDesintfReposcRecon(
                solicitudProcesoCiudadano, mensajeOut, esModificacion, solicitudModernizacion)
                .isExitoso()) {
            return mensajeOut;
        } else if (SubtiposProcesoPmvcEnum.RECON_ECO_SIN_TRM_SOAT.getId().equals(tipoModernizacion)
                && !getValidacioReconEcoSinTrmSoat(solicitudProcesoCiudadano, mensajeOut).isExitoso()) {
            return mensajeOut;
        } else if (SubtiposProcesoPmvcEnum.DESINTF_REPO.getId().equals(tipoModernizacion)
                && !getValidacionDesintfRepo(
                solicitudProcesoCiudadano, mensajeOut, solicitudModernizacion, esModificacion)
                .isExitoso()) {
            return mensajeOut;
        } else if (SubtiposProcesoPmvcEnum.DESINTF_DESTR_PERD_ACC.getId().equals(tipoModernizacion)
                && !getValidacioDesintfDestrPerAcc(solicitudProcesoCiudadano, mensajeOut).isExitoso()) {
            return mensajeOut;
        } else if (SubtiposProcesoPmvcEnum.DESINTF_DESTR_PERD.getId().equals(tipoModernizacion)
                && !getValidacioDesintfDestrPer(solicitudProcesoCiudadano, mensajeOut).isExitoso()) {
            log.info("valor de tipoModernizacion " + tipoModernizacion);
            return mensajeOut;
        } else if (SubtiposProcesoPmvcEnum.REPO_HURTO.getId().equals(tipoModernizacion)
                && !getValidacioRepocionHurto(solicitudProcesoCiudadano, mensajeOut, solicitudModernizacion)
               .isExitoso()) {
            return mensajeOut;
        }
        mensajeOut.setContenido(mensajeOut.getContenido());
        return mensajeOut;
    }

    private ValidacionModernizacionOut validarIsExitoso(ValidacionModernizacionOut mensajeOut) {
        mensajeOut.setExitoso(mensajeOut.getCodigoRespuesta() != null &&
                CodigoRespuestaEnum.EXITOSO.toString().equals(mensajeOut.getCodigoRespuesta())
                ? Boolean.TRUE : Boolean.FALSE);
        return mensajeOut;
    }

    private ValidacionModernizacionOut getValidacioReconEcoConTrmSoat(
            SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano,
            ValidacionModernizacionOut mensajeOut)
            throws ErrorGeneralException, ElementoNoEncontradoException {
        // validacion de subTipo RECON_ECO_CON_TRM_SOAT = Reconocimiento económico de
        // vehículos
        // operativos por desintegración física total sin fines de reposición
        List<RespuestaValidacion> listaValidaciones = iCoordinarModernizacionService.coordinarValRecEcoConRTMSOAT(
                solicitudProcesoCiudadano.getId());
        if (!procesarRespuestasValidador(
                solicitudProcesoCiudadano.getId(),
                listaValidaciones,
                mensajeOut)
                .isExitoso()) {
            return mensajeOut;
        }
        EstadosCodigoDescripcionPmvcEnum estadoNuevo = EstadosCodigoDescripcionPmvcEnum.DISPONIBILIDAD_PENDIENTE;
        mensajeOut.setContenido(estadoNuevo);
        return mensajeOut;
    }

    private ValidacionModernizacionOut getValidacionDesintfReposcRecon(
            SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadanoEntity,
            ValidacionModernizacionOut mensajeOutModernizacion,
            boolean esModificacion,
            SolicitudModernizacionEntity solicitudModernizacionEntity)
            throws ErrorGeneralException, ElementoNoEncontradoException {
        // validacion de subTipo DESINTF_REPOSC_RECON = Reconocimiento económico de
        // vehículos
        // operativos por desintegración física total con fines de reposición
        List<RespuestaValidacion> listaValidacion = iCoordinarModernizacionService
                .coordinarValRepoReco(solicitudProcesoCiudadanoEntity.getId());
        if (!procesarRespuestasValidador(
                solicitudProcesoCiudadanoEntity.getId(),
                listaValidacion,
                mensajeOutModernizacion)
                .isExitoso()) { // Controlar salida de metodo
            return mensajeOutModernizacion;
        }
        EstadosCodigoDescripcionPmvcEnum estadoNuevo = EstadosCodigoDescripcionPmvcEnum.DISPONIBILIDAD_PENDIENTE;
        if (iCreiService.validarFechaActivacionCrei() && !esModificacion) {
            listaValidacion = iCoordinarModernizacionService.coordinarValCreiCarga(solicitudProcesoCiudadanoEntity.getId());
            if (procesarRespuestasValidadorCrei(solicitudProcesoCiudadanoEntity.getId(), listaValidacion)) {
                solicitudModernizacionEntity.setIdMarcaCrei(ConstantesPMVCLibrary.MARCA_CREI);
                mensajeOutModernizacion.setValidacionIvaCrei(
                        CodigosValidacionIvaCreiEnum.VALIDACION_IVA_CREI_OK.getCodigo());
                mensajeOutModernizacion.setMensaje(
                        MessageFormat.format(
                                iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_REGSOLI_ACEPTADO_CREI),
                                solicitudProcesoCiudadanoEntity.getId().toString(),
                                estadoNuevo.getDescripcion()));
            } else {
                mensajeOutModernizacion.setValidacionIvaCrei(
                        CodigosValidacionIvaCreiEnum.VALIDACION_IVA_CREI_ERROR.getCodigo());
            }
            mensajeOutModernizacion.setExitoso(Boolean.FALSE); // Controlar salida de metodo
            mensajeOutModernizacion.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
            return mensajeOutModernizacion;
        }
        mensajeOutModernizacion.setContenido(estadoNuevo);
        return mensajeOutModernizacion;
    }

    private ValidacionModernizacionOut getValidacioReconEcoSinTrmSoat(
            SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano,
            ValidacionModernizacionOut mensajeOut)
            throws ErrorGeneralException, ElementoNoEncontradoException {
        // validacion de subTipo de RECON_ECO_SIN_TRM_SOAT = Reconocimiento económico de
        // vehículos no
        // operativos por desintegración física total sin fines de reposición
        List<RespuestaValidacion> listaValidaciones = iCoordinarModernizacionService.coordinarValRecEcoSinRTMSOAT(
                solicitudProcesoCiudadano.getId());
        if (!procesarRespuestasValidador(
                solicitudProcesoCiudadano.getId(),
                listaValidaciones,
                mensajeOut)
                .isExitoso()) {
            return mensajeOut;
        }
        EstadosCodigoDescripcionPmvcEnum estadoNuevo = EstadosCodigoDescripcionPmvcEnum.DISPONIBILIDAD_PENDIENTE;
        mensajeOut.setContenido(estadoNuevo);
        return mensajeOut;
    }

    private ValidacionModernizacionOut getValidacionDesintfRepo(
            SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano,
            ValidacionModernizacionOut mensajeOut,
            SolicitudModernizacionEntity solicitudModernizacionEntity,
            boolean esModificacion)
            throws ErrorGeneralException, ElementoNoEncontradoException {
        // validacion de subTipo de proceso DESINTF_REPO = Desintegración física total
        // con fines de
        // reposición
        List<RespuestaValidacion> listaValidaciones = iCoordinarModernizacionService.coordinarValFinesReposicion(
                solicitudProcesoCiudadano.getId());
        if (!procesarRespuestasValidador(
                solicitudProcesoCiudadano.getId(),
                listaValidaciones,
                mensajeOut)
                .isExitoso()) { // Controlar salida de metodo
            return mensajeOut;
        }
        EstadosCodigoDescripcionPmvcEnum estadoNuevo = EstadosCodigoDescripcionPmvcEnum.ACEPTADA;
        if (iCreiService.validarFechaActivacionCrei() && !esModificacion) {
            listaValidaciones = iCoordinarModernizacionService.coordinarValCreiCarga(solicitudProcesoCiudadano.getId());
            if (procesarRespuestasValidadorCrei(solicitudProcesoCiudadano.getId(), listaValidaciones)) {
                solicitudModernizacionEntity.setIdMarcaCrei(ConstantesPMVCLibrary.MARCA_CREI);
                mensajeOut.setValidacionIvaCrei(
                        CodigosValidacionIvaCreiEnum.VALIDACION_IVA_CREI_OK.getCodigo());
                mensajeOut.setMensaje(
                        MessageFormat.format(
                                iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_REGSOLI_ACEPTADO_CREI),
                                solicitudProcesoCiudadano.getId().toString(),
                                estadoNuevo.getDescripcion()));
            } else {
                mensajeOut.setValidacionIvaCrei(
                        CodigosValidacionIvaCreiEnum.VALIDACION_IVA_CREI_ERROR.getCodigo());
            }
            mensajeOut.setExitoso(Boolean.FALSE); // Controlar salida de metodo
            mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());
            return mensajeOut;
        }
        mensajeOut.setContenido(estadoNuevo);
        return mensajeOut;
    }

    private ValidacionModernizacionOut getValidacioDesintfDestrPerAcc(
            SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano,
            ValidacionModernizacionOut mensajeOut)
            throws ErrorGeneralException, ElementoNoEncontradoException {
        // validacion de subTipo DESINTF_DESTR_PERD_ACC = Reposición por pérdida o
        // destrucción total en
        // accidente transito
        List<RespuestaValidacion> listaValidaciones = iCoordinarModernizacionService
                .coordinarDestrucTotalRepo(solicitudProcesoCiudadano.getId());
        if (!procesarRespuestasValidador(
                solicitudProcesoCiudadano.getId(),
                listaValidaciones,
                mensajeOut)
                .isExitoso()) {
            return mensajeOut;
        }
        EstadosCodigoDescripcionPmvcEnum estadoNuevo = EstadosCodigoDescripcionPmvcEnum.ACEPTADA;
        mensajeOut.setContenido(estadoNuevo);
        return mensajeOut;
    }

    private ValidacionModernizacionOut getValidacioDesintfDestrPer(
            SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano,
            ValidacionModernizacionOut mensajeOut)
            throws ErrorGeneralException, ElementoNoEncontradoException {
        // validacion de subTipo DESINTF_DESTR_PERD = Reposición por pérdida o
        // destrucción total por
        // caso fortuito o fuerza mayor
        List<RespuestaValidacion> listaValidaciones = iCoordinarModernizacionService.coordinarValDestrucTotalOPerd(
                solicitudProcesoCiudadano.getId());
        if (!procesarRespuestasValidador(
                solicitudProcesoCiudadano.getId(),
                listaValidaciones,
                mensajeOut)
                .isExitoso()) {
            return mensajeOut;
        }
        EstadosCodigoDescripcionPmvcEnum estadoNuevo = EstadosCodigoDescripcionPmvcEnum.ACEPTADA;
        mensajeOut.setContenido(estadoNuevo);
        return mensajeOut;
    }

    private ValidacionModernizacionOut getValidacioRepocionHurto(
            SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano,
            ValidacionModernizacionOut mensajeOut,
            SolicitudModernizacionEntity solicitudModernizacion)
            throws ErrorGeneralException, ElementoNoEncontradoException {
        // validacion de subTipo REPO_HURTO = Reposición de vehículo por Hurto
        String nuevaFecha = FechaUtilidad.convertirDateToStringDos(solicitudModernizacion.getFechaHechos());
        List<RespuestaValidacion> listaValidaciones = iCoordinarModernizacionService.coordinarValRepoHurto(
                solicitudProcesoCiudadano.getId(), nuevaFecha);
        if (!procesarRespuestasValidador(
                solicitudProcesoCiudadano.getId(),
                listaValidaciones,
                mensajeOut)
                .isExitoso()) {
            return mensajeOut;
        }
        EstadosCodigoDescripcionPmvcEnum estadoNuevo = EstadosCodigoDescripcionPmvcEnum.ACEPTADA;
        mensajeOut.setContenido(estadoNuevo);
        return mensajeOut;
    }

    private MensajeCargaOUT procesarRespuestasValidador(
            Long idSolicitud,
            List<RespuestaValidacion> respuestaValidacions,
            MensajeCargaOUT mensajeOut)
            throws ElementoNoEncontradoException, ErrorGeneralException {
        // se encarga de procesar las validaciones de los coordinar. SI
        // falla hace cambio de estado y envia notificación de correo electronico
        mensajeOut.setExitoso(Boolean.TRUE);
        StringBuilder validaciones = new StringBuilder();
        validaciones.append("<br><ul>");
        if (respuestaValidacions != null && !respuestaValidacions.isEmpty()) {
            for (RespuestaValidacion respuestaValidacion : respuestaValidacions) {
                if (!respuestaValidacion.getRespuestaValidacionApiCLient().isExitoso()) {
                    validaciones
                            .append("<li>")
                            .append(
                                    respuestaValidacion.getRespuestaValidacionApiCLient().getMensaje())
                            .append("</li>");
                    mensajeOut.setExitoso(Boolean.FALSE);
                }
            }
        }
        validaciones.append("</ul><br>");
        if (!mensajeOut.isExitoso()) {
            validacionFallidaCoordinar(idSolicitud, mensajeOut, validaciones);
        }
        return mensajeOut;
    }

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void validacionFallidaCoordinar(Long idSolicitud, MensajeCargaOUT mensajeOut, StringBuilder validaciones) throws ElementoNoEncontradoException, ErrorGeneralException {
        String mensaje;
        mensaje = MessageFormat.format(
                iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_REGSOLI_RECHAZADO),
                validaciones.toString());
        mensajeOut.setMensaje(mensaje);
        mensajeOut.setExitoso(Boolean.FALSE);
        mensajeOut.setCodigoResultado(CodigoRespuestaEnum.FALLIDO.toString());

        iCambioEstadoSolicitudService.cambiarEstadoSolicitud(
                idSolicitud, EstadosSolicitudPmvcEnum.RECHAZADA.getCodigo(), mensaje);

        Optional<SolicitudProcesoCiudadanoEntity> solicitudProcesoCiudadano = solicitudProcesoCiudadanoRepository
                .findById(idSolicitud);
        if (solicitudProcesoCiudadano.isPresent()) {
            solicitudProcesoCiudadano
                    .get()
                    .setEstado(EstadoSolicitudCiudadanoEnum.TERMINADO.getCodigo());
            solicitudProcesoCiudadanoRepository.save(solicitudProcesoCiudadano.get());
            iNotificacionModernizacionService.enviarCorreoNotificacion(idSolicitud, null);
        }
    }

    private boolean procesarRespuestasValidadorCrei(
            Long idSolicitud, List<RespuestaValidacion> respuestaValidacions) {
        // Se crea nuevo procesador de respuestas del validador debido a que si la
        // solicitud
        // no permite acceder al proceso crei continue sin bloquear dicha solicitud.
        log.info("procesarRespuestasValidador. {}", idSolicitud);
        boolean valido = true;
        if (respuestaValidacions != null && !respuestaValidacions.isEmpty()) {
            for (RespuestaValidacion respuestaValidacion : respuestaValidacions) {
                if (!respuestaValidacion.getRespuestaValidacionApiCLient().isExitoso()) {
                    valido = false;
                }
            }
        }
        return valido;
    }
}
