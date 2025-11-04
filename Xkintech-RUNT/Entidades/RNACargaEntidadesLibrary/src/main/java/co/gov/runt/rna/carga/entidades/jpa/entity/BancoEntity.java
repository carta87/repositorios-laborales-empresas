package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase mapeada con los datos de los bancos parametrizados.
 *
 * @version 1.0.0
 * @author angela.garcia
 */
@Entity
@Table(name = "PA_BANCO", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class BancoEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "BANCO_ID")
  private Integer id;

  @Column(name = "BANCO_DETALLE")
  private String detalle;

  @Column(name = "BANCO_IDSOLREPOR")
  private String estado;
}
