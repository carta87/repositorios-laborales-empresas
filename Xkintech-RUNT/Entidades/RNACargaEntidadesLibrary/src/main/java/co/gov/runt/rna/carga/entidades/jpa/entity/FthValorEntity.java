package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.RH_VALITEFIC
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RH_VALITEFIC", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class FthValorEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** */
  @EmbeddedId protected FTHValorPKEntity idFTHValor;

  @Column(name = "VALITEFIC_VALIRITEM")
  private String valor;

  @JoinColumn(
      name = "VALITEFIC_FICTECHOM_NROFICHA",
      referencedColumnName = "FICTECHOM_NROFICHA",
      insertable = false,
      updatable = false)
  @ManyToOne(fetch = FetchType.LAZY)
  private FthEntity fichaTecnicaHomologacion;

  @Column(name = "VALITEFIC_ITEMFTH_ITEMFTHID", insertable = false, updatable = false)
  private Long itemFTH;
}
