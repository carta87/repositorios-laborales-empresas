package co.gov.runt.rna.carga.entidades.jpa.entity;

import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad Constantes. RUNTPROD.COM_CONSTANTE
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "COM_CONSTANTE", schema = "RUNT")
@Data
@NoArgsConstructor
public class ComConstanteEntity {

  @EmbeddedId private ComConstantePK id;

  @Column(name = "CONSTANTE_ESTADO")
  private String estado;

  @Column(name = "CONSTANTE_VALOR")
  private String valor;
}
