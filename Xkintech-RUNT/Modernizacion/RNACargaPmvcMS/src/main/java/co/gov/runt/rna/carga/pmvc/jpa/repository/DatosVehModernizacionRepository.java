package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.DatosVehModernizacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * entidad DatosVehModernizacionEntity
 *
 * @author David Pinillos
 */
@Repository
public interface DatosVehModernizacionRepository extends JpaRepository<DatosVehModernizacionEntity, Long> {

    /**
     * Consultar el vehiculo por placa
     *
     * @param placa placa del vehiculo
     * @return DatosVehModernizacionEntity
     */
    @Query("SELECT d FROM DatosVehModernizacionEntity d WHERE d.placa =:placa")
    DatosVehModernizacionEntity consultarPorPlaca(String placa);
}
