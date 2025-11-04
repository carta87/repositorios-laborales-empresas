package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad tipo postulacion CREI. CSWPROC.SC_PA_TIPOPOSTUCREI
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "SC_PA_TIPOPOSTUCREI", schema = "RUNT")
@Data
@NoArgsConstructor
public class TipoPostulacionEntity {

  @Id
  @Column(name = "TIPOPOSTUCREI_ID")
  private Integer id;

  @Column(name = "TIPOPOSTUCREI_NOMBRE")
  private String nombre;

  @Column(name = "TIPOPOSTUCREI_FREG")
  private Date fechaRegistro;

  @Column(name = "TIPOPOSTUCREI_ESTADO")
  private String estado;

  @Column(name = "TIPOPOSTUCREI_VALCERTDIJIN")
  private int validaDijin;

  @Column(name = "TIPOPOSTUCREI_VALCERTDESIN")
  private int validaDesintegracion;
}
