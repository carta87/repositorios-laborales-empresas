package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Entidad de certificado precrei CSWPROC.SC_PRECREI */
@Entity
@Table(name = "SC_PRECREI", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class PreCreiEntity {
  @Id
  @SequenceGenerator(name = "PrecreiSEQ", sequenceName = "SC_PRECREI_SEQ", allocationSize = 1)
  @GeneratedValue(generator = "PrecreiSEQ", strategy = GenerationType.SEQUENCE)
  @Column(name = "PRECREI_ID")
  private Long id;

  @Column(name = "PRECREI_NUMERO")
  private String numero;

  @Column(name = "PRECREI_FECHA")
  @Temporal(javax.persistence.TemporalType.DATE)
  private Date fecha;

  @Column(name = "PRECREI_ARCHIVO")
  private String archivo;

  @Column(name = "PRECREI_NROREGVEH")
  private Long numeroRegistroVehicular;

  @Column(name = "PRECREI_USUARIO")
  private String usuario;

  @Column(name = "PRECREI_FECHAREGISTRO")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "PRECREI_CREI")
  private Long crei;

  @Column(name = "PRECREI_IDSOLICITUD")
  private Long solicitud;
}
