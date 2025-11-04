package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad homologacion subtipo de motivo revision dijin.
 *
 * @author Carrlos Tafur.
 */
@Entity
@Table(name = "SM_PA_HOMSUBMOTDIJ", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class HomogacionSubTipoMotivoRevDijinEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "HOMSUBMOTDIJ_ID")
  private Integer id;

  @Column(name = "HOMSUBMOTDIJ_ESTADO")
  private String estado;

  @JoinColumn(name = "HOMSUBMOTDIJ_SUBTIPOPROC_ID")
  @ManyToOne(optional = false)
  private SubTipoProcesoEntity subTipoProcesoEntidad;

  @JoinColumn(name = "HOMSUBMOTDIJ_MOTREVDIJ_NOMBRE")
  @ManyToOne(optional = false)
  private MotivoRevisionDijinEntity motivoRevisionDijinEntidad;
}
