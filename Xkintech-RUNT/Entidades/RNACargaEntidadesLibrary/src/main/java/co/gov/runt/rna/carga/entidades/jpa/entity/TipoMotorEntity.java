package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_TIPOMOTOR
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_TIPOMOTOR", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class TipoMotorEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Identiticador de la tabla PA_TIPOMOTOR */
  @Id
  @Column(name = "TIPOMOTOR_IDTIPMOTO")
  private Integer id;

  /** Nombre tipo motor */
  @Column(name = "TIPOMOTOR_NOMBRE")
  private String nombre;

  /** Estado del registro tipo motor */
  @Column(name = "TIPOMOTOR_ESTADO")
  private String estado;
}
