package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad Automotor involucrado. RUNTPROD.RI_AUTOINVOL
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RI_AUTOINVOL", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class AutomotorInvolucradoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "AUTOINVOL_IDREVEIN")
  private Long id;

  @JoinColumn(name = "AUTOINVOL_ACCIDENTE_IDREGACC", referencedColumnName = "ACCIDENTE_IDREGACC")
  @ManyToOne(optional = false)
  private AccidenteEntity accidente;

  @Column(name = "AUTOINVOL_PLACA")
  private String placa;
}
