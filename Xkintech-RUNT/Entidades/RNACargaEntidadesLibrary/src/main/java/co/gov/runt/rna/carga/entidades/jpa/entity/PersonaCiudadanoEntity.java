package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad persona ciudadano. CSWPROC.SC_PERSONA
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_PERSONA", schema = "RUNT")
@Data
@NoArgsConstructor
public class PersonaCiudadanoEntity {

  @Id
  @SequenceGenerator(
      name = "SeqPersonaCiudadanoId",
      schema = "CSWPROC",
      sequenceName = "SC_PERSONA_SQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqPersonaCiudadanoId", strategy = GenerationType.SEQUENCE)
  @Column(name = "PERSONA_ID")
  private Long id;

  @Column(name = "PERSONA_TIPODOC")
  private String tipoDoc;

  @Column(name = "PERSONA_NUMDOC")
  private String numeroDoc;

  @Column(name = "PERSONA_PNOMBRE")
  private String primerNombre;

  @Column(name = "PERSONA_SNOMBRE")
  private String segundoNombre;

  @Column(name = "PERSONA_PAPELLIDO")
  private String primerApellido;

  @Column(name = "PERSONA_SAPELLIDO")
  private String segundoApellido;

  @Column(name = "PERSONA_EMAIL")
  private String email;

  @Column(name = "PERSONA_TELEFONO")
  private String telefono;

  @Column(name = "PERSONA_CELULAR")
  private String celular;

  @Column(name = "PERSONA_DEPTO")
  private String departamento;

  @Column(name = "PERSONA_MUNCIPIO")
  private String municipio;

  @Column(name = "PERSONA_DIRECCION")
  private String direccion;

  @Column(name = "PERSONA_FECHAREG")
  private Date fechaRegistro;

  @Column(name = "PERSONA_FECHAACT")
  private Date fechaActualizacion;

  @Column(name = "PERSONA_TIPOREGIS")
  private String tipoRegistro;

  @Column(name = "PERSONA_TIPODOCREPL")
  private String tipoDocRepresentanteLegal;

  @Column(name = "PERSONA_NUMDOCREPL")
  private String numeroDocRepresentanteLegal;

  @Column(name = "PERSONA_RAZONSOCIAL")
  private String razonSocial;

  @Column(name = "PERSONA_NITEMPRESA")
  private String nit;

  @Column(name = "PERSONA_ACEPTATERMINOS")
  private int aceptaTerminos;
}
