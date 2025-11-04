package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad Municipio. RUNTPROD.PA_MUNICPIO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_MUNICPIO", schema = "RUNT")
@Getter
@Setter
public class MunicipioEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "MUNICPIO_DIVIPOL")
  private Long id;

  @Column(name = "MUNICPIO_NOMBRE")
  private String nombre;

  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "MUNICPIO_DEPARTAME_CODDPTO")
  private DepartamentoEntity departamento;
}
