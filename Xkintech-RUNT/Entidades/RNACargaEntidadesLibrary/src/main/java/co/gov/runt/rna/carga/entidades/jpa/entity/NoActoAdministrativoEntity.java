package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad No de acto administrativo. CSWPROC.NO_ACTO_ADMINISTRATIVO
 *
 * @since 1.0.0
 */
@Entity
@Getter
@Setter
@Table(name = "NO_ACTO_ADMINISTRATIVO", schema = "RUNT")
public class NoActoAdministrativoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "ACTOADMIN_ID")
  private Long id;

  @Column(name = "ACTOADMIN_ACTO_ADMIN")
  private String numeroActoAdmin;

  @Column(name = "ACTOADMIN_RUTA_ACTO_ADMIN")
  private String ruta;

  @Column(name = "ACTOADMIN_ESTADO")
  private String estado;

  @Column(name = "ACTOADMIN_FREG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "ACTOADMIN_USERREG")
  private String usuarioRegistra;

  @Column(name = "ACTOADMIN_FACT")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaActualizacion;

  @Column(name = "ACTOADMIN_USERACT")
  private String usuacioActualizacion;

  @JoinColumn(name = "ACTOADMIN_MATRICULA_IRREG_ID", referencedColumnName = "MATRIRRE_ID")
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private NoMatriculasIrregularesEntity noMatriculaIrregular;
}
