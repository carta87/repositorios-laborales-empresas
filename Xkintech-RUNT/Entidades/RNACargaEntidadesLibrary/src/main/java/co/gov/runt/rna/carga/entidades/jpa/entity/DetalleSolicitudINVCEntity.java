/** DetalleSolicitudINVCEntidad 17/07/2019 COPYRIGHT © 2019 REGISTRO UNICO NACIONAL DE TRANSITO */
package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase
 *
 * @version 1.0.0
 * @author mrebollo
 */
@Entity
@Table(name = "INVC_SOLICITUD_DETALLE", schema = "RUNT")
@Cacheable(false)
@XmlRootElement
@Getter
@Setter
public class DetalleSolicitudINVCEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** id */
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "DETALLE_SOLICITUD_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.INVC_SOLICITUD_DETALLE_SEQ",
      name = "DETALLE_SOLICITUD_SEQ",
      allocationSize = 1)
  @Basic(optional = false)
  @NotNull
  @Column(name = "DETINVC_ID")
  private Long detinvcId;

  /** detinvcNumplaca */
  @Size(max = 10)
  @Column(name = "DETINVC_NUMPLACA")
  private String detinvcNumplaca;

  /** detinvcNumvin */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 17)
  @Column(name = "DETINVC_NUMVIN")
  private String detinvcNumvin;

  /** detinvcNummotor */
  @Size(max = 50)
  @Column(name = "DETINVC_NUMMOTOR")
  private String detinvcNummotor;

  /** detinvcNumchasis */
  @Size(max = 50)
  @Column(name = "DETINVC_NUMCHASIS")
  private String detinvcNumchasis;

  /** detinvcNumserie */
  @Size(max = 50)
  @Column(name = "DETINVC_NUMSERIE")
  private String detinvcNumserie;

  /** detinvcMarca */
  @Column(name = "DETINVC_MARCA")
  private Long detinvcMarca;

  /** detinvcLinea */
  @Column(name = "DETINVC_LINEA")
  private Long detinvcLinea;

  /** detinvcNummodel */
  @Size(max = 4)
  @Column(name = "DETINVC_NUMMODEL")
  private String detinvcNummodel;

  /** detinvcClaveh */
  @Column(name = "DETINVC_CLAVEH")
  private Short detinvcClaveh;

  /** detinvcCarroceria */
  @Column(name = "DETINVC_CARROCERIA")
  private Short detinvcCarroceria;

  /** detinvcTipserv */
  @Column(name = "DETINVC_TIPSERV")
  private Short detinvcTipserv;

  /** detinvcFthchasiscarrozado */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 15)
  @Column(name = "DETINVC_FTHCHASISCARROZADO")
  private String detinvcFthchasiscarrozado;

  /** detinvcFthcarroceria */
  @Size(max = 15)
  @Column(name = "DETINVC_FTHCARROCERIA")
  private String detinvcFthcarroceria;

  /** detinvcCapcarga */
  @Column(name = "DETINVC_CAPCARGA")
  private Long detinvcCapcarga;
  // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these
  // annotations to enforce field validation

  /** detinvcPbv */
  @Basic(optional = false)
  @NotNull
  @Column(name = "DETINVC_PBV")
  private BigDecimal detinvcPbv;

  /** detinvcNumejes */
  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 2)
  @Column(name = "DETINVC_NUMEJES")
  private String detinvcNumejes;

  /** detinvcNconfig */
  @Size(max = 15)
  @Column(name = "DETINVC_NCONFIG")
  private String detinvcNconfig;

  @Column(name = "DETINVC_ALERSERVI")
  private Boolean alertaTipoServicio;

  @Column(name = "DETINVC_ALERFTHCA")
  private Boolean alertaFTHCarroceria;

  /** detinvcTipopropId */
  @JoinColumn(name = "DETINVC_TIPOPROP_ID", referencedColumnName = "TIPOPROP_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private TipoPropietarioEntity detinvcTipopropId;

  /** detinvcSolicitud */
  @JoinColumn(name = "DETINVC_SOLICITUD", referencedColumnName = "SOLINVC_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY,
      optional = false)
  private SolicitudINVCEntity detinvcSolicitud;
}
