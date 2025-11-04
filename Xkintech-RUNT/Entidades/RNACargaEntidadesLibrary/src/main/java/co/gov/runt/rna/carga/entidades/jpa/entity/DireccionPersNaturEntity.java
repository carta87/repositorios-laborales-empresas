package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad que contiene la información de las direcciones de las personas con sus respectivos
 * teléfonos y ciudad a la que pertenece.
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "TR_PERSDIREC", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class DireccionPersNaturEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "PERSDIREC_IDENTIFIC")
  private Long id;

  @Size(max = 300)
  @Column(name = "PERSDIREC_DIRECCION")
  private String direccion;

  @Size(max = 20)
  @Column(name = "PERSDIREC_TIPODIREC_NOMBRE")
  private String tipoDireccion;

  @Size(max = 1)
  @Column(name = "PERSDIREC_PRINCIPAL")
  private String esPrincipal;

  @Size(max = 30)
  @Column(name = "PERSDIREC_TELEFONO")
  private String telefono;

  @Size(max = 30)
  @Column(name = "PERSDIREC_FAX")
  private String fax;

  @Size(max = 1)
  @Column(name = "PERSDIREC_MIGRADO")
  private String migrado;

  @Column(name = "PERSDIREC_FECMIGRA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaMigrado;

  @Column(name = "PERSDIREC_FECHREGIS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "PERSDIREC_ESTADO_NOMBRE")
  private String estado;

  @Column(name = "PERSDIREC_MUNICPIO_DIVIPOL")
  private Long idMunicipio;

  @JoinColumn(
      name = "PERSDIREC_PERSONA_IDPERSONA",
      referencedColumnName = "PERSNATUR_PERSONA_IDPERSONA")
  @ManyToOne(optional = false)
  private PersonaNaturalEntity personaNatural;
}
