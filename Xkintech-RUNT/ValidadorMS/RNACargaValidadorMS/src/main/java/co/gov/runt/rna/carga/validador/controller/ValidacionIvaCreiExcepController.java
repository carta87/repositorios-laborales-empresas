package co.gov.runt.rna.carga.validador.controller;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.validador.service.IValidacionCargaExceptuadaService;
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
@RequestMapping("validaCargaExceptuada")
@RequiredArgsConstructor
public class ValidacionIvaCreiExcepController {

  private final IValidacionCargaExceptuadaService iValidacionCargaExceptuadaService;

  /**
   * CUR01362-Validar existencia otras solicitudes IVA CREI Carga Exceptuada
   *
   * @param idSolicitud Número de solicitud
   * @return Información sobre la validación ejecutada
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarOtrasSolicitudesCargExc", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarOtrasSolicitudesCargExc(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return iValidacionCargaExceptuadaService.validarOtrasSolicitudesCargExc(idSolicitud);
  }

  /**
   * CUR01355-Validar clase y carrocería del vehículo carga exceptuada
   *
   * @param idSolicitud Número de solicitud
   * @return Información sobre la validación ejecutada
   */
  @GetMapping(path = "/validarClaseCarroceria", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarClaseCarroceria(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return iValidacionCargaExceptuadaService.validarClaseCarroceria(idSolicitud);
  }

  /**
   * CUR01353-Validar estado vehículo carga exceptuada
   *
   * @param idSolicitud Número de solicitud
   * @return Información sobre la validación ejecutada
   */
  @GetMapping(path = "/validarEstadoCargExc", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarEstadoCargExc(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    return iValidacionCargaExceptuadaService.validarEstadoCargExc(idSolicitud);
  }

  /**
   * CUR01354-Validar modalidad de transporte
   *
   * @param idSolicitud Número de solicitud
   * @return Información sobre la validación ejecutada
   */
  @GetMapping(path = "/validarModalidadCargExc", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarModalidadCargExc(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    return iValidacionCargaExceptuadaService.validarModalidadCargExc(idSolicitud);
  }
}
