package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad log proceso. CSWPROC.SC_LOGVALIDACION
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_LOGVALIDACION", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class LogValidacionProcesosEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqLogValidacionProcesos",
      sequenceName = "SC_LOGVALIDACION_SQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqLogValidacionProcesos", strategy = GenerationType.SEQUENCE)
  @Column(name = "LOGVALIDACION_ID")
  private Long logvalidacionId;

  @Column(name = "LOGVALIDACION_FECHA_REG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date logvalidacionFechaReg;

  @Column(name = "LOGVALIDACION_RESULTADO")
  private String logvalidacionResultado;

  @Column(name = "LOGVALIDACION_CODVAL")
  private Integer logvalidacionCodval;

  @Column(name = "LOGVALIDACION_DESCAUSALRECH")
  private String logvalidacionDescausalrech;

  @Column(name = "LOGVALIDACION_CODRECHAZO")
  private String logvalidacionCodrechazo;

  @Column(name = "LOGVALIDACION_MENSAJE")
  private String logvalidacionMensaje;

  @JoinColumn(name = "LOGVALIDACION_SOLPROCIUD_ID", referencedColumnName = "SOLPROCIUD_ID")
  @ManyToOne(optional = false)
  private SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano;

  @JoinColumn(name = "LOGVALIDACION_TIPOPROCESO", referencedColumnName = "TIPOPROCESO_ID")
  @ManyToOne(optional = false)
  private TipoProcesoEntity tipoProceso;

  @Override
  public String toString() {
    return "LogValidacionProcesos{"
        + "logvalidacionId="
        + logvalidacionId
        + ", logvalidacionFechaReg="
        + logvalidacionFechaReg
        + ", logvalidacionResultado="
        + logvalidacionResultado
        + ", logvalidacionCodval="
        + logvalidacionCodval
        + ", logvalidacionDescausalrech="
        + logvalidacionDescausalrech
        + ", logvalidacionCodrechazo="
        + logvalidacionCodrechazo
        + ", logvalidacionMensaje="
        + logvalidacionMensaje
        + ", solicitudProcesoCiudadano="
        + solicitudProcesoCiudadano
        + ", tipoProceso="
        + tipoProceso
        + '}';
  }
}
