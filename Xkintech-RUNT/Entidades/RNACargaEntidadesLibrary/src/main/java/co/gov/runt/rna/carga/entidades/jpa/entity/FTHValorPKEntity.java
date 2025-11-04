package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 * PRIMARY KEY FTH RUNTPROD.RH_VALITEFIC
 *
 * @since 1.0.0
 */
@Embeddable
public class FTHValorPKEntity implements Serializable {

  @Column(name = "VALITEFIC_FICTECHOM_NROFICHA")
  private String fichaTecnicaHomologacion;

  @Column(name = "VALITEFIC_ITEMFTH_ITEMFTHID")
  private long itemFTH;

  @Override
  public int hashCode() {
    return super.hashCode();
  }

  @Override
  public boolean equals(Object obj) {
    return super.equals(obj);
  }
}
