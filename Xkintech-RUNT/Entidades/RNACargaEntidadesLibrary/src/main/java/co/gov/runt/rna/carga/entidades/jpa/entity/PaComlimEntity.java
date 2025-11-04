package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad PaComlim. PA_COMLIM
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_COMLIM", schema = "RUNT")
@Getter
@Setter
public class PaComlimEntity implements Serializable {
  private static final long serialVersionUID = 1L;
  // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these
  // annotations to enforce field validation
  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "COMLIM_ID")
  private BigDecimal id;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 50)
  @Column(name = "COMLIM_TIPOCOM_ID")
  private String tipoComId;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 50)
  @Column(name = "COMLIM_SENAL_TL")
  private String senalTl;
}
