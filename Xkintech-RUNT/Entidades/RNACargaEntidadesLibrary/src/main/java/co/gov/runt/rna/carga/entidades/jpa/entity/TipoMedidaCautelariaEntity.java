package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad TipoMedidasCautelariasEntity Schema - RUNTPROD Table - PA_TIPMEDCAU
 *
 * @author juan.cerquera
 */
@Entity
@Table(name = "PA_TIPMEDCAU", schema = "RUNT")
@Data
@Setter
@Getter
@Cacheable(false)
@NoArgsConstructor
public class TipoMedidaCautelariaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "TIPMEDCAU_NOMBRE")
  private String id;

  @Column(name = "TIPMEDCAU_DESCRIPCI")
  private String descripcion;
}
