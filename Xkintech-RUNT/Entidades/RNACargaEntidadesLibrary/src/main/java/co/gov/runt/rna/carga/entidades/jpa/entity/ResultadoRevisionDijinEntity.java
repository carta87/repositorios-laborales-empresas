package co.gov.runt.rna.carga.entidades.jpa.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Entidad ResultadoRevisionDijin. RUNTPROD.PA_RESREVDIJ */
@Entity
@Table(name = "PA_RESREVDIJ", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class ResultadoRevisionDijinEntity {

  @Id
  @NotNull
  @Column(name = "RESREVDIJ_NOMBRE")
  private String nombre;

  @Column(name = "RESREVDIJ_DESCRIPCI")
  private String descripcion;
}
