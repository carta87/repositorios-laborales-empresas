package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad MedidasCautelariasEntity Schema - RUNTPROD Table - RA_MEDICAUTE
 *
 * @author Cindy Hernandez
 */
@Entity
@Table(name = "RA_MEDICAUTE", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
@NoArgsConstructor
public class MedidaCautelariaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @NotNull
  @GeneratedValue(strategy = GenerationType.AUTO)
  @Column(name = "MEDICAUTE_IDMEDIDA")
  private Long id;

  @Column(name = "MEDICAUTE_CAURESTRA_NOMBRE")
  private String medicauteCaurestraNombre;

  @Column(name = "MEDICAUTE_DESCRIPCI")
  private String medicauteDescripci;

  @Column(name = "MEDICAUTE_ENTIJURIS_IDENENTID")
  private long medicauteEntijurisIdenentid;

  @Column(name = "MEDICAUTE_ESTADO")
  private String medicauteEstado;

  @Column(name = "MEDICAUTE_ESTMEDCAU_NOMBRE")
  private String nombreEstmedcau;

  @Column(name = "MEDICAUTE_ESTPAGMED_NOMBRE")
  private String medicauteEstpagmedNombre;

  @Temporal(TemporalType.DATE)
  @Column(name = "MEDICAUTE_FECHEXPE")
  private Date medicauteFechexpe;

  @Temporal(TemporalType.DATE)
  @Column(name = "MEDICAUTE_FECHLEVAN")
  private Date medicauteFechlevan;

  @Temporal(TemporalType.DATE)
  @Column(name = "MEDICAUTE_FECHRADI")
  private Date medicauteFechradi;

  @Temporal(TemporalType.DATE)
  @Column(name = "MEDICAUTE_FECMIGRA")
  private Date medicauteFecmigra;

  @Column(name = "MEDICAUTE_IDDEMANDA")
  private String medicauteIddemanda;

  @Column(name = "MEDICAUTE_IDDEMANTE")
  private String medicauteIddemante;

  @Column(name = "MEDICAUTE_MIGRADO")
  private String medicauteMigrado;

  @Column(name = "MEDICAUTE_MUNICIPIO_IDMUNICIP")
  private java.math.BigDecimal medicauteMunicipioIdmunicip;

  @Column(name = "MEDICAUTE_NRODOCUM")
  private String medicauteNrodocum;

  @Column(name = "MEDICAUTE_PROCESO_IDPROCESO")
  private java.math.BigDecimal medicauteProcesoIdproceso;

  @Column(name = "MEDICAUTE_TIPODEMAE")
  private String medicauteTipodemae;

  @Column(name = "MEDICAUTE_TIPODEMAN")
  private String medicauteTipodeman;

  @ManyToOne(
      cascade = {},
      fetch = FetchType.EAGER)
  @JoinColumn(name = "MEDICAUTE_TIPMEDCAU_NOMBRE")
  private TipoMedidaCautelariaEntity tipoMedidaCautelaria;

  @Column(name = "MEDICAUTE_AUTOMOTOR_NROREGVEH")
  private Long numeroRegistroAutomotor;
}
