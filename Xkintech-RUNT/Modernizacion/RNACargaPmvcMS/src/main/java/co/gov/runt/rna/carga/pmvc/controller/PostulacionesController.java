package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.pmvc.service.IPostulacionesService;
import co.gov.runt.rna.carga.validador.api.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.validador.api.dto.SolicitudPMVCOut;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Clase encargada de exponer servicios generales de postulaciones para modernizacion.
 *
 * @author Carlos tafur
 */
@RestController
@RequestMapping("/postulaciones")
@RequiredArgsConstructor
public class PostulacionesController {

  private final IPostulacionesService iPostulacionesService;

  /**
   * Metodo para consultar el número de solicitudes de postulación.
   *
   * @param consultaSolicitudPMVCIn datos para la postulacion
   * @return SolicitudPMVCOut
   */
  @PostMapping(path = "/validarPostulacionActiva", produces = MediaType.APPLICATION_JSON_VALUE)
  public SolicitudPMVCOut validarPostulacionActiva(
      @RequestBody ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn) {
    return iPostulacionesService.validarPostulacionActiva(consultaSolicitudPMVCIn);
  }
}
