package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.HomogacionSubTipoMotivoRevDijinEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * entidad HomogacionSubTipoMotivoRevDijinEntity
 *
 * @author Carlos Tafur
 */
@Repository
public interface HomologacionTipoCancelacionRespository extends JpaRepository<HomogacionSubTipoMotivoRevDijinEntity, Integer> {

    @Query(
            "SELECT COUNT(h) FROM HomogacionSubTipoMotivoRevDijinEntity h WHERE h.motivoRevisionDijinEntidad.nombre = :motivoRna AND h.subTipoProcesoEntidad.id = :idSubProceso AND h.estado = 'ACTIVO'"
    )
    Integer findMotivo (String motivoRna, Long idSubProceso);


}
