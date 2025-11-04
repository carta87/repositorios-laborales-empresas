package co.gov.runt.rna.carga.validador.jpa.repository;

import co.gov.runt.rna.carga.validador.jpa.entity.ValidacionContadorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/** Repositorio que agrupa consultas nativas utilizadas en validaciones de IVACREI */
@Repository
public interface ValCargaExceptuadaRepository
    extends JpaRepository<ValidacionContadorEntity, Long> {

  @Query(
      value =
          """
      SELECT COUNT(DISTINCT SOLPROCIUD_PLACA)
      FROM CSWPROC.SC_SOLPROCIUD
      WHERE 1=1
        AND SOLPROCIUD_ESTADO NOT IN ('DESISTIDA','RECHAZADA','VENCIDA')
        AND SOLPROCIUD_TIPOPROCESO_ID = 15
        AND SOLPROCIUD_PLACA = :placa
        AND SOLPROCIUD_ID != :solicitud
      """,
      nativeQuery = true)
  String validaOtrasSolicitudes(String placa, Long solicitud);

  @Query(
      value =
          """
              SELECT COUNT(DISTINCT TIPCARCAR_TIPOCARRO_IDCARROCE)
              FROM RUNTPROD.PA_TIPCARCAR
              WHERE TIPCARCAR_TIPOCARRO_IDCARROCE = :idCarroceria
              """,
      nativeQuery = true)
  String validarCarroceria(String idCarroceria);

  @Query(
      value =
          """
              SELECT TIPOCARRO_CLASVEHIC_IDCLASE
              FROM RUNTPROD.PA_TIPOCARRO
              WHERE TIPOCARRO_IDCARROCE = :idCarroceria
              """,
      nativeQuery = true)
  String extraeClase(String idCarroceria);
}
