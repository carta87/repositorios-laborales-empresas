/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Anexos. SC_ANEXOICREI
 *
 * @since 1.0.0 paulo.martinez
 */
@Entity
@Cacheable(false)
@Table(name = "SC_ANEXOICREI", schema = "RUNT")
@XmlRootElement
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AnexoicreiEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(
      name = "SeqAnexoSolicitudId",
      sequenceName = "SC_ANEXOICREI_SEQ",
      allocationSize = 1)
  @GeneratedValue(generator = "SeqAnexoSolicitudId", strategy = GenerationType.SEQUENCE)
  @Column(name = "ANEXOICREI_ID")
  private Long anexoicreiId;

  @Size(max = 100)
  @Column(name = "ANEXOICREI_ARCHIVO")
  private String anexoicreiArchivo;

  @Size(max = 100)
  @Column(name = "ANEXOICREI_TIPO")
  private String anexoicreiTipo;

  @Size(max = 500)
  @Column(name = "ANEXOICREI_PATH")
  private String anexoicreiPath;

  @Basic(optional = false)
  @NotNull
  @Size(min = 1, max = 20)
  @Column(name = "ANEXOICREI_ESTADO")
  private String anexoicreiEstado;

  @Column(name = "ANEXOICREI_FECHA_ULT_ACT")
  @Temporal(TemporalType.TIMESTAMP)
  private Date anexoicreiFechaUltAct;

  @Column(name = "ANEXOICREI_SOLPROCIUDID")
  private Long anexoicreiSolProciud;

  @Column(name = "ANEXOICREI_ANEXO_ID")
  private String anexoicreirTipoAnexo;
}
