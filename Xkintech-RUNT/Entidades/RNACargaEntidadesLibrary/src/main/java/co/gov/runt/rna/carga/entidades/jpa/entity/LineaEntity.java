package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_LINEA
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_LINEA", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class LineaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Identificador de la linea */
  @Id
  @Column(name = "LINEA_IDLINEA")
  private Long id;

  /** Nombre de la marca */
  @Column(name = "LINEA_NOMBRE")
  private String nombre;

  /** Estado */
  @Column(name = "LINEA_ESTADO")
  private String estado;

  /** Marca asociada a la linea */
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "LINEA_MARCA_IDMARCA")
  private MarcaEntity marcaEntidad;
}
