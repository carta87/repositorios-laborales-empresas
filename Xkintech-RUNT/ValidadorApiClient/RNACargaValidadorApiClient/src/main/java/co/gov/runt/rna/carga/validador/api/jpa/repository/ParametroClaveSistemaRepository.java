package co.gov.runt.rna.carga.validador.api.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.ParametroClaveEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de
 * parametros por clave
 *
 * @author Carlos Tafur
 */
@Repository
public interface ParametroClaveSistemaRepository extends JpaRepository<ParametroClaveEntity, Long> {
  /**
   * Método encargado de obtener parametros a traves de una clave
   *
   * @param clave PARAMETRO_CLAVE
   * @return Constante
   */
  @Query("SELECT c FROM ParametroClaveEntity c WHERE c.clave = :clave ")
  ParametroClaveEntity findByClave(String clave);
}
