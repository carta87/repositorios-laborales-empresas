package co.gov.runt.rna.carga.validador.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudModernizacionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * entidad SolicitudModernizacionEntity schema = CSWPROC tabla = SM_SOLMODERCARG
 *
 * @author Carlos Tafur
 */
@Repository
public interface SolicitudModernizacionRepository
    extends JpaRepository<SolicitudModernizacionEntity, Long> {

  /**
   * Metodo para consultar solicitudes de modernizacion.
   *
   * @param tipoDocumento
   * @param numeroDocumento
   * @param subTiposProceso
   * @param estados
   * @return List
   */
  @Query(
      "SELECT s FROM SolicitudModernizacionEntity s WHERE"
          + " s.solicitudProcesoCiudadano.personaCrei.tipoDoc = :tipoDocumento "
          + "and s.solicitudProcesoCiudadano.personaCrei.numeroDoc = :numeroDocumento"
          + " and s.solicitudProcesoCiudadano.subTipoProceso.codigo in :subTiposProceso "
          + "and s.estadoModernizacion.estadoNombre in :estados")
  List<SolicitudModernizacionEntity> getSolicitudesPMVC(
      String tipoDocumento,
      String numeroDocumento,
      List<String> subTiposProceso,
      List<String> estados);

  /**
   * Metodo para consultar solicitud por id.
   *
   * @param id
   * @return SolicitudModernizacionEntity
   */
  @Query(
      " SELECT s FROM SolicitudModernizacionEntity s WHERE "
          + "s.solicitudProcesoCiudadano.id = :id ")
  SolicitudModernizacionEntity consultarSolicitud(Long id);
}
