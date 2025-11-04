package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad accidente. RUNTPROD.RI_ACCIDENTE
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RI_ACCIDENTE", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class AccidenteEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "ACCIDENTE_IDREGACC")
  private Long id;

  @Column(name = "ACCIDENTE_FECHACCID")
  @Temporal(TemporalType.DATE)
  private Date fechaAccidente;

  @Column(name = "ACCIDENTE_NUMEACCID")
  private String numeroAccidente;
}
