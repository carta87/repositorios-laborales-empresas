package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad motivo cancelacion. RUNTPROD.PA_MOTIVO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_MOTIVO", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class MotivoCancelacionEntity implements Serializable {

  @Id
  @Size(max = 50)
  @Column(name = "MOTIVO_NOMBRE")
  private String nombre;

  @Size(max = 100)
  @Column(name = "MOTIVO_DESCRIPCI")
  private String descripcion;

  @Column(name = "MOTIVO_ESTADO_NOMBRE")
  private String estado;
}
