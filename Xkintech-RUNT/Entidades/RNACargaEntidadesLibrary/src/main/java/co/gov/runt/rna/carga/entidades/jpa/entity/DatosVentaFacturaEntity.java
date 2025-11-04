/** DatosVentaFacturaEntidad 17/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase mapeada con los datos de la venta.
 *
 * @version 1.0.0
 * @author mrebollo
 */
@Entity
@Table(name = "INVC_DATOS_VENTA", schema = "RUNT")
@Cacheable(false)
@XmlRootElement
@Getter
@Setter
public class DatosVentaFacturaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** id */
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "DATOS_VENTA_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.INVC_DATOS_VENTA_SEQ",
      name = "DATOS_VENTA_SEQ",
      allocationSize = 1)
  @Basic(optional = false)
  @NotNull
  @Column(name = "DATVEN_ID")
  private Long datvenId;

  /** datvenNumfacpre */
  @Basic(optional = false)
  @NotNull
  @Column(name = "DATVEN_NUMFACPRE")
  private String datvenNumfacpre;

  /** datvenValsiniva */
  @Basic(optional = false)
  @NotNull
  @Column(name = "DATVEN_VALSINIVA")
  private BigDecimal datvenValsiniva;
  /** datvenTipdoc */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 10)
  @Column(name = "DATVEN_TIPDOC")
  private String datvenTipdoc;
  /** datvenNumdocvend */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 10)
  @Column(name = "DATVEN_NUMDOCVEND")
  private String datvenNumdocvend;
  /** datvenNombrerazsocial */
  @Basic(optional = false)
  @NotNull
  @Column(name = "DATVEN_NOMBRERAZSOCIAL")
  private String datvenNombrerazsocial;

  /** datvenSolinvc */
  @JoinColumn(name = "DATVEN_SOLINVC", referencedColumnName = "SOLINVC_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private SolicitudINVCEntity datvenSolinvc;
}
