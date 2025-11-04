package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidad log proceso. CSWPROC.RA_CERCUMVEH
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RA_CERCUMVEH", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class RaCercumvehFinalEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(generator = "IDENTIFIC_SEQ", strategy = GenerationType.SEQUENCE)
  @SequenceGenerator(
      name = "CERCUMVEH_IDENTIFIC_SEQ",
      sequenceName = "IDENTIFIC_SEQ",
      schema = "CSWPROC",
      allocationSize = 1)
  @Column(name = "CERCUMVEH_IDENTIFIC")
  private BigDecimal id;

  @Size(max = 10)
  @Column(name = "CERCUMVEH_NUMPLACA")
  private String placa;

  @Column(name = "CERCUMVEH_CAPCARRNA")
  private Long capacidadCargaRegistradaRNA;

  @Column(name = "CERCUMVEH_CAPCARGMT")
  private Long capacidadCargaValidadaMT;

  @Column(name = "CERCUMVEH_PESORNA")
  private BigDecimal pesoBrutoVehicularRegistradoRNA;

  @Column(name = "CERCUMVEH_PESOMT")
  private BigDecimal pesoBrutoVehicularValidadoMT;

  @Size(max = 2)
  @Column(name = "CERCUMVEH_CESIDEREC")
  private String cedeDerechos;

  @Size(max = 2)
  @Column(name = "CERCUMVEH_TRASPASEG")
  private String transpaso;

  @Column(name = "CERCUMVEH_AUTOMOTOR_NROREGVEH")
  private Long numeroVehiculo;

  @ToString.Exclude
  @JoinColumn(name = "CERCUMVEH_CERCUMREQ_IDREGDOC", referencedColumnName = "CERCUMREQ_IDREGDOC")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.EAGER)
  private RaCercumreqFinalEntity cercumvehCercumreqIdregdoc;
}
