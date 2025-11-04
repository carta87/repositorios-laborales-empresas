package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad solicitud persona público. CSWPROC.SC_PERSONA_SOLPUB
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_PERSONA_SOLPUB", schema = "RUNT")
@Data
@NoArgsConstructor
public class SolicitudPersonaPublicoEntity {

  @Id
  @SequenceGenerator(
      name = "SeqSolicitudPersonaPub",
      schema = "CSWPROC",
      sequenceName = "SC_PERSONA_SOLPUB_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqSolicitudPersonaPub", strategy = GenerationType.SEQUENCE)
  @Column(name = "PERSONASOLPUB_ID")
  private Long id;

  @Column(name = "PERSONASOLPUB_APELLIDOS")
  private String apellidos;

  @Column(name = "PERSONASOLPUB_NOMBRES")
  private String nombres;

  @Column(name = "PERSONASOLPUB_TIPODOC")
  private String tipoDoc;

  @Column(name = "PERSONASOLPUB_NUMDOC")
  private String numeroDoc;

  @Column(name = "PERSONASOLPUB_EMAIL")
  private String email;

  @Column(name = "PERSONASOLPUB_ENVIADO")
  private Integer enviado;

  @Column(name = "PERSONASOLPUB_FECHAREGISTRO")
  private Date fechaRegistro;

  @Column(name = "PERSONASOLPUB_DEPTO")
  private String departamento;

  @Column(name = "PERSONASOLPUB_MUNIC")
  private String municipio;

  @Column(name = "PERSONASOLPUB_REQFACTURA")
  private Integer requiereFactura;

  @Column(name = "PERSONASOLPUB_FACTURAENVIADA")
  private Integer facturaEnviada;

  @Column(name = "PERSONASOLPUB_INTENTOS_ENVIO")
  private Integer intentosEnvio;

  @Column(name = "PERSONASOLPUB_SIN_INFO_EXTERNA")
  private String infoExterna;
}
