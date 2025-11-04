package co.gov.runt.rna.carga.pmvc.service.implementation;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudProcesoCiudadanoEntity;
import co.gov.runt.rna.carga.pmvc.enums.CodigosCoordinarPmvcEnum;
import co.gov.runt.rna.carga.pmvc.service.ICoordinarModernizacionService;
import co.gov.runt.rna.carga.pmvc.utilities.ConstantesPmvc;
import co.gov.runt.rna.carga.utilidades.jpa.repository.SolicitudProcesoCiudadanoRepository;
import co.gov.runt.rna.carga.utilidades.utilities.ConstantesUtilidad;
import co.gov.runt.rna.carga.validador.api.dto.RespuestaValidacion;
import co.gov.runt.rna.carga.validador.api.service.IValidadorGeneralService;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Clase que implementa las funcionalidades de la interfaz ICoordinarModernizacionService
 *
 * @author Kevin Hernandez
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CoordinarModernizacionService implements ICoordinarModernizacionService {

  private final IValidadorGeneralService validadorGeneralService;
  private final SolicitudProcesoCiudadanoRepository solicitudProcesoCiudadanoRepository;

  @Override
  public List<RespuestaValidacion> coordinarValCreiCarga(Long idSolicitud)
      throws ErrorGeneralException {
    return coordinarGenerico(idSolicitud, CodigosCoordinarPmvcEnum.COOR_VAL_IVA_CREI.getCodigo());
  }

  /**
   * Implementacion de CUR0565-Coordinar validaciones transversales solicitud PMVC
   *
   * @param idSolicitud identificador de la solicitud
   * @return List<RespuestaValidacion> lista de respuestas de las diferentes validaciones
   */
  @Override
  public List<RespuestaValidacion> coordinarValidacionesTransversales(Long idSolicitud)
      throws ErrorGeneralException {
    log.info("Coordinar Validaciones Transversales solicitud modernización: {}", idSolicitud);
    return coordinarGenerico(idSolicitud, CodigosCoordinarPmvcEnum.COOR_TRANS_SOL_PMVC.getCodigo());
  }

  /**
   * Implementacion de CUR0566-Coordinar validaciones Alternativa 1
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  public List<RespuestaValidacion> coordinarValRecEcoConRTMSOAT(Long idSolicitud)
      throws ErrorGeneralException {
    log.info("Coordinar validaciones Alternativa 1 solicitud modernización: {}", idSolicitud);
    return coordinarGenerico(idSolicitud, CodigosCoordinarPmvcEnum.COOR_RE_CON_RTMSOAT.getCodigo());
  }

  /**
   * CUR01115-Coordinar validaciones PMVC destrucción total o perdida con fines de reposición
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  @Override
  public List<RespuestaValidacion> coordinarValDestrucTotalOPerd(Long idSolicitud)
      throws ErrorGeneralException {
    return coordinarGenerico(
        idSolicitud, CodigosCoordinarPmvcEnum.COOR_DESTRUC_TOTAL_O_PERDIDA.getCodigo());
  }

  /**
   * CUR0567- Coordinar validaciones Alternativa 2
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  public List<RespuestaValidacion> coordinarValRepoHurto(Long idSolicitud, String fecha)
      throws ErrorGeneralException {
    return coordinarGenerico(
        idSolicitud, CodigosCoordinarPmvcEnum.COOR_REPO_HURTO.getCodigo(), fecha);
  }

  /**
   * Implementacion de CUR01145-Coordinar validaciones reposición por hurto
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  public List<RespuestaValidacion> coordinarValRepoReco(Long idSolicitud)
      throws ErrorGeneralException {
    return coordinarGenerico(idSolicitud, CodigosCoordinarPmvcEnum.COOR_VAL_REPO_RECO.getCodigo());
  }

  /**
   * CUR0568- Coordinar validaciones Alternativa 5
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  @Override
  public List<RespuestaValidacion> coordinarDestrucTotalRepo(Long idSolicitud)
      throws ErrorGeneralException {
    return coordinarGenerico(
        idSolicitud, CodigosCoordinarPmvcEnum.COOR_DEST_TOTAL_REPO.getCodigo());
  }

  /**
   * Implementacion de CUR01113-Coordinar validaciones Alternativa 3
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  public List<RespuestaValidacion> coordinarValRecEcoSinRTMSOAT(Long idSolicitud)
      throws ErrorGeneralException {
    return coordinarGenerico(idSolicitud, CodigosCoordinarPmvcEnum.COOR_RE_SIN_RTMSOAT.getCodigo());
  }

  /**
   * CUR01114-Coordinar validaciones Alternativa 4
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  public List<RespuestaValidacion> coordinarValFinesReposicion(Long idSolicitud)
      throws ErrorGeneralException {
    return coordinarGenerico(
        idSolicitud, CodigosCoordinarPmvcEnum.COOR_FINES_REPOSICION.getCodigo());
  }

  private List<RespuestaValidacion> coordinarGenerico(Long idSolicitud, Integer codigo)
      throws ErrorGeneralException {
    List<RespuestaValidacion> listaRespuestas = new ArrayList<>();
    RespuestaValidacion respuestaValidacion = new RespuestaValidacion();
    try {
      if (idSolicitud == null) {
        respuestaValidacion.setIdValidacion(0);
        respuestaValidacion.setRespuestaValidacionApiCLient(
            new MensajeCargaOUT(false, ConstantesUtilidad.MSJ_ERROR_CAMPOS_OBLIGATORIOS));
        listaRespuestas.add(respuestaValidacion);
        return listaRespuestas;
      }

      SolicitudProcesoCiudadanoEntity solicitudCiudadano =
          solicitudProcesoCiudadanoRepository.findById(idSolicitud).orElse(null);
      Map<String, Object> parametros = new HashMap<>();
      parametros.put(ConstantesPmvc.ID_SOLICITUD, idSolicitud.toString());
      parametros.put(
          ConstantesPmvc.NRO_PLACA,
          solicitudCiudadano == null ? "" : solicitudCiudadano.getPlaca());
      listaRespuestas = validadorGeneralService.procesarValidacionesGenerales(parametros, codigo);

      return listaRespuestas;
    } catch (Exception e) {
      log.info(
          "Ocurrió un error en la coordinación: {} - Modernización"
              + " CoordinarModernizacionService.coordinarGenerico",
          codigo,
          e);
      throw new ErrorGeneralException(ConstantesPmvc.MSJ_ERROR_GENERAL);
    }
  }

  private List<RespuestaValidacion> coordinarGenerico(
      Long solicitud, Integer codigo, String fecha) throws ErrorGeneralException {
    List<RespuestaValidacion> listaRespuesta = new ArrayList<>();
    RespuestaValidacion respuestaValidacion = new RespuestaValidacion();
    try {
      if (solicitud == null) {
        respuestaValidacion.setIdValidacion(0);
        respuestaValidacion.setRespuestaValidacionApiCLient(
            new MensajeCargaOUT(false, ConstantesUtilidad.MSJ_ERROR_CAMPOS_OBLIGATORIOS));
        listaRespuesta.add(respuestaValidacion);
        return listaRespuesta;
      }

      SolicitudProcesoCiudadanoEntity solicitudCiudadanoEntity =
          solicitudProcesoCiudadanoRepository.findById(solicitud).orElse(null);
      Map<String, Object> parametros = new HashMap<>();
      parametros.put(ConstantesPmvc.ID_SOLICITUD, solicitud.toString());
      parametros.put(
          ConstantesPmvc.NRO_PLACA,
              solicitudCiudadanoEntity == null ? "" : solicitudCiudadanoEntity.getPlaca());
      parametros.put("fecha", fecha);
      listaRespuesta = validadorGeneralService.procesarValidacionesGenerales(parametros, codigo);

      return listaRespuesta;
    } catch (Exception e) {
      log.info(
          "Ocurrio un error Modernización CoordinarModernizacionService.coordinarGenerico {0}"
              + " ",
          e);
      throw new ErrorGeneralException(ConstantesUtilidad.MSJ_ERROR_GENERAL);
    }
  }
}
