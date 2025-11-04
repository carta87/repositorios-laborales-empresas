package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.pmvc.service.IPostulacionesService;
import co.gov.runt.rna.carga.validador.api.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.validador.api.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.validador.api.service.IValidacionPmvcService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Clase que implementa las funcionalidades de la interfaz IPostulacionesService
 *
 * @author Carlos Tafur
 */
@Service
@RequiredArgsConstructor
public class PostulacionesService implements IPostulacionesService {

  private final IValidacionPmvcService iValidacionPmvcService;

  @Override
  public SolicitudPMVCOut validarPostulacionActiva(
      ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn) {
    return iValidacionPmvcService.validarPostulacionActiva(consultaSolicitudPMVCIn);
  }
}
