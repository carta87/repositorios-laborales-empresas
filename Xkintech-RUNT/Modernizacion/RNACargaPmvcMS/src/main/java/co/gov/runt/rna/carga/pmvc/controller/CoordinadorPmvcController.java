package co.gov.runt.rna.carga.pmvc.controller;

import co.gov.runt.rna.carga.pmvc.service.ICoordinarModernizacionService;
import co.gov.runt.rna.carga.validador.api.dto.RespuestaValidacion;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Clase donde se implementan servicios REST para la gestión de coordinaciones de modernizacion
 *
 * @author Kevin Hernandez
 */
@RestController
@RequestMapping("coordinador")
@RequiredArgsConstructor
public class CoordinadorPmvcController {

  private final ICoordinarModernizacionService coordinarModernizacionService;

  /**
   * CUR0565-Coordinar validaciones transversales solicitud PMVC
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  @GetMapping(
      path = "/coordinarValidacionesTransversales",
      produces = MediaType.APPLICATION_JSON_VALUE)
  public List<RespuestaValidacion> coordinarValidacionesTransversales(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return coordinarModernizacionService.coordinarValidacionesTransversales(idSolicitud);
  }

  /**
   * CUR0566-Coordinar validaciones Reconocimiento económico con RTM y SOAT
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  @GetMapping(path = "/coordinarValRecEcoConRTMSOAT", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<RespuestaValidacion> coordinarValRecEcoConRTMSOAT(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return coordinarModernizacionService.coordinarValRecEcoConRTMSOAT(idSolicitud);
  }

  /**
   * CUR0567- Coordinar validaciones PMVC con fines de reposición y reconocimiento económico
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  @GetMapping(path = "/coordinarValRepoReco", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<RespuestaValidacion> coordinarValRepoReco(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return coordinarModernizacionService.coordinarValRepoReco(idSolicitud);
  }

  /**
   * CUR0568-Coordinar validaciones PMVC destrucción total por accidente transito con repo
   *
   * @param idSolicitud identificador de la solicitud.
   * @return lista de respuestas de las diferentes validaciones.
   */
  @GetMapping(path = "/coordinarDestrucTotalRepo", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<RespuestaValidacion> coordinarDestrucTotalRepo(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return coordinarModernizacionService.coordinarDestrucTotalRepo(idSolicitud);
  }

  /**
   * CUR01113-Coordinar validaciones Reconocimiento económico sin RTM y SOAT
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  @GetMapping(path = "/coordinarValRecEcoSinRTMSOAT", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<RespuestaValidacion> coordinarValRecEcoSinRTMSOAT(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return coordinarModernizacionService.coordinarValRecEcoSinRTMSOAT(idSolicitud);
  }

  /**
   * CUR01114-Coordinar validaciones PMVC con fines de reposición
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  @GetMapping(path = "/coordinarValFinesReposicion", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<RespuestaValidacion> coordinarValFinesReposicion(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return coordinarModernizacionService.coordinarValFinesReposicion(idSolicitud);
  }

  /**
   * CUR01150- Coordinar validaciones CREI Carga
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  @GetMapping(path = "/coordinarValCreiCarga", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<RespuestaValidacion> coordinarValCreiCarga(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return coordinarModernizacionService.coordinarValCreiCarga(idSolicitud);
  }

  /**
   * CUR01115-Coordinar validaciones PMVC destrucción total o perdida con fines de reposición
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  @GetMapping(path = "/coordinarValDestrucTotalOPerd", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<RespuestaValidacion> coordinarValDestrucTotalOPerd(
      @RequestParam("idSolicitud") Long idSolicitud) throws ErrorGeneralException {
    return coordinarModernizacionService.coordinarValDestrucTotalOPerd(idSolicitud);
  }

  /**
   * CUR01145-Coordinar validaciones reposición por hurto
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  @GetMapping(path = "/coordinarValRepoHurto", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<RespuestaValidacion> coordinarValRepoHurto(
      @RequestParam("idSolicitud") Long idSolicitud,
      @RequestParam("fecha") String fechaRegistroBase)
      throws ErrorGeneralException {
    return coordinarModernizacionService.coordinarValRepoHurto(idSolicitud, fechaRegistroBase);
  }
}
