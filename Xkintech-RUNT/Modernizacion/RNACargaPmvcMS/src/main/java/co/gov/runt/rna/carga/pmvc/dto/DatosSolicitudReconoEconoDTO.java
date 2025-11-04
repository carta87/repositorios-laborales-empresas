package co.gov.runt.rna.carga.pmvc.dto;

import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DatosSolicitudReconoEconoDTO
 *
 * @author David Pinillos
 */
@Data
@NoArgsConstructor
public class DatosSolicitudReconoEconoDTO {
  private Long idRegistro;
  private Long solicitud;
  private String usuarioRegistra;
  private String ipRegistro;
  private Integer idProceso;
  private String estadoAnterior;
  private List<DatosPropietarioDTO> listaPropietarios;
}
