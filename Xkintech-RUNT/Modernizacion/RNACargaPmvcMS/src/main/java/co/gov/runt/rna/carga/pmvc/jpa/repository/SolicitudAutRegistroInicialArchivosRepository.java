package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.SolicitudAutRegInicialArchivosEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * entidad SolicitudAutRegInicialArchivosEntety tabla = SolicitudAutRegInicialArchivos
 *
 * @author Carlos Tafur
 */
@Repository
public interface SolicitudAutRegistroInicialArchivosRepository
    extends JpaRepository<SolicitudAutRegInicialArchivosEntity, Long> {

  /**
   * Metodo para consultar por archivo solicitud y tipo de anexo.
   *
   * @param id identificador
   * @param tipo tipo
   * @return SolicitudAutRegInicialArchivosEntity
   */
  @Query(value =
         "SELECT s FROM SolicitudAutRegInicialArchivosEntity s WHERE"
             + " s.solicitudModernizacionEntity.smodercargId =:id AND s.anexoAutorizacionRegistroInicial"
             + " =:tipo AND s.estado='ACTUALES'")
  SolicitudAutRegInicialArchivosEntity consultarArchivoSolicitudYTipoAnexo(Long id, Long tipo);
}
