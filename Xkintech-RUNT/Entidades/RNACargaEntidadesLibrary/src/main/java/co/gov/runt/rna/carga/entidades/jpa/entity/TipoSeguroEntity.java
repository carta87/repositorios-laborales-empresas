package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad TipoSeguro. RUNTPROD.PA_TIPOSEGUR
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_TIPOSEGUR", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class TipoSeguroEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "TIPOSEGUR_IDTIPSEG")
  private Integer id;

  @Column(name = "TIPOSEGUR_NOMBRE")
  private String nombre;
}
