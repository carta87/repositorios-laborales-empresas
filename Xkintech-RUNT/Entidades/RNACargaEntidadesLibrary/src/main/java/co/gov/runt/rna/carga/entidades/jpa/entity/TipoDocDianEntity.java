/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.runt.rna.carga.entidades.jpa.entity;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Entidad TipoDocDian. CSWPROC.SC_PA_TDOCDIAN */
@Entity
@Table(name = "SC_PA_TDOCDIAN", schema = "RUNT")
@Cacheable(false)
@Setter
@Getter
public class TipoDocDianEntity {

  @Id
  @Column(name = "TDOCDIAN_ID")
  private Short tdocdianId;

  @Column(name = "TDOCDIAN_CODDIAN")
  private String tdocdianCoddian;

  @Column(name = "TDOCDIAN_DESCRIPCION")
  private String tdocdianDescripcion;

  @Column(name = "TDOCDIAN_TIPOIDENT_IDTIPIDE")
  private String tdocdianTipoidentIdtipide;
}
