package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad log proceso. SC_LOGVALCREI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_LOGVALCREI", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class LogValidacionCreiEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqLogValidacioncreiId",
      sequenceName = "SC_LOGVALCREI_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqLogValidacioncreiId", strategy = GenerationType.SEQUENCE)
  @Column(name = "LOGVALCREI_ID")
  private Long logvalcreiId;

  @Column(name = "LOGVALCREI_FECSIS")
  @Temporal(TemporalType.DATE)
  private Date logvalcreiFecsis;

  @Column(name = "LOGVALCREI_CODVAL")
  private String logvalcreiCodval;

  @Column(name = "LOGVALCREI_RESLTDO")
  private String logvalcreiResltdo;

  @Column(name = "LOGVALCREI_CODRECH")
  private String logvalcreiCodrech;

  @Column(name = "LOGVALCREI_DESRECH")
  private String logvalcreiDesrech;

  @JoinColumn(name = "LOGVALCREI_POSTUCREI_ID", referencedColumnName = "POSTUCREI_IDENTIFIC")
  @ManyToOne(optional = false)
  private PostulacionCreiEntity postulacionCrei;
}
