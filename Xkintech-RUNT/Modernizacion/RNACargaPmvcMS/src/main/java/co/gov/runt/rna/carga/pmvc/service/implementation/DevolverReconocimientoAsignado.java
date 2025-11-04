package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudModernizacionEntity;
import co.gov.runt.rna.carga.pmvc.library.jpa.repository.SolicitudModernizacionRepository;
import co.gov.runt.rna.carga.pmvc.library.service.IDisponibilidadEconomicaService;
import co.gov.runt.rna.carga.pmvc.service.IDevolverReconocimientoAsignado;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Clase que implementa las funcionalidades de la interfaz IReconocimientoService
 *
 * @author Carlos Tafur
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DevolverReconocimientoAsignado implements IDevolverReconocimientoAsignado {

  private final IDisponibilidadEconomicaService iDisponibilidadEconomicaService;
  private final SolicitudModernizacionRepository solicitudModernizacionRepository;

  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public MensajeCargaOUT devolverReconocimientoAsignado(Long idSolicitud) {
    try {
      SolicitudModernizacionEntity elementoActualizado = null;
      SolicitudModernizacionEntity solicitud =
          solicitudModernizacionRepository.consultarSolicitud(idSolicitud);

      if (solicitud.getValorReconocimiento() != null && solicitud.getValorReconocimiento() > 0) {
        MensajeCargaOUT aut =
            iDisponibilidadEconomicaService.devolverDisponibilidadEconom(
                solicitud.getValorReconocimiento(), solicitud);
        if (aut.isExitoso()) {
          solicitud.setValorReconocimiento(0L);
          solicitud.setDisponPendNotificado((short) 0);
          elementoActualizado = solicitudModernizacionRepository.save(solicitud);
        }
      }
      return elementoActualizado != null
          ? new MensajeCargaOUT(Boolean.TRUE, null)
          : new MensajeCargaOUT(
              Boolean.FALSE, "No se pudo actualizar el valor del reconocimiento económico.");
    } catch (Exception e) {
      log.info("Error al actualizar el valor del reconocimiento económico.");
      return new MensajeCargaOUT(Boolean.FALSE, null);
    }
  }
}
