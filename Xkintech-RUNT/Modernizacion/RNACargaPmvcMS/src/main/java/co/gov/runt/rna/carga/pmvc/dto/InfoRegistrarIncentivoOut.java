package co.gov.runt.rna.carga.pmvc.dto;

import co.gov.runt.rna.carga.entidades.dto.MensajeCargaOUT;
import java.util.List;
import lombok.*;

/**
 * DTO que contiene los atributos requeridos.
 *
 * @author Carlos Tafur
 */
@Getter
@Setter
@Builder(builderMethodName = "builderDTO")
public class InfoRegistrarIncentivoOut extends MensajeCargaOUT {

  private String placa;
  private Long solicitud;
  private String tipoModernizacion;
  private String fechaRegistro;
  private String estadoSolicitud;
  private String tipoDocumento;
  private String numeroDocumento;
  private Long valor;
  private List<PropietarioDTO> listPropietarios;
}
