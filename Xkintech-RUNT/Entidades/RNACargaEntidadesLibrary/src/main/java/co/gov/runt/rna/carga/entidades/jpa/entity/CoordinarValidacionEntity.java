package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad validaciones CSWPROC.SC_COORVALIDA
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_COORVALIDA", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class CoordinarValidacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "COORVALIDA_ID")
  private Integer id;

  @Column(name = "COORVALIDA_PRIORIDAD")
  private int prioridad;

  @Column(name = "COORVALIDA_ESTADO")
  private String estado;

  @Column(name = "COORVALIDA_TIPO")
  private String tipo;

  @JoinColumn(name = "COORVALIDA_COORDINAR_ID", referencedColumnName = "COORDINAR_ID")
  @ManyToOne(optional = false)
  private CoordinarEntity coordinarId;

  @JoinColumn(name = "COORVALIDA_VALIDACION_ID", referencedColumnName = "VALIDACION_ID")
  @ManyToOne(optional = false)
  private ValidacionEntity validacionId;
}
