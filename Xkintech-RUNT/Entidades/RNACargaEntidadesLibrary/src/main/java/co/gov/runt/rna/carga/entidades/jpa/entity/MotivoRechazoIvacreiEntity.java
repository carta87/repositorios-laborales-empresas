package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad MotivoRechazoIvacreiEntity. CSWPROC.SC_PA_MOTRECHAZO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_PA_MOTRECHAZO", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class MotivoRechazoIvacreiEntity {
  @Id
  @Column(name = "MOTRECHAZO_ID")
  private Long motrechazoId;

  @Column(name = "MOTRECHAZO_CODIGO")
  private String motrechazoCodigo;

  @Column(name = "MOTRECHAZO_DESCRIPCION")
  private String motrechazoDescripcion;

  @Column(name = "MOTRECHAZO_FECHAREG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date motrechazoFechareg;
}
