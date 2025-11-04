/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Entidad VehiculoPostuladoCreiEntity. CSWPROC.SC_DATVEHCREI */
@Entity
@Table(name = "SC_DATVEHCREI", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class VehiculoPostuladoCreiEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqVehiculoPostuladoCreiGen",
      sequenceName = "SC_DATVEHCREI_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqVehiculoPostuladoCreiGen", strategy = GenerationType.SEQUENCE)
  @Column(name = "DATVEHCREI_ID")
  private Long id;

  @Column(name = "DATVEHCREI_TECNAUTOM_CAPACIDAD")
  private Integer capacidad;

  @Column(name = "DATVEHCREI_MODASERVI_IDEMODSER")
  private Integer datvehcreiModaserviIdemodser;

  @JoinColumn(name = "DATVEHCREI_CLASVEHIC_IDCLASE", referencedColumnName = "CLASVEHIC_IDCLASE")
  @ManyToOne(optional = false)
  private ClaseVehiculoEntity clasesVehiculoHQ;

  @JoinColumn(name = "DATVEHCREI_TIPOSERVI_IDETIPSER", referencedColumnName = "TIPOSERVI_IDETIPSER")
  @ManyToOne(optional = false)
  private TipoServicioEntity tipoServicioHQ;

  @JoinColumn(name = "DATVEHCREI_POSTUCREI_IDENTIFIC", referencedColumnName = "POSTUCREI_IDENTIFIC")
  @ManyToOne(optional = false)
  private PostulacionCreiEntity postulacionCrei;
}
