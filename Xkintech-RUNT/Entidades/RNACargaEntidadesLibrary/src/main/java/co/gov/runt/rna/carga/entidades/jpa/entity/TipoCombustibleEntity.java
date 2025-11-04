package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Contiene la lista de Tipos de Combustibles definida para los vehículos automotores y avaladas por
 * el Ministerio de Transporte. Tales como: - Gasolina - ACPM - Gas Natural - Mixto (Gasolina y Gas
 * Natural) - Alcohol - Eléctrico - Híbridos - Energía Solar
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_TIPOCOMBU", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class TipoCombustibleEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "TIPOCOMBU_NOMBRE")
  private String nombre; // Nombre con el que se identifican los tipos de combustible para vehículos

  @Column(name = "TIPOCOMBU_DESCRIPCI")
  private String descripcion; // Nombre del tipo de combustible.
}
