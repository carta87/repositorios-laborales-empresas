package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad DisponibilidadEconomicaDetalle. CSWPROC.SM_DISPECON_DETALLE
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_DISPECON_DETALLE", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class DisponibilidadEconomicaDetalleEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Basic(optional = false)
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "DISPECONDETALLE_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SM_DISPECON_DETALLE_SEQ",
      name = "DISPECONDETALLE_SEQ",
      allocationSize = 1)
  @Column(name = "DISPECONDET_ID")
  private Long id;

  @Basic(optional = false)
  @Column(name = "DISPECONDET_FECHA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Basic(optional = false)
  @Column(name = "DISPECONDET_ACCION")
  private String accion;

  @Basic(optional = false)
  @Column(name = "DISPECONDET_MONTO")
  private long monto;

  @Basic(optional = false)
  @Column(name = "DISPECONDET_DISPONIBLE")
  private long valorDisponible;

  @Basic(optional = false)
  @Column(name = "DISPECONDET_ASIGNADO")
  private long valorAsignado;

  @Basic(optional = false)
  @Column(name = "DISPECONDET_PAGADO")
  private long valorPagado;

  @Basic(optional = false)
  @Column(name = "DISPECONDET_USUARIO")
  private String usuario;

  @JoinColumn(name = "DISPECONDET_DISPECONID", referencedColumnName = "DISPECON_ID")
  @ManyToOne(optional = false)
  private DisponibilidadEconomicaEntity disponibilidadEconomica;

  @JoinColumn(name = "DISPECONDET_SMODERCARGID", referencedColumnName = "SMODERCARG_ID")
  @ManyToOne(optional = false)
  private SolicitudModernizacionEntity solicitudPMVC;
}
