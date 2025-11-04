package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Asociada a cada trámite RUNTPROD.PA_TIPOTRAMI
 *
 * @author David Pinillos
 */
@Entity
@Table(name = "PA_TIPOTRAMI", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class TipoTramiteEntity implements Serializable {

  private static final long serialVersionUID = 1L;
  /*
   * parametro de llave primaria que identifica  el codigo de tramite
   */
  @Id
  @Basic(optional = false)
  @NotNull
  @Column(name = "TIPOTRAMI_CODTRAMIT")
  private Short codigoTramite;
  /*
   * parametro que describe el valor del tipo de tramite
   */
  @Basic(optional = false)
  @NotNull
  @Column(name = "TIPOTRAMI_DESCRIPCI")
  private String descripcion;
  /*
   * parametro que indica si el tramite tiene generacion de pago
   */
  @Basic(optional = false)
  @NotNull
  @Column(name = "TIPOTRAMI_GENEPAGO")
  private String generaPago;
  /*
   * parametro del estado de el tramite
   */
  @Column(name = "TIPOTRAMI_ESTADO")
  private String estado;
  /*
   * parametro de la sigla del tramite
   */
  @Column(name = "TIPOTRAMI_SIGLA")
  private String sigla;
  /*
   * parametro del estampado cronologico
   */
  @Column(name = "TIPOTRAMI_ESTAMCRON")
  private String estampadoCronologico;
  /*
   * parametro indicador de la orden
   */
  @Column(name = "TIPOTRAMI_ORDEN")
  private Short orden;
  /*
   * parametro indicador de la solicitud
   */
  @Column(name = "TIPOTRAMI_SOLICITUD")
  private String solicitud;
  /*
   * parametro de multiliquidacion
   */
  @Column(name = "TIPOTRAMI_MULTILIQU")
  private String multiliquidacion;
  /*
   * parametro de ejecutaDesintFisica
   */
  @Column(name = "TIPOTRAMI_EJEDESFIS")
  private String ejecutaDesintFisica;
  /*
   * parametro de indentificacion del metodo de tipificacion
   */
  @Column(name = "TIPOTRAMI_METTIPDES")
  private String metodoTipificacion;
  /*
   * parametro de validacion tecnicomecanica
   */
  @Column(name = "TIPOTRAMI_REQVALRTM")
  private String validacionTecnicoMecan;
  /*
   * parametro del tipo de concepto
   */
  @Column(name = "TIPOTRAMI_REVATPCO")
  private String validacionTipoConcepto;
  /*
   * parametro de validacion del tipo de concepto del CUPL
   */
  @Column(name = "TIPOTRAMI_CUPROTRAU")
  private String validacionTipConcepCupl;
  /*
   * parametro de RNEC
   */
  @Column(name = "TIPOTRAMI_REVALRNEC")
  private String validacionRnec;
  /*
   * parametro del tipo de registro de la solicitud
   */
  @JoinColumn(name = "TIPOTRAMI_TIPOREGIS_IDTIPOREG", referencedColumnName = "TIPREGSOL_ID")
  @ManyToOne(optional = false)
  private TipoRegistroSolicitudEntity tipoRegistroSolicitud;
}
