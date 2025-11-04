/** SolicitudINVCEntidad 17/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Clase mapeada con los datos de la solicitud
 *
 * @version 1.0.0
 * @author mrebollo
 */
@Entity
@Table(name = "INVC_SOLICITUD", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
@NoArgsConstructor
public class SolicitudINVCEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructor */
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SOLICITUD_INVC_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.INVC_SOLICITUD_SEQ",
      name = "SOLICITUD_INVC_SEQ",
      allocationSize = 1)
  @Basic(optional = false)
  @NotNull
  @Column(name = "SOLINVC_ID")
  private Long solinvcId;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Column(name = "SOLINVC_FECHAREG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date solinvcFechareg;

  /** Constructor */
  @Column(name = "SOLINVC_NROREGVEH")
  private Long solinvcNroregveh;

  /** Constructor */
  @OneToMany(cascade = CascadeType.ALL, mappedBy = "detinvcSolicitud", fetch = FetchType.LAZY)
  private List<DetalleSolicitudINVCEntity> detalleSolicitudINVCEntidadList;

  /** Constructor */
  @OneToMany(cascade = CascadeType.ALL, mappedBy = "invcanexoSolinvcId", fetch = FetchType.LAZY)
  private List<DocumentosAnexoEntity> documentosAnexoEntidadList;

  /** Constructor */
  @OneToMany(cascade = CascadeType.ALL, mappedBy = "datvenSolinvc", fetch = FetchType.LAZY)
  private List<DatosVentaFacturaEntity> datosVentaFacturaEntidadList;

  /** Constructor */
  @OneToMany(cascade = CascadeType.ALL, mappedBy = "propinvcSolinvcId", fetch = FetchType.LAZY)
  private List<PropietarioINVEntity> propietarioEntidadList;

  /** Constructor */
  @JoinColumn(name = "SOLINVC_ESTADO", referencedColumnName = "ESTADO_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private EstadoSolicitudINVEntity solinvcEstado;

  /** Constructor */
  @JoinColumn(name = "SOLINVC_SOLPROCIUDID", referencedColumnName = "SOLPROCIUD_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private SolicitudProcesoCiudadanoEntity solinvcSolprociudid;
}
