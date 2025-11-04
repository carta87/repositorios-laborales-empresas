package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Entidad de certificado crei CSWPROC.SC_CREI */
@Entity
@Table(name = "SC_CREI", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class CreiEntity {
  @Id
  @SequenceGenerator(name = "CreiSEQ", sequenceName = "SC_CREI_SEQ", allocationSize = 1)
  @GeneratedValue(generator = "CreiSEQ", strategy = GenerationType.SEQUENCE)
  @Column(name = "CREI_ID")
  private Long id;

  @Column(name = "CREI_NUMERO")
  private String numero;

  @Column(name = "CREI_FECHA")
  @Temporal(javax.persistence.TemporalType.DATE)
  private Date fecha;

  @Column(name = "CREI_ARCHIVO")
  private String archivo;

  @Column(name = "CREI_NROREGVEH")
  private Long numeroRegistoVehicular;

  @Column(name = "CREI_USUARIO")
  private String usuario;

  @Column(name = "CREI_FECHAREGISTRO")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "CREI_IDSOLICITUD")
  private Long solicitud;
}
