package co.gov.runt.rna.carga.validador.jpa.repository;

import co.gov.runt.rna.carga.validador.dto.DatosPersonaIVACREI;
import co.gov.runt.rna.carga.validador.jpa.entity.ValidacionContadorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar solicitudes de persona
 * nativo
 *
 * @since 1.0.0
 */
@Repository
public interface PersonaNativoRepository extends JpaRepository<ValidacionContadorEntity, Long> {

  /**
   * Metodo para consultar persona
   *
   * @param idPersona id persona a validar
   * @return Datos de la persona
   */
  @Query(
      value =
          """
                    SELECT PERSONA_TIPOIDENT_IDTIPDOC,PERSONA_NRODOCUME
                    FROM RUNTPROD.TR_PERSONA
                    WHERE PERSONA_IDPERSONA =:idPersona
                    """,
      nativeQuery = true)
  DatosPersonaIVACREI consultarPersona(String idPersona);
}
