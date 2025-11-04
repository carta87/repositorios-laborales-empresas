package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Tarea Programada. CSWCORETRANS.PA_TAREAPROGRAMADA
 *
 * @author Carlos Tafur
 */
@Entity
@Table(name = "PA_TAREAPROGRAMADA", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class TareaProgramadaEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "TAREAPROG_ID")
  private Long id;

  @Column(name = "TAREAPROG_NOMBRE")
  private String nombre;

  @Column(name = "TAREAPROG_DESCRIPCION")
  private String descripcion;

  @Column(name = "TAREAPROG_DOMINIO")
  private String dominio;

  @Column(name = "TAREAPROG_ESTADO")
  private Integer estado;

  @Column(name = "TAREAPROG_FECHAREGISTRO")
  private Date fechaRegistro;
}
