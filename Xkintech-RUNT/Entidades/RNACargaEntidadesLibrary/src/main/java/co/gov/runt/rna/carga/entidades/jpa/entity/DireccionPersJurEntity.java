package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad contiene la información de las direcciones de las empresas con sus respectivos teléfonos
 * y ciudad a la que pertenece.
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "TR_EMPRDIREC", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class DireccionPersJurEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @EmbeddedId protected DireccionPersJurPk direccionPersJurPk;

  @Size(max = 300)
  @Column(name = "EMPRDIREC_DIRECCION")
  private String direccion;

  @Size(max = 50)
  @Column(name = "EMPRDIREC_TELEFONO")
  private String telefono;

  @Size(max = 30)
  @Column(name = "EMPRDIREC_CELULAR")
  private String celular;

  @Size(max = 30)
  @Column(name = "EMPRDIREC_FAX")
  private String fax;

  @Size(max = 1)
  @Column(name = "EMPRDIREC_MIGRADO")
  private String migrado;

  @Column(name = "EMPRDIREC_FECMIGRA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaMigrado;

  @Size(max = 300)
  @Column(name = "EMPRDIREC_EMAIL")
  private String email;

  @Column(name = "EMPRDIREC_FECHREGIS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @JoinColumn(
      name = "EMPRDIREC_EMPRESA_PERSONA",
      referencedColumnName = "EMPRESA_PERSONA_IDPERSONA",
      insertable = false,
      updatable = false)
  @ManyToOne(optional = false)
  private EmpresaEntity empresaEntidad;

  @Column(name = "EMPRDIREC_ESTADO")
  private String estado;

  @Column(name = "EMPRDIREC_MUNICPIO_DIVIPOL")
  private Long idMunicipio;
}
