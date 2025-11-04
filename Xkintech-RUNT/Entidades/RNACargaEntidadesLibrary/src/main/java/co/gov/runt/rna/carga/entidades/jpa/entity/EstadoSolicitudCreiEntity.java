package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;

/**
 * Entidad Estado Solicitud. CSWPROC.SC_PA_ESTSOLCREI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_PA_ESTSOLCREI", schema = "RUNT")
@Data
public class EstadoSolicitudCreiEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "ESTSOLCREI_ID")
  private Integer estsolcreiId;

  @Column(name = "ESTSOLCREI_CODIGO")
  private String estsolcreiCodigo;

  @Column(name = "ESTSOLCREI_DESCRIPCION")
  private String estsolcreiDescripcion;

  @Column(name = "ESTSOLCREI_FECHAREG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date estsolcreiFechareg;
}
