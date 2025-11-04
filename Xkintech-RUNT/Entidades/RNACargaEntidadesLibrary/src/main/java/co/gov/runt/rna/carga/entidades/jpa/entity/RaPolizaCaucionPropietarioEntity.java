package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad para los propietarios de una Póliza de caución. RUNTPROD.RA_POLCAUPRO
 *
 * @author angela.garcia
 */
@Entity
@Table(name = "RA_POLCAUPRO", schema = "RUNT")
@Data
@NoArgsConstructor
@Cacheable(false)
public class RaPolizaCaucionPropietarioEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(generator = "SEQRaPolcauproFinalEntidadID", strategy = GenerationType.SEQUENCE)
  @SequenceGenerator(
      name = "SEQRaPolcauproFinalEntidadID",
      sequenceName = "RA_POLCAUPRO_SEQ",
      schema = "RUNTPROD",
      allocationSize = 1)
  @Basic(optional = false)
  @NotNull
  @Column(name = "POLCAUPRO_IDENTIFIC")
  private BigDecimal id;

  @JoinColumn(name = "POLCAUPRO_CERCUMREQ_IDREGDOC", referencedColumnName = "CERCUMREQ_IDREGDOC")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.EAGER)
  private RaCercumreqFinalEntity certificadoCumplimientoRequisitos;

  @Column(name = "POLCAUPRO_POLICAUCI_IDENTIFIC")
  private Long idPolizaCaucion;

  @Column(name = "POLCAUPRO_PERSONA_IDPERSONA")
  private Long idPersona;
}
