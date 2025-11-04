package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.pmvc.dto.*;
import co.gov.runt.rna.carga.pmvc.library.dto.TramiteCiudadanoPmvcDTO;
import co.gov.runt.rna.carga.pmvc.service.IModernizacionService;
import co.gov.runt.rna.carga.pmvc.service.IvalidacionCoordinarGeneralService;
import co.gov.runt.rna.carga.utilidades.dto.ComentarioMTDTO;
import co.gov.runt.utilidades.exception.ElementoNoEncontradoException;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Clase donde se implementan servicios REST para la gestión de Modernizacion
 *
 * @author Carlos Tafur
 */
@RestController
@RequestMapping("/auth/modernizacion")
@RequiredArgsConstructor
public class ModernizacionController {

  private final IModernizacionService iModernizacionService;
  private final IvalidacionCoordinarGeneralService ivalidacionCoordinarGeneralService;

  /**
   * Servicio para obtener la informacion de una solicitud por su ID
   *
   * @param id Identificador único de la solicitud a consultar
   * @return InfoRegistrarIncentivoOutDTO
   */
  @GetMapping(path = "/consultarSolicitud/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  public InfoRegistrarIncentivoOut consultarSolicitudId(@PathVariable Long id)
      throws ElementoNoEncontradoException {
    return iModernizacionService.consultarSolicitudModernizacion(id);
  }

  /**
   * Servicio para obtener la informacion de una persona por su ID
   *
   * @param id Identificador único del cliente a consultar
   * @return PropietarioDTO
   * @throws ElementoNoEncontradoException Error
   */
  @GetMapping(path = "/obtenerPersonaById/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  public PropietarioDTO consultarPersonaById(@PathVariable Long id)
      throws ElementoNoEncontradoException {
    return iModernizacionService.obtenerInfoPersonaById(id);
  }

  /**
   * Servicio para validar informacion de solicitud.
   *
   * @param solicitudModernizacionDTO Datos de solicitud.
   * @return DTO
   */
  @PostMapping(path = "/validar", produces = MediaType.APPLICATION_JSON_VALUE)
  public ValidacionModernizacionOut validarInformacionSolicitud(
      @RequestBody SolicitudModernizacionDTO solicitudModernizacionDTO)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    return iModernizacionService.validarInformacionSolicitud(solicitudModernizacionDTO);
  }

  /**
   * Ws que permite validar la informacion de una solicitud de modernización
   * Implementacion
   * CUR0571-Registrar solicitud programa modernización vehículos de carga
   *
   * @param id Informacion de la solicitud.
   * @return DTO
   */
  @GetMapping(path = "/consultar", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<ValidacionModernizacionOut> consultarInformacionSolicitud(
      @RequestParam("id") Long id) throws ElementoNoEncontradoException {
    return new ResponseEntity<>(
        iModernizacionService.consultarInformacionSolicitudXId(id), HttpStatus.OK);
  }

  /**
   * Consulta de certificados de cumplimiento.
   *
   * @param idPMVC @param idPMVC identificador modernizacion
   * @return ResponseEntity<CertificadoCumplimientoDTO>
   */
  @GetMapping(value = "/consultaCertificadosCumplimiento/{idPMVC}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<CertificadoCumplimientoDTO> consultarCertificadoCumplimiento(
      @PathVariable("idPMVC") String idPMVC)
      throws ElementoNoEncontradoException, ErrorGeneralException {
    return new ResponseEntity<>(
        iModernizacionService.obtenerCertificadoCumplimientoByIdSolicitud(idPMVC), HttpStatus.OK);
  }

  /**
   * Servicio para obtener el historial de una solicitud
   *
   * @param id Identificador único de la solicitud a consultar
   * @return List<LogProcesoDTO>
   * @throws ElementoNoEncontradoException error
   */
  @GetMapping(path = "/historialSolicitud/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<LogProcesoDTO> consultarHistorialSolicitud(@PathVariable Long id)
      throws ElementoNoEncontradoException {
    return iModernizacionService.obtenerLogProcesos(id);
  }

  /**
   * CUR01125- Metodo para consultar los estados rechazados o devueltos que tenido
   * una solicitud.
   *
   * @param idSolicitudPMVC Identificador único de la solicitud a consultar
   * @return List<LogProcesoDTO>
   * @throws ElementoNoEncontradoException error
   */
  @GetMapping(path = "/consulta/detalleMT/{idSolicitudPMVC}", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<LogProcesoDTO> obtenerEstadosDetalleMT(@PathVariable Long idSolicitudPMVC)
            throws ElementoNoEncontradoException {
    return iModernizacionService.obtenerEstadosDetalleMT(idSolicitudPMVC);
  }

  /**
   * CUR01125- Metodo que consume informacion para ver detalle MT de solicitudes
   * de modernizacion en
   * mistramites.
   *
   * @param idSolicitud identificador de solicitud
   * @return lista de comentario MT
   */
  @GetMapping(value = "/consulta/comentarioMT", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<ComentarioMTDTO> obtenerComentarioMT(
      @RequestParam("idSolicitud") final Long idSolicitud) throws ElementoNoEncontradoException {
    return iModernizacionService.obtenerComentariosMT(idSolicitud);
  }

  /**
   * CURO1130 Servicio para desistir solicitud de modernizacion.
   *
   * @param tramiteCiudadanoDTO datos del tramite.
   * @return objecto de la validacion.
   */
  @PostMapping(path = "desistir", produces = MediaType.APPLICATION_JSON_VALUE)
  public MensajeCargaOUT desistirSolicitud(@RequestBody TramiteCiudadanoPmvcDTO tramiteCiudadanoDTO)
      throws ErrorGeneralException {
    return iModernizacionService.desistirSolicitud(tramiteCiudadanoDTO);
  }

  /**
   * CURO1131 Servicio para continuar la solicitud de modernizacion.
   *
   * @param idSolicitudCiudadano identificador de solicitud
   * @param esModificacion       indicador si es modificacion
   * @return onbjecto de la validacion.
   */
  @PostMapping(path = "/continuarRegistro", produces = MediaType.APPLICATION_JSON_VALUE)
  public ValidacionModernizacionOut validacionesRegistroSolicitud(
      @RequestParam("idSolicitudCiudadano") Long idSolicitudCiudadano,
      @RequestParam("esModificacion") boolean esModificacion)
          throws ElementoNoEncontradoException, ErrorGeneralException {
    return ivalidacionCoordinarGeneralService.validacionesRegistroSolicitud(
        idSolicitudCiudadano, esModificacion);
  }

  /**
   * CURO1134 Servicio para consultar los bancos.
   *
   * @return lista de bancos.
   */
  @GetMapping(path = "/consultaBancos", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<BancoDTO> consultarBanco() {
    return iModernizacionService.consultarBanco();
  }

  /**
   * CURO1134 Servicio para consultar los tipos cuenta.
   *
   * @return lista de tipos cuenta.
   */
  @GetMapping(path = "consultaTipoCuenta", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<TipoCuentaDTO> consultarTipoCuenta() {
    return iModernizacionService.consultarTipoCuenta();
  }

  /**
   * Metodo que permite registrar una nueva solicitud de modernización
   * Implementacion CUR0571-Registrar solicitud programa modernización
   * vehículos de carga
   *
   * @param validacionModernizacionOut Informacion de la solicitud
   * @return ValidacionModernizacionOut
   */
  @PostMapping(path = "/registrar", produces = MediaType.APPLICATION_JSON_VALUE,consumes = MediaType.APPLICATION_JSON_VALUE)
  public ValidacionModernizacionOut registrarSolicitud(@RequestBody ValidacionModernizacionOut validacionModernizacionOut) {
    return iModernizacionService.registrarSolicitudModernizacion(validacionModernizacionOut);
  }

}
