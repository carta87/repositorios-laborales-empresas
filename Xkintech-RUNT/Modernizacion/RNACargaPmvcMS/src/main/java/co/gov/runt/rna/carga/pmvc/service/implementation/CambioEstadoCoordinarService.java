package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudModernizacionEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.pmvc.dto.LogProcesoDTO;
import co.gov.runt.rna.carga.pmvc.dto.ValidacionModernizacionOut;
import co.gov.runt.rna.carga.pmvc.library.utilities.ConstantesPMVCLibrary;
import co.gov.runt.rna.carga.pmvc.service.ICambioEstadoCoordinarService;
import co.gov.runt.rna.carga.pmvc.service.ICambioEstadoSolicitudService;
import co.gov.runt.rna.carga.pmvc.service.IOpcionFinRegistroPmvcService;
import co.gov.runt.rna.carga.pmvc.service.ISolicitudModernizacionService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.enums.EstadosCodigoDescripcionPmvcEnum;
import co.gov.runt.rna.carga.utilidades.service.IMensajesValidacionService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.model.enums.CodigoRespuestaEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CambioEstadoCoordinarService implements ICambioEstadoCoordinarService {

    private final IMensajesValidacionService iMensajesValidacionService;
    private final ICambioEstadoSolicitudService iCambioEstadoSolicitudService;
    private final IOpcionFinRegistroPmvcService iOpcionFinRegistroPmvcService;
    private final ISolicitudModernizacionService iSolicitudModernizacionService;

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public ValidacionModernizacionOut cambiarEstadoCoordinar(SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano, EstadosCodigoDescripcionPmvcEnum estadoNuevo, Long idSolicitudCiudadano,
          SolicitudModernizacionEntity solicitudModernizacion, ValidacionModernizacionOut mensajeOut, boolean esModificacion) throws ElementoNoEncontradoException {
        try {

            if (esModificacion) {
                List<LogProcesoDTO> listaProcesos = obtenerLogProcesos(idSolicitudCiudadano);
                String estadoAnterior = listaProcesos.get(0).getEstado();
                log.info("El estado Anterior "  + estadoAnterior + "para hacer el cambio de estado");
                if (estadoAnterior.equals(EstadosCodigoDescripcionPmvcEnum.ACEPTADA.getDescripcion())) {
                    estadoNuevo = EstadosCodigoDescripcionPmvcEnum.ACEPTADA;
                } else if (estadoAnterior.equals(
                        EstadosCodigoDescripcionPmvcEnum.DISPONIBILIDAD_EXISTENTE.getDescripcion())) {
                    estadoNuevo = EstadosCodigoDescripcionPmvcEnum.DISPONIBILIDAD_EXISTENTE;
                } else {
                    log.info(
                            "El estado Anterior "
                                    + estadoAnterior
                                    + " no se puede obtener el codigo de la solicitud {}",
                            solicitudProcesoCiudadano.getId().toString());
                }
            }

            iCambioEstadoSolicitudService.cambiarEstadoSolicitud(
                    solicitudProcesoCiudadano.getId(),
                    estadoNuevo.getCodigoDescripcion(),
                    null);
            log.info("ejecucion del metodo opcionFinRegistroModern con el estado "+ estadoNuevo.getCodigoDescripcion());
            iOpcionFinRegistroPmvcService.opcionFinRegistroModern(
                    solicitudProcesoCiudadano, estadoNuevo.getCodigoDescripcion(), solicitudModernizacion);

            mensajeOut.setMensaje(
                    MessageFormat.format(
                            iMensajesValidacionService.consultar(ConstantesPmvc.PMVC_MJS_REGSOLI_ACEPTADO),
                            solicitudProcesoCiudadano.getId().toString(),
                            estadoNuevo.getDescripcion()));
            mensajeOut.setExitoso(Boolean.TRUE);
            mensajeOut.setCodigoRespuesta(CodigoRespuestaEnum.EXITOSO.toString());

        } catch (Exception exception) {
            mensajeOut.setMensaje(ConstantesPMVCLibrary.MJS_ERROR_CREAR_SOLICITUD);
            log.info("Error al registrar la solicitud MODERNIZACION Validaciones", exception);
            throw new ElementoNoEncontradoException(ConstantesPMVCLibrary.MJS_ERROR_CREAR_SOLICITUD);
        }
        return mensajeOut;
    }

    private List<LogProcesoDTO> obtenerLogProcesos(Long idSolicitud)
            throws ElementoNoEncontradoException {
        //informacion para ver historial de solicitudes de
        //modernizacion en mistramites
        List<LogProcesoDTO> historial = iSolicitudModernizacionService.obtenerHistorialSolicitud(idSolicitud);
        if (historial == null) {
            return new ArrayList<>();
        }
        for (int i = historial.size() - 1; i >= 0; i--) {
            if (historial.get(i).getEstado().equals(" ") || historial.get(i).getEstado().isEmpty()) {
                historial.remove(i);
            }
        }
        return historial;
    }
}
