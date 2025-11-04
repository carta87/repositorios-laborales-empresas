package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.*;

/**
 * Entidad Postulación Crei. CSWPROC.SC_POSTUCREI
 *
 * @since 1.0.0
 */
@Entity
@Data
@Table(name = "SC_POSTUCREI", schema = "RUNT")
@Cacheable(false)
public class PostulacionCreiEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqPostulacionCreiId",
      sequenceName = "SC_POSTUCREI_SEQ",
      allocationSize = 1,
      schema = "CSWPROC")
  @GeneratedValue(generator = "SeqPostulacionCreiId", strategy = GenerationType.SEQUENCE)
  @Column(name = "POSTUCREI_IDENTIFIC")
  private Long postucreiIdentific;

  @Column(name = "POSTUCREI_FECHPOSTU")
  @Temporal(TemporalType.TIMESTAMP)
  private Date postucreiFechpostu;

  @Column(name = "POSTUCREI_FECHMODIF")
  @Temporal(TemporalType.TIMESTAMP)
  private Date postucreiFechmodif;

  @Column(name = "POSTUCREI_FECHREGIS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date postucreiFechregis;

  @Column(name = "POSTUCREI_NUMTAROPER")
  private String postucreiNumtaroper;

  @Column(name = "POSTUCREI_FECHEXPTAROPER")
  @Temporal(TemporalType.TIMESTAMP)
  private Date postucreiFechexptaroper;

  @Column(name = "POSTUCREI_FECHVENTAROPER")
  @Temporal(TemporalType.TIMESTAMP)
  private Date postucreiFechventaroper;

  @Column(name = "POSTUCREI_FECHAAPROBA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date postucreiFechaaproba;

  @Column(name = "POSTUCREI_FECHEXPCREI")
  @Temporal(TemporalType.TIMESTAMP)
  private Date postucreiFechaExpedicionCrei;

  @Column(name = "POSTUCREI_EMPRESATAROPER")
  private String postucreiEmpresaTarOper;

  @ManyToOne(optional = false)
  @JoinColumn(name = "POSTUCREI_SOLPROCIUD_ID", referencedColumnName = "SOLPROCIUD_ID")
  private SolicitudProcesoCiudadanoEntity postucreiSolprociudId;

  @ManyToOne(optional = false)
  @JoinColumn(name = "POSTUCREI_TIPOPOSTUCREI_ID", referencedColumnName = "TIPOPOSTUCREI_ID")
  private TipoPostulacionEntity postucreiTipopostucreiId;

  @ManyToOne(optional = false)
  @JoinColumn(name = "POSTUCREI_AUTOMOTORVIEJO_ID", referencedColumnName = "AUTOMOTOR_NROREGVEH")
  private AutomotorEntity automotorViejo;

  @ManyToOne(optional = false)
  @JoinColumn(name = "POSTUCREI_AUTOMOTORNUEVO_ID", referencedColumnName = "AUTOMOTOR_NROREGVEH")
  private AutomotorEntity automotorNuevo;

  @ManyToOne(optional = false)
  @JoinColumn(name = "POSTUCREI_ESTSOLCREI_ID", referencedColumnName = "ESTSOLCREI_ID")
  private EstadoSolicitudCreiEntity postucreiEstsolcreiId;

  @ManyToOne(optional = false)
  @JoinColumn(name = "POSTUCREI_MOTRECHTO_ID", referencedColumnName = "MOTRECHTO_ID")
  private MotivoRechazoToEntity motivoRechazoTO;

  @Column(name = "POSTUCREI_AUTOTRANS_IDAUTTRA")
  private Long postucreiAutotransIdAuttra;

  @Column(name = "POSTUCREI_RADIOACCION")
  private String postucreiRadioAccion;
}
