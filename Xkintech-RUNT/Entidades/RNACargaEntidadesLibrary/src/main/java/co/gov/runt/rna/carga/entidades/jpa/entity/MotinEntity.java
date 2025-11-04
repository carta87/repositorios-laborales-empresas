package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad motin, sedicion, incineracion o asonada de vehiculos de carga. RA_MOTSEDASO
 * RUNTPROD.RA_MOTSEDASO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RA_MOTSEDASO", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class MotinEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "MOTSEDASO_IDENTIFIC")
  private Long id;

  @Column(name = "MOTSEDASO_AUTOMOTOR_NROREGVEH")
  private Long automotor;

  @Column(name = "MOTSEDASO_ESTADOCUM_NOMBRE")
  private String estado;

  @Column(name = "MOTSEDASO_FECHEXPED")
  @Temporal(TemporalType.DATE)
  private Date fechaExpedicion;

  @Column(name = "MOTSEDASO_FECHSUCES")
  @Temporal(TemporalType.DATE)
  private Date fechaSuceso;

  @JoinColumn(
      name = "MOTSEDASO_AUTOMOTOR_NROREGVEH",
      referencedColumnName = "AUTOMOTOR_NROREGVEH",
      insertable = false,
      updatable = false)
  @ManyToOne
  private AutomotorEntity automotorEntity;
}
