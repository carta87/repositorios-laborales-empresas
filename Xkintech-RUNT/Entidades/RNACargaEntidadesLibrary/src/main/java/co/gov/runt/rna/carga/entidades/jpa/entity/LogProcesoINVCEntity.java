package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad log proceso. CSWPROC.INVC_LOGPROCESO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "INVC_LOGPROCESO", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class LogProcesoINVCEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "LOGPROCESO_SEQ")
  @SequenceGenerator(
      sequenceName = "INVC_LOGPROCESO_SEQ",
      name = "LOGPROCESO_SEQ",
      allocationSize = 1,
      schema = "CSWPROC")
  @Column(name = "LOGPROCESO_ID")
  @Basic(optional = false)
  @NotNull
  private Long id;

  @Column(name = "LOGPROCESO_SOLPROCIUD_ID")
  @Basic(optional = false)
  @NotNull
  private long idSolicitud;

  @Column(name = "LOGPROCESO_FECHA")
  @Temporal(TemporalType.TIMESTAMP)
  @NotNull
  @Basic(optional = false)
  private Date fechaProceso;

  @Column(name = "LOGPROCESO_ESTADO_ANT")
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 200)
  private String estadoAnterior;

  @Column(name = "LOGPROCESO_ESTADO_NUE")
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 200)
  private String estadoNuevo;

  @Column(name = "LOGPROCESO_USUARIO_REG")
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 50)
  private String usuarioRegistra;

  @Column(name = "LOGPROCESO_DESCRIPCION")
  @Size(max = 4000)
  private String descripcion;

  @Column(name = "LOGPROCESO_PERSONA_NOMBRE")
  @Size(max = 200)
  private String personaNombre;
}
