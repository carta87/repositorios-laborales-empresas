package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad anexo solicitud normalizacion. CSWPROC.SN_ANEXOSOLICITUD
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SN_ANEXOSOLICITUD", schema = "RUNT")
@Setter
@Getter
public class AnexoNormalizacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqAnexoSolicitudNormalizacionId",
      sequenceName = "SN_ANEXOSOLICITUD_SEQ",
      allocationSize = 1)
  @GeneratedValue(
      generator = "SeqAnexoSolicitudNormalizacionId",
      strategy = GenerationType.SEQUENCE)
  @Column(name = "ANEXOSOL_ID")
  private Long id;

  @Column(name = "ANEXOSOL_NOMBRE")
  private String nombre;

  @Column(name = "ANEXOSOL_EXTENSION")
  private String extension;

  @Column(name = "ANEXOSOL_PATH")
  private String path;

  @Column(name = "ANEXOSOL_ESTADO")
  private String estado;

  @JoinColumn(name = "ANEXOSOL_SNORMACARGID", referencedColumnName = "SNORMACARG_ID")
  @ManyToOne(optional = false)
  private SolicitudNormalizacionEntity solicitudNormalizacion;

  @Column(name = "ANEXOSOL_TIPOANEXO")
  private Long idTipoAnexo;
}
