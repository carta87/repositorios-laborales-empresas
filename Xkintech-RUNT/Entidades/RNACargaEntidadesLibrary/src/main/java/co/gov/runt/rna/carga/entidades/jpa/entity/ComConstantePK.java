package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;
import lombok.Data;

/**
 * Clase PK ComConstanteEntity
 *
 * @since 1.0.0
 */
@Embeddable
@Data
public class ComConstantePK implements Serializable {
  @Column(name = "CONSTANTE_GRUPO")
  private String grupo;

  @Column(name = "CONSTANTE_NOMBRE")
  private String nombre;
}
