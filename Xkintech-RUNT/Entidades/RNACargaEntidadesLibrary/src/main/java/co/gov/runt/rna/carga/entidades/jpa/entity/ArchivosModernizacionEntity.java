package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad ArchivosModernizacion. SM_MODERCARGFILES
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SM_MODERCARGFILES", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class ArchivosModernizacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "MODERCARGFILES_SEQ")
  @SequenceGenerator(
      sequenceName = "CSWPROC.SM_MODERCARGFILES_SEQ",
      name = "MODERCARGFILES_SEQ",
      allocationSize = 1)
  @Basic(optional = false)
  @Column(name = "MODERCARGFILE_ID")
  private Long id;

  @Column(name = "MODERCARGFILE_NOMBRE")
  private String nombreArchivo;

  @Column(name = "MODERCARGFILE_EXTENSION")
  private String extension;

  @Column(name = "MODERCARGFILE_PATH")
  private String path;

  @Column(name = "MODERCARGFILE_ESTADO")
  private String estado;

  @JoinColumn(name = "MODERCARGFILE_SMODERCARGID", referencedColumnName = "SMODERCARG_ID")
  @ManyToOne(optional = false)
  private SolicitudModernizacionEntity solicitudModernizacionEntity;

  @JoinColumn(name = "MODERCARGFILE_ANEXOSUB_ID")
  @ManyToOne(optional = false)
  private AnexosEntity tipoAnexo;
}
