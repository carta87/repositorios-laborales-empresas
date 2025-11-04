package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Contiene el listado de vehículos postulados al anterior programa de modernización que tienen
 * prioridad en el nuevo programa.
 *
 * @author Carlos Tafur
 */
@Entity
@Table(name = "SM_DESPOSTULADOS", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class DespostuladoEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "SMDESP_ID")
  private Long id;

  @Column(name = "SMDESP_PLACA")
  private String placa;

  @Column(name = "SMDESP_FECHA")
  @Temporal(TemporalType.DATE)
  private Date fechaPostulacion;

  @Column(name = "SMDESP_SOLPROCIUD")
  private Long idSolicitudCiudadano;

  @Column(name = "SMDESP_ESTADO")
  private String estado;
}
