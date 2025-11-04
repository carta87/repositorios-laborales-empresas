package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad motivos revision dijin.
 *
 * @author Carrlos Tafur.
 */
@Entity
@Table(name = "PA_MOTREVDIJ", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class MotivoRevisionDijinEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "MOTREVDIJ_NOMBRE")
  private String nombre;

  @Column(name = "MOTREVDIJ_DESCRIPCI")
  private String descripcion;

  @OneToOne
  @JoinColumn(name = "MOTREVDIJ_MOTIVO_NOMBRE", referencedColumnName = "MOTIVO_NOMBRE")
  private MotivoCancelacionEntity motivoEntidad;
}
