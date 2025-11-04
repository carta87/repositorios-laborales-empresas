package co.gov.runt.rna.carga.validador.api.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.CoordinarValidacionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * entidad CoordinarValidacionEntity
 *
 * @since 1.0.0
 */
@Repository
public interface CoordinarValidacionRepository
    extends JpaRepository<CoordinarValidacionEntity, Integer> {

  /**
   * Metodo que devuelve la lista de validaciones automaticas parametrizadas en base de datos
   *
   * @param coordinarId identificador del grupo de validaciones
   * @return lista de validaciones
   */
  @Query(
      """
          SELECT s FROM CoordinarValidacionEntity s
           WHERE s.coordinarId.id = :coordinarId
           AND s.tipo = 'AUTOMATICO'
           AND s.estado = 'ACTIVO'
           AND s.coordinarId.estado = 'ACTIVO'
           AND s.validacionId.estado = 'ACTIVO' ORDER BY s.prioridad
          """)
  List<CoordinarValidacionEntity> consultarValidacionesAutomaticas(Integer coordinarId);
}
