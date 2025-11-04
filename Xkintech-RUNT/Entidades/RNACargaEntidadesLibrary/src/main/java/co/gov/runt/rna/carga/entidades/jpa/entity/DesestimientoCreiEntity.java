package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "SC_DESISTECREI", schema = "RUNT")
@Cacheable(false)
public class DesestimientoCreiEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqDesestimientoCreiId",
      sequenceName = "SC_DESISTECREI_SEQ",
      allocationSize = 1,
      schema = "CSWPROC")
  @GeneratedValue(generator = "SeqDesestimientoCreiId", strategy = GenerationType.SEQUENCE)
  @Column(name = "DESISTECREI_ID")
  private Long desistecreiId;

  @Column(name = "DESISTECREI_NUMEIDENT")
  private String desistecreiNumeident;

  @Column(name = "DESISTECREI_FECHAREG")
  @Temporal(TemporalType.DATE)
  private Date desistecreiFechareg;

  @Column(name = "DESISTECREI_FECHAAPRU")
  @Temporal(TemporalType.DATE)
  private Date desistecreiFechaapru;

  @Column(name = "DESISTECREI_OBSERVACION")
  private String desistecreiObservacion;

  @JoinColumn(name = "DESISTECREI_SOLPROCIUD_ID", referencedColumnName = "SOLPROCIUD_ID")
  @ManyToOne(optional = true)
  private SolicitudProcesoCiudadanoEntity solicitudProcesoCiudadano;
}
