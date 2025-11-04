package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad DisponibilidadEconomica. CSWPROC.SM_DISPONIBECONOM
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_DISPONIBECONOM", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class DisponibilidadEconomicaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Basic(optional = false)
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "DISPONIBECONOM_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SM_DISPONIBECONOM_SEQ",
      name = "DISPONIBECONOM_SEQ",
      allocationSize = 1)
  @Column(name = "DISPECON_ID")
  private Long id;

  @Basic(optional = false)
  @Column(name = "DISPECON_CDP")
  private String nroCDP;

  @Basic(optional = false)
  @Column(name = "DISPECON_VALOR")
  private long valorCDP;

  @Basic(optional = false)
  @Column(name = "DISPECON_FECHAREG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Basic(optional = false)
  @Column(name = "DISPECON_DISPONIBLE")
  private long valorDisponible;

  @Basic(optional = false)
  @Column(name = "DISPECON_ASIGNADO")
  private long valorAsignado;

  @Basic(optional = false)
  @Column(name = "DISPECON_PAGADO")
  private long valorPagado;

  @Basic(optional = false)
  @Column(name = "DISPECON_ESTADO")
  private String estado;

  @Temporal(TemporalType.DATE)
  @Column(name = "DISPECON_CDPFECHINI")
  private Date fechaInicioCDP;

  @Temporal(TemporalType.DATE)
  @Column(name = "DISPECON_CDPFECHFIN")
  private Date fechaFinCDP;
}
