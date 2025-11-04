package co.gov.runt.rna.carga.pmvc.mapper;

import co.gov.runt.rna.carga.entidades.jpa.entity.ComConstanteEntity;
import co.gov.runt.rna.carga.pmvc.dto.ComConstanteDTO;
import org.mapstruct.Mapper;

/**
 * Mapeos entre objetos ComConstante
 *
 * @author Sergio Guerrero
 */
@Mapper(componentModel = "spring")
public interface ComConstantesMapper {
  ComConstanteDTO mapToDto(ComConstanteEntity comConstanteEntity);
}
