package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad liquidaciones de pago de normalizacion por caucion. CSWPROC.LQ_CAUCION
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "LQ_CAUCION", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class LiquidacionCaucionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqLiquidacionCaucionId",
      sequenceName = "LQ_CAUCION_SEQ",
      allocationSize = 1,
      schema = "CSWPROC")
  @GeneratedValue(generator = "SeqLiquidacionCaucionId", strategy = GenerationType.SEQUENCE)
  @Column(name = "LQCAUCION_IDENTIFIC")
  private Long id;

  @Column(name = "LQCAUCION_AUTOTRANS_IDAUTTRA")
  private Long idAutoridad;

  @Column(name = "LQCAUCION_TIPCONLIQ_IDENTIFIC")
  private Integer tipoLiquidacion;

  @Column(name = "LQCAUCION_ESTALIQUI_ESTLIQNOM")
  private String estadoLiquidacion;

  @Column(name = "LQCAUCION_FECHREGIS")
  @Temporal(TemporalType.DATE)
  private Date fechaRegistro;

  @Column(name = "LQCAUCION_FECVIGPAG")
  @Temporal(TemporalType.DATE)
  private Date fechaVigenciaPago;

  @Column(name = "LQCAUCION_VALOR")
  private BigDecimal valor;

  @Column(name = "LQCAUCION_TIPOIDENT_IDTIPIDE")
  private String tipoDocSolcitante;

  @Column(name = "LQCAUCION_NRODOCUME")
  private String numDocSolicitante;

  @Column(name = "LQCAUCION_SOLPROCIUD")
  private Long idSolicitud;

  @Column(name = "LQCAUCION_ESTAPAGO_ID")
  private String estadoPago;
}
