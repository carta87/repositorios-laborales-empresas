package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Esta tabla contiene el certificado de cumplimiento de requisitos o el certificado de aprobación
 * de caución.
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_RA_CERCUMREQ", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class SmRaCercumreqEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "CERCUMREQ_IDREGDOC")
  private Long idRegistroCertificadoCumplimientoReq;

  @Size(max = 15)
  @Column(name = "CERCUMREQ_NUMECERTI")
  private String nroCertificado;

  @Column(name = "CERCUMREQ_FECHEXPED")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaExpedicionCertificado;

  @Column(name = "CERCUMREQ_AUTOTRANS_IDAUTTRA")
  private Long idEntidadTransito;

  @Size(max = 30)
  @Column(name = "CERCUMREQ_ESTADOCUM_NOMBRE")
  private String estadoDocumento;

  @Size(max = 50)
  @Column(name = "CERCUMREQ_TIPCERREP_ID")
  private String tipoCertificadoReposicion;

  @Size(max = 15)
  @Column(name = "CERCUMREQ_CAPACARGA")
  private String capacidadCarga;

  @Column(name = "CERCUMREQ_PESO")
  private BigDecimal pesoBrutoVehicular;

  @Size(max = 50)
  @Column(name = "CERCUMREQ_ESTACERTI_NOMBRE")
  private String estadoCertificado;

  @Column(name = "CERCUMREQ_TIPOSERVI_IDETIPSER")
  private Short tipoServicioCodigo;

  @Size(max = 20)
  @Column(name = "CERCUMREQ_FICTECHOM_NROFICHA")
  private String fichaTecnicaHomologacionVehiculo;

  @Size(max = 20)
  @Column(name = "CERCUMREQ_FICTECHOM_NROFICCAR")
  private String fichaTecnicaHomologacionCarroceria;

  @Size(max = 15)
  @Column(name = "CERCUMREQ_CONFIGURA_NOMBRE")
  private String configuracion;

  @Column(name = "CERCUMREQ_AUTOMOTOR_NROREGVEH")
  private Long vehAutomotor;

  @Column(name = "CERCUMREQ_FECHANULA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaAnulacion;

  @Size(max = 20)
  @Column(name = "CERCUMREQ_USUARIO")
  private String funcionarioAccionAnulacion;

  @Size(max = 1)
  @Column(name = "CERCUMREQ_SRS")
  private String srs;

  @Size(max = 20)
  @Column(name = "CERCUMREQ_USUAREGIS")
  private String usuarioAccionRegistra;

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
  private Short procesoPMVC;

  @Column(name = "CERCUMREQ_CLASVEHIC_IDCLASE")
  private Short claseVehiculo;

  @Column(name = "CERCUMREQ_TIPOCARRO_IDCARROCE")
  private Short carroceriaVehiculo;

  @Column(name = "CERCUMREQ_NUMEJES")
  private Short ejesVehiculo;

  @Column(name = "CERCUMREQ_POLICAUCI_IDENTIFIC")
  private BigInteger idPolizaCaucion;

  @Column(name = "CERCUMREQ_TIPAUTAUT_ID")
  private Short idAutorizacion;

  @Size(max = 500)
  @Column(name = "CERCUMREQ_EMAILSOLI")
  private String correoSolicitante;

  @Column(name = "CERCUMREQ_IDREGDOC_HQ")
  private Long cercumreqIdregdocHq;

  @OneToMany(mappedBy = "cercumvehCercumreqIdregdoc")
  private List<SmRaCercumvehEntity> smRaCercumvehEntidadList;

  @OneToMany(mappedBy = "polcauproCercumreqIdregdoc")
  private List<SmRaPolcauproEntity> smRaPolcauproEntidadList;

  @Column(name = "CERCUMREQ_SMODERCARG_ID")
  private String idProcesoPmvc;

  @Column(name = "CERCUMREQ_TIPO_PROD_AUT")
  private String tipoProdAut;

  @Column(name = "CERCUMREQ_PROPLEASING_IDPERS")
  private Long idPersonaLeasing;

  @Column(name = "CERCUMREQ_FTHMANUAL")
  private String fthManual;
}
