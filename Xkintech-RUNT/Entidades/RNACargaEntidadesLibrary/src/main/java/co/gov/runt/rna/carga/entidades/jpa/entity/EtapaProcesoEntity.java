package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad etapas proceso solicitud. CSWPROC.SN_PA_ETAPROCESO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SN_PA_ETAPROCESO", schema = "RUNT")
@Setter
@Getter
public class EtapaProcesoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "ETAPAPROC_ID")
  private String id;

  @Column(name = "ETAPAPROC_DETALLE")
  private String detalle;

  @Column(name = "ETAPAPROC_IDSOLREPOR")
  private long idSolicitudReporte;
}
