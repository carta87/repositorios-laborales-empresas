package co.gov.runt.rna.carga.entidades.jpa.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Data;

/**
 * Entidad tipo proceso a liquidar RUNT (HQ). RUNTPROD.PA_TIPCONLIQ
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PA_TIPCONLIQ", schema = "RUNT")
@Data
public class TipoProcesoHQEntity {

  @Id
  @Column(name = "TIPCONLIQ_IDENTIFIC")
  private Long id;

  @Column(name = "TIPCONLIQ_NOMBRE")
  private String nombre;

  @Column(name = "TIPCONLIQ_DESCRIPCI")
  private String descripcion;

  @Column(name = "TIPCONLIQ_ESTADO_NOMBRE")
  private String activo;
}
