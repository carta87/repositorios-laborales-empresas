package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad Autoridad Transito HQ. RUNTPROD.GE_AUTOTRANS
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "GE_AUTOTRANS", schema = "RUNT")
@Getter
@Setter
public class AutoridadTransitoHQEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "AUTOTRANS_IDAUTTRA")
  private Long autotransIdauttra;

  @Column(name = "AUTOTRANS_AREAINFLU_NOMBRE")
  private String autotransAreainfluNombre;

  @Column(name = "AUTOTRANS_CAJINCPRO")
  private String autotransCajincpro;

  @Column(name = "AUTOTRANS_CLASAUTOR_NOMBRE")
  private String autotransClasautorNombre;

  @ManyToOne
  @JoinColumn(name = "AUTOTRANS_EMPRESA_PERSONA")
  private EmpresaEntity empresa;

  @Column(name = "AUTOTRANS_ESTADO")
  private String autotransEstado;

  @Temporal(TemporalType.DATE)
  @Column(name = "AUTOTRANS_FECHFINAL")
  private Date autotransFechfinal;

  @Temporal(TemporalType.DATE)
  @Column(name = "AUTOTRANS_FECHINICI")
  private Date autotransFechinici;

  @Temporal(TemporalType.DATE)
  @Column(name = "AUTOTRANS_FECRESCLA")
  private Date autotransFecrescla;

  @Column(name = "AUTOTRANS_IAC")
  private String autotransIac;

  @Column(name = "AUTOTRANS_INDIPOBLA")
  private BigDecimal autotransIndipobla;

  @Column(name = "AUTOTRANS_MUNICIPIO_DIVIPOL")
  private BigDecimal autotransMunicipioDivipol;

  @Column(name = "AUTOTRANS_NRORESCLA")
  private String autotransNrorescla;

  @Column(name = "AUTOTRANS_PARQAUTOM")
  private BigDecimal autotransParqautom;

  @Column(name = "AUTOTRANS_PRESUPUES")
  private BigDecimal autotransPresupues;

  @Column(name = "AUTOTRANS_TIPOAT")
  private String autotransTipoat;

  @Column(name = "AUTOTRANS_TIPOSISTE_ID")
  private String autotransTiposisteId;

  @Column(name = "AUTOTRANS_VALIIP")
  private String autotransValiip;
}
