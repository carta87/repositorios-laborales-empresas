package co.gov.runt.rna.carga.validador.dto;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para SolicitudesPMVCIn.
 *
 * @author Carlos Tafur
 */
@Data
@NoArgsConstructor
public class SolicitudesPMVCIn {
  private String tipoDocumento;
  private String numeroDocumento;
  private List<String> codTipoSubproceso;
  private List<String> estados;
}
