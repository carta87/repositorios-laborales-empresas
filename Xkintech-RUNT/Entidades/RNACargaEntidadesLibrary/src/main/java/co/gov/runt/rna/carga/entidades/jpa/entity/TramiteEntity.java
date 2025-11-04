package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * TramiteEntity RUNTPROD.GE_TRAMITE
 *
 * @author David Pinillos
 */
@Entity
@Table(name = "GE_TRAMITE", schema = "RUNT")
@Getter
@Setter
public class TramiteEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Basic(optional = false)
  @NotNull
  @GeneratedValue(generator = "SeqTramiteEntidadId", strategy = GenerationType.SEQUENCE)
  @SequenceGenerator(
      name = "SeqTramiteEntidadId",
      sequenceName = "GE_TRAMITE_SEQ",
      allocationSize = 1,
      schema = "RUNTPROD")
  @Column(name = "TRAMITE_IDTRAMITE")
  private Long tramiteId;

  @Column(name = "TRAMITE_ORDETRAMI")
  private Long ordenTramite;

  @Column(name = "TRAMITE_ESTATRAMI_NOMBRE")
  private String estadoTramite;

  @JoinColumn(name = "TRAMITE_SOLICITUD_IDENSOLIC", referencedColumnName = "SOLICITUD_IDENSOLIC")
  @ManyToOne(optional = false)
  private SolicitudEntity solicitud;

  @JoinColumn(name = "TRAMITE_TIPOTRAMI_CODTRAMIT", referencedColumnName = "TIPOTRAMI_CODTRAMIT")
  @ManyToOne(optional = false)
  private TipoTramiteEntity tipoTramite;
}
