package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_CLAVEHCAR
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_CLAVEHCAR", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class ClaseVehiculoCargaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Identificador de la tabla PA_CLASVEHIC. */
  @Id
  @Column(name = "CLAVEHCAR_IDENTIFIC")
  private Long id; // Identificador
  /** Identificador de la tabla PA_CLASVEHIC. */
  @Column(name = "CLAVEHCAR_CLASVEHIC_IDCLASE")
  private Short claseVehiculoId;
  /** Identificador de la tabla PA_CLASVEHIC. */
  @Column(name = "CLAVEHCAR_ESTADO_NOMBRE")
  private String estado;
  /** Identificador de la tabla PA_CLASVEHIC. */
  @Column(name = "CLAVEHCAR_FECHACTIV")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaActivacion;
  /** Identificador de la tabla PA_CLASVEHIC. */
  @Column(name = "CLAVEHCAR_FECHINACT")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaInactivacion;
  /** Identificador de la tabla PA_CLASVEHIC. */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 20)
  @Column(name = "CLAVEHCAR_USUARIO")
  private String usuario;
}
