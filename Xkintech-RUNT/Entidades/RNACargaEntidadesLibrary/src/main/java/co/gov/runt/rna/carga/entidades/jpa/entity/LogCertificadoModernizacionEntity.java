package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad que contiene el proceso de solicitud de modernización
 *
 * @author samuel
 */
@Entity
@Table(name = "SM_LOGCERTIFICADO", schema = "RUNT")
@Setter
@Getter
public class LogCertificadoModernizacionEntity implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SM_LOGCERTIFICADO_SEQ")
  @SequenceGenerator(
      sequenceName = "SM_LOGCERTIFICADO_SEQ",
      name = "SM_LOGCERTIFICADO_SEQ",
      allocationSize = 1)
  @Column(name = "LOGCERTI_ID")
  private Long id;

  @Column(name = "LOGCERTI_SOLPROCIUD_ID")
  private Long idSolicitud;

  @Column(name = "LOGCERTI_FECHAREG")
  @Temporal(TemporalType.TIMESTAMP)
  private Date fechaRegistro;

  @Column(name = "LOGCERTI_ETAPAPROCESO")
  private String etapaProceso;
}
