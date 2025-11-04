package co.gov.runt.rna.carga.validador.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.TipoDocDianEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author DAvid Pinillos
 */
@Repository
public interface TipoDocDianRepository extends JpaRepository<TipoDocDianEntity,Short> {

    /**
     * bMetodo para buscar codigo Runt
     *
     * @param tdocrunt tipo de documento
     * @return TipoDocDianEntity
     */
    @Query(
            value = "SELECT t FROM TipoDocDianEntity t WHERE t.tdocdianTipoidentIdtipide = :tdocrunt "
    )
    TipoDocDianEntity buscarPorCodigoRunt(final String tdocrunt);
}
