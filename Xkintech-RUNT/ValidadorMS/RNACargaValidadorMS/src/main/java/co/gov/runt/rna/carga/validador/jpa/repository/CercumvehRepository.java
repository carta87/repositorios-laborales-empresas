package co.gov.runt.rna.carga.validador.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.SmRaCercumvehEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * entidad SmRaCercumvehEntity
 *
 * @since 1.0.0
 */
@Repository
public interface CercumvehRepository extends JpaRepository<SmRaCercumvehEntity, Long> {

  /**
   * Metodo de consulta de Certificados de Cumplimiento de Requisitos
   *
   * @param placa placa de consulta
   * @return lista de resultados
   */
  List<SmRaCercumvehEntity> findByPlaca(String placa);
}
