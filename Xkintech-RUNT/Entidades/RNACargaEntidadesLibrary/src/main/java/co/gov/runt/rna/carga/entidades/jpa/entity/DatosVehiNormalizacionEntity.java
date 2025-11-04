package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad datos vehiculo. CSWPROC.SN_DATOSVEH
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SN_DATOSVEH", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class DatosVehiNormalizacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "DATOSVEH_ID")
  private Long id;

  @Column(name = "DATOSVEH_PLACA")
  private String placa;

  @Column(name = "DATOSVEH_IDMARCA")
  private long marcaId;

  @Column(name = "DATOSVEH_IDLINEA")
  private long lindeaId;

  @Column(name = "DATOSVEH_IDCLASE")
  private int claseId;

  @Column(name = "DATOSVEH_TIPOSERVI")
  private int tipoServicioId;

  @Column(name = "DATOSVEH_MODELO")
  private int modelo;

  @Column(name = "DATOSVEH_PESOBRUVEH")
  private long pesoBrutoVehicular;

  @Column(name = "DATOSVEH_IDCOLOR")
  private int colorId;

  @JoinColumn(name = "DATOSVEH_SNORMACARGID", referencedColumnName = "SNORMACARG_ID")
  @ManyToOne(optional = false)
  private SolicitudNormalizacionEntity solicitudPNVC;
}
