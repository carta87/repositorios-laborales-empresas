package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Almacena los vehículos de reposición registrados en el Certificado de Cumplimiento de Requisitos
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_RA_CERCUMVEH", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class SmRaCercumvehEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "CERCUMVEH_IDENTIFIC")
  private Long id;

  @Column(name = "CERCUMVEH_AUTOMOTOR_NROREGVEH")
  private Long vehAutomotor;

  @Size(max = 10)
  @Column(name = "CERCUMVEH_NUMPLACA")
  private String placa;

  @Column(name = "CERCUMVEH_CAPCARRNA")
  private Long capacidadCargaRNA;

  @Column(name = "CERCUMVEH_CAPCARGMT")
  private Long capacidadCargaMT;

  @Column(name = "CERCUMVEH_PESORNA")
  private BigDecimal pesoBrutoVehicularRNA;

  @Column(name = "CERCUMVEH_PESOMT")
  private BigDecimal pesoBrutoAutorizado;

  @Size(max = 2)
  @Column(name = "CERCUMVEH_CESIDEREC")
  private String cedeDerechos;

  @Size(max = 2)
  @Column(name = "CERCUMVEH_TRASPASEG")
  private String transferencia;

  @ToString.Exclude
  @JoinColumn(name = "CERCUMVEH_CERCUMREQ_IDREGDOC", referencedColumnName = "CERCUMREQ_IDREGDOC")
  @ManyToOne
  private SmRaCercumreqEntity cercumvehCercumreqIdregdoc;
}
