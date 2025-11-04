package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad Log Documento Vencido. CSWPROC.SM_LOGESTADODOCS
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_LOGESTADODOCS", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class LogDocVencidoEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "LOGESTADODOCS_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SM_LOGESTADODOCS_SEQ",
      name = "LOGESTADODOCS_SEQ",
      allocationSize = 1)
  @Basic(optional = false)
  @Column(name = "LOGESTDOC_ID")
  private Long id;

  @Column(name = "LOGESTDOC_TIPODOC")
  private String tipoDocumento;

  @Column(name = "LOGESTDOC_IDDOC")
  private String idDocumento;

  @Column(name = "LOGESTDOC_IDSOLICITUD")
  private String idSolicitud;

  @Column(name = "LOGESTDOC_FECHA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "LOGESTDOC_ESTADOANT")
  private String estadoAnterior;

  @Column(name = "LOGESTDOC_ESTADONVO")
  private String estadoNuevo;

  @Column(name = "LOGESTDOC_USUARIO")
  private String usuario;

  @Column(name = "LOGESTDOC_DESCRIPCION")
  private String descripcion;
}
