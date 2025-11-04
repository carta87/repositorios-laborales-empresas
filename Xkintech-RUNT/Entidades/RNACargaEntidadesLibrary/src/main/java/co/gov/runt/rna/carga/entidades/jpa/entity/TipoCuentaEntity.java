package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase mapeada con los tipos de cuenta parametrizados.
 *
 * @version 1.0.0
 * @author angela.garcia
 */
@Entity
@Table(name = "PA_TIPO_CUENTA", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class TipoCuentaEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "TCUENTA_ID")
  private Integer id;

  @Column(name = "TCUENTA_DETALLE")
  private String detalle;

  @Column(name = "TCUENTA_IDSOLREPOR")
  private String estado;
}
