package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.List;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad matriculas irregulares. CSWPROC.NO_MATRICULAS_IRREGULARES
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "NO_MATRICULAS_IRREGULARES", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class NoMatriculasIrregularesEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "MATRIRRE_ID")
  private Long id;

  @Column(name = "MATRIRRE_PLACA")
  private String placa;

  @Column(name = "MATRIRRE_OT_NOMBRE")
  private String otroNombre;

  @Column(name = "MATRIRRE_CAUSAL")
  private String causal;

  @Column(name = "MATRIRRE_NROREGVEH")
  private Long nroRegVeh;

  @Column(name = "MATRIRRE_ESTADO")
  private String estado;

  @Column(name = "MATRIRRE_CERTCUMPREQ")
  private short certificadoCumpleReq;

  @OneToMany(cascade = CascadeType.ALL, mappedBy = "noMatriculaIrregular", fetch = FetchType.LAZY)
  private List<NoActoAdministrativoEntity> noActoAdministrativo;
}
