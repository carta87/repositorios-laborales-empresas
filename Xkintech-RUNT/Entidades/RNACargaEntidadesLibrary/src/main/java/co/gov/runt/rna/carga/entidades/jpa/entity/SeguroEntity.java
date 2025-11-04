package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad Seguro. RUNTPROD.RS_POLISEGUR
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RS_POLISEGUR", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class SeguroEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "POLISEGUR_NROPOLIZA")
  private Long nroPoliza;

  @Column(name = "POLISEGUR_ESTAPOLIZ_NOMBRE")
  private String estado;

  @Column(name = "POLISEGUR_FECINIPOL")
  @Temporal(TemporalType.DATE)
  private Date fechaInicio;

  @Column(name = "POLISEGUR_FECVENPOL")
  @Temporal(TemporalType.DATE)
  private Date fechaVencimiento;

  @Column(name = "POLISEGUR_FECHREGIS")
  @Temporal(TemporalType.DATE)
  private Date fechaRegistro;

  @Column(name = "POLISEGUR_NROPLACA")
  private String placa;

  @ManyToOne
  @JoinColumn(name = "POLISEGUR_AUTOMOTOR_NROREGVEH")
  private AutomotorEntity automotorEntidad;

  @ManyToOne
  @JoinColumn(name = "POLISEGUR_TIPOSEGUR_IDTIPSEG")
  private TipoSeguroEntity tipoSeguroEntidad;
}
