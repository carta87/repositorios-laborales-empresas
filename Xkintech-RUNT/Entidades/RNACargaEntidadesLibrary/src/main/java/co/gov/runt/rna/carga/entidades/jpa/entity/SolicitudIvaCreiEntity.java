package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad solicitud iva crei. CSWPROC.SC_SOLIVACREI
 *
 * @since 1.0.0
 */
@Entity
@Getter
@Setter
@Table(name = "SC_SOLIVACREI", schema = "RUNT")
@Cacheable(false)
public class SolicitudIvaCreiEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SOLIVACREI_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SC_SOLIVACREI_SEQ",
      name = "SOLIVACREI_SEQ",
      allocationSize = 1)
  @Column(name = "SOLIVACREI_ID")
  private Long id;

  @Column(name = "SOLIVACREI_FECHAINICIOTO")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaInicio;

  @Column(name = "SOLIVACREI_FECHAFINTO")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaFin;

  @Column(name = "SOLIVACREI_VINNUEVO")
  private String vinNuevo;

  @Column(name = "SOLIVACREI_TAROPERANUMTO")
  private String numeroTarjetaOperacion;

  @Column(name = "SOLIVACREI_NROREGVEH")
  private Long numeroRegistroVehicular;

  @JoinColumn(name = "SOLIVACREI_SOLPROCIUDID", referencedColumnName = "SOLPROCIUD_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano;

  @Column(name = "SOLIVACREI_AUTORIDADTO")
  private BigInteger idAutoridadTransito;

  @JoinColumn(name = "SOLIVACREI_RADIOACCION", referencedColumnName = "RADIACCIO_IDRADIO")
  @ManyToOne(optional = false)
  private RadioAccionEntity idRadioAccion;

  @Column(name = "SOLIVACREI_EMPRESAAFILIACION")
  private String nombreEmpresaAfiliadora;

  @Column(name = "SOLIVACREI_FTHCARROCERIA")
  private String solivacreiFthCarroceria;

  @Column(name = "SOLIVACREI_ENTFINANCIERA")
  private String solivacreiEntidadFinanciera;

  @Column(name = "SOLIVACREI_LEASING")
  private String solivacreiLeasing;

  @Column(name = "SOLIVACREI_MODTRANS")
  private Integer modalidadTransito;

  @Column(name = "SOLIVACREI_MODSERV")
  private Integer tipoServicio;

  @Column(name = "SOLIVACREI_PLAZO")
  private Integer plazo;

  @Column(name = "SOLIVACREI_CREIEXC")
  private Integer creiExclusion;

  @Column(name = "SOLIVACREI_CLASAUT")
  private Integer claseAutorizada;
}
