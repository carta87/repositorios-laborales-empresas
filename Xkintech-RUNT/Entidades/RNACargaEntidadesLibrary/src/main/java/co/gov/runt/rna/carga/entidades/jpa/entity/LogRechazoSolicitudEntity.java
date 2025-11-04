package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import lombok.Getter;
import lombok.Setter;

/**
 * Esta clase es la representación de un rechazo de solicitud INVC.
 *
 * @author mmontoya
 * @name LogRechazoSolicitudEntidad
 * @version 1.0
 * @since 2023-11-01
 */
@Cacheable(false)
@Entity
@Getter
@Setter
@Table(name = "INVC_LOGRECSOL", schema = "RUNT")
public class LogRechazoSolicitudEntity implements Serializable {

  /** Identificador del registro. */
  @Id
  @Column(name = "LOGRECSOL_ID")
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "LogRechazoSolicitudSeq")
  @SequenceGenerator(
      allocationSize = 1,
      name = "LogRechazoSolicitudSeq",
      schema = "CSWPROC",
      sequenceName = "INVC_LOGRECSOL_SEQ")
  private Long id;

  /** Datos con los cuales se rechazó la solicitud. */
  @Column(name = "LOGRECSOL_DATOS")
  private String datos;

  /** Fecha en la que se registró el log. */
  @Column(name = "LOGRECSOL_FECHA")
  @Temporal(javax.persistence.TemporalType.DATE)
  private Date fecha;

  /** Mensaje de rechazo de la creación de solicitud. */
  @Column(name = "LOGRECSOL_RECHAZO")
  private String rechazo;
}
