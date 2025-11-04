package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_EQUICONFI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_EQUICONFI", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class EquivalenciaConfiEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "EQUICONFI_IDENTIFIC")
  private Integer id;

  @Column(name = "EQUICONFI_CONFIGURA_NOMBRE")
  private String configRegistrar;

  @Column(name = "EQUICONFI_CONFIGURA_NOMBEQUIV")
  private String configEquivalencia;

  @Column(name = "EQUICONFI_CANTIVEHI")
  private String cantidad;

  @Column(name = "EQUICONFI_ESTADO_NOMBRE")
  private String estado;
}
