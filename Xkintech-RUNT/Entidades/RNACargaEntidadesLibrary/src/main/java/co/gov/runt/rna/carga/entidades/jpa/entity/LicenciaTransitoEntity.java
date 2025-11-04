package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad licencia de transito.
 *
 * @author Carrlos Tafur.
 */
@Entity
@Table(name = "EV_LICETRANS", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
@NoArgsConstructor
public class LicenciaTransitoEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "LICETRANS_NUMLICTRA")
  private String id;

  @JoinColumn(name = "LICETRANS_AUTOMOTOR_NROREGVEH", referencedColumnName = "AUTOMOTOR_NROREGVEH")
  @ManyToOne
  private AutomotorEntity automotor;

  @Column(name = "LICETRANS_ESTLICTRA_NOMBRE")
  private String estado;

  @Column(name = "LICETRANS_FECHEXPED")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaExpedicion;
}
