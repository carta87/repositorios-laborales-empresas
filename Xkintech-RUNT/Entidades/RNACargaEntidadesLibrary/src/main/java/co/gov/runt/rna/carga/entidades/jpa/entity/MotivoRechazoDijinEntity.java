package co.gov.runt.rna.carga.entidades.jpa.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Entidad MotivoRechazoDijin. RUNTPROD.PA_MOTRECREV */
@Entity
@Table(name = "PA_MOTRECREV", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class MotivoRechazoDijinEntity {

  @Id
  @NotNull
  @Column(name = "MOTRECREV_NOMBRE")
  private String nombre;

  @Column(name = "MOTRECREV_DESCRIPCI")
  private String descripcion;
}
