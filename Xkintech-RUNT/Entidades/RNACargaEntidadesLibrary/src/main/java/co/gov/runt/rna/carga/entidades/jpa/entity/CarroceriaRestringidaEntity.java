package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad log proceso. CSWPROC.PA_TIPCARCAR
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_TIPCARCAR", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class CarroceriaRestringidaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "TIPCARCAR_IDENTIFIC")
  private Long id;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 20)
  @Column(name = "TIPCARCAR_ESTADO_NOMBRE")
  private String estado;

  @Column(name = "TIPCARCAR_FECHACTIV")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaActivacion;

  @Column(name = "TIPCARCAR_FECHINACT")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaInactivacion;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 20)
  @Column(name = "TIPCARCAR_USUARIO")
  private String usuario;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 50)
  @Column(name = "TIPCARCAR_TIPCERREP_ID")
  private String tipoCertificadoRepo;

  @JoinColumn(name = "TIPCARCAR_TIPOCARRO_IDCARROCE", referencedColumnName = "TIPOCARRO_IDCARROCE")
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private TipoCarroceriaEntity tipoCarroceria;
}
