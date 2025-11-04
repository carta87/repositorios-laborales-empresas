package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.automotor.dto.api.InformacionAutomotorDTO;
import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.pmvc.service.IAutorizacionRegIniService;
import co.gov.runt.rna.carga.utilidades.dto.external.TransLiquidacionOutDTO;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * Clase donde se implementan servicios REST para la Solicitar autorización registro inicial
 *
 * @author David Pinillos
 */
@RestController
@RequestMapping("auth/registroInicial")
@RequiredArgsConstructor
public class AutorizacionRegIniController {

  private final IAutorizacionRegIniService autorizacionRegIniService;

  /**
   * Metodo para consultar si la tarifa esta activa
   *
   * @param idSolicitud id de la solicitud de normalizacion
   * @return MensajeCargaOUT
   */
  @GetMapping(path = "/validarTarifa", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarTarifa(@RequestParam("idSolicitud") Long idSolicitud) {
    return autorizacionRegIniService.validarTarifa(idSolicitud);
  }

  /**
   * Servicio para registrar la autorizacion de registro inicial.
   *
   * @param autorizacionRegistroInicialDTO datos de autorizacion de registro.
   * @return objeto de validacion.
   */
  @PostMapping(
      path = "/registrar",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT registrarAutorizacionRegistroInicial(
      @RequestBody AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO) {
    return autorizacionRegIniService.registrarAutorizacionRegistroInicial(autorizacionRegistroInicialDTO);
  }

  /**
   * Servicio para obtener el tipo de autorizacion
   *
   * @param placa numero de placa.
   * @return objeto de validacion.
   */
  @GetMapping(path = "/obtenerTipoAutorizacion", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT obtenerTipoAutorizacion(@RequestParam("placa") String placa) {
    return autorizacionRegIniService.obtenerTipoAutorizacion(placa);
  }

  /**
   * Servicio para buscar autorizacion de registro inicial
   *
   * @param nroVIN numero de vin
   * @return objeto de validacion.
   */
  @GetMapping(path = "/buscarAutorizacionRegIni", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT buscarAutorizacionRegIni(
      @RequestParam("nroVIN") String nroVIN)
      throws ErrorGeneralException {
    return autorizacionRegIniService.buscarAutorizacionRegIni(nroVIN);
  }

  /**
   * Servicio para realizar validaciones de automotor
   *
   * @param automotor informacion automotor.
   * @return objeto de validacion.
   */
  @PostMapping(
      path = "/validacionesVIN",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT realizarValidaciones(@RequestBody InformacionAutomotorDTO automotor)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    return autorizacionRegIniService.realizarValidacionesVIN(automotor);
  }

  /**
   * Servicio para validar si es plca cancelada.
   *
   * @param placa numero de placa.
   * @return objeto de validacion.
   */
  @GetMapping(path = "/validarPlacaCancelada", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarPlacaCancelada(@RequestParam("placa") String placa) {
    return autorizacionRegIniService.validarPlacaCancelada(placa);
  }

  /**
   * Servicio para consultar los propietarios de un vehiculo.
   *
   * @param placa numero de placa.
   * @return objeto de validacion.
   */
  @GetMapping(path = "/consultarPropietarios", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT consultarPropietarios(@RequestParam("placa") String placa) {
    return autorizacionRegIniService.consultarPropietarios(placa);
  }

  /**
   * Servicio oara consultar la informacion de propietarios
   *
   * @param infoPropietarioIn informacion de propietarios.
   * @return objeto de validacion.
   */
  @PostMapping(
      path = "/consultaInfoPropietario",
      consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT consultaInfoPropietario(@RequestBody InfoPropietarioIn infoPropietarioIn) {
    return autorizacionRegIniService.consultaInfoPropietario(infoPropietarioIn);
  }

  /**
   * Servicio oara consultar la informacion de locatarios.
   *
   * @param infoLocatarioIn informacion locatario.
   * @return objeto de validacion.
   */
  @PostMapping(
      path = "/consultaInfoLocatario",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT consultaInfoLocatario(@RequestBody InfoPropietarioIn infoLocatarioIn) {
    return autorizacionRegIniService.consultaInfoLocatario(infoLocatarioIn);
  }

  /**
   * Servicio para consultar datos por placa cancelada.
   *
   * @param placa numero de placa.
   * @return bjeto de validacion.
   */
  @GetMapping(path = "/consultarDatosPlaca", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT consultarDatosPlacaCancelada(@RequestParam("placa") String placa) {
    return autorizacionRegIniService.consultarDatosPlacaCancelada(placa);
  }

  /**
   * Servicio para actualizar los soportes de la solicitud.
   *
   * @param actualizarDocumentosSoporteIn datos para actualizacion.
   * @return objeto de validacion.
   */
  @PostMapping(
      path = "/registrarSoportes",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT actualizarDocumentosSoporte(
      @RequestBody ActualizarDocumentosSoporteIn actualizarDocumentosSoporteIn) {
    return autorizacionRegIniService.actualizarDocumentosSoporte(actualizarDocumentosSoporteIn);
  }

  /**
   * Servicio que realiza validaciones de vehiculos que seran reemplazados.
   *
   * @param autorizacionRegistroInicialDTO datos para actualizar.
   * @return objeto de validacion.
   */
  @PostMapping(
      path = "/validacionesPlacasCanceladasReposicion",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validacionesPlacasCanceladasReposicion(
      @RequestBody AutorizacionRegistroInicialDTO autorizacionRegistroInicialDTO) {
    return autorizacionRegIniService.validacionesPlacasCanceladasReposicion(
        autorizacionRegistroInicialDTO);
  }

  /**
   * Servicio consulta el listado de soportes a utilizar en la solicitud.
   *
   * @return lista acrhivos adjuntos.
   */
  @GetMapping(path = "/soportes", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT consultarSoportesSolicitud() {
    return autorizacionRegIniService.consultarSoportesSolicitud(null, false);
  }

  /**
   * Mètodo alterno de consulta de anexos paramètricos.
   *
   * @param tipoModernizacion tipo modernizacion.
   * @param nroId numero de id
   * @param tipoFTHChasis tipo fth chasis.
   * @return lista archivos.
   */
  @GetMapping(path = "/anexos", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<ArchivoAdjuntoDTO> consultarAnexosSolicitud(
      @RequestParam("tipoModenizacion") String tipoModernizacion,
      @RequestParam("nroId") Long nroId,
      @RequestParam("tipoFTHChasis") String tipoFTHChasis) {
    return autorizacionRegIniService.consultarAnexosSolicitud(
        tipoModernizacion, tipoFTHChasis, nroId);
  }

  /**
   * Servicio para consultar la placa y realizar validaciones
   *
   * @param validarConfiguracion informacion de validacion.
   * @return objecto validacion.
   */
  @PostMapping(
      path = "/consultarDatosPlacaValida",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT consultarDatosPlacaValidada(
      @RequestBody ValidarConfiguracionDTO validarConfiguracion)
      throws ErrorGeneralException, ElementoNoEncontradoException {
    return autorizacionRegIniService.consultarDatosPlacaValidada(validarConfiguracion);
  }

  /**
   * Ajuste ingreso de la FTH carrocería por el ciudadano.
   *
   * @param fthChasis fth chasis
   * @param fthManual fth manual
   * @param claseVehiculo clase de vehiculo
   * @param modalidadServicio modalidad servicio.
   * @return objeto de validacion.
   */
  @GetMapping(path = "/validarFTHManual", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT validarFTHManual(
      @RequestParam("FTHChasis") String fthChasis,
      @RequestParam("fthManual") String fthManual,
      @RequestParam("claseVehiculo") String claseVehiculo,
      @RequestParam("modalidad") Long modalidadServicio) {
    return autorizacionRegIniService.validarFTHManual(
        fthChasis, fthManual, claseVehiculo, modalidadServicio);
  }

  /**
   * Ajuste ingreso de la FTH carrocería por el ciudadano.
   *
   * @param fthManual fth manual.
   * @return objeto de validacion.
   */
  @GetMapping(path = "/consultarFTH", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT consultarFTHManual(@RequestParam("FTH") String fthManual) {
    return autorizacionRegIniService.consultarFTH(fthManual);
  }

  /**
   * Servivio para generar la liquidacion de modernizacion.
   *
   * @param idSolicitud identificador solicitud.
   * @return objeto de liquidacion.
   */
  @GetMapping(path = "/generarCUPL", produces = MediaType.APPLICATION_JSON_VALUE)
  public TransLiquidacionOutDTO generarCUPL(@RequestParam("idSolicitud") Long idSolicitud)
          throws ErrorGeneralException {
    return autorizacionRegIniService.generarCUPL(idSolicitud);
  }
}
