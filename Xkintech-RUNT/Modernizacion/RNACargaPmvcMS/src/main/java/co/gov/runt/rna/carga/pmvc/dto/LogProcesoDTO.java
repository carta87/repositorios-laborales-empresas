package co.gov.runt.rna.carga.pmvc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO que contiene los atributos requeridos.
 *
 * @author Carlos Tafur
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LogProcesoDTO {

  private String fecha;
  private String fechaCompleta;
  private String estado;
  private String descripcion;
}
