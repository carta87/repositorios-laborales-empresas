package co.gov.runt.rna.carga.pmvc.mapper;

import co.gov.runt.rna.carga.entidades.jpa.entity.TipoCuentaEntity;
import co.gov.runt.rna.carga.pmvc.dto.TipoCuentaDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * Mapeos entre objetos de tipo cuenta
 *
 * @author Carlos Tafur
 */
@Mapper(componentModel = "spring")
public interface TipoCuentaMapper {

  @Mappings({
          @Mapping(source = "id", target = "idCuenta"),
          @Mapping(source = "detalle", target = "detalleCuenta"),
          @Mapping(source = "estado", target = "estadoCuenta"),
  })
  TipoCuentaDTO mapToDto(TipoCuentaEntity tipoCuenta);
}
