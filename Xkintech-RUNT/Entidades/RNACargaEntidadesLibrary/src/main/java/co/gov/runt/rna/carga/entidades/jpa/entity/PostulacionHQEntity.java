package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad accidente. RUNTPROD.GE_POSTULACI
 *
 * @author Carlos Tafur
 */
@Entity
@Table(name = "GE_POSTULACI", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class PostulacionHQEntity implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "GE_POSTULACI_SEQ")
  @SequenceGenerator(
      sequenceName = "RUNTPROD.GE_POSTULACI_SEQ",
      name = "GE_POSTULACI_SEQ",
      allocationSize = 1)
  @Column(name = "POSTULACI_IDENTIFIC")
  private Long id;

  @Column(name = "POSTULACI_TIPOPOSTU_NOMBRE")
  private String tipoPostulacion;

  @Column(name = "POSTULACI_PERSONA_IDPERSONA")
  private Long idPersonaSolicitante;

  @Column(name = "POSTULACI_MUNICPIO_DIVIPOL")
  private Long idMunicipioSolicitante;

  @Column(name = "POSTULACI_DIRECCION")
  private String direccionSolicitante;

  @Column(name = "POSTULACI_TELEFONO")
  private String telefonoSolicitante;

  @Column(name = "POSTULACI_CELULAR")
  private String celularSolicitante;

  @Column(name = "POSTULACI_EMAIL")
  private String emailSolicitante;

  @Column(name = "POSTULACI_AUTOMOTOR_NROREGVEH")
  private Long idAutomotor;

  @Column(name = "POSTULACI_MARCA_IDMARCA")
  private Integer idMarca;

  @Column(name = "POSTULACI_LINEA_IDLINEA")
  private Integer idLinea;

  @Column(name = "POSTULACI_CLASVEHIC_IDCLASE")
  private Integer idClase;

  @Column(name = "POSTULACI_NUMEJES")
  private Short numEjes;

  @Column(name = "POSTULACI_COLOR_IDCOLOR")
  private Short idColor;

  @Column(name = "POSTULACI_CAPACIDAD")
  private Long capacidadToneladas;

  @Column(name = "POSTULACI_TIPOSERVI_IDETIPSER")
  private Short tipoServicio;

  @Column(name = "POSTULACI_MODELO_ID")
  private Short modelo;

  @Column(name = "POSTULACI_AUTOTRANS_IDAUTTRA")
  private Long idAutoridad;

  @Column(name = "POSTULACI_NUMCHASIS")
  private String nroChasis;

  @Column(name = "POSTULACI_NUMSERIE")
  private String nroSerie;

  @Column(name = "POSTULACI_NUMMOTOR")
  private String nroMotor;

  @Column(name = "POSTULACI_NUMVIN")
  private String nroVin;

  @Column(name = "POSTULACI_CONFIGURA_NOMBRE")
  private String configuracionVehiculo;

  @Column(name = "POSTULACI_TIPOCARRO_IDCARROCE")
  private Integer tipoCarroceria;

  @Column(name = "POSTULACI_FECHPOSTU")
  @Temporal(TemporalType.DATE)
  private Date fechaPostulacion;

  @Column(name = "POSTULACI_ESTAPOSTU_NOMBRE")
  private String estadoPostulacion;

  @Column(name = "POSTULACI_FECHSUCES")
  @Temporal(TemporalType.DATE)
  private Date fechaHechos;

  @Column(name = "POSTULACI_IPAT_IDENTIFIC")
  private Long idIPAT;

  @Column(name = "POSTULACI_MUNICPIO_DVPLDESIN")
  private Long idCiudadDesintegracion;

  @Column(name = "POSTULACI_USUARIO")
  private String usuario;

  @Column(name = "POSTULACI_AUTOTRANS_IDENTMODI")
  private String idAutoridadRegistra;

  @Column(name = "POSTULACI_IPMODIFIC")
  private String ip;

  @Column(name = "POSTULACI_FECHMODIF")
  @Temporal(TemporalType.DATE)
  private Date fechaModificacion;

  @Column(name = "POSTULACI_NROMODIFI")
  private Integer nroModificaciones;

  @Column(name = "POSTULACI_FECHREGIS")
  @Temporal(TemporalType.DATE)
  private Date fechaRegistro;
}
