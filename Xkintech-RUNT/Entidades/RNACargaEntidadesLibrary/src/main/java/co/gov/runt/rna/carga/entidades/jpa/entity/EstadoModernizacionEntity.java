package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Estado de Modernizacion Schema - CSWPROC Table = SM_PA_ESTADO
 *
 * @author Cindy Hernandez
 */
@Entity
@Table(name = "SM_PA_ESTADO", schema = "RUNT")
@Getter
@Setter
@NoArgsConstructor
public class EstadoModernizacionEntity implements Serializable {

  @Id
  @Column(name = "ESTADO_ID")
  private Integer estadoId;

  @Column(name = "ESTADO_CODIGO")
  private String estadoCodigo;

  @Column(name = "ESTADO_NOMBRE")
  private String estadoNombre;
}
