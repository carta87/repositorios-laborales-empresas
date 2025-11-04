package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.LocatarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * LiquidacionProcesoHQEntity
 *
 * @author David Pinillos
 */
@Repository
public interface LocatarioRepository extends JpaRepository<LocatarioEntity, Long> {
    /**
     * Permite consultar si una persona con tipo y numero de documento es un
     * locatario
     *
     * @param idpropietario Identificador del propietario leasgin
     * @param tdoc Tipo de documento
     * @param ndoc Numero de documento
     * @return Conteo
     */
    @Query(
            value =
                    "SELECT COUNT(1) FROM RUNTPROD.TR_LOCATARIO L " +
                            "INNER JOIN RUNTPROD.TR_PERSONA P ON L.LOCATARIO_PERSONA_IDPERSONA=P.PERSONA_IDPERSONA " +
                            "WHERE L.LOCATARIO_PROPIETAR_IDPROPIET=:idpropietario " +
                            "AND L.LOCATARIO_ESTADO_NOMBRE='ACTIVO' " +
                            "AND P.PERSONA_NRODOCUME=:ndoc " +
                            "AND P.PERSONA_TIPOIDENT_IDTIPDOC=:tdoc " +
                            "AND P.PERSONA_ESTAPERSO_NOMBRE='ACTIVA'",
            nativeQuery = true)
    Integer validarPersonaLocatario(Long idpropietario, String tdoc, String ndoc);

}
