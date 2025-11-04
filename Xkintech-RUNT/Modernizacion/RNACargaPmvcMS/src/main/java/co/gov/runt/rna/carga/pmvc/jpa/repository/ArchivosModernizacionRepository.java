package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.ArchivosModernizacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * entidad ArchivosModernizacionEntity tabla = SM_MODERCARGFILES
 *
 * @author Carlos Tafur
 */
@Repository
public interface ArchivosModernizacionRepository
    extends JpaRepository<ArchivosModernizacionEntity, Long> {

  /**
   * Metodo para consultar archivo anexo asociado a un tipo de anexo y a una solicitud.
   *
   * @param idmodernizacion identificador modernizacion
   * @param tipo tipo
   * @return ArchivosModernizacionEntity
   */
  @Query(
      "SELECT d FROM ArchivosModernizacionEntity d WHERE"
          + " d.solicitudModernizacionEntity.smodercargId =:idmodernizacion AND"
          + " d.tipoAnexo.anexosId =:tipo AND d.estado='ACTUALES' order by d.id desc")
  ArchivosModernizacionEntity archivosSolicitudTipoProceso(
      final Long idmodernizacion, final Integer tipo);

  /**
   * Metodo para obtener una entidad por su id
   *
   * @param idArchivo id de la entidad a consultar
   * @return ArchivosModernizacionEntity
   */
  @Query("SELECT a FROM ArchivosModernizacionEntity a WHERE a.id =: idArchivo")
  ArchivosModernizacionEntity getPorId(Long idArchivo);
}
