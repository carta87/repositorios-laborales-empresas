package co.gov.runt.rna.carga.pmvc.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO que contiene los atributos requeridos para propietario.
 *
 * @author Carlos Tafur
 */
@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class PropietarioDTO {

  private Long id;
  private String nombres;
  private String tipoDoc;
  private String numDoc;
  private String fechaPropiedad;
  private String solidario;
  private String estado;
  private String tipoDocod;
  private String correo;
}
