package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad tipos de documentos FTH RUNTPROD.PA_TIPOIDENT
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_TIPOIDENT", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class TipoIdentEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "TIPOIDENT_IDTIPIDE")
  private String id;

  @Column(name = "TIPOIDENT_VISUALIZA")
  private String abreviatura;

  @Column(name = "TIPOIDENT_NOMBRE")
  private String nombre;
}
