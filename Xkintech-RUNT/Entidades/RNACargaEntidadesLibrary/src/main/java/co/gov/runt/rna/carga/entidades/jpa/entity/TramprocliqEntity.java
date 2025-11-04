package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * TramprocliqEntity CSWPROC.SC_PA_TRAMPROCLIQ
 *
 * @author Ddiaz
 */
@Entity
@Table(name = "SC_PA_TRAMPROCLIQ", schema = "RUNT")
@Getter
@Setter
public class TramprocliqEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "TRAMPROCLIQ_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SC_PA_TRAMPROCLIQ_SEQ",
      name = "TRAMPROCLIQ_SEQ",
      allocationSize = 1)
  @Column(name = "TRAMPROCLIQ_ID")
  private Long id;

  @Column(name = "TRAMPROCLIQ_TIPOPROID")
  private Long tipoProceso;

  @Column(name = "TRAMPROCLIQ_SUBTIPOID")
  private Long subTipoProceso;

  @Column(name = "TRAMPROCLIQ_TRAMITEID")
  private Long idTramite;
}
