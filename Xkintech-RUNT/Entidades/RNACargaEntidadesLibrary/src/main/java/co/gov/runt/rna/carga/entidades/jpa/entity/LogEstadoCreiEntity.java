package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad log estado crei. CSWPROC.SC_LOGESTCREI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_LOGESTCREI", schema = "RUNT")
@Setter
@Getter
public class LogEstadoCreiEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Basic(optional = false)
  @NotNull
  @SequenceGenerator(
      name = "SeqLogEstadoId",
      sequenceName = "SC_LOGESTCREI_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqLogEstadoId", strategy = GenerationType.SEQUENCE)
  @Column(name = "LOGESTCREI_ID")
  private BigDecimal logestcreiId;

  @Basic(optional = false)
  @NotNull
  @Column(name = "LOGESTCREI_FECAMBIO")
  @Temporal(TemporalType.TIMESTAMP)
  private Date logestcreiFecambio;

  @Size(max = 250)
  @Column(name = "LOGESTCREI_DESCRIPCION")
  private String logestcreiDescripcion;

  @JoinColumn(name = "LOGESTCREI_POSTUCREI_ID", referencedColumnName = "POSTUCREI_IDENTIFIC")
  @ManyToOne(optional = false)
  private PostulacionCreiEntity logestcreiPostucreiId;

  @JoinColumn(name = "LOGESTCREI_MOTRECHAZO_ID", referencedColumnName = "MOTRECHAZO_ID")
  @ManyToOne
  private MotivoRechazoCreiEntity logestcreiMotrechazoId;

  @JoinColumn(name = "LOGESTCREI_ESTSOLCREI_ID", referencedColumnName = "ESTSOLCREI_ID")
  @ManyToOne(optional = false)
  private EstadoSolicitudCreiEntity logestcreiEstsolcreiId;
}
