package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidad vehiculos retirados. CSWPROC.SN_VEHIRETI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SN_VEHIRETI", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@ToString
public class VehiculoRetiradoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "VEHIRETI_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SN_VEHIRETI_SEQ",
      name = "VEHIRETI_SEQ",
      allocationSize = 1)
  @Column(name = "VEHIRETI_ID")
  private BigDecimal id;

  @Column(name = "VEHIRETI_PLACA")
  private String placa;

  @Column(name = "VEHIRETI_ESTADO")
  private String estado;

  @JoinColumn(name = "VEHIRETI_SUBTIPOPROCID", referencedColumnName = "SUBTIPOPROC_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private SubTipoProcesoEntity subtipoProceso;

  @JoinColumn(name = "VEHIRETI_TIPOPROCESOID", referencedColumnName = "TIPOPROCESO_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private TipoProcesoEntity tipoProceso;

  @JoinColumn(name = "VEHIRETI_SOLNORMAID", referencedColumnName = "SNORMACARG_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private SolicitudNormalizacionEntity solicitudNormalizacion;

  @Column(name = "VEHIRETI_AUTORIZADO")
  private String estadoAutorizado;

  @Column(name = "VEHIRETI_FECHA_INGRESO")
  private Date fechaIngreso;

  @Column(name = "VEHIRETI_FECHA_AUTORIZADO")
  private Date fechaAutorizado;

  @Column(name = "VEHIRETI_MOTIVO")
  private String motivo;
}
