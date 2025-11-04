package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad motivos rechazo. CSWPROC.SC_PA_MOTRECHAZ
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_PA_MOTRECHAZ", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class MotivoRechazoEntity implements Serializable {

  private static final long serialVersionUID = 3L;

  @Id
  @Column(name = "MOTRECHAZ_CODMOTIVO")
  private String codigo;

  @Column(name = "MOTRECHAZ_NOMBRE")
  private String nombre;

  @Column(name = "MOTRECHAZ_DESCRIPCI")
  private String descripcion;

  @Column(name = "MOTRECHAZ_APPAVAHU")
  private String appavahu;
}
