package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad TarifaTipoProceso. RUNTPROD.PA_TATIPCOLQ
 *
 * @since 1.0.0
 */
@Entity
@Cacheable(false)
@Table(name = "PA_TATIPCOLQ", schema = "RUNT")
@Data
@NoArgsConstructor
public class TarifaTipoProcesoEntity implements Serializable {
  @Id
  @Column(name = "TATIPCOLQ_IDENTIFIC")
  private Long id;

  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "TATIPCOLQ_TIPCONLIQ_IDENTIFIC")
  private TipoProcesoHQEntity tipoProceso;

  @Column(name = "TATIPCOLQ_TARIFAMT")
  private BigDecimal tarifaMT;

  @Column(name = "TATIPCOLQ_TARIFRUNT")
  private BigDecimal tarifaRUNT;

  @Column(name = "TATIPCOLQ_FECHREGIS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "TATIPCOLQ_FECHVIGEN")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaVigencia;
}
