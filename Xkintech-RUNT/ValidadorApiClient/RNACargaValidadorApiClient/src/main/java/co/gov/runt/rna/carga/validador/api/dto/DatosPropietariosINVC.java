/** DatosPropietariosINVC 9/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
package co.gov.runt.rna.carga.validador.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * {Clase con los datos del propietario}
 *
 * @version 1.0.0
 * @author mrebollo
 */
@Data
@NoArgsConstructor
public class DatosPropietariosINVC {

  /** Nombre de la razon social */
  private String nomRazonSocial;
  /** Campo correo electronico */
  private String correoElectronico;
  /** Campo tipo de documento */
  private String tipoDocumento;
  /** Campo numero de documento */
  private String numDocumento;
}
