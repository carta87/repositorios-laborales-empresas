package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Solicitud de Modernizacion Schema - CSWPROC Table - SM_SOLMODERCARG
 *
 * @author Cindy Hernandez
 */
@Entity
@Table(name = "SM_SOLMODERCARG", schema = "RUNT")
@Data
@Getter
@Setter
@NoArgsConstructor
public class SolicitudModernizacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "SMODERCARG_ID")
  @SequenceGenerator(
      name = "SeqSolicitudModernizacionId",
      sequenceName = "SM_SOLMODERCARG_SEQ",
      allocationSize = 1,
      schema = "CSWPROC")
  @GeneratedValue(generator = "SeqSolicitudModernizacionId", strategy = GenerationType.SEQUENCE)
  private Long smodercargId;

  @Column(name = "SMODERCARG_FECHA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date smodercargFecha;

  @Column(name = "SMODERCARG_FECHARECON")
  @Temporal(TemporalType.TIMESTAMP)
  private Date smodercargFecharecon;

  @Column(name = "SMODERCARG_VALORRECON")
  private Long valorReconocimiento;

  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "SMODERCARG_SOLPROCIUDID")
  private SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano;

  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "SMODERCARG_ESTADO")
  private EstadoModernizacionEntity estadoModernizacion;

  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "SMODERCARG_NROREGVEH")
  private AutomotorEntity automotor;

  @Column(name = "SMODERCARG_FECHAHECHOS")
  @Temporal(TemporalType.DATE)
  private Date fechaHechos;

  @Column(name = "SMODERCARG_MARCACION_CREI")
  private Long idMarcaCrei;

  @Column(name = "SMODERCARG_TECN_LIMP")
  private String tecnologiasLimpias;

  @Column(name = "SMODERCARG_DISPPENNOTIF")
  private Short disponPendNotificado;

  @Column(name = "SMODERCARG_PORCENTRECON")
  private Short porcentajeReconocimiento;

  @Column(name = "SMODERCARG_REGISTRO_HQ")
  private Short registroEnHQ;

  @Column(name = "SMODERCARG_GE_POSTULACI_ID")
  private Long idPostulaci;

  @Column(name = "SMODERCARG_NOTIFPLACACANCEL")
  private Short notificadoPlacaCancelada;

  @OneToMany(cascade = CascadeType.ALL, mappedBy = "solicitudModernizacionEntity")
  private List<ArchivosModernizacionEntity> archivosAdjuntos;

  @OneToMany(cascade = CascadeType.ALL, mappedBy = "solicitudPMVC")
  private List<DatosVehModernizacionEntity> datosVehiculo;
}
