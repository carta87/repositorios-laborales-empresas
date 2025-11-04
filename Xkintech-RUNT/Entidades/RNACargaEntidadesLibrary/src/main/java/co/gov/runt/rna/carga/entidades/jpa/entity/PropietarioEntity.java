package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad Constantes. RUNTPROD.TR_PROPIETAR
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "TR_PROPIETAR", schema = "RUNT")
@Cacheable(false)
@Data
@NoArgsConstructor
public class PropietarioEntity implements Serializable {

  @Id
  @Column(name = "PROPIETAR_IDPROPIET")
  private Long id;

  @ManyToOne
  @JoinColumn(name = "PROPIETAR_AUTOMOTOR_NOREGVEHI")
  private AutomotorEntity automotorEntidad;

  @Column(name = "PROPIETAR_ESTADO_NOMBRE")
  private String estado;

  @ManyToOne
  @JoinColumn(name = "PROPIETAR_PERSONA_IDPERSONA")
  private PersonaHQEntity personaHQEntidad;

  @ManyToOne
  @JoinColumn(name = "PROPIETAR_TIPOPROPI_CODTIPPRO")
  private TipoPropiedadEntity tipoPropiedadEntidad;

  @Column(name = "PROPIETAR_PROINDIVI")
  private String proindiviso;

  @Column(name = "PROPIETAR_FECINIPRO")
  @Temporal(TemporalType.DATE)
  private Date fechaInicioPropiedad;

  @Column(name = "PROPIETAR_PORCPROPI")
  private Float porcentajePropiedad;

  @Column(name = "PROPIETAR_PROSEGEST")
  private String seguroDelEstado;

  @Column(name = "PROPIETAR_FECFINPRO")
  @Temporal(TemporalType.DATE)
  private Date fechaFinPropiedad;

  @Column(name = "PROPIETAR_MIGRADO")
  private String migrado;

  @Column(name = "PROPIETAR_FECMIGRA")
  @Temporal(TemporalType.DATE)
  private Date fechaMigracion;

  @Column(name = "PROPIETAR_FECHACTUA")
  @Temporal(TemporalType.DATE)
  private Date fechaActualizacion;
}
