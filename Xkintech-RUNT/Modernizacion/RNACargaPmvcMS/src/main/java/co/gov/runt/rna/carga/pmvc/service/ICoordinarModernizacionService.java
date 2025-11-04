package co.gov.runt.rna.carga.pmvc.service;

import co.gov.runt.rna.carga.validador.api.dto.RespuestaValidacion;
import co.gov.runt.utilidades.exception.ErrorGeneralException;
import java.util.List;

/**
 * Interfaz con los metodos generales de coordinar modernizacion.
 *
 * @author Kevin Hernandez
 */
public interface ICoordinarModernizacionService {

  /**
   * Implementacion de CUR0565-Coordinar validaciones transversales solicitud PMVC
   *
   * @param idSolicitud identificador de la solicitud
   * @return List<RespuestaValidacion> lista de respuestas de las diferentes validaciones
   */
  List<RespuestaValidacion> coordinarValidacionesTransversales(Long idSolicitud)
      throws ErrorGeneralException;

  /**
   * Implementacion de CUR0566-Coordinar validaciones Alternativa 1
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  List<RespuestaValidacion> coordinarValRecEcoConRTMSOAT(Long idSolicitud)
      throws ErrorGeneralException;

  /**
   * Implementacion de CUR01145-Coordinar validaciones reposición por hurto
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  List<RespuestaValidacion> coordinarValRepoHurto(Long idSolicitud, String fecha)
      throws ErrorGeneralException;

  /**
   * CUR0567- Coordinar validaciones Alternativa
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  List<RespuestaValidacion> coordinarValDestrucTotalOPerd(Long idSolicitud)
      throws ErrorGeneralException;

  /**
   * CUR01115-Coordinar validaciones PMVC destrucción total o perdida con fines de reposición
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  List<RespuestaValidacion> coordinarValRepoReco(Long idSolicitud) throws ErrorGeneralException;

  /**
   * Implementacion de CUR0568-Coordinar validaciones Alternativa 5
   *
   * @param idSolicitud identificador de la solicitud.
   * @return lista de respuestas de las diferentes validaciones.
   */
  List<RespuestaValidacion> coordinarDestrucTotalRepo(Long idSolicitud)
      throws ErrorGeneralException;

  /**
   * Implementacion de CUR01113-Coordinar validaciones Alternativa 3
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  List<RespuestaValidacion> coordinarValRecEcoSinRTMSOAT(Long idSolicitud)
      throws ErrorGeneralException;

  /**
   * CUR01114-Coordinar validaciones Alternativa 4
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  List<RespuestaValidacion> coordinarValFinesReposicion(Long idSolicitud)
      throws ErrorGeneralException;

  /**
   * Implementacion de CUR01150- Coordinar validaciones CREI Carga
   *
   * @param idSolicitud identificador de la solicitud
   * @return lista de respuestas de las diferentes validaciones
   */
  List<RespuestaValidacion> coordinarValCreiCarga(Long idSolicitud) throws ErrorGeneralException;
}
