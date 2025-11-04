package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.MotivoCancelacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * entidad MotivoCancelacionEntity schema = RUNTPROD tabla = PA_MOTIVO
 *
 * @author Carlos Tafur
 */
@Repository
public interface MotivoCancelacionRepository extends JpaRepository<MotivoCancelacionEntity, Long> {

  /**
   * Metodo para obtener motivo de cancelacion por nombre
   *
   * @param nombre nombre
   * @return MotivoCancelacionEntity
   */
  MotivoCancelacionEntity findByNombre(final String nombre);
}
