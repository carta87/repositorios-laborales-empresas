package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad Declaracion Importaciones. RUNTPROD.RA_DECLIMPOR
 *
 * @author sebastian.roa
 */
@Entity
@Table(name = "RA_DECLIMPOR", schema = "RUNT")
@Setter
@Getter
public class DeclaracionImportacionEntity implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      sequenceName = "RUNTPROD.RA_DECLIMPOR_SEQ",
      name = "SeqDecId",
      allocationSize = 1,
      schema = "RUNTPROD")
  @GeneratedValue(generator = "SeqDecId", strategy = GenerationType.SEQUENCE)
  @Column(name = "DECLIMPOR_NRODECIMP")
  private long declimporNrodecimp;

  @Column(name = "DECLIMPOR_DECLIMPOR")
  private String declimporDeclimpor;

  @Column(name = "DECLIMPOR_DECLSIMPL")
  private String declimporDeclsimpl;

  @Column(name = "DECLIMPOR_ESTADO_NOMBRE")
  private String declimporEstadoNombre;

  @Temporal(TemporalType.DATE)
  @Column(name = "DECLIMPOR_FECDECIMP")
  private Date declimporFecdecimp;

  @Temporal(TemporalType.DATE)
  @Column(name = "DECLIMPOR_FECHLEVAN")
  private Date declimporFechlevan;

  @Column(name = "DECLIMPOR_NROLEVANT")
  private String declimporNrolevant;

  @Column(name = "DECLIMPOR_NUMEIDENT")
  private String declimporNumeident;

  @Column(name = "DECLIMPOR_SUBPARARA")
  private String declimporSubparara;

  @Column(name = "DECLIMPOR_TIPOIDENT_IDTIPIDE")
  private String declimporTipoidentIdtipide;

  // bi-directional many-to-one association to AutosDeclaracionImportacion
  @OneToMany(mappedBy = "raDeclimpor")
  private List<AutosDeclaracionImportacionEntity> raDecimpauts;
}
