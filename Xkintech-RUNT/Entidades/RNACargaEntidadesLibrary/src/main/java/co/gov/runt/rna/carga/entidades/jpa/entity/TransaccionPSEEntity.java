package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;

/**
 * Entidad Transacción PSE - CSWPROC.SC_LQPROCEPSE
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_LQPROCEPSE", schema = "RUNT")
@Cacheable(false)
@Data
public class TransaccionPSEEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqTransaccionPseId",
      sequenceName = "SC_LQPROCEPSE_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqTransaccionPseId", strategy = GenerationType.SEQUENCE)
  @Column(name = "LQPROCEPSE_ID")
  private Long lqprocepseId;

  @Column(name = "LQPROCEPSE_PAYMENTID")
  private String lqprocepsePaymentId;

  @Column(name = "LQPROCEPSE_VALOR")
  private BigDecimal lqprocepseValor;

  @Column(name = "LQPROCEPSE_IVA")
  private BigDecimal lqprocepseIva;

  @Column(name = "LQPROCEPSE_REF1")
  private String lqprocepseRef1;

  @Column(name = "LQPROCEPSE_REF2")
  private String lqprocepseRef2;

  @Column(name = "LQPROCEPSE_REF3")
  private String lqprocepseRef3;

  @Column(name = "LQPROCEPSE_DESCRIPCION")
  private String lqprocepseDescripcion;

  @Column(name = "LQPROCEPSE_EMAIL")
  private String lqprocepseEmail;

  @Column(name = "LQPROCEPSE_FECHATRANS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date lqprocepseFechatrans;

  @Column(name = "LQPROCEPSE_ESTADO")
  private String lqprocepseEstado;

  @Column(name = "LQPROCEPSE_CUS")
  private String lqprocepseCus;

  @Column(name = "LQPROCEPSE_CODIGORETORNO")
  private String lqprocepseCodigoRetorno;
}
