package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.TarifaTipoProcesoEntity;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * TarifaTipoProcesoEntity
 *
 * @since 1.0.0
 */
@Repository
public interface TarifaTipoProcesoRepository extends JpaRepository<TarifaTipoProcesoEntity, Long> {

  /**
   * Método para la consulta de tarifas de acuerdo al tipo de proceso
   *
   * @param tipoProcesoId identificador tipo proceso
   * @return valor tarifa
   */
  @Query(
      value =
          "SELECT TATIPCOLQ_TARIFRUNT + TATIPCOLQ_TARIFAMT FROM RUNTPROD.PA_TATIPCOLQ TR INNER JOIN"
              + " PA_TIPCONLIQ TL ON TR.TATIPCOLQ_TIPCONLIQ_IDENTIFIC=TL.TIPCONLIQ_IDENTIFIC WHERE"
              + " TL.TIPCONLIQ_IDENTIFIC = :tipoProcesoId AND TR.TATIPCOLQ_FECHVIGEN >="
              + " CURRENT_DATE",
      nativeQuery = true)
  BigDecimal consultarTarifaTipoProceso(@Param("tipoProcesoId") Long tipoProcesoId);
}
