package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad solicitud ciudadano. CSWPROC.SC_SOLPROCIUD
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_SOLPROCIUD", schema = "RUNT")
@Data
@NoArgsConstructor
public class SolicitudProcesoCiudadanoEntity implements Serializable {

  @Id
  @SequenceGenerator(
      name = "SeqSolicitudProcesoCiudadanoanoId",
      schema = "CSWPROC",
      sequenceName = "SC_SOLPROCIUD_SEQ",
      allocationSize = 1)
  @GeneratedValue(
      generator = "SeqSolicitudProcesoCiudadanoanoId",
      strategy = GenerationType.SEQUENCE)
  @Column(name = "SOLPROCIUD_ID")
  private Long id;

  @JoinColumn(name = "SOLPROCIUD_TIPOPROCESO_ID", referencedColumnName = "TIPOPROCESO_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  private TipoProcesoEntity tipoProceso;

  @Column(name = "SOLPROCIUD_PLACA")
  private String placa;

  @Column(name = "SOLPROCIUD_FECHAREG")
  private Date fechaRegistro;

  @Column(name = "SOLPROCIUD_FECHAMOD")
  private Date fechaModificacion;

  @Column(name = "SOLPROCIUD_ACEPTATERM")
  private Integer aceptaTerminoCondiciones;

  @JoinColumn(name = "SOLPROCIUD_PERSONA_ID", referencedColumnName = "PERSONA_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  private PersonaCiudadanoEntity personaCrei;

  @JoinColumn(name = "SOLPROCIUD_TIPOPOSTUCREI_ID", referencedColumnName = "TIPOPOSTUCREI_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  private TipoPostulacionEntity tipoPostulacion;

  @Column(name = "SOLPROCIUD_ESTADO")
  private String estado;

  @Column(name = "SOLPROCIUD_REQPAGO")
  private Integer requierePago;

  @JoinColumn(name = "SOLPROCIUD_PERSONASOLPUB_ID", referencedColumnName = "PERSONASOLPUB_ID")
  @OneToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  private SolicitudPersonaPublicoEntity personaPublico;

  @Column(name = "SOLPROCIUD_ARCHIVO")
  private byte[] archivo;

  @Column(name = "SOLPROCIUD_MOTIVOCANCELADO")
  private String motivoCancelacion;

  @Column(name = "SOLPROCIUD_FECHHORAACEPTATER")
  private Date fechAceptaTerminosCondicion;

  @Column(name = "SOLPROCIUD_TIPOPOSTVEHC_ID")
  private String tipoPostulacionVehiCarga;

  @Column(name = "SOLPROCIUD_NOTAS")
  private String notas;

  @Column(name = "SOLPROCIUD_PERSONA_TIPODOCU")
  private String tipoDocPersona;

  @Column(name = "SOLPROCIUD_PERSONA_NRODOCU")
  private String numeroDocPersona;

  @JoinColumn(name = "SOLPROCIUD_SUBTIPOPROC_ID", referencedColumnName = "SUBTIPOPROC_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  private SubTipoProcesoEntity subTipoProceso;
}
