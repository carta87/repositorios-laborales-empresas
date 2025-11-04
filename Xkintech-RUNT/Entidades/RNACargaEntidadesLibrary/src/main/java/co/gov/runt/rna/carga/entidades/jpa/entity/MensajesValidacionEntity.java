package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad mensajes val. CSWPROC.SC_PA_MENSAJESVAL
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_PA_MENSAJESVAL", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class MensajesValidacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqMensajesValidacion",
      sequenceName = "SC_PA_MENSAJESVAL_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqMensajesValidacion", strategy = GenerationType.SEQUENCE)
  @Column(name = "MENSAJESVAL_ID")
  private Long mensajesvalId;

  @Column(name = "MENSAJESVAL_COD")
  private String mensajesvalCod;

  @Column(name = "MENSAJESVAL_MSJ")
  private String mensajesvalMsj;

  @Column(name = "MENSAJESVAL_FREG")
  @Temporal(TemporalType.DATE)
  private Date mensajesvalFreg;

  @Column(name = "MENSAJESVAL_FACT")
  @Temporal(TemporalType.DATE)
  private Date mensajesvalFact;

  @Column(name = "MENSAJESVAL_TITULO")
  private String mensajesvalTitulo;
}
