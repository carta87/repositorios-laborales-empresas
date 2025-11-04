package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad tipo proceso ciudadano. CSWPROC.SC_PA_TIPOPROCESO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_PA_TIPOPROCESO", schema = "RUNT")
@Data
@NoArgsConstructor
public class TipoProcesoEntity {

  @Id
  @Column(name = "TIPOPROCESO_ID")
  private Long id;

  @Column(name = "TIPOPROCESO_NOMBRE")
  private String nombre;

  @Column(name = "TIPOPROCESO_FECHAREG")
  private Date fechaRegistro;

  @Column(name = "TIPOPROCESO_FECHAMOD")
  private Date fechaModificacion;

  @Column(name = "TIPOPROCESO_USERREG")
  private String usuarioRegistro;

  @Column(name = "TIPOPROCESO_USERMOD")
  private String usuarioModificacion;

  @JoinColumn(name = "TIPOPROCESO_TIPCONLIQ", referencedColumnName = "TIPCONLIQ_IDENTIFIC")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  private TipoProcesoHQEntity tipoProcesoHQ;

  @Column(name = "TIPOPROCESO_RQPAGO")
  private Integer requierePago;

  @Column(name = "TIPOPROCESO_PERSONINSC")
  private Integer personaInscrita;

  @Column(name = "TIPOPROCESO_ESTADO")
  private Integer estado;

  @Column(name = "TIPOPROCESO_CODIGO")
  private String codigo;

  @Column(name = "TIPOPROCESO_ESTADO_PORTAL")
  private String estadoPortal;
}
