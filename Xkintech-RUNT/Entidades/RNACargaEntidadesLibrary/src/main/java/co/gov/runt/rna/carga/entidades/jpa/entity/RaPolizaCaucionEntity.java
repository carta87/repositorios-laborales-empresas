package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad log proceso. RUNTPROD.INVC_LOGPROCESO
 *
 * @author juan.cerquera
 */
@Entity
@Table(name = "RA_POLICAUCI", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class RaPolizaCaucionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(generator = "SEQRaPolizacaucionEntidadID", strategy = GenerationType.SEQUENCE)
  @SequenceGenerator(
      name = "SEQRaPolizacaucionEntidadID",
      sequenceName = "RA_POLICAUCI_SEQ",
      schema = "RUNTPROD",
      allocationSize = 1)
  @Basic(optional = false)
  @Column(name = "POLICAUCI_IDENTIFIC")
  private Long id;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 20)
  @Column(name = "POLICAUCI_NROPOLIZA")
  private String policauciNropoliza;

  @Basic(optional = false)
  @NotNull
  @Column(name = "POLICAUCI_FECHEXPED")
  @Temporal(TemporalType.TIMESTAMP)
  private Date policauciFechexped;

  @Basic(optional = false)
  @NotNull
  @Column(name = "POLICAUCI_FECHINICI")
  @Temporal(TemporalType.TIMESTAMP)
  private Date policauciFechinici;

  @Basic(optional = false)
  @NotNull
  @Column(name = "POLICAUCI_FECHVENCI")
  @Temporal(TemporalType.TIMESTAMP)
  private Date policauciFechvenci;

  @Basic(optional = false)
  @NotNull
  @Column(name = "POLICAUCI_VALOPOLIZ")
  private Long policauciValopoliz;

  @Size(max = 10)
  @Column(name = "POLICAUCI_PLACA")
  private String policauciPlaca;

  @Size(max = 25)
  @Column(name = "POLICAUCI_IDVEUNINT")
  private String policauciIdveunint;

  @Size(max = 50)
  @Column(name = "POLICAUCI_NROMOTOR")
  private String policauciNromotor;

  @Size(max = 50)
  @Column(name = "POLICAUCI_NROCHASIS")
  private String policauciNrochasis;

  @Size(max = 50)
  @Column(name = "POLICAUCI_NROSERIE")
  private String policauciNroserie;

  @Column(name = "POLICAUCI_MODELO")
  private Short policauciModelo;

  @Column(name = "POLICAUCI_NROEJES")
  private Short policauciNroejes;

  @Size(max = 15)
  @Column(name = "POLICAUCI_CAPACARGA")
  private String policauciCapacarga;

  @Column(name = "POLICAUCI_PESO")
  private BigDecimal policauciPeso;

  @Basic(optional = false)
  @NotNull
  @Column(name = "POLICAUCI_FECHREGIS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date policauciFechregis;

  @Basic(optional = false)
  @NotNull
  @Column(name = "POLICAUCI_ESTPOLCAU_NOMBRE")
  private String policauciEstpolcauNombre;

  @Column(name = "POLICAUCI_FECHANULA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date policauciFechanula;

  @Size(max = 20)
  @Column(name = "POLICAUCI_USUANULAC")
  private String policauciUsuanulac;

  @Column(name = "POLICAUCI_ANUCERCAR_IDENTIFIC")
  private Long policauciAnucercarIdentific;

  @Size(max = 50)
  @Column(name = "POLICAUCI_IPANULACI")
  private String policauciIpanulaci;

  @Size(max = 50)
  @Column(name = "POLICAUCI_EMAILSOLI")
  private String policauciEmailsoli;

  @Size(max = 50)
  @Column(name = "POLICAUCI_EMAILASEG")
  private String policauciEmailaseg;

  @Column(name = "POLICAUCI_MARCA_IDMARCA")
  private Long policauciMarca;

  @Column(name = "POLICAUCI_LINEA_IDLINEA")
  private Long policauciLinea;

  @Column(name = "POLICAUCI_CLASVEHIC_IDCLASE")
  private Short policauciIdClase;

  @Column(name = "POLICAUCI_TIPOCARRO_IDCARROCE")
  private Short policauciTipoCarroIdCarroce;

  @Column(name = "POLICAUCI_TIPOSERVI_IDETIPSER")
  private Short policauciTipoServiIdTipSer;

  @Column(name = "POLICAUCI_FICTECHOM_NROFICHA")
  private String policauciFictechomNroFicha;

  @Column(name = "POLICAUCI_FICTECHOM_NROFICCAR")
  private String policauciFictechomNroFichaCar;

  @Column(name = "POLICAUCI_CONFIGURA_NOMBRE")
  private String policauciConfiguracion;

  @Column(name = "POLICAUCI_AUTOMOTOR_NROREGVEH")
  private Long policaucinroRegistroVehiculo;

  @Column(name = "POLICAUCI_AUTOTRANS_IDAUTTRA")
  private Long policaucinroAutotransId;
}
