package co.gov.runt.rna.carga.validador.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para SolicitudesPNVCOut
 *
 * @author Kevin Hernandez
 */
@Data
@NoArgsConstructor
public class SolicitudesPNVCOut {
  private Long idSolicitudPNVC;
  private Long idSolicitudCiudadano;
  private String estadoSolicitud;
  private String fechaSolicitud;
  private String tipoNormalizacion;
  private String codTipoNormalizacion;
  private String placa;
}
