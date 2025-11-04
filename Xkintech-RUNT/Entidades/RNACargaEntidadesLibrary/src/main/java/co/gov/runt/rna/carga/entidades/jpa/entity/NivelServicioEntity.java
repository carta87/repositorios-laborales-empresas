package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_NIVESERVI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_NIVESERVI", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class NivelServicioEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Identiticador del registro */
  @Id
  @Column(name = "NIVESERVI_IDNIVSERV")
  private Integer id;

  /** Nombre */
  @Column(name = "NIVESERVI_NOMBRE")
  private String nombre;

  /** Estado del registro */
  @Column(name = "NIVESERVI_ESTADO")
  private String estado;
}
