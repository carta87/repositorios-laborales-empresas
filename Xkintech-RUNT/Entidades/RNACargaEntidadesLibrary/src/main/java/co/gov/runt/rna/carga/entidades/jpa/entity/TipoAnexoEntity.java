/** TipoAnexoEntidad 17/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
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
 * Clase mapeada con los datos parametricos de los documentos anexos
 *
 * @version 1.0.0
 * @author mrebollo
 */
@Entity
@Table(name = "INVC_PA_ANEXO", schema = "RUNT")
@Cacheable(false)
@XmlRootElement
@Getter
@Setter
public class TipoAnexoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructor */
  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "INVCPANEXO_ID")
  private Long invcpanexoId;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 100)
  @Column(name = "INVCPANEXO_DESCRIPCION")
  private String invcpanexoDescripcion;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 50)
  @Column(name = "INVCPANEXO_ESTADO")
  private String invcpanexoEstado;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 20)
  @Column(name = "INVCPANEXO_TIPODOCUMENTO")
  private String invcpanexoTipodocumento;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Column(name = "INVCPANEXO_TAMANIO")
  private Short invcpanexoTamanio;

  @Column(name = "INVCPANEXO_CIUDADANO")
  private Boolean invcpanexoCiudadano;

  @Column(name = "INVCPANEXO_UNICO")
  private Boolean invcpanexoUnico;

  @Column(name = "INVCPANEXO_OBLIGATORIO")
  private Boolean invcpanexoObligatorio;

  @Column(name = "INVCPANEXO_TIPOPERSONA")
  private String invcpanexoTipoPersona;

  /** Constructor */
  @OneToMany(cascade = CascadeType.ALL, mappedBy = "invcanexoInvcpanexoId")
  private List<DocumentosAnexoEntity> documentosAnexoEntidadList;
}
