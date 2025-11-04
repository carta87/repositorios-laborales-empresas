package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad log proceso. CSWPROC.SM_LOGPROCESO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_LOGPROCESO", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class LogProcesoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "LOGPROCESO_ID")
  private Long id;

  @Column(name = "LOGPROCESO_SOLPROCIUD_ID")
  private long idSolicitud;

  @Column(name = "LOGPROCESO_FECHA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaProceso;

  @Column(name = "LOGPROCESO_ESTADO_ANT")
  private String estadoAnterior;

  @Column(name = "LOGPROCESO_ESTADO_NUE")
  private String estadoNuevo;

  @Column(name = "LOGPROCESO_USUARIO_REG")
  private String usuarioRegistra;

  @Column(name = "LOGPROCESO_DESCRIPCION")
  private String descripcion;

  @Column(name = "LOGPROCESO_PERSONA_NOMBRE")
  private String personaNombre;
}
