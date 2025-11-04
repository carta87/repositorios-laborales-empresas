package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Data;

/**
 * FiltroTramitesDTO filtro de un tramite de solicitud
 *
 * @author David Pinillos
 */
@Data
public class FiltroTramitesDTO {
  private Long idSolicitud;
  private String placa;
  private Long tipoProceso;
  private Long subTipoProceso;
}
