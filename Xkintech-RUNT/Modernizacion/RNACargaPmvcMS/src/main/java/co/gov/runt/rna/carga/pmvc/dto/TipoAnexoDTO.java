package co.gov.runt.rna.carga.pmvc.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO que contiene los atributos requeridos para el manejo de tipos de anexo.
 *
 * @author Cindy Hernandez
 */
@Getter
@Setter
@Builder
public class TipoAnexoDTO {

  private Long id;
  private String nombre;
  private String descripcion;
  private Integer tamanio;
  private String tipoDocumento;
}
