package co.gov.runt.rna.carga.entidades.jpa.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Entidad plantilla para certificados crei */
@Entity
@Table(name = "SC_PLANTILLA", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
@NoArgsConstructor
public class PlantillaEntity {

  @Id
  @Column(name = "PLANTILLA_ID")
  private Long id;

  @Column(name = "PLANTILLA_NOMBRE")
  private String nombre;

  @Column(name = "PLANTILLA_ARCHIVO")
  private byte[] archivo;

  @Column(name = "PLANTILLA_TIPO")
  private String tipo;

  @Column(name = "PLANTILLA_ESTADO")
  private Boolean estado;

  @Column(name = "PLANTILLA_CODIGO")
  private String codigo;

  @ManyToOne
  @JoinColumn(name = "PLANTILLA_ID_PADRE")
  private PlantillaEntity plantillaPadre;
}
