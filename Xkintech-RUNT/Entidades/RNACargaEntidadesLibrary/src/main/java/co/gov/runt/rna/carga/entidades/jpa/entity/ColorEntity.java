package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_COLOR
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_COLOR", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class ColorEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "COLOR_IDCOLOR")
  private Integer id; // Número de registro

  @Column(name = "COLOR_CODCOLMIN")
  private String codigoMinisterio;

  @Column(name = "COLOR_PRIMARIO")
  private String colorPrimario;

  @Column(name = "COLOR_ESTADO")
  private String colorEstado;

  @Column(name = "COLOR_GAMACOLOR_NOMBRE")
  private String colorGama;
}
