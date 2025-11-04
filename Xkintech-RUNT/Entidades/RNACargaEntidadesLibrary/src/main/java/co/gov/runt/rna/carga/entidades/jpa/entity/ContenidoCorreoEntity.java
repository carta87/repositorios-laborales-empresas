package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad contenido email. CSWPROC.SC_PA_CONTEMAIL
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_PA_CONTEMAIL", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class ContenidoCorreoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "CONTEMAIL_ID")
  private Long id;

  @Column(name = "CONTEMAIL_CODIGO")
  private String codigo;

  @Column(name = "CONTEMAIL_CONT")
  private String contenido;

  @Column(name = "CONTEMAIL_ASUNTO")
  private String asunto;

  @Column(name = "CONTEMAIL_TITULO")
  private String titulo;

  @Lob
  @Column(name = "CONTEMAIL_CONTLARGO")
  private byte[] contCorreoLargo;
}
