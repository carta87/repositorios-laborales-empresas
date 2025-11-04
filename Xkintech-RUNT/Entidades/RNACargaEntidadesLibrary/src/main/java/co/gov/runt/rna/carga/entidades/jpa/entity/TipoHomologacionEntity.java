package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad FTH RUNTPROD.PA_TIPOHOMOL
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_TIPOHOMOL", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class TipoHomologacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "TIPOHOMOL_TIPOHOMOL")
  private String idTipoHomologacion;

  @Column(name = "TIPOHOMOL_NOMBRE")
  private String nombre;
}
