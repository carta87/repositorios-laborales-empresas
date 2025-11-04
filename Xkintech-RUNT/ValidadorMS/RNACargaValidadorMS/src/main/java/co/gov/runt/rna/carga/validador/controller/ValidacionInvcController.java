package co.gov.runt.rna.carga.validador.controller;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.service.IValidacionInvcService;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("validacion")
@RequiredArgsConstructor
public class ValidacionInvcController {

  private final IValidacionInvcService validacionService;

  /**
   * CUR01246-Validar tipo de servicio para INVC
   *
   * @param idSolicitud identificador de la solicitud
   * @param vin Numero de vin
   * @return MensajeOut
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(
      path = "/invc/validarTipoServicioVehiculo",
      produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarTipoServicioVehiculoInvc(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("vin") String vin)
      throws ErrorGeneralException {
    return validacionService.validarTipoServicioVehiculo(idSolicitud, vin);
  }

  /**
   * CUR01250-Validar clases de vehículos y tipos de carrocerías para INVC
   *
   * @param idSolicitud
   * @param vin
   * @return
   */
  @GetMapping(path = "/validarClasesdeVehCarroceria", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarClasesdeVehCarroceria(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("vin") String vin)
      throws ErrorGeneralException {
    return validacionService.validarClasesdeVehCarroceria(idSolicitud, vin);
  }
}
