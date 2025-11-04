package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_MODASERVI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_MODASERVI", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class ModalidadServicioEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Identiticador del registro */
  @Id
  @Column(name = "MODASERVI_IDEMODSER")
  private Integer id;

  /** Nombre */
  @Column(name = "MODASERVI_NOMBRE")
  private String nombre;

  /** Estado del registro */
  @Column(name = "MODASERVI_ESTADO")
  private String estado;
}
