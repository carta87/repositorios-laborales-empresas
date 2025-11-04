package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_CLASVEHIC
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_CLASVEHIC", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class ClaseVehiculoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Identificador de la tabla PA_CLASVEHIC. */
  @Id
  @Column(name = "CLASVEHIC_IDCLASE")
  private Short id; // Identificador

  /** Variable Nombre de la clase de vehículo */
  @Column(name = "CLASVEHIC_NOMBRE")
  private String nombre;

  /** Variable Estado de la clase del vehículo */
  @Column(name = "CLASVEHIC_ESTADO")
  private String estado;

  /** Variable Cantidad de placas */
  @Column(name = "CLASVEHIC_CANTPLACA")
  private Integer cantidadPlacas;

  /** Variable permite prorroga excepcional */
  @Column(name = "CLASVEHIC_PERPROEXP")
  private String permiteProrrogaExcepcional;

  /** Variable Para saber si es de carga */
  @Column(name = "CLASVEHIC_CARGA")
  private String carga;

  /** Variable requiere FTH */
  @Column(name = "CLASVEHIC_REQFTHDET")
  private String requiereFthDetalle;

  /** Variable requiere FTH matricula inicial */
  @Column(name = "CLASVEHIC_REQUFTHMI")
  private String requiereFthMatriculaInicial;

  /** Variable requiere tracción */
  @Column(name = "CLASVEHIC_REQUTRACC")
  private String requiereTraccion;
}
