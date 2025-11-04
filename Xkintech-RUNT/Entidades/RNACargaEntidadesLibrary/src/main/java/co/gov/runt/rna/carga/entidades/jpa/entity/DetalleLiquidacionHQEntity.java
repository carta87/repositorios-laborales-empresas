package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "LQ_DETPROTRA", schema = "RUNT")
@Getter
@Setter
public class DetalleLiquidacionHQEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @Basic(optional = false)
  @Column(name = "DETPROTRA_IDENTIFIC")
  private Long detprotraIdentific;

  @Basic(optional = false)
  @Column(name = "DETPROTRA_ENCAASOBA_ENCASOBID")
  private long detprotraEncaasobaEncasobid;

  @Column(name = "DETPROTRA_VALORECAU")
  private BigDecimal detprotraValorecau;

  @Column(name = "DETPROTRA_PROCEPAGO_ID")
  private Short detprotraProcepagoId;

  @Column(name = "DETPROTRA_MEDIOPAGO_ID")
  private Short detprotraMediopagoId;

  @Column(name = "DETPROTRA_NROOPERAC")
  private Integer detprotraNrooperac;

  @Column(name = "DETPROTRA_NROAUTORI")
  private Integer detprotraNroautori;

  @Column(name = "DETPROTRA_RECAUDADO_ID")
  private Integer detprotraRecaudadoId;

  @Column(name = "DETPROTRA_CODISUCUR")
  private Short detprotraCodisucur;

  @Column(name = "DETPROTRA_SECGRAREG")
  private Integer detprotraSecgrareg;

  @Column(name = "DETPROTRA_CAUSDEVOL_ID")
  private String detprotraCausdevolId;

  @Column(name = "DETPROTRA_RESERVADO")
  private String detprotraReservado;

  @Basic(optional = false)
  @Column(name = "DETPROTRA_ESTAPAGO_ID")
  private String detprotraEstapagoId;

  @Column(name = "DETPROTRA_NROLOTE")
  private Long detprotraNrolote;

  @Column(name = "DETPROTRA_FECHELIMI")
  @Temporal(TemporalType.DATE)
  private Date detprotraFechelimi;

  @Column(name = "DETPROTRA_ESTPAGCON_NOMBRE")
  private String detprotraEstpagconNombre;

  @JoinColumn(name = "DETPROTRA_LQPROCTRA_IDENTIFIC", referencedColumnName = "LQPROCTRA_IDENTIFIC")
  @ManyToOne(optional = false)
  private LiquidacionProcesoHQEntity liquidacionProcesoHQ;
}
