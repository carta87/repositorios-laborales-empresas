/** PropietarioINVEntity 17/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase mapeada con la informacion de los propietarios
 *
 * @version 1.0.0
 * @author mrebollo
 */
@Entity
@Table(name = "INVC_PROPIETARIO", schema = "RUNT")
@Cacheable(false)
@XmlRootElement
@Getter
@Setter
public class PropietarioINVEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructor */
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "PROPIETARIO_INVC_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.INVC_PROPIETARIO_SEQ",
      name = "PROPIETARIO_INVC_SEQ",
      allocationSize = 1)
  @Basic(optional = false)
  @NotNull
  @Column(name = "PROPINVC_ID")
  private Long propinvcId;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Column(name = "PROPINVC_IDPERSONA")
  private long propinvcIdpersona;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 100)
  @Column(name = "PROPINVC_TIPOPER")
  private String propinvcTipoper;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 20)
  @Column(name = "PROPINVC_NRODOCUME")
  private String propinvcNrodocume;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 1)
  @Column(name = "PROPINVC_TIPOIDENT_IDTIPDOC")
  private String propinvcTipoidentIdtipdoc;

  /** Constructor */
  @Basic(optional = false)
  @Column(name = "PROPINVC_MAIL")
  private String propinvcMail;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 300)
  @Column(name = "PROPINVC_NOMBRE")
  private String propinvcNombre;

  /** Constructor */
  @JoinColumn(name = "PROPINVC_SOLINVC_ID", referencedColumnName = "SOLINVC_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private SolicitudINVCEntity propinvcSolinvcId;
}
