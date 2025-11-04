package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad log proceso. CSWPROC.RA_CERCUMREQ
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RA_CERCUMREQ", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class RaCercumreqFinalEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(generator = "SEQRaCercumreqFinalEntidadID", strategy = GenerationType.SEQUENCE)
  @SequenceGenerator(
      name = "SEQRaCercumreqFinalEntidadID",
      sequenceName = "RA_CERCUMREQ_SEQ",
      schema = "RUNTPROD",
      allocationSize = 1)
  @Column(name = "CERCUMREQ_IDREGDOC")
  private BigDecimal id;

  @Size(max = 15)
  @Column(name = "CERCUMREQ_NUMECERTI")
  private String numeroCertificado;

  @Column(name = "CERCUMREQ_FECHEXPED")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaExpedicion;

  @Size(max = 15)
  @Column(name = "CERCUMREQ_CAPACARGA")
  private String capacidadCarga;

  @Column(name = "CERCUMREQ_PESO")
  private BigDecimal pesoBruto;

  @Column(name = "CERCUMREQ_ESTACERTI_NOMBRE")
  @Size(max = 50)
  private String estadoCertificado;

  @Column(name = "CERCUMREQ_FECHANULA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaAnulacion;

  @Size(max = 20)
  @Column(name = "CERCUMREQ_USUARIO")
  private String funcionarioRealizoAnulacion;

  @Size(max = 1)
  @Column(name = "CERCUMREQ_SRS")
  private String srs;

  @Size(max = 20)
  @Column(name = "CERCUMREQ_USUAREGIS")
  private String usuarioRegistra;

  @Column(name = "CERCUMREQ_FECHREGIS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Size(max = 50)
  @Column(name = "CERCUMREQ_IPREGISTR")
  private String ipRegistro;

  @Column(name = "CERCUMREQ_ANUCERCAR_IDENTIFIC")
  private Long motivoAnulacion;

  @Size(max = 50)
  @Column(name = "CERCUMREQ_IPANULACI")
  private String ipAnulacion;

  @Column(name = "CERCUMREQ_TIPPROAUT_IDENTIFIC")
  private Short tipoProceso;

  @Column(name = "CERCUMREQ_NUMEJES")
  private Short ejes;

  @Column(name = "CERCUMREQ_TIPAUTAUT_ID")
  private Short tipoAutorizacion;

  @Size(max = 500)
  @Column(name = "CERCUMREQ_EMAILSOLI")
  private String email;

  @Column(name = "CERCUMREQ_AUTOTRANS_IDAUTTRA")
  private Long idauttra;

  @Column(name = "CERCUMREQ_ESTADOCUM_NOMBRE")
  private String estadoDocumento;

  @Column(name = "CERCUMREQ_CONFIGURA_NOMBRE")
  private String idConfiguracionVehiculo;

  @Column(name = "CERCUMREQ_TIPCERREP_ID")
  private String tipoCertificadoReposicion;

  @Column(name = "CERCUMREQ_AUTOMOTOR_NROREGVEH")
  private Long numeroRegistroVehiculo;

  @Column(name = "CERCUMREQ_POLICAUCI_IDENTIFIC")
  private Long cercumreqPolicauciIdentific;

  @Column(name = "CERCUMREQ_FICTECHOM_NROFICCAR")
  private String numeroFichaTecnicaCarroceria;

  @Column(name = "CERCUMREQ_FICTECHOM_NROFICHA")
  private String numeroFichaTecnicaChasis;

  @Column(name = "CERCUMREQ_TIPOSERVI_IDETIPSER")
  private Short tipoServicio;

  @OneToMany(cascade = CascadeType.ALL, mappedBy = "cercumvehCercumreqIdregdoc")
  private Collection<RaCercumvehFinalEntity> raCercumvehFinalEntidadList;
}
