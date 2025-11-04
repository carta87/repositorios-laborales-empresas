package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad Representante legal. RUNTPROD.TR_REPRLEGAL
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "TR_REPRLEGAL", schema = "RUNT")
@Getter
@Setter
public class RepresentanteLegalEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "REPRLEGAL_IDREPLEG")
  private long reprlegalIdrepleg;

  @Column(name = "REPRLEGAL_EMPTRAINT_IDENTIFIC")
  private BigDecimal reprlegalEmptraintIdentific;

  @Column(name = "REPRLEGAL_ESTADO_NOMBRE")
  private String reprlegalEstadoNombre;

  @Temporal(TemporalType.DATE)
  @Column(name = "REPRLEGAL_FECMIGRA")
  private Date reprlegalFecmigra;

  @Temporal(TemporalType.DATE)
  @Column(name = "REPRLEGAL_FECREPLEG")
  private Date reprlegalFecrepleg;

  @Temporal(TemporalType.DATE)
  @Column(name = "REPRLEGAL_FERERELE")
  private Date reprlegalFererele;

  @Temporal(TemporalType.DATE)
  @Column(name = "REPRLEGAL_FEVERELEG")
  private Date reprlegalFevereleg;

  @Column(name = "REPRLEGAL_MIGRADO")
  private String reprlegalMigrado;

  @Column(name = "REPRLEGAL_TIPACTREP_NOMBRE")
  private String reprlegalTipactrepNombre;

  @Column(name = "REPRLEGAL_TIPOCONTR")
  private BigDecimal reprlegalTipocontr;

  @ManyToOne
  @JoinColumn(name = "REPRLEGAL_EMPRESA_IDPERSONA")
  private EmpresaEntity empresa;

  @ManyToOne
  @JoinColumn(name = "REPRLEGAL_PERSONA_IDEREPPER")
  private PersonaHQEntity persona;
}
