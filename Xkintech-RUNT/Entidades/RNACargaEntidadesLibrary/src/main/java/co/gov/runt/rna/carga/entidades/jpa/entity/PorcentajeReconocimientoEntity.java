package co.gov.runt.rna.carga.entidades.jpa.entity;

import com.sun.istack.NotNull;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad Porcentaje de reconocimiento. CSWPROC.SM_PORCENTRECONO
 *
 * @author Andres.Forero
 */
@Entity
@Table(name = "SM_PORCENTRECONO", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class PorcentajeReconocimientoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "PORCENTRECON_SEQ")
  @SequenceGenerator(
      sequenceName = "SM_PORCENTRECONO_SEQ",
      name = "PORCENTRECON_SEQ",
      allocationSize = 1,
      schema = "CSWPROC")
  @Column(name = "PORCENTRECONO_ID")
  @NotNull
  private Long id;

  @JoinColumn(name = "PORCENTRECONO_SUBTIPOPROC", referencedColumnName = "SUBTIPOPROC_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private SubTipoProcesoEntity subtipoProceso;

  @Column(name = "PORCENTRECONO_FECHAINICIAL")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaInicial;

  @Column(name = "PORCENTRECONO_FECHAFINAL")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaFinal;

  @Column(name = "PORCENTRECONO_PORCENTAJE")
  private Short porcentaje;

  @Column(name = "PORCENTRECONO_PORCTECLIM")
  private Short porcentajeTecnLimpias;
}
