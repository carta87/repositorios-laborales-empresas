package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Constantes. RUNTPROD.RA_FICHOMVEH
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RA_FICHOMVEH", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class FthAutomotorEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "FICHOMVEH_IDENTIFIC")
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "FICHOMVEH_SEQ")
  @SequenceGenerator(
      sequenceName = "RUNTPROD.RA_FICHOMVEH_SEQ",
      name = "FICHOMVEH_SEQ",
      allocationSize = 1)
  private Long id;

  @JoinColumn(name = "FICHOMVEH_FICTECHOM_NROCERHOM", referencedColumnName = "FICTECHOM_NROFICHA")
  @ManyToOne
  private FthEntity fthEntidad;

  @Column(name = "FICHOMVEH_FECHINICI")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaInicio;

  @Column(name = "FICHOMVEH_FECHFIN")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaFin;

  @JoinColumn(name = "FICHOMVEH_AUTOMOTOR_NROREGVEH", referencedColumnName = "AUTOMOTOR_NROREGVEH")
  @ManyToOne
  private AutomotorEntity automotor;
}
