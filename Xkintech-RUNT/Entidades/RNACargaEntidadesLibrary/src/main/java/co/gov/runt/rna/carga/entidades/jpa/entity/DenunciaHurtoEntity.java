package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.sql.Timestamp;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad DenunciaHurtoEntidad. RUNTPROD.RA_DENUHURTO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RA_DENUHURTO", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class DenunciaHurtoEntity {

  /** Constructor */
  @Id
  @SequenceGenerator(
      name = "SeqDenunciaHurtoId",
      sequenceName = "RA_DENUHURTO_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqDenunciaHurtoId", strategy = GenerationType.SEQUENCE)
  @Column(name = "DENUHURTO_IDENTIFIC")
  private Long id;

  /** Constructor */
  @Column(name = "DENUHURTO_FECHEXPED")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaExpedicion;

  /** Constructor */
  @JoinColumn(name = "DENUHURTO_AUTOMOTOR_NROREGVEH", referencedColumnName = "AUTOMOTOR_NROREGVEH")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private AutomotorEntity idAutomotor;

  /** Constructor */
  @Column(name = "DENUHURTO_FECHHURTO")
  private Timestamp fechaHurto;

  /** Constructor */
  @Column(name = "DENUHURTO_ESTADOCUM_NOMBRE")
  private String estadoDocumento;

  /** Constructor */
  @JoinColumn(name = "DENUHURTO_MUNICPIO_DIVIPOL", referencedColumnName = "MUNICPIO_DIVIPOL")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private MunicipioEntity idMunicipioDenuncia;

  /** Constructor */
  @Column(name = "DENUHURTO_DIRECCION")
  private String direccionDenuncia;

  /** Constructor */
  @JoinColumn(name = "DENUHURTO_MUNICPIO_HURTO", referencedColumnName = "MUNICPIO_DIVIPOL")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private MunicipioEntity idMunicipioHurto;

  /** Constructor */
  @Column(name = "DENUHURTO_HECHOS")
  private String hechosHurto;

  /** Constructor */
  @Column(name = "DENUHURTO_USUAREGIS")
  private Long idUsuario;

  /** Constructor */
  @Column(name = "DENUHURTO_NUMCERTIF")
  private String numeroCertificado;
}
