package co.gov.runt.rna.carga.validador.controller;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.service.IValidacionNormalizacionService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * Clase donde se implementan servicios REST para la gestión de validaciones transversales
 *
 * @since 1.0.0
 * @author Deisy Diaz
 */
@RestController
@RequestMapping("validacion")
@RequiredArgsConstructor
public class ValidacionNormalizacionController {

  private final IValidacionNormalizacionService validacionService;

  /**
   * CUR01141-Validar registro del vehículo
   *
   * @param solicitud identificador de la solicitud
   * @return MensajeCargaOUT mensaje con respuesta de la validacion
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarRegistroVehiculo", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarRegistroVehiculo(@RequestParam("idSolicitud") Long solicitud)
      throws ErrorGeneralException {
    return validacionService.validarRegistroVehiculo(solicitud);
  }

  /**
   * CUR01143-Validar tipo de servicio del vehículo
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT mensaje con respuesta de la validacion
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarTipoServicioVehiculo", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarTipoServicioVehiculo(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return validacionService.validarTipoServicioVehiculo(idSolicitud);
  }

  /**
   * CUR0617-Validar fecha de matrícula para normalización.
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT mensaje con respuesta de la validacion
   */
  @GetMapping(path = "/validarFechaMatriculaVehiculo", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarFechaMatriculaVehiculo(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return validacionService.validarFechaMatriculaVehiculo(idSolicitud);
  }

  /**
   * CUR0642-Validar que el vehículo NO haya sido objeto de reposición
   *
   * @param nroPlaca
   * @param idSolicitud
   * @return MensajeOut
   */
  @GetMapping(path = "/validarNoReposicion", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarNoReposicion(
      @RequestParam("nroPlaca") String nroPlaca, @RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return validacionService.validarNoReposicion(nroPlaca, idSolicitud);
  }

  /**
   * CUR01176-Valida si el vehiculo es apto para normalizacion CCR
   *
   * @param nroPlaca numero de placa automotor
   * @param idSolicitud identificador del solicitud
   * @return MensajeOut
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarPlacasCCR", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarNormalizacionCCR(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("nroPlaca") String nroPlaca)
      throws ErrorGeneralException {
    return validacionService.validarNormalizacionCCR(nroPlaca, idSolicitud);
  }

  /**
   * CUR01144-Validar vehículos mal matriculados
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeOut
   */
  @GetMapping(path = "/validarVehiMalMatriculado", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarVehiculoMalMatriculados(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return validacionService.validarVehiculoMalMatriculados(idSolicitud);
  }

  /**
   * CUR0622-Validar vehículo con normalizaciones duplicadas
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeOut
   */
  @GetMapping(path = "/validarSolicitudDuplicada", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarSolicitudDuplicada(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return validacionService.validarSolicitudDuplicada(idSolicitud);
  }

  /**
   * CUR0695-Validar estado propietarios
   *
   * @param idSolicitud identificador de la solicitud
   * @param nroPlaca Numero de placa
   * @return MensajeOut
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validar/validarPropietarios", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarPropietarios(
      @RequestParam("nroPlaca") String nroPlaca, @RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return validacionService.validarPropietarios(nroPlaca, idSolicitud);
  }

  /**
   * CUR01177-Validar vehículo en proceso de modernización
   *
   * @param idSolicitud identificador de la solicitud
   * @param placa Placa del vehículo a validar
   * @return MensajeOut
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarProcModernizacionActivo", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarProcNormalizacionActivo(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("nroPlaca") String placa)
      throws ErrorGeneralException {
    return validacionService.validarProcModernizacionActivo(placa, idSolicitud);
  }

  /**
   * CUR01221 Validar proceso registro inicial
   *
   * @param nroPlaca numero de placa
   * @param idSolicitud idSolicitud
   * @return MensajeOut
   * @throws ErrorGeneralException Información en caso de error
   * @throws ElementoNoEncontradoException en caso de no encontrar automotor por placa
   */
  @GetMapping(path = "/validarRegInicial", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarRegInicial(
      @RequestParam("nroPlaca") String nroPlaca, @RequestParam("idSolicitud") Long idSolicitud)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    return validacionService.validarRegInicial(nroPlaca, idSolicitud);
  }

  /**
   * CUR00340-Validar existencia de la capacidad de carga
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT con respuesta de la validación
   */
  @GetMapping(path = "/validarCapacidadCarga", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarCapacidadCarga(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return validacionService.validarCapacidadCarga(idSolicitud);
  }
}
