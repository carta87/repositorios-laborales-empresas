package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_RADIACCIO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_RADIACCIO", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class RadioAccionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Identificador de la tabla PA_RADIACCIO Codigo identificador del radio de accion asociado a la
   * empresa transportadora
   */
  @Id
  @Column(name = "RADIACCIO_IDRADIO")
  private Short id;

  /** Nombre del radio de acción sobre el cual la empresa puede operar */
  @Column(name = "RADIACCIO_NOMBRE")
  private String nombre;

  /** Estado del radio de acción */
  @Column(name = "RADIACCIO_ESTADO")
  private String estado;
}
