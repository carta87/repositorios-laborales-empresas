package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.entidades.jpa.entity.LogValidaEntity;
import co.gov.runt.rna.carga.pmvc.library.dto.MotivoRechazoDTO;
import co.gov.runt.rna.carga.pmvc.library.mapper.LogValidacionMapper;
import co.gov.runt.rna.carga.utilidades.service.ILogValidacionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador para los servicios de log validacion
 *
 * @author David Pinillos
 */
@RestController
@RequestMapping("/log")
@RequiredArgsConstructor
public class LogValidacionController {

  private final LogValidacionMapper logValidacionMapper;
  private final ILogValidacionService iLogValidacionService;

  /**
   * Consultar los motivos de rechazo de una solicitud por su id
   *
   * @param idSolicitud de la solicitud a consultar
   * @return motivos de rechazo
   */
  @GetMapping(path = "/logDetalleRUNT/{idSolicitud}", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<MotivoRechazoDTO> obtenerMotivosRechazo(
      @PathVariable("idSolicitud") Long idSolicitud) {
    List<LogValidaEntity> logValidaEntities =
        iLogValidacionService.obtenerMotivosRechazo(idSolicitud);
    return logValidacionMapper.motivoRechazoToDto(logValidaEntities);
  }
}
