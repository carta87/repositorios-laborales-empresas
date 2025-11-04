/** DatosFacturaINVCIn 17/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
package co.gov.runt.rna.carga.validador.api.dto;

import java.math.BigDecimal;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * {Inserte descripcion}
 *
 * @version 1.0.0
 * @author mrebollo
 */
@Data
@NoArgsConstructor
public class DatosFacturaINVCIn {

  /** Id de la solicitud */
  private String numfacpre;

  /** Id de la solicitud */
  private BigDecimal valsiniva;

  /** Id de la solicitud */
  private String tipdoc;

  /** Id de la solicitud */
  private String numdocvend;

  /** Id de la solicitud */
  private String nombrerazsocial;
}
