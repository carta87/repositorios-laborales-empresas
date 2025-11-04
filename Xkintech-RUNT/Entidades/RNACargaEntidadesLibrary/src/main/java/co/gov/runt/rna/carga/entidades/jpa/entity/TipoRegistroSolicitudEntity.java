package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tipo de registro asociada a una solicitud RUNTPROD.PA_TIPREGSOL
 *
 * @author David Pinillos
 */
@Entity
@Table(name = "PA_TIPREGSOL", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class TipoRegistroSolicitudEntity implements Serializable {

  private static final long serialVersionUID = 1L;
  /*llave primaria que relacion el identificador del id de tramite
   */
  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "TIPREGSOL_ID")
  private Short id;
  /*
   * parametro de el nombre del registro
   */
  @Basic(optional = false)
  @NotNull
  @Column(name = "TIPREGSOL_NOMBRE")
  private String nombre;
}
