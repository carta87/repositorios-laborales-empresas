package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.AnexosEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * entidad SubTipoProcesoEntity tabla = SM_ANEXOS
 *
 * @author Carlos Tafur
 */
@Repository
public interface AnexosRepository extends JpaRepository<AnexosEntity, Integer> {

  /**
   * Metodo para consulta de anexos por pantalla y tipo de modernizacion.
   *
   * @param pantalla pantalla
   * @param tipoModernizacion tipo de modernizacion
   * @param tipoPersona tipo de persona
   * @return List<AnexosEntity>
   */
  @Query(
      "SELECT a FROM AnexosEntity a WHERE (a.anexosPantalla = :pantalla OR a.anexosPantalla IS NULL"
          + " )  AND (a.anexosTipopersona = :tipoPersona OR a.anexosTipopersona IS NULL)  AND"
          + " (a.anexosTipoModernizacion = :tipoModernizacion OR a.anexosTipoModernizacion IS NULL)"
          + "  AND a.anexosEstado = 'A'")
  List<AnexosEntity> consultarAnexosByPantallaAndTipoPersonaAndTipoModerniza(
      String pantalla, String tipoPersona, String tipoModernizacion);
}
