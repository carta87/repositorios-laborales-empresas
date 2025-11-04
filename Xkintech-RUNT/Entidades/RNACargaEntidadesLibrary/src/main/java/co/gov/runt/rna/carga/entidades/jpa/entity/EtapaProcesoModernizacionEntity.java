package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad etapas proceso de solicitud. CSWPROC.SM_PA_ETAPAPROCESO.
 *
 * @author Carlos Tafur.
 */
@Entity
@Table(name = "SM_PA_ETAPAPROCESO", schema = "RUNT")
@Setter
@Getter
public class EtapaProcesoModernizacionEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "ETAPAPROC_ID")
  private String id;

  @Column(name = "ETAPAPROC_DETALLE")
  private String detalle;

  @Column(name = "ETAPAPROC_IDSOLREPOR")
  private Long idSolicitudReporte;
}
