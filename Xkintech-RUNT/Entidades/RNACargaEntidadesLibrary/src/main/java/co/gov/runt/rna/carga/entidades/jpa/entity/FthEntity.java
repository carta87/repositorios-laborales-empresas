package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.RH_FICTECHOM
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RH_FICTECHOM", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class FthEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "FICTECHOM_NROFICHA")
  private String idFTH;

  @Column(name = "FICTECHOM_FECHFICHA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaGeneracion;

  // APROBADA - RECHAZADA - PENDIENTE DE APROBACION
  @Column(name = "FICTECHOM_ESTFICTEC_NOMBRE")
  private String estado;

  @Column(name = "FICTECHOM_SOLICITUD_IDENSOLIC")
  private Long idSolicitud;

  @JoinColumn(name = "FICTECHOM_TIPOHOMOL_TIPOHOMOL", referencedColumnName = "TIPOHOMOL_TIPOHOMOL")
  @ManyToOne
  private TipoHomologacionEntity tipoHomologacion;

  @JoinColumn(name = "FICTECHOM_TIPOCARRO_IDCARROCE", referencedColumnName = "TIPOCARRO_IDCARROCE")
  @ManyToOne
  private TipoCarroceriaEntity tipoCarroceria;

  @Column(name = "FICTECHOM_CLASVEHIC_IDCLASE")
  private Long idClase;

  @Column(name = "FICTECHOM_FICTECHOM_NROFICHA")
  private String fichaTecnicaChasisCarrozado;

  @Column(name = "FICTECHOM_MODASERVI_IDEMODSER")
  private Long idModalidadServicio;
}
