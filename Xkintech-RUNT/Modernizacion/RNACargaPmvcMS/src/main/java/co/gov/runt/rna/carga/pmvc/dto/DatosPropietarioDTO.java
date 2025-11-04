package co.gov.runt.rna.carga.pmvc.dto;

import java.util.List;
import co.gov.runt.rna.carga.pmvc.library.dto.DatosArchivoReconoEconoDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * DatosPropietarioDTO
 *
 * @author David Pinillos
 */
@Getter
@Setter
public class DatosPropietarioDTO {
  private String tipoDocumentoPropietario;
  private String numeroDocumentoPropietario;
  private Integer idCuenta;
  private Integer idBanco;
  private String numeroCuenta;
  private String porcentaje;
  private String email;
  private String idPropietario;
  private List<DatosArchivoReconoEconoDTO> listArchivo;
}
