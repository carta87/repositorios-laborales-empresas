package co.gov.runt.rna.carga.pmvc.mapper;

import co.gov.runt.rna.carga.entidades.jpa.entity.SmRaCercumvehEntity;
import co.gov.runt.rna.carga.pmvc.dto.CertificadoCumplimientoAutomotorDTO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * Mapeos entre objetos CertificadoCumplimientoAutomotor
 *
 * @author Carlos Tafur
 */
@Mapper(componentModel = "spring")
public interface CertificadoCumplimientoAutomotorMapper {

  @Mappings({
    @Mapping(source = "id", target = "id"),
    @Mapping(source = "vehAutomotor", target = "vehAutomotor"),
    @Mapping(source = "placa", target = "placa"),
    @Mapping(source = "capacidadCargaRNA", target = "capacidadCargaRNA"),
    @Mapping(source = "capacidadCargaMT", target = "capacidadCargaMT"),
    @Mapping(source = "pesoBrutoVehicularRNA", target = "pesoBrutoVehicularRNA"),
    @Mapping(source = "pesoBrutoAutorizado", target = "pesoBrutoAutorizado"),
    @Mapping(source = "cedeDerechos", target = "cedeDerechos"),
    @Mapping(source = "transferencia", target = "transferencia")
  })
  CertificadoCumplimientoAutomotorDTO mapToDto(SmRaCercumvehEntity entidad);

  List<CertificadoCumplimientoAutomotorDTO> mapToDto(List<SmRaCercumvehEntity> entidad);
}
