package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad tipo de anexo solicitud modernizacion. SM_PA_TIPOANEXO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_PA_TIPOANEXO", schema = "RUNT")
@Setter
@Getter
public class TipoAnexoSmEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "TANEXO_ID")
  private Long tanexoId;

  @Column(name = "TANEXO_NOMBRE")
  private String tanexoNombre;

  @Column(name = "TANEXO_ESTADO")
  private String tanexoEstado;
}
