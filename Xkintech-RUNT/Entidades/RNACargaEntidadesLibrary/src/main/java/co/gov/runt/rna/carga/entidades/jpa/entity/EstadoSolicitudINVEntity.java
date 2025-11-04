/** EstadoSolicitudEntidad 17/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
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
 * Clase mapeada con los estados de la solicitud
 *
 * @version 1.0.0
 * @author mrebollo
 */
@Entity
@Table(name = "INVC_PA_ESTADO", schema = "RUNT")
@Cacheable(false)
@XmlRootElement
@Getter
@Setter
public class EstadoSolicitudINVEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructor */
  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "ESTADO_ID")
  private Short estadoId;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 20)
  @Column(name = "ESTADO_CODIGO")
  private String estadoCodigo;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 100)
  @Column(name = "ESTADO_NOMBRE")
  private String estadoNombre;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 20)
  @Column(name = "ESTADO_ESTADO")
  private String estadoEstado;

  /** Constructor */
  @OneToMany(cascade = CascadeType.ALL, mappedBy = "solinvcEstado")
  private List<SolicitudINVCEntity> solicitudINVCEntidadList;
}
