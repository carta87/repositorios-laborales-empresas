package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad flujos permitidos modrnizacion dependiendo de su estado actual CSWPROC.SM_PA_FLUJESTA
 *
 * @author Carlos Tafur.
 */
@Entity
@Table(name = "SM_PA_FLUJESTA", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class FlujoEstadoModernizacionEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "FLUJESTA_ID")
  private Long flujestaId;

  @Column(name = "FLUJESTA_EST_ACTUAL_COD")
  private String flujestaEstActualCod;

  @Column(name = "FLUJESTA_EST_PERMITIDO_COD")
  private String flujestaEstPermitidoCod;

  @Column(name = "FLUJESTA_DESISTIMIENTO")
  private String flujestaDesistimiento;
}
