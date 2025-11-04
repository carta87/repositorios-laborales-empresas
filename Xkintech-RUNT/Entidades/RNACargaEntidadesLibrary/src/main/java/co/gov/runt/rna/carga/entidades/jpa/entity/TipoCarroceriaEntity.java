package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_TIPOCARRO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_TIPOCARRO", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class TipoCarroceriaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Identiticador del registro */
  @Id
  @Column(name = "TIPOCARRO_IDCARROCE")
  private Integer id;

  @Column(name = "TIPOCARRO_CLASVEHIC_IDCLASE")
  private Integer idClase;

  /** Nombre */
  @Column(name = "TIPOCARRO_NOMBRE")
  private String nombre;

  /** Estado del registro */
  @Column(name = "TIPOCARRO_ESTADO")
  private String estado;

  /** Homologado */
  @Column(name = "TIPOCARRO_HOMDOBCAB")
  private String homologado;
}
