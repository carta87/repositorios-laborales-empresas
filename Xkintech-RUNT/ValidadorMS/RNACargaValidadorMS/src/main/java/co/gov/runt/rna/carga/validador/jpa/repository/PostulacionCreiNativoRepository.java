package co.gov.runt.rna.carga.validador.jpa.repository;

import co.gov.runt.rna.carga.validador.jpa.entity.ValidacionContadorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/** Repositorio que agrupa consultas nativas utilizadas en validaciones de postulaciones IVACREI */
@Repository
public interface PostulacionCreiNativoRepository
    extends JpaRepository<ValidacionContadorEntity, Long> {

  /**
   * Consulta que exista una postulación IVA CREI en estado APROBADO NO UTILIZADO, asociada a la
   * placa recibida
   *
   * @param placa Placa presente en la solicitud
   * @return id de la postulación encontrada
   */
  @Query(
      value =
          """
            SELECT DISTINCT POSTUCREI_SOLPROCIUD_ID SOLICITUD_EXCLUSION
            FROM CSWPROC.SC_POSTUCREI
            INNER JOIN RUNTPROD.RA_AUTOMOTOR ON AUTOMOTOR_NROREGVEH = POSTUCREI_AUTOMOTORVIEJO_ID
            INNER JOIN CSWPROC.SC_SOLPROCIUD ON SOLPROCIUD_PLACA = AUTOMOTOR_PLACA_NUMPLACA
            WHERE POSTUCREI_ESTSOLCREI_ID = 1
            AND AUTOMOTOR_PLACA_NUMPLACA = :placa
            AND ROWNUM < 2
           """,
      nativeQuery = true)
  String consutarPostulacionCrei(String placa);
}
