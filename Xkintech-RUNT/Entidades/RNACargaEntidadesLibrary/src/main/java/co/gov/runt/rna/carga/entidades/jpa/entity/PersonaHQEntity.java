package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Esta entidad almacena todas las personas, sean naturales o jurídicas, que estan registradas en el
 * RUNT.
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "TR_PERSONA", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class PersonaHQEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "PERSONA_IDPERSONA")
  private Long personaIdpersona;

  @Column(name = "PERSONA_NRODOCUME")
  private String personaNrodocume;

  @Column(name = "PERSONA_MIGRADO")
  private String personaMigrado;

  @Column(name = "PERSONA_IPINSCRIP")
  private String personaIpinscrip;

  @Column(name = "PERSONA_AUTOTRANS_IDAUTTRA")
  private Long personaAutotransIdauttra;

  @Column(name = "PERSONA_USUAREGIS")
  private String personaUsuaregis;

  @Column(name = "PERSONA_DIGITVERI")
  private String personaDigitveri;

  @JoinColumn(name = "PERSONA_TIPOIDENT_IDTIPDOC", referencedColumnName = "TIPOIDENT_IDTIPIDE")
  @ManyToOne(optional = false)
  private TipoIdentEntity tipoIdentEntidad;

  @Column(name = "PERSONA_ESTAPERSO_NOMBRE")
  private String estado;

  @Column(name = "PERSONA_TIPOPERSO_NOMBRE")
  private String tipoPersona;

  @OneToOne(mappedBy = "persona")
  private EmpresaEntity empresaEntidad;

  @OneToOne(mappedBy = "personaHQEntidad")
  private PersonaNaturalEntity personaNatural;
}
