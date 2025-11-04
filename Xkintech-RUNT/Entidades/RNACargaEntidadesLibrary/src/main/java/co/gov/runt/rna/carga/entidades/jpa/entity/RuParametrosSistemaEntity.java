package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Data;

/**
 * Entidad RuParametrosSistema. CSWPROC.RU_PARAMETROSISTEMA
 *
 * @since 1.0.0
 */
@Entity
@Cacheable(false)
@Table(name = "RU_PARAMETROSISTEMA", schema = "RUNT")
@Data
public class RuParametrosSistemaEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @NotNull
  @Column(name = "PARAMETRO_CLAVE")
  private String clave;

  @Column(name = "PARAMETRO_VALOR")
  private String valor;
}
