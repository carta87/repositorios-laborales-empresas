package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidad de persona natural.
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "TR_PERSNATUR", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@ToString
@NoArgsConstructor
public class PersonaNaturalEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "PERSNATUR_PERSONA_IDPERSONA")
  private Long id;

  @Column(name = "PERSNATUR_NOMBRE1")
  private String nombre1;

  @Column(name = "PERSNATUR_NOMBRE2")
  private String nombre2;

  @Column(name = "PERSNATUR_APELLIDO1")
  private String apellido1;

  @Column(name = "PERSNATUR_APELLIDO2")
  private String apellido2;

  @Column(name = "PERSNATUR_EMAIL")
  private String email;

  @Column(name = "PERSNATUR_CELULAR")
  private String celular;

  @Column(name = "PERSNATUR_MUNICPIO_DIVIPOL")
  private Long idMunicipio;

  @JoinColumn(
      name = "PERSNATUR_PERSONA_IDPERSONA",
      referencedColumnName = "PERSONA_IDPERSONA",
      insertable = false,
      updatable = false)
  @OneToOne(optional = false)
  private PersonaHQEntity personaHQEntidad;
}
