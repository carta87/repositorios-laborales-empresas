package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Anexos. SM_ANEXOS
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_ANEXOS", schema = "RUNT")
@XmlRootElement
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AnexosEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "ANEXOS_ID")
  private Integer anexosId;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 100)
  @Column(name = "ANEXOS_NOMBRE")
  private String anexosNombre;

  @Size(max = 20)
  @Column(name = "ANEXOS_TIPOPERSONA")
  private String anexosTipopersona;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 1)
  @Column(name = "ANEXOS_ESTADO")
  private String anexosEstado;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 100)
  @Column(name = "ANEXOS_PANTALLA")
  private String anexosPantalla;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 11)
  @Column(name = "ANEXOS_OPCIONAL")
  private String anexosOpcional;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 1)
  @Column(name = "ANEXOS_PEDIR_POR_PROPIETARIO")
  private String anexosPedirPorPropietario;

  @Basic(optional = false)
  @NotNull
  @Column(name = "ANEXOS_TAMANO")
  private Integer anexosTamano;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 20)
  @Column(name = "ANEXOS_EXTENSION")
  private String anexosExtension;

  @Size(max = 500)
  @Column(name = "ANEXOS_MSJ_INFORMATIVO")
  private String anexosMsjInformativo;

  @Basic(optional = false)
  @NotNull
  @Column(name = "ANEXOS_CANTIDAD")
  private Integer anexosCantidad;

  @Size(max = 60)
  @Column(name = "ANEXOS_TIPO_MODERNIZACION")
  private String anexosTipoModernizacion;

  @Size(max = 20)
  @Column(name = "ANEXOS_FTH")
  private String anexosFTH;

  @Size(max = 1)
  @Column(name = "ANEXOS_LEASING")
  private String anexosLeasing;
}
