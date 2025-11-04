package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad Valor de reconocimiento. CSWPROC.SM_PA_VALORECON
 *
 * @author Andres.Forero
 */
@Entity
@Table(name = "SM_PA_VALORECON", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class ValorReconocimientoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "SMVALORECON_IDENTIFIC")
  private Long id;

  @JoinColumn(name = "SMVALORECON_CONFIGURACION", referencedColumnName = "CONFIGURA_NOMBRE")
  @ManyToOne(optional = false)
  private ConfiguracionVehEntity configuracion;

  @Column(name = "SMVALORECON_VALORECON")
  private long valorReconocimiento;

  @Column(name = "SMVALORECON_ESTADO")
  private String estado;

  @Column(name = "SMVALORECON_FECHREGIS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date valoreconFechregis;
}
