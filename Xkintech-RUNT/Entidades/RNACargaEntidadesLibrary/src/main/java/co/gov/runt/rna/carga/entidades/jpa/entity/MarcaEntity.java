package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_MARCA
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_MARCA", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class MarcaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Identificador de la marca */
  @Id
  @Column(name = "MARCA_IDMARCA")
  private Integer id;

  /** Codigo de la marca */
  @Column(name = "MARCA_CODMARCA")
  private String codigo;

  /** Nombre de la marca */
  @Column(name = "MARCA_NOMBRE")
  private String nombre;

  /** Estado del registro */
  @Column(name = "MARCA_ESTADO")
  private String estado;

  @Column(name = "MARCA_ABREVIATU")
  private String abreviatura;
}
