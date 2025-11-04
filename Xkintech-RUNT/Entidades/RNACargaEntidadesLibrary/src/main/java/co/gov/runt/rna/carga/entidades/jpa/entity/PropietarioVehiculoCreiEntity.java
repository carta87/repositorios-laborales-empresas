/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import lombok.Getter;
import lombok.Setter;

/** Entidad PropietarioVehiculoCreiEntity, CSWPROC.SC_VEHPROPCREI */
@Entity
@Table(name = "SC_VEHPROPCREI", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class PropietarioVehiculoCreiEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqPropietarioVehiculoCreiGen",
      sequenceName = "SC_VEHPROPCREI_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqPropietarioVehiculoCreiGen", strategy = GenerationType.SEQUENCE)
  @Column(name = "VEHPROPCREI_ID")
  private Long vehpropcreiId;

  @Column(name = "VEHPROPCREI_FECHAREG")
  @Temporal(TemporalType.DATE)
  private Date vehpropcreiFechareg;

  @Column(name = "VEHPROPCREI_PLACA")
  private String vehpropcreiPlaca;

  @JoinColumn(name = "VEHPROPCREI_NOREGVEHI", referencedColumnName = "AUTOMOTOR_NROREGVEH")
  @ManyToOne(optional = false)
  private AutomotorEntity automotor;

  @JoinColumn(name = "VEHPROPCREI_IDPROPIET", referencedColumnName = "PROPIETAR_IDPROPIET")
  @ManyToOne(optional = false)
  private PropietarioEntity propietario;

  @JoinColumn(name = "VEHPROPCREI_POSTUCREI_ID", referencedColumnName = "POSTUCREI_IDENTIFIC")
  @ManyToOne(optional = false)
  private PostulacionCreiEntity postulacionCrei;
}
