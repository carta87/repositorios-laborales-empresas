package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.sql.Timestamp;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad Certificado Licencia transito. RUNTPROD.CE_CERLICTRA
 *
 * @since 1.0.0
 */
@Entity
@Table(name = "CE_CERLICTRA", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class CerlictraEntity {

  @Id
  @Column(name = "CERLICTRA_NROCERTIF")
  private String numeroCertificado;

  @Column(name = "CERLICTRA_SOLICITUD_IDENSOLIC")
  private Long solicitudId;

  @Column(name = "CERLICTRA_AUTOTRANS_IDAUTTRA")
  private Long autoTransId;

  @Column(name = "CERLICTRA_FECHEXPED")
  private Timestamp fechaExpedicion;

  @Column(name = "CERLICTRA_ESTAIMP")
  private String estadoImpresion;
}
