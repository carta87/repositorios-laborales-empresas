/** DocumentosAnexoEntidad 17/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase mapeada con los datos de los documentos anexos
 *
 * @version 1.0.0
 * @author mrebollo
 */
@Entity
@Table(name = "INVC_ANEXO", schema = "RUNT")
@Cacheable(false)
@XmlRootElement
@Getter
@Setter
public class DocumentosAnexoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructor */
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "DOCUMENTO_ANEXO_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.INVC_ANEXO_SEQ",
      name = "DOCUMENTO_ANEXO_SEQ",
      allocationSize = 1)
  @Basic(optional = false)
  @NotNull
  @Column(name = "INVCANEXO_ID")
  private Long invcanexoId;

  /** Constructor */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 200)
  @Column(name = "INVCANEXO_RUTA")
  private String invcanexoRuta;

  @Column(name = "INVCANEXO_ESTADO")
  private String invcanexoEstado;

  @Column(name = "INVCANEXO_FECHA_REGISTRO")
  @Temporal(TemporalType.TIMESTAMP)
  private Date invcanexoFechaRegistro;

  /** Constructor */
  @JoinColumn(name = "INVCANEXO_INVCPANEXO_ID", referencedColumnName = "INVCPANEXO_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private TipoAnexoEntity invcanexoInvcpanexoId;

  /** Constructor */
  @JoinColumn(name = "INVCANEXO_SOLINVC_ID", referencedColumnName = "SOLINVC_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private SolicitudINVCEntity invcanexoSolinvcId;
}
