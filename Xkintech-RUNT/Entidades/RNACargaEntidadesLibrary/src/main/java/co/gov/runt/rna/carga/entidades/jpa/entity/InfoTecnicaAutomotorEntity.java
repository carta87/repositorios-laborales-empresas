package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.RA_TECNAUTOM
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RA_TECNAUTOM", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class InfoTecnicaAutomotorEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "TECNAUTOM_IDENTIFIC")
  private Long idInfoTecnica;

  @JoinColumn(name = "TECNAUTOM_AUTOMOTOR_NROREGVEH", referencedColumnName = "AUTOMOTOR_NROREGVEH")
  @ManyToOne
  private AutomotorEntity automotor;

  @Column(name = "TECNAUTOM_CAPACARGA")
  private Long capacidadCarga;

  @Column(name = "TECNAUTOM_CAPAPASAJ")
  private Integer cantPasajerosDePie;

  @Column(name = "TECNAUTOM_PESO")
  private BigDecimal peso;

  @Column(name = "TECNAUTOM_POTENCIA")
  private Integer potencia;

  @Column(name = "TECNAUTOM_PUERTAS")
  private Integer puertas;

  @Column(name = "TECNAUTOM_FECHINICI")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaInicio;

  @Column(name = "TECNAUTOM_FECHFIN")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaFin;

  @Column(name = "TECNAUTOM_NROEJES")
  private Short ejes;

  @Column(name = "TECNAUTOM_PASASENTA")
  private Long cantPasajerosSentados;
}
