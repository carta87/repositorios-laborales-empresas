package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO que contiene los atributos requeridos para el manejo de Certificado del propietario.
 *
 * @author Carlos Tafur
 */
@Getter
@Setter
public class CertificadoCumplimientoPropietarioDTO {
  private Long id;
  private Long idpersona;
  private Long polizaCaucion;
  private String tipoDocumentoAbrev;
  private String nroDocumento;
  private String nombre;
  private String email;
}
