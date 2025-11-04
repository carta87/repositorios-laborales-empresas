package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase mapeada con los datos de revision tecnica mecanica.
 *
 * @author Carlos Tafur
 */
@Entity
@Table(name = "RA_RETEMEGAS", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class RevisionTecnicoMecanicaEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "RETEMEGAS_NROCERREV")
  private String retemegasNrocerrev;

  @Column(name = "RETEMEGAS_AUTOMOTOR_NROREGVEH")
  private Long numeroRegistro;

  @Basic(optional = false)
  @Column(name = "RETEMEGAS_FECHEXPED")
  @Temporal(TemporalType.TIMESTAMP)
  private Date retemegasFechexped;

  @Column(name = "RETEMEGAS_FECHVENCI")
  @Temporal(TemporalType.TIMESTAMP)
  private Date retemegasFechvenci;

  @Basic(optional = false)
  @Column(name = "RETEMEGAS_ESTAPRUEB_NOMBRE")
  private String retemegasEstapruebNombre;

  @Column(name = "RETEMEGAS_NUMPLACA")
  private String retemegasNumplaca;

  @Column(name = "RETEMEGAS_REVTECADA_NOMBRE")
  private String retemegasRevtecadaNombre;
}
