package co.gov.runt.rna.carga.pmvc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enumerador acciones de disponibilidad economica.
 *
 * @author Carlos Tafur
 */
@Getter
@AllArgsConstructor
public enum AccionesDispnEconomEnum {
  /** Constante ASIGNADO */
  ASIGNADO("Asignado"),
  /** Constante REGISTRADO */
  REGISTRADO("Registrado"),
  /** Constante ANULADO */
  ANULADO("Anulado"),
  /** Constante DEVUELTO */
  DEVUELTO("Devuelto"),
  /** Constante PAGADO */
  PAGADO("Pagado"),
  /** Constante CREADO */
  CREADO("Creado"),
  /** Constante ADICION */
  ADICION("Adicion");

  private final String nombre;
}
