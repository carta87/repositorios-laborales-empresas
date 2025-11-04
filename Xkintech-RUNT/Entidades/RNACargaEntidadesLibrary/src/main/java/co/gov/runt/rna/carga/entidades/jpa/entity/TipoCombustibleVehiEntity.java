package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad responsable de almacenar los tipos de combustible para un vehículo determinado
 * RA_TIPCOMVEH
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RA_TIPCOMVEH", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class TipoCombustibleVehiEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "TIPCOMVEH_IDENTIFIC")
  private Long id; // Identificador del tipo de combustible

  @JoinColumn(name = "TIPCOMVEH_TIPOCOMBU_NOMBRE", referencedColumnName = "TIPOCOMBU_NOMBRE")
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private TipoCombustibleEntity nombre; // Nombre del tipo de combustible

  @Column(name = "TIPCOMVEH_AUTOMOTOR_NROREGVEH")
  private Long numRegistro; // Número de registro del vehículo
}
