package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tabla que contiene los archivos cargados para la solicitud de reconocimiento economico
 *
 * @author dsalamanca
 */
@Entity
@Cacheable(false)
@Table(name = "SM_SOLRECECONOFILES", schema = "RUNT")
@Data
@NoArgsConstructor
public class ArchivosSolicitudReconEconoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SM_SOLRECECONOFILES_SEQ",
      sequenceName = "SM_SOLRECECONOFILES_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SM_SOLRECECONOFILES_SEQ", strategy = GenerationType.SEQUENCE)
  @Column(name = "SOLRECECONOFILES_ID")
  private Long idArchivoSolRecno;

  @JoinColumn(name = "SOLRECECONOFILES_SOLRCONO_ID", referencedColumnName = "SOLRECECONO_ID")
  @ManyToOne(
      cascade = {},
      fetch = FetchType.EAGER)
  private SolicitudReconocimientoEntity solicitudReconocimientoEntidad;

  @Column(name = "SOLRECECONOFILES_NOMBRE")
  private String nombreArchivoSolRecno;

  @Column(name = "SOLRECECONOFILES_EXTENSION")
  private String extensionArchivoSolRecno;

  @Column(name = "SOLRECECONOFILES_IDANEXO")
  private Integer idTipoAnexoSolRecno;

  @Column(name = "SOLRECECONOFILES_PATH")
  private String pathArchivoSolRecno;

  @Column(name = "SOLRECECONOFILES_SUBTPROC_ID")
  private Integer idSubProcesArchivoSolRecno;

  @Column(name = "SOLRECECONOFILES_ESTADO")
  private String estado;
}
