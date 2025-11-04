package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad solicitud ciudadano. CSWPROC.SN_SOLNORMACARG
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SN_PA_ESTADO", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class EstadoNormalizacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "ESTADO_ID")
  private Long id;

  @Size(min = 1, max = 20)
  @Column(name = "ESTADO_CODIGO")
  private String codigo;

  @Size(min = 1, max = 100)
  @Column(name = "ESTADO_NOMBRE")
  private String nombre;
}
