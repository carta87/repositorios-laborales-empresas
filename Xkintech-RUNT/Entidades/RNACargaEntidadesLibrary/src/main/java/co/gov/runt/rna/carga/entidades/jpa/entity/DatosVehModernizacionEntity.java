package co.gov.runt.rna.carga.entidades.jpa.entity;

import java.io.Serializable;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidad que Contiene los datos de los vehículos asociados a una solicitud para el Programa de
 * Modernización de Vehículos de Carga (PMVC). Schema - CSWPROC Table - SM_SOLMODERCARG
 *
 * @author Cindy Hernandez
 */
@Entity
@Table(name = "SM_DATOSVEH", schema = "RUNT")
@Getter
@Setter
@NoArgsConstructor
public class DatosVehModernizacionEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Basic(optional = false)
  @Column(name = "DATOSVEH_ID")
  private Long id;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_PLACA")
  private String placa;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_IDMARCA")
  private long marcaId;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_IDLINEA")
  private long lindeaId;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_IDCLASE")
  private short claseId;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_NROEJES")
  private short nroEjes;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_IDCOLOR")
  private int colorId;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_CAPACARGA")
  private long capacidadCarga;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_TIPOSERVI")
  private short tipoServicioId;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_MODELO")
  private short modelo;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_IDAUTTRA")
  private long autoridadId;

  @Column(name = "DATOSVEH_NROCHASIS")
  private String nroChasis;

  @Column(name = "DATOSVEH_NROSERIE")
  private String nroSerie;

  @Column(name = "DATOSVEH_NROMOTOR")
  private String nroMotor;

  @Column(name = "DATOSVEH_NROVIN")
  private String nroVin;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_CONFIGUR")
  private String configuracion;

  @Basic(optional = false)
  @Column(name = "DATOSVEH_IDTIPOCARROCER")
  private int tipoCarroceriaid;

  @ToString.Exclude
  @JoinColumn(name = "DATOSVEH_SMODERCARGID", referencedColumnName = "SMODERCARG_ID")
  @ManyToOne(optional = false)
  private SolicitudModernizacionEntity solicitudPMVC;
}
