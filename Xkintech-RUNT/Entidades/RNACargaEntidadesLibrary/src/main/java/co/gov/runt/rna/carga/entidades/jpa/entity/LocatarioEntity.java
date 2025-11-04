package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad RUNTPROD.TR_LOCATARIO
 *
 * @author David Pinillos
 */
@Entity
@Table(name = "TR_LOCATARIO", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class LocatarioEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "LOCATARIO_IDENTIFIC")
  private Long id;

  @JoinColumn(name = "LOCATARIO_PROPIETAR_IDPROPIET")
  private Long propietarioEntidad;

  @JoinColumn(name = "LOCATARIO_PERSONA_IDPERSONA")
  private Long personaEntidad;

  @JoinColumn(name = "LOCATARIO_ESTADO_NOMBRE")
  private String estadoEntidad;

  @Column(name = "LOCATARIO_FECHAINIC")
  private Date fechaInicio;

  @Column(name = "LOCATARIO_FECHAFIN")
  private Date fechaFin;

  @JoinColumn(name = "LOCATARIO_TIPOLOCAT_ID")
  private Integer tipoLocatario;
}
