package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad ParametroClave. CSWPROC.RU_PARAMETROSISTEMA
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "RU_PARAMETROSISTEMA", schema = "RUNT")
@Data
@NoArgsConstructor
public class ParametroClaveEntity {
  @Id
  @Column(name = "PARAMETRO_CLAVE")
  private String clave;

  @Column(name = "FECHA_CREACION")
  private Date fechaCreacion;

  @Column(name = "FECHA_MODIFICACION")
  private Date fechaModificacion;

  @Column(name = "USUARIO_CREACION")
  private String usuarioCrea;

  @Column(name = "USUARIO_MODIFICACION")
  private String usuarioModifica;

  @Column(name = "PARAMETRO_VALOR")
  private String valor;

  @Column(name = "IP_CREACION")
  private String ipCreacion;

  @Column(name = "IP_MODIFICACION")
  private String ipModifica;
}
