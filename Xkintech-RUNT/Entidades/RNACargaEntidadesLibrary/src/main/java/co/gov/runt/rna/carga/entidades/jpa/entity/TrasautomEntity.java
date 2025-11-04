package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Transformacion de un automotor RUNTPROD.RA_TRASAUTOM
 *
 * @author David Pinillos
 */
@Entity
@Table(name = "RA_TRASAUTOM", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class TrasautomEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "TRASAUTOM_IDENTIFIC")
  private Long trasautomIdentific;

  @Basic(optional = false)
  @NotNull
  @Column(name = "TRASAUTOM_AUTOMOTOR_NROREGVEH")
  private Long trasautomAutomotorNroregveh;

  @Column(name = "TRASAUTOM_TIPOTRANS_NOMBRE")
  private String trasautomTipotransNombre;

  @Column(name = "TRASAUTOM_DESCRIPCI")
  private String trasautomDescripci;

  @Column(name = "TRASAUTOM_ESTADO_NOMBRE")
  private String trasautomEstadoNombre;

  @Column(name = "TRASAUTOM_FECHINICI")
  @Temporal(TemporalType.TIMESTAMP)
  private Date trasautomFechinici;

  @Column(name = "TRASAUTOM_TIPOCOMBU_NOMBRE")
  private String trasautomTipocombuNombre;

  @Column(name = "TRASAUTOM_NROPLACA")
  private String trasautomNroplaca;

  @Column(name = "TRASAUTOM_NUEVMODEL")
  private Long trasautomNuevmodel;

  @Column(name = "TRASAUTOM_TIPOREPO_NOMBRE")
  private String trasautomTiporepoNombre;

  @Column(name = "TRASAUTOM_TIPOCARRO_IDCARROCE")
  private Integer trasautomTipocarroIdcarroce;

  @Column(name = "TRASAUTOM_ANOTTRANS_NOMBRE")
  private String trasautomAnottransNombre;

  @Column(name = "TRASAUTOM_NUMECERTI")
  private String trasautomNumecerti;

  @Column(name = "TRASAUTOM_PRESERVI_NOREPRSE")
  private Long trasautomPreserviNoreprse;

  @Column(name = "TRASAUTOM_FACTTRANS")
  private String trasautomFacttrans;

  @Column(name = "TRASAUTOM_TIPDOCTRA_NOMBRE")
  private String trasautomTipdoctraNombre;

  @Column(name = "TRASAUTOM_FECHCERTI")
  @Temporal(TemporalType.TIMESTAMP)
  private Date trasautomFechcerti;

  @Column(name = "TRASAUTOM_NUMEJES")
  private Long trasautomNumejes;

  @Column(name = "TRASAUTOM_FECHFACTU")
  @Temporal(TemporalType.TIMESTAMP)
  private Date trasautomFechfactu;

  @Column(name = "TRASAUTOM_DECLIMPOR")
  private String trasautomDeclimpor;

  @Column(name = "TRASAUTOM_FECEXPFAC")
  @Temporal(TemporalType.TIMESTAMP)
  private Date trasautomFecexpfac;

  @Column(name = "TRASAUTOM_FICTECHOM_NROFICHA")
  private String trasautomFictechomNroficha;

  @Column(name = "TRASAUTOM_NRODOCUME")
  private String trasautomNrodocume;

  @Column(name = "TRASAUTOM_TIPOIDENT_IDTIPIDE")
  private String trasautomTipoidentIdtipide;

  @Column(name = "TRASAUTOM_NROMOTOR")
  private String trasautomNromotor;

  @Column(name = "TRASAUTOM_CAMBMOTOR")
  private String trasautomCambmotor;

  @Column(name = "TRASAUTOM_TIPINGMOT_NOMBRE")
  private String trasautomTipingmotNombre;

  @Column(name = "TRASAUTOM_PESOTOTAL")
  private Long trasautomPesototal;

  @Column(name = "TRASAUTOM_CARGAUTIL")
  private Long trasautomCargautil;
}
