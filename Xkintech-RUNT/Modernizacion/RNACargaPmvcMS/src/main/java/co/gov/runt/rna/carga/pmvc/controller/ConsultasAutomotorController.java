package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.automotor.dto.api.Automotor;
import co.gov.runt.rna.carga.automotor.service.IAutomotorService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Clase donde se implementan servicios REST para la gestión de automotor.
 *
 * @author Carlos Tafur.
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("serviciosAutomotor")
public class ConsultasAutomotorController {

  private final IAutomotorService iAutomotorService;

  /**
   * Servicio que obtiene una entidad de un vehículo por su placa.
   *
   * @param placa numero de placa.
   * @return datos del automotor.
   */
  @GetMapping(path = "/infoVehiculo" , produces = MediaType.APPLICATION_JSON_VALUE)
  public Automotor getByPlaca(@RequestParam("placa") String placa) throws ElementoNoEncontradoException {
    return iAutomotorService.obtenerInformacionVehiculo(placa);
  }
}
