package co.gov.runt.rna.carga.pmvc.jpa.repository;

import co.gov.runt.rna.carga.entidades.jpa.entity.TramprocliqEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

/**
 * Repositorio que contiene todas las operaciones necesarias para gestionar la información de la
 * TramprocliqEntity
 *
 * @author Carlos Tafur.
 */
@Repository
public interface TramprocliqRepository extends JpaRepository<TramprocliqEntity, BigDecimal> {}
