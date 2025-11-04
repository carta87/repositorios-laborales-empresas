package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import javax.persistence.*;
import lombok.Data;

/**
 * Entidad Liquidación Ciudadano. CSWPROC.SC_LQPROCESOS
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_LQPROCESOS", schema = "RUNT")
@Cacheable(false)
@Data
public class LiquidacionCiudadanoEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqLiquidacionCiudadanoId",
      sequenceName = "SC_LQPROCESOS_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqLiquidacionCiudadanoId", strategy = GenerationType.SEQUENCE)
  @Column(name = "LQPROCESOS_ID")
  private long lqprocesosId;

  @Column(name = "LQPROCESOS_FECHREG")
  @Temporal(TemporalType.DATE)
  private Date lqprocesosFechreg;

  @Column(name = "LQPROCESOS_VIGENPAGO")
  @Temporal(TemporalType.DATE)
  private Date lqprocesosVigenpago;

  @Column(name = "LQPROCESOS_VALORUNT")
  private BigDecimal lqprocesosValorunt;

  @Column(name = "LQPROCESOS_FORMPAGO")
  private String lqprocesosFormpago;

  @Column(name = "LQPROCESOS_FECHAUSO")
  @Temporal(TemporalType.DATE)
  private Date lqprocesosFechauso;

  @Column(name = "LQPROCESOS_ESTADO")
  private String lqprocesosEstado;

  @Column(name = "LQPROCESOS_FECHAPAGO")
  @Temporal(TemporalType.DATE)
  private Date lqprocesosFechapago;

  @Column(name = "LQPROCESOS_FECHACT")
  @Temporal(TemporalType.DATE)
  private Date lqprocesosFechact;

  @JoinColumn(name = "LQPROCESOS_LQPROCTRA_IDENTIFIC", referencedColumnName = "LQPROCTRA_IDENTIFIC")
  @ManyToOne(optional = false)
  private LiquidacionProcesoHQEntity liquidacionProcesoHQ;

  @JoinColumn(name = "LQPROCESOS_SOLPROCIUD_ID", referencedColumnName = "SOLPROCIUD_ID")
  @ManyToOne(optional = false)
  private SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano;

  @OneToMany(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinTable(
      name = "SC_LQPROCE_LQPROCEPSE",
      joinColumns = @JoinColumn(name = "LQPROCELQPROPSE_PROCE_ID"),
      inverseJoinColumns = @JoinColumn(name = "LQPROCELQPROPSE_PROCEPSE_ID"))
  @OrderBy("lqprocepseId DESC")
  private List<TransaccionPSEEntity> transaccionesPse;

  @Column(name = "LQPROCESOS_VALORIVA")
  private BigDecimal lqprocesosValorIva;

  @Column(name = "LQPROCESOS_UTILIZADO")
  private String lqprocesosUtilizado;
}
