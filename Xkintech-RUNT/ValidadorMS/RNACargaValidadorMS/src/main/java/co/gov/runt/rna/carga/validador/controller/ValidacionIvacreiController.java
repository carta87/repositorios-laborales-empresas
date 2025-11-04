package co.gov.runt.rna.carga.validador.controller;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.service.IValidacionIvacreiService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Controlador de validaciones IVACREI */
@RestController
@RequestMapping("validacion")
@RequiredArgsConstructor
public class ValidacionIvacreiController {

  private final IValidacionIvacreiService iValidacionIvacreiService;

  /**
   * CUR01308-Validar propiedad del vehiculo
   *
   * @param idSolicitud Número de solicitud
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarPropietarios", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarPropietarios(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return iValidacionIvacreiService.validarPropietarios(idSolicitud);
  }

  /**
   * Validacion para determinar si existe una postulacion crei exclusion en estado APROBADO NO
   * UTILIZADO para la placa asosiciada a la soliditud ivacrei
   *
   * @param idSolicitud Número de solicitud
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validaCreiExclusion", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarExclusionIvaCrei(@RequestParam("solicitud") Long idSolicitud) {
    return iValidacionIvacreiService.validarPostulacionIvacrei(idSolicitud);
  }

  /**
   * CUR01307-Validar estado vehiculo
   *
   * @param idSolicitud Número de solicitud
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarEstadoVehiculo", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarEstadoVehiculo(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return iValidacionIvacreiService.validarEstadoVehiculo(idSolicitud);
  }

  /**
   * CUR01315 - Servicio para validar la TO del vehículo de la solicitud
   *
   * @param idSolicitud identificador de la solicitud ciudadana
   * @return MensajeCargaOUT
   */
  @GetMapping(path = "/validarTO", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarTO(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return iValidacionIvacreiService.validarTO(idSolicitud);
  }

  /**
   * CUR01309 - Servicio para validar el tipo de servicio del vehículo de la solicitud Servicio para
   * validar el tipo de servicio del vehículo de la solicitud
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   */
  @GetMapping(path = "/validarTipoServicioIvaCrei", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarTipoServicio(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return iValidacionIvacreiService.validarTipoServicio(idSolicitud);
  }

  /**
   * CUR01312 - Validar el numero maximo de vehiculos en los propietarios del vehiculo de la
   * solicitud
   *
   * @param idSolicitud identificador solicitud ciudadana
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarMaxVehiculosIvacrei", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarMaxVehiculos(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return iValidacionIvacreiService.validarMaxVehiculos(idSolicitud);
  }

  /**
   * CUR01310 - Servicio para validar la modalidad del vehículo de la solicitud
   *
   * @param idSolicitud identificador solicitud
   * @return MensajeCargaOUT
   */
  @GetMapping(path = "/validarModalidad", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarModalidad(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return iValidacionIvacreiService.validarModalidad(idSolicitud);
  }

  /**
   * CUR01311 - Servicio para validar la clase y grupo del vehículo de la solicitud
   *
   * @param idSolicitud identificador solicitud
   * @return MensajeCargaOUT
   */
  @GetMapping(path = "/validarClaseGrupo", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarClaseGrupo(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return iValidacionIvacreiService.validarClaseGrupo(idSolicitud);
  }

  /**
   * CUR01313-Validar número máximo beneficios CREI pasajero Servicio para validar el número maximo
   * de beneficios en los propietarios del vehículo de la solicitud
   *
   * @param idSolicitud identificador solicitud
   * @return MensajeCargaOUT
   */
  @GetMapping(path = "/validarMaxBeneficios", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarMaxBeneficios(@RequestParam("idSolicitud") Long idSolicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    return iValidacionIvacreiService.validarMaxBeneficios(idSolicitud);
  }

  /**
   * CUR01338-Validar num máx vehiculos CREI pasajeros Matricula Cancelada
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   */
  @GetMapping(path = "/validarMaxVehiculosPasajeros", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarMaxVehiculosPasajeros(@RequestParam("idSolicitud") Long idSolicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    return iValidacionIvacreiService.validarMaxVehiculosCreiPasajerosMatriculaCancelada(
        idSolicitud);
  }

  /**
   * CUR01339-Validar estado del veh�culo matricula cancelada
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   */
  @GetMapping(path = "/validarPlacaCancelada", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarEstadoVehiculoMatriculaCancelada(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return iValidacionIvacreiService.validarEstadoVehiculoMatriculaCancelada(idSolicitud);
  }

  /**
   * CUR01283-Validar existencia otras solicitudes IVA CREI exención Servicio para validar la
   * existencia otras solicitudes de IVA CREI del vehiculo de la solicitud
   *
   * @param idSolicitud id de la Solicitud
   * @return Información sobre la validación ejecutada
   */
  @GetMapping(path = "validarOtrasSolicitudes", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarOtrasSolicitudes(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return iValidacionIvacreiService.validarOtrasSolicitudes(idSolicitud);
  }

/**
 * CUR01314-Validar RUT ante DIAN
 *
 * @param idSolicitud id de la Solicitud
 * @return Información sobre la validación ejecutada
 */
  @GetMapping(path = "/validaRutDian", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validaPersonaDian(@RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException, ElementoNoEncontradoException {
    return iValidacionIvacreiService.validarRutDian(idSolicitud);
  }
}
