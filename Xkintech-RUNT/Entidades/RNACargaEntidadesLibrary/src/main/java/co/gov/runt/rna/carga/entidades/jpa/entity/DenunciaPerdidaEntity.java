package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.sql.Timestamp;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad DenunciaPerdidaEntidad. RUNTPROD.RA_DENUPERDI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RA_DENUPERDI", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class DenunciaPerdidaEntity {

  @Id
  @SequenceGenerator(
      name = "SeqDenunciaPerdidaId",
      sequenceName = "RA_DENUPERDI_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqDenunciaPerdidaId", strategy = GenerationType.SEQUENCE)
  @Column(name = "DENUPERDI_IDENTIFIC")
  private Long id;

  @Column(name = "DENUPERDI_FECHDENUN")
  private Timestamp fechaDenuncia;

  @Column(name = "DENUPERDI_ESTADOCUM_NOMBRE")
  private String estadoDocumento; // Tabla PA_ESTADOCUM

  @JoinColumn(name = "DENUPERDI_AUTOMOTOR_NROREGVEH", referencedColumnName = "AUTOMOTOR_NROREGVEH")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private AutomotorEntity idAutomotor;

  @Column(name = "DENUPERDI_USUAREGIS")
  private Long idUsuario;

  @Column(name = "DENUPERDI_HECHOS")
  private String hechosPerdida;

  @Column(name = "DENUPERDI_MUNICPIO_DIVIPOL")
  private Long idMunicipioDenuncia;

  @Column(name = "DENUPERDI_FECHEXPED")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaExpedicion;

  @Column(name = "DENUPERDI_DIRECCION")
  private String direcionDenuncia;

  @Column(name = "DENUPERDI_MUNICPIO_PERDIDA")
  private Long idMunicipioPerdida;

  @Column(name = "DENUPERDI_NUMCERTIF")
  private String numeroCertificado;
}
