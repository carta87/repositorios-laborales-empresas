package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;

/**
 * Entidad flujo estados proceso. CSWPROC.INVC_PA_FLUJESTA
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "INVC_PA_FLUJESTA", schema = "RUNT")
@Cacheable(false)
public class FlujoEstadoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "FLUJESTA_ID")
  private Long id;

  @Column(name = "FLUJESTA_EST_ACTUAL_COD")
  private String codigoActual;

  @Column(name = "FLUJESTA_EST_PERMITIDO_COD")
  private String codigoPermitido;

  @Column(name = "FLUJESTA_DESISTIMIENTO")
  private String desistimiento;
}
