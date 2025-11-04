package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad Constantes. RUNTPROD.PA_TIPOPROPI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_TIPOPROPI", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class TipoPropiedadEntity implements Serializable {

  @Id
  @Column(name = "TIPOPROPI_ID")
  private Integer id;

  @Column(name = "TIPOPROPI_NOMBRE")
  private String nombre;
}
