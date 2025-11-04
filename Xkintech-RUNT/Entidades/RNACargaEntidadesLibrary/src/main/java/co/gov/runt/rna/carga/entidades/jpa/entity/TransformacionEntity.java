package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import javax.persistence.Table;
import javax.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TransformacionEntity RUNTPROD.TM_TRAMTRANS
 *
 * @author David Pinillos
 */
@Entity
@Table(name = "TM_TRAMTRANS", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class TransformacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @EmbeddedId protected TransformacionPK transformacionPK;

  @Size(max = 50)
  @Column(name = "TRAMTRANS_NROMOTOR")
  private String nroMotor;

  @Column(name = "TRAMTRANS_NUEVMODEL")
  private Short nuevoModelo;

  @Size(max = 20)
  @Column(name = "TRAMTRANS_TIPOREPO_NOMBRE")
  private String tipoRepotenciacion;

  @Size(max = 200)
  @Column(name = "TRAMTRANS_DESCRIPCI")
  private String descripcionCambio;

  @Size(max = 30)
  @Column(name = "TRAMTRANS_ANOTTRANS_NOMBRE")
  private String anotacionTransformacion;

  @Column(name = "TRAMTRANS_TIPOCARRO_IDCARROCE")
  private Integer tipoCarroceriaId;
}
