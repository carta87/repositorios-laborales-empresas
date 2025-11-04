package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad solicitud CSWPROC.GE_SOLICITUD
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "GE_SOLICITUD", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class SolicitudEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "IDENSOLIC_SEQ")
  @SequenceGenerator(
      sequenceName = "SOLICITUD_IDENSOLIC_SEQ",
      name = "IDENSOLIC_SEQ",
      allocationSize = 1,
      schema = "CSWPROC")
  @Column(name = "SOLICITUD_IDENSOLIC")
  @NotNull
  private Long id;

  @Column(name = "SOLICITUD_PERSONA_NRODOCUME")
  private String numeroDocumentoPersona;

  @Column(name = "SOLICITUD_PLACA_NUMPLACA")
  private String numPlaca;

  @Column(name = "SOLICITUD_FECHREGIS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "SOLICITUD_FECHVIGEN")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaVigencia;

  @Column(name = "SOLICITUD_FECHEJECU")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaEjecucion;
}
