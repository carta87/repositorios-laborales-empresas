package co.gov.runt.rna.carga.pmvc.mapper;

import co.gov.runt.rna.carga.entidades.jpa.entity.SmRaCercumreqEntity;
import co.gov.runt.rna.carga.pmvc.dto.CertificadoCumplimientoDTO;
import co.gov.runt.utilidades.utilities.FechaUtilidad;
import java.util.Date;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;

/**
 * Mapeos entre objetos CertificadoCumplimiento
 *
 * @author Carlos Tafur
 */
@Mapper(componentModel = "spring")
public interface CertificadoCumplimientoMapper {

  @Mappings({
    @Mapping(
        source = "idRegistroCertificadoCumplimientoReq",
        target = "idRegistroCertificadoCumplimientoReq"),
    @Mapping(source = "nroCertificado", target = "nroCertificado"),
    @Mapping(
        source = "fechaExpedicionCertificado",
        target = "fechaExpedicionCertificado",
        qualifiedByName = "dateToString"),
    @Mapping(source = "idEntidadTransito", target = "idEntidadTransito"),
    @Mapping(source = "estadoDocumento", target = "estadoDocumento"),
    @Mapping(source = "tipoCertificadoReposicion", target = "tipoCertificadoReposicion"),
    @Mapping(source = "capacidadCarga", target = "capacidadCarga"),
    @Mapping(source = "pesoBrutoVehicular", target = "pesoBrutoVehicular"),
    @Mapping(source = "estadoCertificado", target = "estadoCertificado"),
    @Mapping(source = "tipoServicioCodigo", target = "tipoServicioCodigo"),
    @Mapping(
        source = "fichaTecnicaHomologacionVehiculo",
        target = "fichaTecnicaHomologacionVehiculo"),
    @Mapping(
        source = "fichaTecnicaHomologacionCarroceria",
        target = "fichaTecnicaHomologacionCarroceria"),
    @Mapping(source = "configuracion", target = "configuracion"),
    @Mapping(source = "vehAutomotor", target = "vehAutomotor"),
    @Mapping(
        source = "fechaAnulacion",
        target = "fechaAnulacion",
        qualifiedByName = "dateToString"),
    @Mapping(source = "funcionarioAccionAnulacion", target = "funcionarioAccionAnulacion"),
    @Mapping(source = "srs", target = "srs"),
    @Mapping(source = "usuarioAccionRegistra", target = "usuarioAccionRegistra"),
    @Mapping(source = "fechaRegistro", target = "fechaRegistro", qualifiedByName = "dateToString"),
    @Mapping(source = "ipRegistro", target = "ipRegistro"),
    @Mapping(source = "motivoAnulacion", target = "motivoAnulacion"),
    @Mapping(source = "ipAnulacion", target = "ipAnulacion"),
    @Mapping(source = "procesoPMVC", target = "procesoPMVC"),
    @Mapping(source = "claseVehiculo", target = "claseVehiculo"),
    @Mapping(source = "carroceriaVehiculo", target = "carroceriaVehiculo"),
    @Mapping(source = "ejesVehiculo", target = "ejesVehiculo"),
    @Mapping(source = "idPolizaCaucion", target = "idPolizaCaucion"),
    @Mapping(source = "idAutorizacion", target = "idAutorizacion"),
    @Mapping(source = "correoSolicitante", target = "correoSolicitante"),
    @Mapping(source = "cercumreqIdregdocHq", target = "cercumreqIdregdocHq"),
    @Mapping(source = "idProcesoPmvc", target = "idProcesoPmvc"),
    @Mapping(source = "tipoProdAut", target = "tipoProdAut"),
    @Mapping(source = "fthManual", target = "fthManual")
  })
  CertificadoCumplimientoDTO mapToDto(SmRaCercumreqEntity entidad);

  List<CertificadoCumplimientoDTO> mapToDto(List<SmRaCercumreqEntity> entidad);

  @Named("dateToString")
  default String myCustomTransformation(Date fecha) {
    String respuesta = null;
    if (fecha != null) {
      respuesta = FechaUtilidad.convertirDateToStringHora(fecha);
    }
    return respuesta;
  }
}
