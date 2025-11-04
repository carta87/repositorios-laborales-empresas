package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad revision dijin sijin. RUNTPROD.RA_REVIDIJIN
 *
 * @author Carrlos Tafur.
 */
@Entity
@Table(name = "RA_REVIDIJIN", schema = "RUNT")
@Setter
@Getter
public class RevisionDijinEntity implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      sequenceName = "RA_REVIDIJIN_SEQ",
      name = "LogRevisionDijinEntidadSeq",
      allocationSize = 1,
      schema = "RUNTPROD")
  @GeneratedValue(generator = "LogRevisionDijinEntidadSeq", strategy = GenerationType.SEQUENCE)
  @Column(name = "REVIDIJIN_IDENTIFIC")
  private long id;

  @Column(name = "REVIDIJIN_AUTOTRANS_IDAUTTRA")
  private BigDecimal revidijinAutotransIdauttra;

  @Column(name = "REVIDIJIN_ESTADOCUM_NOMBRE")
  private String estadoDocumNombre;

  @Column(name = "REVIDIJIN_FECHEXPED")
  private Timestamp fechaExpedicion;

  @Column(name = "REVIDIJIN_FECHREGIS")
  private Timestamp fechaRegistro;

  @JoinColumn(name = "REVIDIJIN_MOTRECREV_NOMBRE")
  @ManyToOne(cascade = CascadeType.PERSIST)
  private MotivoRechazoDijinEntity revidijinMotrecrevNombre;

  @JoinColumn(name = "REVIDIJIN_MOTREVDIJ_NOMBRE")
  @ManyToOne
  private MotivoRevisionDijinEntity revidijinMotrevdijNombre;

  @JoinColumn(name = "REVIDIJIN_MUNICPIO_DIVIPOL")
  @ManyToOne
  private MunicipioEntity municipioDivipol;

  @Column(name = "REVIDIJIN_NUMCERTIF")
  private String numeroCertificado;

  @Column(name = "REVIDIJIN_OBSERVACI")
  private String observacivaciones;

  @JoinColumn(name = "REVIDIJIN_PERSONA_IDPERSPRO")
  @ManyToOne
  private PersonaHQEntity personaIdperspro;

  @JoinColumn(name = "REVIDIJIN_PERSONA_IDPERSTEC")
  @ManyToOne
  private PersonaHQEntity personaIdperstec;

  @Temporal(TemporalType.DATE)
  @Column(name = "REVIDIJIN_PLADESFIS")
  private Date revidijinPladesfis;

  @JoinColumn(name = "REVIDIJIN_RESREVDIJ_NOMBRE")
  @ManyToOne
  private ResultadoRevisionDijinEntity revidijinResrevdijNombre;

  @Column(name = "REVIDIJIN_USUAREGIS")
  private String usuarioRegistrado;

  // bi-directional many-to-one association to RaAutomotor
  @ManyToOne
  @JoinColumn(name = "REVIDIJIN_AUTOMOTOR_NROREGVEH")
  private AutomotorEntity automotor;
}
