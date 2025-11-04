package co.gov.runt.rna.carga.validador.dto;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para SolicitudesPNVCIn
 *
 * @author Kevin Hernandez
 */
@Data
@NoArgsConstructor
public class SolicitudesPNVCIn {
  private String fechaInicio;
  private String fechaFin;
  private String placa;
  private String tipoDocumento;
  private String numeroDocumento;
  private String codTipoSubproceso;
  private Long idSolicitud;
  private List<String> estados;
}
