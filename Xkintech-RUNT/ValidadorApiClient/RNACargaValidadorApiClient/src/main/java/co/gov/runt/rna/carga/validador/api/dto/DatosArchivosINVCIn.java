/** DatosArchivosINVC 9/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
package co.gov.runt.rna.carga.validador.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * {Clase que tiene los datos de los archivos anexos}
 *
 * @version 1.0.0
 * @author mrebollo
 */
@Data
@NoArgsConstructor
public class DatosArchivosINVCIn {

  /** Campo Id del documento */
  private Long id;

  /** Campo tipo de documento */
  private String tipodocumento;

  /** Campo numero de documento */
  private String numDocumento;

  /** Arreglo de bytes */
  private String archivo;
}
