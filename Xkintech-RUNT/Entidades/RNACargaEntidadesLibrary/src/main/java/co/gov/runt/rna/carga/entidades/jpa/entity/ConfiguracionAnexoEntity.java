package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad Constantes. CSWPROC.SC_CONFIGANEXO con los configuracion de los anexos que van para cada
 * etapa en normalizacion
 *
 * @version 1.0.0
 * @author ddiaz
 */
@Getter
@Setter
@Entity
@Table(name = "SC_CONFIGANEXO", schema = "RUNT")
public class ConfiguracionAnexoEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "CONFANEXO_ID")
  private Long id;

  @Column(name = "CONFANEXO_TIPOPERSONA")
  private String tipoPersona;

  @Column(name = "CONFANEXO_ESTADO")
  private String estado;

  @Column(name = "CONFANEXO_USUARIO")
  private String usuario;

  @Column(name = "CONFANEXO_FECHAREG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "CONFANEXO_FECHAMOD")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaModficacion;

  @Column(name = "CONFANEXO_OPCIONAL")
  private String opcional;

  @Column(name = "CONFANEXO_PROPIETARIO")
  private String propietario;

  @JoinColumn(name = "CONFANEXO_SUBPROC_ID", referencedColumnName = "SUBTIPOPROC_ID")
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private SubTipoProcesoEntity subTipoProceso;

  @JoinColumn(name = "CONFANEXO_TANEXO_ID", referencedColumnName = "TIPOANEXO_ID")
  @ManyToOne(optional = false)
  private TipoAnexoNormalizacionEntity tipoAnexoNormalizacion;
}
