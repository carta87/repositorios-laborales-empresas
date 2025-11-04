package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.*;

/**
 * Entidad Constantes. RUNTPROD.RA_AUTOMOTOR
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RA_AUTOMOTOR", schema = "RUNT")
@Getter
@Setter
@NoArgsConstructor
public class AutomotorEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Identificador de la tabla RA_AUTOMOTOR Número de registro */
  @Id
  @Column(name = "AUTOMOTOR_NROREGVEH")
  private Long nroRegistro;

  /** Variable Placa del automotor */
  @Column(name = "AUTOMOTOR_PLACA_NUMPLACA")
  private String placa;

  /** Variable Estado del automotor */
  @Column(name = "AUTOMOTOR_ESTAVEHIC_NOMBRE")
  private String estado;

  /** Variable Identificador del grupo del automotor */
  @Column(name = "AUTOMOTOR_GRUPO_IDGRUPO")
  private String idGrupo;

  /** Variable año de fabricación del automotor */
  @Column(name = "AUTOMOTOR_ANOFABRIC")
  private Short anoFabricacion;

  /** Variable modelo del automotor */
  @Column(name = "AUTOMOTOR_MODELO")
  private Short modelo;

  /** Variable repuesto */
  @Column(name = "AUTOMOTOR_ESTAREPOS")
  private String estaRepuesto;

  /** Variable corresponde a la fecha del automotor */
  @Column(name = "AUTOMOTOR_FECHREGIS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  /** Variable identificador unico internacional */
  @Column(name = "AUTOMOTOR_IDVEUNINT")
  private String idVehicularUnicoInternacional;

  /** Variable numero de chasis */
  @Column(name = "AUTOMOTOR_NROCHASIS")
  private String automotorNrochasis;

  /** Variable número de motor */
  @Column(name = "AUTOMOTOR_NROMOTOR")
  private String nroMotor;

  /** Variable re-grabacion número de chasis */
  @Column(name = "AUTOMOTOR_NROREGCHA")
  private String nroRegrabacionChasis;

  /** Variable número de re-grabación de motor */
  @Column(name = "AUTOMOTOR_NROREGMOT")
  private String nroRegrabacionMotor;

  /** Variable número de re-grabación */
  @Column(name = "AUTOMOTOR_NROREGSER")
  private String nroRegrabacionSerie;

  /** Variable Número de serie */
  @Column(name = "AUTOMOTOR_NROSERIE")
  private String nroSerie;

  /** Variable Cilindraje */
  @Column(name = "AUTOMOTOR_CILINDRAJ")
  private Integer cilindraje;

  /** Variable esta repotenciado */
  @Column(name = "AUTOMOTOR_REPOTENCI")
  private String estaRepotenciado;

  /** Variable fecha cancelacion */
  @Column(name = "AUTOMOTOR_FECHCANCE")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaCancelacion;

  /** Variable es de enseñanza */
  @Column(name = "AUTOMOTOR_ENSENAZA")
  private String esEnsenanza;

  /** Variable migrado automotor */
  @Column(name = "AUTOMOTOR_MIGRADO")
  private String migrado;

  /** Variable Tipo de vehículo */
  @Column(name = "AUTOMOTOR_ANTICLASI_NOMBRE")
  private String tipoVehiculo;

  /** Variable es seguridad estado */
  @Column(name = "AUTOMOTOR_SEGUESTAD")
  private String esSeguridadEstado;

  /** Variable validacion documental automotor */
  @Column(name = "AUTOMOTOR_VALDOCEXI")
  private String validacionDocumentalExitosa;

  /** Variable Fecha de la migración */
  @Column(name = "AUTOMOTOR_FECMIGRA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaMigracion;

  /** Variable Fecha de actualizacion */
  @Column(name = "AUTOMOTOR_FECHACTUA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaActualizacion;

  /** Variable Número de plaqueta */
  @Column(name = "AUTOMOTOR_PLAQUETA")
  private String nroPlaqueta;

  /** Variable Número de regrabacion de plaqueta */
  @Column(name = "AUTOMOTOR_NROREGPLA")
  private String nroRegrabacionPlaqueta;

  /** Variable estado de migracion */
  @Column(name = "AUTOMOTOR_ESTAMIGR")
  private String estadoMigracion;

  /** Variable nuevo modelo */
  @Column(name = "AUTOMOTOR_NUEVMODEL")
  private Short nuevoModelo;

  /** Variable nuevo modelo */
  @Column(name = "AUTOMOTOR_NUMCONWS")
  private Long nroConsumosWebService; // Número de consumos por Web Service

  /** Variable nuevo modelo automotor */
  @Column(name = "AUTOMOTOR_NROREGVIN")
  private String nroRegrabacionVin;

  /** Variable número de declaración de importación */
  @Column(name = "AUTOMOTOR_ANTIDECLA")
  private String nroDeclaracionImportacion;

  /** Variable fecha de aceptación de la declaración */
  @Column(name = "AUTOMOTOR_FECACEDEC")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaAceptacionDeclaracion;

  /** Variable Código de la zona - régimen especial */
  @Column(name = "AUTOMOTOR_ZOREGADUA_IDREGIMEN")
  private Short codZonaRegimenEspecial;

  /** Referencia a la clase de vehículo */
  @JoinColumn(name = "AUTOMOTOR_CLASVEHIC_IDCLASE", referencedColumnName = "CLASVEHIC_IDCLASE")
  @ManyToOne(optional = false)
  private ClaseVehiculoEntity claseVehiculo;

  /** Referencia a la clase Color */
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "AUTOMOTOR_COLOR_IDCOLOR")
  private ColorEntity color;

  /** Referencia a la clase Tipo de servicio */
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "AUTOMOTOR_TIPOSERVI_IDETIPSER")
  private TipoServicioEntity tipoServicio;

  /** Referencia a la clase Marca */
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "AUTOMOTOR_MARCA_IDMARCA")
  private MarcaEntity marca;

  /** Referencia a la clase Linea */
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "AUTOMOTOR_LINEA_IDLINEA")
  private LineaEntity linea;

  /** Referencia a la clase Nivel de servicio */
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "AUTOMOTOR_NIVESERVI_IDNIVSER")
  private NivelServicioEntity nivelServicio;

  /** Referencia a la clase Modalidad de servicio */
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "AUTOMOTOR_MODASERVI_IDEMODSER")
  private ModalidadServicioEntity modalidadServicio;

  /** Referencia a la clase Radio de acción */
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "AUTOMOTOR_RADIACCIO_IDRADIO")
  private RadioAccionEntity radioAccion;

  /** Referencia a la clase Tipo de carroceria */
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "AUTOMOTOR_TIPOCARRO_IDCARROCE")
  private TipoCarroceriaEntity tipoCarroceria;

  /** Referencia a la clase Tipo de motor */
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "AUTOMOTOR_TIPOMOTOR_IDTIPMOT")
  private TipoMotorEntity tipoMotor;

  /** Referencia a la clase Pais de origen */
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "AUTOMOTOR_PAIS_IDPAISORI")
  private PaisEntity pais;

  @Column(name = "AUTOMOTOR_AUTOTRANS_IDAUTTRA")
  private Long idAutoridad;

  @Column(name = "AUTOMOTOR_UNIMEDCIL_ID")
  private Short idUnidadMedCilindraje; // Tabla PA_UNIMEDCIL

  @Column(name = "AUTOMOTOR_MOTIVO_NOMBRE")
  private String motivoCancelacion;
}
