package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad Certificado desintegración RUNTPROD.RA_CERDESFIS
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RA_CERDESFIS", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class CertificadoDesintegracionFisicaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "RA_CERDESFIS_SEQ")
  @SequenceGenerator(
      sequenceName = "RUNTPROD.RA_CERDESFIS_SEQ",
      name = "RA_CERDESFIS_SEQ",
      allocationSize = 1)
  @Column(name = "CERDESFIS_IDREGDOC")
  private Long id;

  @JoinColumn(name = "CERDESFIS_AUTOMOTOR_IDAUTMOTO", referencedColumnName = "AUTOMOTOR_NROREGVEH")
  @ManyToOne
  private AutomotorEntity automotor;

  @Column(name = "CERDESFIS_ESTADOCUM_NOMBRE")
  private String estado; // Tabla PA_ESTADOCUM

  @Column(name = "CERDESFIS_TIPINDENT")
  private String tipoIdentDesintegradora;

  @Column(name = "CERDESFIS_NUMEIDENT")
  private String numIdentDesintegradora;

  @Column(name = "CERDESFIS_NOMBRAZON")
  private String nombreDesintegradora;

  @Column(name = "CERDESFIS_CERTDESIN ")
  private String nroCertDesintegradora;

  @Column(name = "CERDESFIS_FECHDESIN")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaExpedicion;

  @Column(name = "CERDESFIS_NROSERIE")
  private String nroSerie;

  @Column(name = "CERDESFIS_NROMOTOR")
  private String nroMotor;

  @Column(name = "CERDESFIS_NROCHASIS")
  private String nroChasis;

  @Column(name = "CERDESFIS_IDVEUNINT")
  private String nroVin;

  @Column(name = "CERDESFIS_CLASVEHIC")
  private Short idClaseVehiculo;

  @Column(name = "CERDESFIS_MARCA")
  private Long idMarcaVehiculo;

  @Column(name = "CERDESFIS_LINEA")
  private Long idLinea;

  @Column(name = "CERDESFIS_COLOR")
  private Integer idColor;

  @Column(name = "CERDESFIS_CILINDRAJE")
  private Integer cilindraje;

  @Column(name = "CERDESFIS_MODELO")
  private Short modelo;

  @Column(name = "CERDESFIS_PLACA")
  private String placa;

  @Column(name = "CERDESFIS_TIPIDEPRO")
  private String tipoIdentPropietario;

  @Column(name = "CERDESFIS_NUMIDEPRO")
  private String numIdentPropietario;

  @Column(name = "CERDESFIS_NOMBRAZO")
  private String nombrePropietario;

  @Column(name = "CERDESFIS_CAPACARGA")
  private BigDecimal capacidadCarga;

  @Column(name = "CERDESFIS_CAPAPASAJ")
  private Short capacidadPasajeros;

  @Column(name = "CERDESFIS_APELLIDO")
  private String apellidosPropietario;

  @Column(name = "CERDESFIS_LICETRANS")
  private String licenciaTransito;

  @Column(name = "CERDESFIS_UNIMEDCIL_ID")
  private Short idUnidadMedCilindraje; // Tabla PA_UNIMEDCIL

  @Column(name = "CERDESFIS_TIPOCOMBU_NOMBRE")
  private String tipoCombustibleNombre; // Tabla PA_TIPOCOMBU

  @Column(name = "CERDESFIS_MUNICPIO_DIVIPOL")
  private Long idMunicipio; // Tabla PA_MUNICPIO

  @Column(name = "CERDESFIS_NUMCERSIJ")
  private String nroCertificadoSijin;

  @Column(name = "CERDESFIS_FECCERSIJ")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaCertificadoSijin;

  @Column(name = "CERDESFIS_NUMEEJES")
  private Short nroEjes;

  @Column(name = "CERDESFIS_NUMACTENT")
  private String nroActaEntrega;

  @Column(name = "CERDESFIS_FECACTENT")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaActaEntrega;

  @Column(name = "CERDESFIS_FECRECAUT")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRecepcionAutom;

  @Column(name = "CERDESFIS_MOTREVDIJ_NOMBRE")
  private String motivoDesintegracion;

  @Column(name = "CERDESFIS_MUNICPIO_IDCERSIJ")
  private Long idMunicipioSijin; // Tabla PA_MUNICPIO

  @Column(name = "CERDESFIS_TIPOSERVI_IDETIPSER")
  private Short idTipoServicio; // Tabla PA_TIPOSERVI

  @Column(name = "CERDESFIS_CONFIGURA_NOMBRE")
  private String configuracion; // Tabla PA_CONFIGURA

  @Column(name = "CERDESFIS_PESBRUVEH")
  private BigDecimal pesoBrutoVehicular;

  @Column(name = "CERDESFIS_FECHREGIS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "CERDESFIS_USUAREGIS")
  private String usuario;

  @Column(name = "CERDESFIS_IPREGISTR")
  private String ip;

  @Column(name = "CERDESFIS_AUTOTRANS_IDAUTTRA")
  private Long idAutoridad; // Tabla GE_AUTOTRANS

  @Column(name = "CERDESFIS_MODASERVI_IDEMODSER")
  private Short idModalidadServicio; // Tabla PA_MODASERVI

  @Column(name = "CERDESFID_TIPOCARRO_IDCARROCE")
  private Integer idTipoCarroceria; // Tabla PA_TIPOCARRO
}
