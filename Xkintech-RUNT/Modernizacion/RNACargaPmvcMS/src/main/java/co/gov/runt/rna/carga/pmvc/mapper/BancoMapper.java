package co.gov.runt.rna.carga.pmvc.mapper;

import co.gov.runt.rna.carga.entidades.jpa.entity.BancoEntity;
import co.gov.runt.rna.carga.pmvc.dto.BancoDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * Mapeos entre objetos de banco
 *
 * @author Carlos Tafur
 */
@Mapper(componentModel = "spring")
public interface BancoMapper {
  @Mappings({
          @Mapping(source = "id", target = "idBanco"),
          @Mapping(source = "detalle", target = "detalleBanco"),
          @Mapping(source = "estado", target = "estadoBanco")
  })
  BancoDTO mapToDto(BancoEntity bancoEntity);
}
