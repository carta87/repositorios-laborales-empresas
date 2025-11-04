package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad Solicitud Reconocimiento CSWPROC.SM_SOLRECECONO
 *
 * @since 1.0.0
 */
@Entity
@Cacheable(false)
@Table(name = "SM_SOLRECECONO", schema = "RUNT")
@Data
@NoArgsConstructor
public class SolicitudReconocimientoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SM_SOLRECECONO_SEQ",
      sequenceName = "SM_SOLRECECONO_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SM_SOLRECECONO_SEQ", strategy = GenerationType.SEQUENCE)
  @Column(name = "SOLRECECONO_ID")
  private Long idSolreconocimiento;

  @Column(name = "SOLRECECONO_TIPDOCU_PROP")
  private String tipoDocuPropietarioSolreconocimiento;

  @Column(name = "SOLRECECONO_NRODOCU_PROP")
  private String nroDocuPropietarioSolreconocimiento;

  @Column(name = "SOLRECECONO_TIPOCUENTA_ID")
  private Integer idtCuentaSolreconocimiento;

  @Column(name = "SOLRECECONO_BANCO_ID")
  private Integer idBancoSolreconocimiento;

  @Column(name = "SOLRECECONO_NUMEROCUENTA")
  private String numeroCuentaSolreconocimiento;

  @Column(name = "SOLRECECONO_PORCENTAJE")
  private String porcentajeSolreconocimiento;

  @Column(name = "SOLRECECONO_FECHAREG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegSolreconocimiento;

  @Column(name = "SOLRECECONO_USUARIO_REG")
  private String usuarioRegSolreconocimiento;

  @Column(name = "SOLRECECONO_IP_REG")
  private String ipRegSolreconocimiento;

  @JoinColumn(name = "SOLRECECONO_SOLPROCIUD_ID", referencedColumnName = "SOLPROCIUD_ID")
  @ManyToOne
  private SolicitudProcesoCiudadanoEntity solicitudCiudadanoEntidad;
}
