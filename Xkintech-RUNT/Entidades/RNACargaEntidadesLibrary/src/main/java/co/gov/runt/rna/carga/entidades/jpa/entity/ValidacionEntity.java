package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad validaciones solicitud ciudadano. CSWPROC.SC_VALIDACION
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_VALIDACION", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class ValidacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "VALIDACION_ID")
  private Integer id;

  @Column(name = "VALIDACION_NOMBRE")
  private String nombre;

  @Column(name = "VALIDACION_URL")
  private String url;

  @Column(name = "VALIDACION_ESTADO")
  private String estado;
}
