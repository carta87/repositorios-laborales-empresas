package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad Declaracion Importaciones Automotor. RUNTPROD.RA_DECIMPAUT
 *
 * @author sebastian.roa
 */
@Entity
@Table(name = "RA_DECIMPAUT", schema = "RUNT")
@Setter
@Getter
public class AutosDeclaracionImportacionEntity implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqAutoId",
      sequenceName = "RUNTPROD.RA_DECIMPAUT_SEQ",
      allocationSize = 1,
      schema = "RUNTPROD")
  @GeneratedValue(generator = "SeqAutoId", strategy = GenerationType.SEQUENCE)
  @Column(name = "DECIMPAUT_IDENTIFIC")
  private long decimpautIdentific;

  @Temporal(TemporalType.DATE)
  @Column(name = "DECIMPAUT_FECHREGIS")
  private Date decimpautFechregis;

  @Column(name = "DECIMPAUT_PRESSERVI_NOREPRSE")
  private BigDecimal decimpautPresserviNoreprse;

  @Column(name = "DECIMPAUT_REGPARIMP_IDENTIFIC")
  private BigDecimal decimpautRegparimpIdentific;

  @Column(name = "DECIMPAUT_REPOENSAM_IDENTIFIC")
  private BigDecimal decimpautRepoensamIdentific;

  @Column(name = "DECIMPAUT_TIPOREGIS")
  private String decimpautTiporegis;

  @Column(name = "DECIMPAUT_VEHIDONAD_IDREGDOC")
  private BigDecimal decimpautVehidonadIdregdoc;

  @Column(name = "DECLIMPOR_NROLEVANT")
  private String declimporNrolevant;

  @ManyToOne
  @JoinColumn(name = "DECIMPAUT_DECLIMPOR_NRODECIMP")
  private DeclaracionImportacionEntity raDeclimpor;

  @ManyToOne
  @JoinColumn(name = "DECIMPAUT_AUTOMOTOR_NROREGVEH")
  private AutomotorEntity raAutomotor;
}
