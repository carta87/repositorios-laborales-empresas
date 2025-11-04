/** TipoPropietarioEntidad 17/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.List;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase mapeada con los datos parametricos de los tipos de propietarios
 *
 * @version 1.0.0
 * @author mrebollo
 */
@Entity
@Table(name = "INVC_PA_TIPO_PROPIETARIO", schema = "RUNT")
@Cacheable(false)
@XmlRootElement
@Getter
@Setter
public class TipoPropietarioEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructor */
  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "TIPOPROP_ID")
  private Short tipopropId;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 100)
  @Column(name = "TIPOPROP_NOMBRE")
  private String tipopropNombre;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 20)
  @Column(name = "TIPOPROP_ESTADO")
  private String tipopropEstado;

  /** Constructor */
  @OneToMany(cascade = CascadeType.ALL, mappedBy = "detinvcTipopropId")
  private List<DetalleSolicitudINVCEntity> detalleSolicitudINVCEntidadList;
}
