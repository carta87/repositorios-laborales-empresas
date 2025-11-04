package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad Autoridad Transito HQ. RUNTPROD.GE_EMPRESA
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "GE_EMPRESA", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class EmpresaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "EMPRESA_PERSONA_IDPERSONA")
  private Long id;

  @OneToOne
  @JoinColumn(name = "EMPRESA_PERSONA_IDPERSONA", referencedColumnName = "PERSONA_IDPERSONA")
  private PersonaHQEntity persona;

  @Column(name = "EMPRESA_CANUSUACT")
  private BigDecimal empresaCanusuact;

  @Column(name = "EMPRESA_CANUSUMAX")
  private BigDecimal empresaCanusumax;

  @Column(name = "EMPRESA_CAPIPAGAD")
  private BigDecimal empresaCapipagad;

  @Column(name = "EMPRESA_CERTEXIST")
  private BigDecimal empresaCertexist;

  @Column(name = "EMPRESA_EMPRCOMPE")
  private String empresaEmprcompe;

  @Column(name = "EMPRESA_ESTAEMPRE_NOMBRE")
  private String empresaEstaempreNombre;

  @Temporal(TemporalType.DATE)
  @Column(name = "EMPRESA_FECHACTUA")
  private Date empresaFechactua;

  @Temporal(TemporalType.DATE)
  @Column(name = "EMPRESA_FECHNOVED")
  private Date empresaFechnoved;

  @Temporal(TemporalType.DATE)
  @Column(name = "EMPRESA_FECMIGRA")
  private Date empresaFecmigra;

  @Temporal(TemporalType.DATE)
  @Column(name = "EMPRESA_FECREGINI")
  private Date empresaFecregini;

  @Temporal(TemporalType.DATE)
  @Column(name = "EMPRESA_FEVEREMER")
  private Date empresaFeveremer;

  @Column(name = "EMPRESA_MAIL")
  private String empresaMail;

  @Column(name = "EMPRESA_MAILCONTA")
  private String empresaMailconta;

  @Column(name = "EMPRESA_MATRMERCA")
  private BigDecimal empresaMatrmerca;

  @Column(name = "EMPRESA_MIGRADO")
  private String empresaMigrado;

  @Column(name = "EMPRESA_MUNICIPIO_IDMUNICIP")
  private BigDecimal empresaMunicipioIdmunicip;

  @Column(name = "EMPRESA_NOMBRCORT")
  private String empresaNombrcort;

  @Column(name = "EMPRESA_PAGINAWEB")
  private String empresaPaginaweb;

  @Column(name = "EMPRESA_PATRLIQUI")
  private BigDecimal empresaPatrliqui;

  @Column(name = "EMPRESA_PENDHABMT")
  private String empresaPendhabmt;

  @Column(name = "EMPRESA_PERCONEXT")
  private String empresaPerconext;

  @Column(name = "EMPRESA_PERCONTEL")
  private String empresaPercontel;

  @Column(name = "EMPRESA_PERSONA")
  private String empresaPersona;

  @Column(name = "EMPRESA_PRESSERVI")
  private String empresaPresservi;

  @Column(name = "EMPRESA_RAZOSOCIA")
  private String empresaRazosocia;

  @Column(name = "EMPRESA_RUT")
  private String empresaRut;

  @Column(name = "EMPRESA_SIGLA")
  private String empresaSigla;

  @Column(name = "EMPRESA_TELINFUSU")
  private String empresaTelinfusu;

  @Column(name = "EMPRESA_TIPOAUTOR_NOMBRE")
  private String empresaTipoautorNombre;

  @Column(name = "EMPRESA_TIPOENTID_NOMBRE")
  private String empresaTipoentidNombre;

  @Column(name = "EMPRESA_TIPOSOCIE_NOMBRE")
  private String empresaTiposocieNombre;

  @Temporal(TemporalType.DATE)
  @Column(name = "EMPRESA_VIGENSOCI")
  private Date empresaVigensoci;

  @Temporal(TemporalType.DATE)
  @Column(name = "EMPRESA_VIGREGEMP")
  private Date empresaVigregemp;

  @OneToMany(mappedBy = "empresa")
  private List<RepresentanteLegalEntity> listaRepresentanteLegal;

  @ManyToOne
  @JoinColumn(name = "EMPRESA_EMPRESA_PRINCIPAL")
  private EmpresaEntity empresaPrincipal;
}
