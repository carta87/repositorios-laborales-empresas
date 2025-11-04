package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad ComentarioMT CSWPROC.SC_COMENTARIOMT
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_COMENTARIOMT", schema = "RUNT")
@Data
@Cacheable(false)
@NoArgsConstructor
public class ComentarioMTEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ComentarioMTEntidad_seq")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SM_COMENTARIOSMT_SEQ",
      name = "ComentarioMTEntidad_seq",
      allocationSize = 1)
  @NotNull
  @Column(name = "COMENT_ID")
  private Long id;

  @Column(name = "COMENT_SOLPROCIUDID")
  private Long idSolicitud;

  @Column(name = "COMENT_FECHA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fecha;

  @Column(name = "COMENT_USUARIO")
  private String usuario;

  @Column(name = "COMENT_TEXTO")
  private String texto;
}
