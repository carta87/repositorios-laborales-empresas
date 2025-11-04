package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad Constantes. CSWPROC.SC_PA_TIPOANEXO con los datos parametricos de los documentos anexos
 * de normalizacion
 *
 * @version 1.0.0
 * @author ddiaz
 */
@Entity
@Table(name = "SC_PA_TIPOANEXO", schema = "RUNT")
@Getter
@Setter
public class TipoAnexoNormalizacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "TIPOANEXO_ID")
  private Short id;

  @Column(name = "TIPOANEXO_NOMBRE")
  private String nombre;

  @Column(name = "TIPOANEXO_ESTADO")
  private String estado;

  @Column(name = "TIPOANEXO_USUARIO")
  private String usuario;

  @Column(name = "TIPOANEXO_FECHAREG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @OneToMany(cascade = CascadeType.ALL, mappedBy = "tipoAnexoNormalizacion", fetch = FetchType.LAZY)
  private List<ConfiguracionAnexoEntity> configuracionAnexos;

  @Column(name = "TIPOANEXO_TIPODOC")
  private String tipoDocumento;

  @Column(name = "TIPOANEXO_TAMANIO")
  private Integer tamanio;
}
