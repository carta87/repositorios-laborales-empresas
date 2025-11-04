package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad Tipo Concepto Liquidación. RUNTPROD.PA_TIPCONLIQ
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_TIPCONLIQ", schema = "RUNT")
@Data
@NoArgsConstructor
public class TipoConceptoLiquidacionEntity implements Serializable {
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  @Column(name = "TIPCONLIQ_IDENTIFIC")
  private Long id;

  @Column(name = "TIPCONLIQ_NOMBRE")
  private String nombre;

  @Column(name = "TIPCONLIQ_DESCRIPCI")
  private String descripcion;

  @Column(name = "TIPCONLIQ_ESTADO_NOMBRE")
  private String estado;

  @Column(name = "TIPCONLIQ_ESTVALIDA")
  private String requierePago;
}
