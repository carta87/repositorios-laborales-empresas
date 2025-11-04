package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad log certificado. CSWPROC.SN_LOGCERTIFICADO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SN_LOGCERTIFICADO", schema = "RUNT")
@Setter
@Getter
public class LogProcesoCertificadoEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SN_LOGCERTIFICADO_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SN_LOGCERTIFICADO_SEQ",
      name = "SN_LOGCERTIFICADO_SEQ",
      allocationSize = 1)
  @Column(name = "LOGCERTI_ID")
  private long id;

  @Column(name = "LOGCERTI_FECHAREG")
  @Temporal(TemporalType.DATE)
  private Date fechaRegistro;

  @Column(name = "LOGCERTI_SOLPROCIUD_ID")
  private Long idSolicitud;

  // bi-directional many-to-one association to SNEtaproceso
  @ManyToOne
  @JoinColumn(name = "LOGCERTI_ETAPAPROCESO")
  private EtapaProcesoEntity etapaProceso;
}
