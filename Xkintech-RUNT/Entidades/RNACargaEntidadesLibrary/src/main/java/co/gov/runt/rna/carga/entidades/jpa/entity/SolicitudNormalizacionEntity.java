package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad solicitud ciudadano. CSWPROC.SN_SOLNORMACARG
 *
 * @since 1.0.0
 */
@Entity
@Getter
@Setter
@Table(name = "SN_SOLNORMACARG", schema = "RUNT")
@Cacheable(false)
public class SolicitudNormalizacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SNORMACARG_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SN_SOLNORMACARG_SEQ",
      name = "SNORMACARG_SEQ",
      allocationSize = 1)
  @Column(name = "SNORMACARG_ID")
  private Long id;

  @Column(name = "SNORMACARG_FECHAREG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @JoinColumn(name = "SNORMACARG_SOLPROCIUDID", referencedColumnName = "SOLPROCIUD_ID")
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private SolicitudProcesoCiudadanoEntity solicitudCiudadano;

  @JoinColumn(name = "SNORMACARG_ESTADO", referencedColumnName = "ESTADO_ID")
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private EstadoNormalizacionEntity estado;

  @OneToMany(cascade = CascadeType.ALL, mappedBy = "solicitudPNVC")
  private List<DatosVehiNormalizacionEntity> datosVehiculo;

  @Column(name = "SNORMACARG_VALOR_CAUCION")
  private Long valorCaucion;

  @Column(name = "SNORMACARG_NROCERTGEN")
  private Long numeroCertificadoGenerado;
}
