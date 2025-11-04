package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_PAIS
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_PAIS", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class PaisEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Identiticador del registro pais */
  @Id
  @Column(name = "PAIS_IDPAIS")
  private Integer id;

  /** Nombre del pais */
  @Column(name = "PAIS_NOMBRE")
  private String nombre;

  /** Sigla del pais */
  @Column(name = "PAIS_SIGLA")
  private String sigla;
}
