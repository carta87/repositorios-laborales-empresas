package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * * Llave primaria de DireccionPersJurEntidad.
 *
 * @since 1.0.0
 */
@Embeddable
@Data
@NoArgsConstructor
public class DireccionPersJurPk implements Serializable {

  @Basic(optional = false)
  @NotNull
  @Column(name = "EMPRDIREC_EMPRESA_PERSONA")
  private long idPersona;

  @Basic(optional = false)
  @NotNull
  @Column(name = "EMPRDIREC_IDCONSDIR")
  private long consecutivoDireccion;
}
