package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad subtipo proceso. CSWPROC.SC_PA_SUBTIPOPROC
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_PA_SUBTIPOPROC", schema = "RUNT")
@Data
@NoArgsConstructor
public class SubTipoProcesoEntity {

  @Id
  @Column(name = "SUBTIPOPROC_ID")
  private Long id;

  @Column(name = "SUBTIPOPROC_NOMBRE")
  private String nombre;

  @Column(name = "SUBTIPOPROC_FECHA")
  private Date fechaRegistro;

  @Column(name = "SUBTIPOPROC_ESTADO")
  private String estado;

  @JoinColumn(name = "SUBTIPOPROC_TIPOPROCESO_ID", referencedColumnName = "TIPOPROCESO_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  private TipoProcesoEntity tipoProceso;

  @Column(name = "SUBTIPOPROC_CLASIFICACION")
  private String clasificacion;

  @Column(name = "SUBTIPOPROC_TIPOPOSTU")
  private String tipoPostulacion;

  @Column(name = "SUBTIPOPROC_CODIGO")
  private String codigo;

  @Column(name = "SUBTIPOPROC_REQUIEREPAGO")
  private String requierePago;
}
