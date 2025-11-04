package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Entidad SmRaPolcauproEntity
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_RA_POLCAUPRO", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class SmRaPolcauproEntity implements Serializable {

  private static final long serialVersionUID = 1L;
  // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these
  // annotations to enforce field validation
  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "POLCAUPRO_IDENTIFIC")
  private BigDecimal id;

  @Basic(optional = false)
  @NotNull
  @Column(name = "POLCAUPRO_PERSONA_IDPERSONA")
  private long idpersona;

  @Column(name = "POLCAUPRO_POLICAUCI_IDENTIFIC")
  private BigInteger polizaCaucion;

  @ToString.Exclude
  @JoinColumn(name = "POLCAUPRO_CERCUMREQ_IDREGDOC", referencedColumnName = "CERCUMREQ_IDREGDOC")
  @ManyToOne
  private SmRaCercumreqEntity polcauproCercumreqIdregdoc;
}
