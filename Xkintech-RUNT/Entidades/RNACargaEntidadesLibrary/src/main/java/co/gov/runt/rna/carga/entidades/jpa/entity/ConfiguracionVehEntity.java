package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.PA_CONFIGURA
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_CONFIGURA", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class ConfiguracionVehEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "CONFIGURA_NOMBRE")
  private String nombre;

  @Column(name = "CONFIGURA_DESCRIPCI")
  private String descripcion;

  @Column(name = "CONFIGURA_NUMEJES")
  private short numeroEjes;

  @Column(name = "CONFIGURA_CLASVEHIC_IDCLASE")
  private short idClaseVehiculo;

  @Column(name = "CONFIGURA_ESTADO_NOMBRE")
  private String estado;
}
