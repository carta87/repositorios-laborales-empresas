package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad SolicitudAutRegInicialArchivos. SM_SOLAUTREGINIFILES
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_SOLAUTREGINIFILES", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class SolicitudAutRegInicialArchivosEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqSolicitudAutRegInicialArchivosId",
      sequenceName = "SM_SOLAUTREGINIFILES_SEQ",
      allocationSize = 1)
  @GeneratedValue(
      generator = "SeqSolicitudAutRegInicialArchivosId",
      strategy = GenerationType.SEQUENCE)
  @Column(name = "SOLAREGIFILE_ID")
  private Long id;

  @Column(name = "SOLAREGIFILE_NOMBRE")
  private String nombre;

  @Column(name = "SOLAREGIFILE_EXTENSION")
  private String extension;

  @Column(name = "SOLAREGIFILE_PATH")
  private String path;

  @Column(name = "SOLAREGIFILE_ESTADO")
  private String estado;

  @Column(name = "SOLAREGIFILE_ANEXOAREGINI_ID")
  private Long anexoAutorizacionRegistroInicial;

  @JoinColumn(name = "SOLAREGIFILE_SMODERCARG_ID")
  @ManyToOne(optional = false)
  private SolicitudModernizacionEntity solicitudModernizacionEntity;
}
