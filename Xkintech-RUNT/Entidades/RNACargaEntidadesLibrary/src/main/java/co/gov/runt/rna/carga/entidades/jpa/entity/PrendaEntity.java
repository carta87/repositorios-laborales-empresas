package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad PrendaEntity Schema - RUNTPROD Table - RA_PRENDA
 *
 * @author Cindy Hernandez
 */
@Entity
@Table(name = "RA_PRENDA", schema = "RUNT")
@Setter
@Getter
@Data
@NoArgsConstructor
@Cacheable(false)
public class PrendaEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "PRENDA_IDPRENDA")
  private Long id;

  @Size(max = 20)
  @Column(name = "PRENDA_ESTADO")
  private String estado;

  @Column(name = "PRENDA_FECHREGIS")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "PRENDA_FECHINSCR")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaInscripcion;

  @Column(name = "PRENDA_FECHLEVAN")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaLevante;

  @Column(name = "PRENDA_FECHMODIF")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaModificacion;

  @Column(name = "PRENDA_GRADALERT_ID")
  private Short gradoAlertaId;

  @Column(name = "PRENDA_FECMIGRA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaMigracion;

  @Size(max = 1)
  @Column(name = "PRENDA_MIGRADO")
  private String migrado;

  @Size(max = 50)
  @Column(name = "PRENDA_TIPOALERT_NOMBRE")
  private String nombreTipoAlerta;

  @Column(name = "PRENDA_IDRGMHQ")
  private Long idPrendaHQ;

  @ManyToOne(
      cascade = {},
      fetch = FetchType.LAZY)
  @JoinColumn(name = "PRENDA_AUTOMOTOR_NROREGVEH")
  private AutomotorEntity automotor;

  @Column(name = "PRENDA_PERSONA_IDPERSONA")
  private Long idPersona;
}
