package co.gov.runt.rna.carga.validador.controller;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.utilidades.dto.ConsultaSolicitudPMVCIn;
import co.gov.runt.rna.carga.utilidades.dto.SolicitudPMVCOut;
import co.gov.runt.rna.carga.validador.service.IValidacionModernizacionService;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Clase donde se implementan servicios REST para la gestión de validaciones de modernizacion
 *
 * @since 1.0.0
 * @author Cindy Hernandez
 */
@RestController
@RequestMapping("validacion")
@RequiredArgsConstructor
public class ValidacionModernizacionController {

  private final IValidacionModernizacionService validacionModernizacionService;

  /**
   * CUR0573-Validar medidas cautelares registradas para el automotor seleccionado
   *
   * @param idSolicitud identificador de la solicitud
   * @param nroPlaca numero de placa del automotor
   * @return MensajeOut
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarLimitacionesPropiedad", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarMedidasCautelares(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("nroPlaca") String nroPlaca)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarMedidasCautelares(idSolicitud, nroPlaca);
  }

  /**
   * CUR0575-Validar gravámenes a la propiedad para PMVC
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @param nroPlaca Placa del vehículo a consultar.
   * @return Resultado de la validación.
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarGravamenes", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarGravamenes(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("nroPlaca") String nroPlaca)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarGravamenes(idSolicitud, nroPlaca);
  }

  /**
   * CUR0584-Validar número máximo de PMVC
   *
   * @param idSolicitud identificador de la solicitud
   * @return MensajeCargaOUT
   */
  @GetMapping(path = "/validarMaximoSolicitudes", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarMaximoSolicitudes(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarMaximoSolicitudes(idSolicitud);
  }

  /**
   * CUR0701- Validar características básicas vehículo
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @param nroPlaca Placa del vehículo a consultar.
   * @return Resultado de la validación.
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarCaracteristicasBasicas", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarCaracteristicasBasicas(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("nroPlaca") String nroPlaca)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarCaracteristicasBasicas(idSolicitud, nroPlaca);
  }

  /**
   * CUR0700-Validar vehículo pendiente de normalizar PMVC
   *
   * @param nroPlaca Número de placa a validar
   * @param idSolicitud identificador de la solicitud
   * @return
   */
  @GetMapping(
      path = "/validarSolicitudesNormalizacion",
      produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarSolicitudesNormalizacion(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("nroPlaca") String nroPlaca)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    return validacionModernizacionService.validarVehiculoPendienteNormalizar(idSolicitud, nroPlaca);
  }

  /**
   * Implementación CUR0579-Validar peso bruto vehicular para PMVC.
   *
   * @param idSolicitud Identificador de la solicitud.
   * @param nroPlaca Placa del vehiculo a validar.
   * @return DTO
   */
  @GetMapping(value = "/validarPesoBrutoVehicular", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<MensajeCargaOUT> validarPesoBrutoVehicular(
      @RequestParam Long idSolicitud, @RequestParam String nroPlaca) throws ErrorGeneralException {
    return new ResponseEntity<>(
        validacionModernizacionService.validarPesoBrutoVehicular(idSolicitud, nroPlaca),
        HttpStatus.OK);
  }

  /**
   * Implementación CUR0581-Validar certificación de motín PMVC.
   *
   * @param idSolicitud
   * @return DTO
   */
  @GetMapping(value = "/validarCertifMotin", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<MensajeCargaOUT> validarCertifMotin(@RequestParam Long idSolicitud)
      throws ErrorGeneralException {
    return new ResponseEntity<>(
        validacionModernizacionService.validarCertificacionMotin(idSolicitud), HttpStatus.OK);
  }

  /**
   * CUR0586- Validar certificación de accidente PMVC
   *
   * @param idSolicitud Placa del vehículo a consultar.
   * @return Resultado de la validación.
   */
  @GetMapping(path = "/validarCertiAccidente", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<MensajeCargaOUT> validarTieneCertificacionAccidente(
      @RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    return new ResponseEntity<>(
        validacionModernizacionService.validarTieneCertificacionAccidente(idSolicitud),
        HttpStatus.OK);
  }

  /**
   * CUR01147-Validar registro de denuncia por hurto
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @param fecha Fecha denuncia.
   * @return Resultado de la validación.
   * @throws ErrorGeneralException Información en caso de error
   */
  @GetMapping(path = "/validarDenunciaHurto", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarDenunciaHurto(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("fecha") String fecha)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarDenunciaHurto(idSolicitud, fecha);
  }

  /**
   * Metodo para consultar el número de solicitudes de postulación. por placa y códigos estado
   *
   * @param consultaSolicitudPMVCIn datos para la postulacion
   * @return SolicitudPMVCOut
   */
  @PostMapping(
      path = "/postulaciones/validarPostulacionActiva",
      produces = MediaType.APPLICATION_JSON_VALUE)
  public SolicitudPMVCOut validarPostulacionActiva(
      @RequestBody ConsultaSolicitudPMVCIn consultaSolicitudPMVCIn) {
    return validacionModernizacionService.validarPostulacionActiva(
        consultaSolicitudPMVCIn.getPlaca(), consultaSolicitudPMVCIn.getEstados());
  }

  /**
   * CUR0577- Validar clases de vehículos y tipos de carrocerías permitidas para PMVC
   *
   * @param idSolicitud identificador de solicitud.
   * @param nroPlaca numero de placa.
   * @return Objecto de validacion.
   */
  @GetMapping(
      path = "/validarClasesdeVehCarroceriaPnvc",
      produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarClasesdeVehCarroceria(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("nroPlaca") String nroPlaca)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarClasesdeVehCarroceria(idSolicitud, nroPlaca);
  }

  /**
   * CUR01136- Servicio para validar numero maximo de vehiculos PMVC.
   *
   * @param idSolicitud identificador de solicitud.
   * @return Objecto de validacion.
   */
  @GetMapping(path = "/validarMaxVehiculos", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarMaximoVehiculos(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarMaximoVehiculos(idSolicitud);
  }

  /**
   * CUR01271-Servicio para validar numero máximo de vehiculos IVA CREI Carga.
   *
   * @param idSolicitud identificador de solicitud.
   * @return Objecto de validacion.
   */
  @GetMapping(path = "/validarMaxVehiculosCrei", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarMaximoVehiculosCrei(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarMaximoVehiculosCrei(idSolicitud);
  }

  /**
   * CUR01282-Validar número máximo de solicitudes IVA CREI Carga.
   *
   * @param idSolicitud identificador de solicitud.
   * @return Objecto de validacion.
   */
  @GetMapping(path = "/validarMaximoSolicitudesCrei", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarMaximoSolicitudesCrei(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarMaximoSolicitudesCrei(idSolicitud);
  }

  /**
   * CUR0574-Validar tipo de servicio del vehículo.
   *
   * @param idSolicitud identificador de la solicitud.
   * @param nroPlaca numero de placa del automotor.
   * @return Objecto de validacion.
   */
  @GetMapping(path = "/validarTipoServicio", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarTipoServicioVehiculo(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("nroPlaca") String nroPlaca)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarTipoServicioVehiculo(idSolicitud, nroPlaca);
  }

  /**
   * CUR0585-Validar antigüedad permitida del vehículo para PMVC
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @return Resultado de la validación.
   */
  @GetMapping(path = "/validarAntiguedadVehiculo", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarAntiguedadVehiculo(@RequestParam("idSolicitud") Long idSolicitud)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarAntiguedadVehiculo(idSolicitud);
  }
  /**
   * CUR01152-Validar certificado desintegracion para la cancelacion de MI
   *
   * @param placa Identificador de la solicitud.
   * @param nroTramite Codigo que identifica el tipo de tromite que se esta realizando de
   *     cancelacion de matrícula inicial
   * @param nroSolicitud Número que identifica la solicitud del tromite de cancelacion de matrícula
   *     inicial
   * @return Resultado de la validacion.
   */
  @GetMapping(path = "/validarMotivosCancelacion", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarMotivosCancelacion(
      @RequestParam("placa") String placa,
      @RequestParam("nroTramite") Long nroTramite,
      @RequestParam("nroSolicitud") Long nroSolicitud)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    return validacionModernizacionService.validarMotivosCancelacionMIDesintegracionPMVC(
        placa, nroTramite, nroSolicitud);
  }

  /**
   * CUR01105 - Validar vigencia RTM para PMVC.
   *
   * @param tipoModernizacionCodigo tipo de modernizacion.
   * @param nroPlaca numero de placa.
   * @return Objecto de validacion.
   */
  @GetMapping(path = "/validarVigenciaRTM", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarVigenciaRTM(
      @RequestParam("tipoModernizacionCodigo") String tipoModernizacionCodigo,
      @RequestParam("nroPlaca") String nroPlaca)
      throws ElementoNoEncontradoException {
    return validacionModernizacionService.validarVigenciaRTM(tipoModernizacionCodigo, nroPlaca);
  }

  /**
   * CUR0578- Validar transformación de tipo de carrocería realizada al vehículo para PMVC.
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @param nroPlaca Placa del vehículo a consultar.
   * @return MensajeCargaOUT
   */
  @GetMapping(path = "/validarTransformacion", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarTransformacion(
      @RequestParam("idSolicitud") Long idSolicitud, @RequestParam("nroPlaca") String nroPlaca)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarTransformacion(idSolicitud, nroPlaca);
  }

  /**
   * CUR0583-Validar vigencia de amparo del vehículo por SOAT para PMVC
   *
   * @param nroPlaca número placa
   * @return MensajeCargaOUT
   */
  @GetMapping(path = "/validarVigAmparoVehiculo", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarVigenciaAmparoVehXSoat(
      @RequestParam("tipoModernizacionCodigo") String tipoModernizacionCodigo,
      @RequestParam("nroPlaca") String nroPlaca)
      throws ErrorGeneralException {
    return validacionModernizacionService.validarVigenciaAmparoVehXSoat(
        tipoModernizacionCodigo, nroPlaca);
  }

  /**
   * Implementacion CUR0582- Validar antigüedad del propietario del vehículo
   * para PMVC
   *
   * @param idSolicitud Identificador de la solicitud a validar.
   * @return MensajeOut Resultado de la validación.
   */
  @GetMapping(path = "/validarAntiguedadPropietario", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarAntiguedadPropietario(@RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException, ElementoNoEncontradoException {
    return validacionModernizacionService.validarAntiguedadPropietario(idSolicitud);
  }
}
