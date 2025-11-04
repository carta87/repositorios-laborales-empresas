package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Tabla que almacena los LOGs de validaciones.
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_LOGVALIDA", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class LogValidaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "LOGVALIDA_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SC_LOGVALIDA_SEQ",
      name = "LOGVALIDA_SEQ",
      allocationSize = 1)
  @Column(name = "LOGVALIDA_ID")
  private Long id;

  @Column(name = "LOGVALIDA_RESULVAL")
  private String resultadoValidacion;

  @Column(name = "LOGVALIDA_FECHORA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaValidacion;

  @Column(name = "LOGVALIDA_DESCRIPCI")
  private String descripcion;

  @Column(name = "LOGVALIDA_MOTRECHAZ_CODMOTIVO")
  private String codigoMotivoRechazo;

  @Column(name = "LOGVALIDA_TIPOVALID_CODVALIDA")
  private String tipoValidacion;

  @Column(name = "LOGVALIDA_SOLPROCIUD_ID")
  private Long idSolicitud;
}
