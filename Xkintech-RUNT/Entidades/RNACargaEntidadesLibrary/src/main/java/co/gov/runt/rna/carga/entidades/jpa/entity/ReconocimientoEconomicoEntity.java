package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad de reconocimiento económico. CSWPROC.SM_RECONOCECONOMICO
 *
 * @author angela.garcia
 */
@Entity
@Table(name = "SM_RECONOCECONOMICO", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class ReconocimientoEconomicoEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "RECONOCECONOMICO_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SM_RECONOCECONOMICO_SEQ",
      name = "RECONOCECONOMICO_SEQ",
      allocationSize = 1)
  @Basic(optional = false)
  @Column(name = "RECONECOM_ID")
  private Long id;

  @JoinColumn(name = "RECONECOM_SMODERCARGID", referencedColumnName = "SMODERCARG_ID")
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private SolicitudModernizacionEntity solicitudPMVC;

  @Basic(optional = false)
  @Column(name = "RECONECOM_FECHAPAGO")
  @Temporal(TemporalType.DATE)
  private Date fechaPago;

  @Column(name = "RECONECOM_NROCOMPROBANTE")
  private String nroComprobante;

  @Basic(optional = false)
  @Column(name = "RECONECOM_FECHAREGPAGO")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistroPago;

  @Column(name = "RECONECOM_USUARIOREGPAGO")
  private String usuarioRegistraPago;
}
