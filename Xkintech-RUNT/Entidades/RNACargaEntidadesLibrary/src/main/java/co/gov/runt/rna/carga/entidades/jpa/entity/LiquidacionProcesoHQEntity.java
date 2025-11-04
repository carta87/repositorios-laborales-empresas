package co.gov.runt.rna.carga.entidades.jpa.entity;

import co.gov.runt.rna.carga.entidades.utilities.ConstantesEntidades;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;

/**
 * Entidad Liuidación Proceso. CSWPROC.LQ_PROCETRAN
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "LQ_PROCETRAN", schema = "RUNT")
@Cacheable(false)
@Data
public class LiquidacionProcesoHQEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqLiquidacionProcesoHQId",
      sequenceName = "LQ_PROCETRAN_SEQ",
      allocationSize = 1,
      schema = "RUNTPROD")
  @GeneratedValue(generator = "SeqLiquidacionProcesoHQId", strategy = GenerationType.SEQUENCE)
  @Column(name = "LQPROCTRA_IDENTIFIC")
  private Long id;

  @Column(name = "LQPROCTRA_FECHREGIS")
  @Temporal(TemporalType.DATE)
  private Date fechaRegistro;

  @Column(name = "LQPROCTRA_FECVIGPAG")
  @Temporal(TemporalType.DATE)
  private Date fechaVigenciaPago;

  @Column(name = "LQPROCTRA_CODBARRAS")
  private String codigoBarras;

  @Column(name = "LQPROCTRA_CANTIDAD")
  private Integer cantidad;

  @Column(name = "LQPROCTRA_CANTUTILI")
  private Integer cantidadUtilizada;

  @Column(name = "LQPROCTRA_ESTALIQUI_ESTLIQNOM")
  private String estado;

  @Column(name = "LQPROCTRA_TIPCONLIQ_IDENTIFIC")
  private Long tipoProcesoHQ;

  @Column(name = "LQPROCTRA_VALOR")
  private BigDecimal valor;

  @Column(name = "LQPROCTRA_AUTOTRANS_IDAUTTRA")
  private Long idAutoridad = ConstantesEntidades.ID_AUTORIDAD_RUNT;

  @Column(name = "LQPROCTRA_TIPOIDENT_IDTIPIDE")
  private String tipoDocSolcitante;

  @Column(name = "LQPROCTRA_NRODOCUME")
  private String numDocSolicitante;
}
