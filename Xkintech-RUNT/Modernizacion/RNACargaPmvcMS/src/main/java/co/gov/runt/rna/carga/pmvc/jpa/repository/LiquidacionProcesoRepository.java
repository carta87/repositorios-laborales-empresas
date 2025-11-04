package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.LiquidacionProcesoHQEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * LiquidacionProcesoHQEntity
 *
 * @author David Pinillos
 */
@Repository
public interface LiquidacionProcesoRepository
    extends JpaRepository<LiquidacionProcesoHQEntity, Long> {}
