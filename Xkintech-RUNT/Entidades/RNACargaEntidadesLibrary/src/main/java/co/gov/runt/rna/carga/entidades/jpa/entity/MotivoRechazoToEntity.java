package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Data;

/**
 * Entidad Motivo Rechazo TO. CSWPROC.SC_PA_MOTRECHTO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_PA_MOTRECHTO", schema = "RUNT")
@Data
public class MotivoRechazoToEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "MOTRECHTO_ID")
  private Long motrechtoId;

  @Column(name = "MOTRECHTO_DESCRIPCION", length = 250)
  private String motrechtoDescripcion;

  @Column(name = "MOTRECHTO_ESTADO", length = 20)
  private String motrechtoEstado;
}
