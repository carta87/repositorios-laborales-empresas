package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_TIPOSERVI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_TIPOSERVI", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class TipoServicioEntity implements Serializable {

  @Id
  @Column(name = "TIPOSERVI_IDETIPSER")
  private Integer id; // Número de registro

  @Column(name = "TIPOSERVI_NOMBRE")
  private String nombre;

  @Column(name = "TIPOSERVI_ESTADO")
  private String estado;
}
