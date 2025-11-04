package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TransformacionPK
 *
 * @author David Pinillos
 */
@Embeddable
@Data
@NoArgsConstructor
public class TransformacionPK implements Serializable {

  @Basic(optional = false)
  @NotNull
  @Column(name = "TRAMTRANS_TRAMITE_IDTRAMITE")
  private long tramiteId;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 50)
  @Column(name = "TRAMTRANS_TIPOTRANS_NOMBRE")
  private String tipoTransformacionNombre;
}
