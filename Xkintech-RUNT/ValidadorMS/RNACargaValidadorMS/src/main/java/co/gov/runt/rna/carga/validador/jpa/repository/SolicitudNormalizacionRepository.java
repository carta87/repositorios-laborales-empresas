package co.gov.runt.rna.carga.validador.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudNormalizacionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * entidad SolicitudNormalizacionEntity
 */
@Repository
public interface SolicitudNormalizacionRepository
    extends JpaRepository<SolicitudNormalizacionEntity, Long> {

  /**
   * Consulta de solicitud normalizacion por Identificador de solicitud ciudadano
   *
   * @param idSolicitud
   * @return
   */
  SolicitudNormalizacionEntity findBySolicitudCiudadanoId(Long idSolicitud);

  /**
   * Consulta de solicitudes de normalizacion por placa
   *
   * @param placa
   * @return
   */
  @Query(
      value =
          """
          SELECT * FROM CSWPROC.SC_SOLPROCIUD SPC
          JOIN CSWPROC.SN_SOLNORMACARG SNM ON SPC.SOLPROCIUD_ID = SNM.SNORMACARG_SOLPROCIUDID
          WHERE SPC.SOLPROCIUD_PLACA = :placa
          """,
      nativeQuery = true)
  List<SolicitudNormalizacionEntity> findByPlaca(String placa);

  /**
   * Consulta de solicitudes de normalizacion por id solicitud y estados
   *
   * @param idSolicitud identificado de la solicitud
   * @param estados lista de estados a consultar
   * @return
   */
  @Query(
      "SELECT s FROM SolicitudNormalizacionEntity s WHERE"
          + " s.solicitudCiudadano.id = :idSolicitud "
          + "and s.estado.nombre in :estados")
  List<SolicitudNormalizacionEntity> findByIdSolCiudEstados(Long idSolicitud, List<String> estados);
}
