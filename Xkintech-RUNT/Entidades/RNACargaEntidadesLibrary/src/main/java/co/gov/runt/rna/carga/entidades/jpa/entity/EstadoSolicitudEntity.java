package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad estado solicitud. CSWPROC.PCR_PA_ESTADO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "PCR_PA_ESTADO", schema = "RUNT")
@Getter
@Setter
public class EstadoSolicitudEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "ESTADO_ID")
  private Short id;

  @Column(name = "ESTADO_CODIGO")
  private String codigo;

  @Column(name = "ESTADO_NOMBRE")
  private String nombre;
}
