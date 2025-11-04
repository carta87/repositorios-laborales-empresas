package co.gov.runt.rna.carga.pmvc.mapper;

import co.gov.runt.rna.carga.entidades.jpa.entity.LogProcesoEntity;
import co.gov.runt.rna.carga.pmvc.dto.LogProcesoDTO;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import java.util.Date;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;

/**
 * Mapeos entre objetos LogProceso
 *
 * @author Carlos Tafur
 */
@Mapper(componentModel = "spring")
public interface LogProcesoMapper {
  @Mappings({
    @Mapping(source = "fechaProceso", target = "fecha", dateFormat = "dd/MM/yyyy"),
    @Mapping(source = "fechaProceso", target = "fechaCompleta", qualifiedByName = "dateToString"),
    @Mapping(source = "estadoNuevo", target = "estado"),
    @Mapping(source = "descripcion", target = "descripcion")
  })
  LogProcesoDTO entidadToDto(LogProcesoEntity logProcesoEntidad);

  List<LogProcesoDTO> entidadToDto(List<LogProcesoEntity> listaLogProcesoEntidad);

  @Named("dateToString")
  default String myCustomTransformation(Date fecha) {
    return FechaUtilidad.convertirDateToStringHora(fecha);
  }
}
