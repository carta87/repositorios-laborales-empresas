package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.*;
import javax.persistence.Cacheable;
import javax.persistence.Entity;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase mapeada con los datos de los documentos de una solicitud.
 *
 * @version 1.0.0
 * @author Carlos Tafur
 */
@Entity
@Table(name = "PA_DOCASOL", schema = "RUNT")
@Cacheable(false)
@Getter
@Setter
public class DocumentoSolicitudEntity implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "DOCASOL_IDDOCASOL")
  private Integer id;

  @Column(name = "DOCASOL_NOMBRE")
  private String nombreDocumento;

  @Column(name = "DOCASOL_ICONO")
  private String iconoDocumento;

  @Column(name = "DOCASOL_SERVICIO")
  private String servicioDocumento;

  @Column(name = "DOCASOL_TIPOTRAMI_CODTRAMIT")
  private Integer codigoTramite;

  @Column(name = "DOCASOL_ESTADOSOL_NOMBRE")
  private String estadoDocumento;
}
