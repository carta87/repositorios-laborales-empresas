package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad anexo solicitud autorizacion registro inicial. SM_ANEXOAREGINI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_ANEXOAREGINI", schema = "RUNT")
@Setter
@Getter
public class AnexosAutorizacionRegistroInicialEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqAnexoAutorizacionRegistroIniciallId",
      sequenceName = "SM_ANEXOAREGINI_SEQ",
      allocationSize = 1)
  @GeneratedValue(
      generator = "SeqAnexoAutorizacionRegistroIniciallId",
      strategy = GenerationType.SEQUENCE)
  @Column(name = "ANEXOAREGINI_ID")
  private Long id;

  @Column(name = "ANEXOAREGINI_ESTADO")
  private String estado;

  @JoinColumn(name = "ANEXOAREGINI_TANEXO_ID")
  @ManyToOne(optional = false)
  private TipoAnexoSmEntity tipoAnexo;
}
