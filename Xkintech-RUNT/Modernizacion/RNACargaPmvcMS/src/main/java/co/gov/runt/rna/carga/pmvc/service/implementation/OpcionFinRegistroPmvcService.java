package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudModernizacionEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.pmvc.library.enums.CasosUsoPmvcEnum;
import co.gov.runt.rna.carga.pmvc.library.service.INotificacionModernizacionService;
import co.gov.runt.rna.carga.pmvc.service.IOpcionFinRegistroPmvcService;
import co.gov.runt.rna.carga.pmvc.service.ISolicitudModernizacionService;
import co.gov.runt.rna.carga.pmvc.service.ITrazabilidadService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.enums.EstadoSolicitudCiudadanoEnum;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudProcesoCiudadanoRepository;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import co.gov.runt.utilidades.model.enums.CodigoRespuestaEnum;
import co.gov.runt.utilidades.utilities.InformacionUsuario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.text.MessageFormat;

/**
 * Clase que implementa las funcionalidades de la interfaz IOpcionFinRegistroPmvcService
 *
 * @author Carlos Tafur.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OpcionFinRegistroPmvcService implements IOpcionFinRegistroPmvcService {

    private final InformacionUsuario informacionUsuario;
    private final ITrazabilidadService iTrazabilidadService;
    private final ISolicitudModernizacionService iSolicitudModernizacionService;
    private final INotificacionModernizacionService iNotificacionModernizacionService;
    private final SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void opcionFinRegistroModern(SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano, String codDesEstadoSolModernizacion, SolicitudModernizacionEntity solicitudModernizacion) throws ErrorGeneralException {

        if (solicitudProcesoCiudadano !=null && codDesEstadoSolModernizacion !=null && solicitudModernizacion !=null){
            solicitudProcesoCiudadano.setEstado(EstadoSolicitudCiudadanoEnum.EN_TRAMITE.getCodigo());
            solicitudProcesoCiudadanoRepository.save(solicitudProcesoCiudadano);
            log.info("Se realizo actualizacion de estado " +EstadoSolicitudCiudadanoEnum.EN_TRAMITE.getCodigo());
            iSolicitudModernizacionService.verificarDespostuladoNuevaSol(
                    solicitudProcesoCiudadano.getPlaca(), solicitudProcesoCiudadano.getId());
            try {
                iNotificacionModernizacionService.enviarCorreoNotificacion(
                        solicitudProcesoCiudadano.getId(), codDesEstadoSolModernizacion);
            } catch (Exception e) {
                log.info("Error al enviar la notificacion de correo electronico, error {}", e.getMessage());
            }
            registrarTrazasDeLogs(solicitudProcesoCiudadano, solicitudModernizacion);
            // FB->33 Fin
        }
    }

    private void registrarTrazasDeLogs(
            SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano,
            SolicitudModernizacionEntity solicitudModernizacion) {
        try {
            // FB->31 Guardar log de auditoria, se agrega extends a las entidades
            // FB->32 Log traza usaurio y traza negocio
            iTrazabilidadService.insertarTrazaNegocio(
                    solicitudProcesoCiudadano.getId().toString(),
                    ConstantesPmvc.TIPO_REGISTRO_PMVC,
                    solicitudModernizacion.getEstadoModernizacion().getEstadoNombre(),
                    ConstantesPmvc.MJS_LOG_NEGOCIO, ConstantesPmvc.ID_AUTORIDAD_TRANSITO);

            iTrazabilidadService.insertarTrazaUsuario(
                    CasosUsoPmvcEnum.CUR0571.toString(),
                    ConstantesPmvc.REGISTRO,
                    MessageFormat.format(
                            ConstantesPmvc.MSJ_LOG_USUARIO,
                            solicitudProcesoCiudadano.getId().toString(),
                            informacionUsuario.getTipoDocUsuario(),
                            informacionUsuario.getNumDocUsuario()), CodigoRespuestaEnum.EXITOSO);
        } catch (Exception e) {
            log.info("Error al registrar los logs LogTrazaNegocio - LogTrazaUsuario   {0}", e);
        }
    }
}
