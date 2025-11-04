package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad para parametrizacion de valores pago caucion. CSWPROC.SN_PA_NOMA_VAL_CAUCION
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SN_PA_NOMA_VAL_CAUCION", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class ValoresNormaCaucionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "NOMA_VAL_CAUCION_ID")
  private Long id;

  @Column(name = "NOMA_VAL_CAUCION_INI_MATRICULA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date inicioMatricula;

  @Column(name = "NOMA_VAL_CAUCION_FIN_MATRICULA")
  @Temporal(TemporalType.TIMESTAMP)
  private Date finMatricula;

  @Column(name = "NOMA_VAL_CAUCION_CONFIGU")
  private String configuracion;

  @Column(name = "NOMA_VAL_CAUCION_VALOR")
  private String valor;

  @Column(name = "NOMA_VAL_CAUCION_ESTADO")
  private String estado;

  @Column(name = "NOMA_VAL_CAUCION_FECHA_REG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "NOMA_VAL_CAUCION_USER_REG")
  private String usuarioRegistro;

  @Column(name = "NOMA_VAL_CAUCION_FECHA_ACT")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaActualizacion;

  @Column(name = "NOMA_VAL_CAUCION_USER_ACT")
  private String usuarioActualizacion;
}
