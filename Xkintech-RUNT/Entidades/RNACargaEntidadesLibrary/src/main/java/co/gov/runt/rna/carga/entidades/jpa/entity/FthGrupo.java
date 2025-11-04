package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.RH_GRUPO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RH_GRUPO", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class FthGrupo implements Serializable {

  @Id
  @Column(name = "GRUPO_GRUPOID")
  private Long id;

  @Column(name = "GRUPO_NOMBRE")
  private String nombreGrupo;

  @Column(name = "GRUPO_ESTADO_NOMBRE")
  private String estadoNombre;

  @Column(name = "GRUPO_ORDEN")
  private Long orden;

  @Column(name = "GRUPO_DESCRIPCI")
  private String descripcion;
}
