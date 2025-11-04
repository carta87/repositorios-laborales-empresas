package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Entidad para condiguraciones de vehiculos de carga para IVA CREI exceptuada */
@Getter
@Setter
@Entity
@Table(name = "PA_CONFIGURA_CARG_EXC", schema = "RUNT")
public class ConfiguracionVehCargaEntity implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "CONFIGURA_NOMBRE")
  private String nombre;

  @Column(name = "CONFIGURA_DESCRIPCI")
  private String descripcion;

  @Column(name = "CONFIGURA_NUMEJES")
  private short nroEjes;

  @Column(name = "CONFIGURA_CLASVEHIC_IDCLASE")
  private Short clase;

  @Column(name = "CONFIGURA_ESTADO_NOMBRE")
  private String estado;
}
