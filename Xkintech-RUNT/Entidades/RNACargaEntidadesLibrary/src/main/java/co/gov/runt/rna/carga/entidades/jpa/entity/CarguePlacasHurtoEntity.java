package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad placas hurto. CSWPROC.SN_CARGPLACHURTO
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SN_CARGPLACHURTO", schema = "RUNT")
@Setter
@Getter
public class CarguePlacasHurtoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "CARGPLACHURTO_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SN_CARGPLACHURTO_SEQ",
      name = "CARGPLACHURTO_SEQ",
      allocationSize = 1)
  @Column(name = "CARGPLACHURTO_ID")
  private Long id;

  @Column(name = "CARGPLACHURTO_PLACA")
  private String placa;
}
