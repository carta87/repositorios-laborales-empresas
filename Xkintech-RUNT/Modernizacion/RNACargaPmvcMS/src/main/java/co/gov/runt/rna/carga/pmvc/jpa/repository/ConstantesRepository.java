package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.ComConstanteEntity;
import co.gov.runt.rna.carga.entidades.jpa.entity.ComConstantePK;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * entidad ComConstanteEntity schema = RUNTPROD tabla = COM_CONSTANTE
 *
 * @author Sergio Guerrero
 */
@Repository
public interface ConstantesRepository extends JpaRepository<ComConstanteEntity, ComConstantePK> {
  /**
   * Metodo que busca por el PK ComConstantePK constantes de modernizacion
   *
   * @param nombre nombre
   * @param grupo grupo
   * @return ComConstanteEntity
   */
  Optional<ComConstanteEntity> findByIdNombreAndIdGrupo(String nombre, String grupo);
}
