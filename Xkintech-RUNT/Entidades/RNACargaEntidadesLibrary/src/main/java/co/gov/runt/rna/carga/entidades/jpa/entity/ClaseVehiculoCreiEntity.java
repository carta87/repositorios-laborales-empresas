package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad log proceso. SC_CLASVEHCREI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_CLASVEHCREI", schema = "RUNT")
@Setter
@Getter
@Cacheable(false)
public class ClaseVehiculoCreiEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "CLASVEHCREI_ID")
  private Integer clasvehcreiId;

  @Column(name = "CLASVEHCREI_CLASVEHIC_IDCLASE")
  private Integer clasvehcreiClasvehicIdclase;

  @Column(name = "CLASVEHCREI_FECHAREG")
  @Temporal(TemporalType.DATE)
  private Date clasvehcreiFechareg;

  @Column(name = "CLASVEHCREI_ESTADO")
  private String clasvehcreiEstado;

  @Column(name = "CLASVEHCREI_MINPASAJ")
  private Integer clasvehcreiMinpasaj;

  @Column(name = "CLASVEHCREI_MAXPASAJ")
  private Integer clasvehcreiMaxpasaj;
}
