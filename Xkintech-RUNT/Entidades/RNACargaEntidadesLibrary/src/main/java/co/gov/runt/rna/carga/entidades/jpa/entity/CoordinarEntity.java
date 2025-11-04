package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad coordinar validacion CSWPROC.SC_COORDINAR
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_COORDINAR", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class CoordinarEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "COORDINAR_ID")
  private Integer id;

  @Column(name = "COORDINAR_NOMBRE")
  private String nombre;

  @Column(name = "COORDINAR_ESTADO")
  private String estado;
}
