package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.PostulacionCreiEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * PostulacionCreiEntity
 *
 * @author David Pinillos
 */
@Repository
public interface PostulacionCreiRepository extends JpaRepository<PostulacionCreiEntity, Long> {

  /**
   * Metodo para consultar la postulacion de una solicitud a IVACREI
   *
   * @param solicitudId identificador de solicitud
   * @return entity
   */
  PostulacionCreiEntity findByPostucreiIdentific(Long solicitudId);
}
