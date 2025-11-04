package co.gov.runt.rna.carga.validador.api.dto;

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
public class ConsultaSolicitudPMVCIn {

  private String placa;
  private List<String> estados;
  private List<String> tiposProcesos;
  private Long tiposProcesosId;
}
