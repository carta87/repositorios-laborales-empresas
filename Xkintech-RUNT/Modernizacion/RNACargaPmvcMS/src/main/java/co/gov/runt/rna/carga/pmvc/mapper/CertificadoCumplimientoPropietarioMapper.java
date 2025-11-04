package co.gov.runt.rna.carga.pmvc.mapper;

import co.gov.runt.rna.carga.entidades.jpa.entity.SmRaPolcauproEntity;
import co.gov.runt.rna.carga.pmvc.dto.CertificadoCumplimientoPropietarioDTO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * Mapeos entre objetos CertificadoCumplimientoPropietario.
 *
 * @author Carlos Tafur
 */
@Mapper(componentModel = "spring")
public interface CertificadoCumplimientoPropietarioMapper {
  @Mappings({
    @Mapping(source = "id", target = "id"),
    @Mapping(source = "idpersona", target = "idpersona"),
    @Mapping(source = "polizaCaucion", target = "polizaCaucion")
  })
  CertificadoCumplimientoPropietarioDTO mapToDto(SmRaPolcauproEntity entidad);

  List<CertificadoCumplimientoPropietarioDTO> mapToDto(List<SmRaPolcauproEntity> entidad);
}
