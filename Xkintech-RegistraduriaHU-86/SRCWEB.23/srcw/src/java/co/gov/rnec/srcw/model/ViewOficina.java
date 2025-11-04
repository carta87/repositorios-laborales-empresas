package co.gov.rnec.srcw.model;

import java.io.Serializable;




import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * @author MauricioTascon
 *	Mapeo de la vista para obtener informacion de la entidad asociada de un usuario
 */
@Entity
@Table(name = "viewOficina" )
@XmlRootElement

public class ViewOficina implements Serializable {
	private static final long serialVersionUID = 10000L;
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "codOficina")
    private String codOficina;
    
	@Basic(optional = false)
    @Column(name = "descOficina")
    private String descOficina;
   
	@Basic(optional = false)
    @Column(name = "tipoOficina")
    private String tipoOficina;
    
	@Basic(optional = false)
    @Column(name = "descTipoOficina")
    private String descTipoOficina;
    
	@Basic(optional = false)
    @Column(name = "codPais")
    private Integer codPais;
    
	@Basic(optional = false)
    @Column(name = "descPais")
    private String descPais;
    
	@Basic(optional = false)
    @Column(name = "codDepto")
    private Short codDepto;
    
	@Basic(optional = false)
    @Column(name = "descDepto")
    private String descDepto;
    
	@Basic(optional = false)
    @Column(name = "mpio")
    private Integer mpio;
    
	@Basic(optional = false)
    @Column(name = "descMpio")
    private String descMpio;

	public String getCodOficina() {
		return codOficina;
	}

	public void setCodOficina(String codOficina) {
		this.codOficina = codOficina;
	}

	public String getDescOficina() {
		return descOficina;
	}

	public void setDescOficina(String descOficina) {
		this.descOficina = descOficina;
	}

	public String getTipoOficina() {
		return tipoOficina;
	}

	public void setTipoOficina(String tipoOficina) {
		this.tipoOficina = tipoOficina;
	}

	public String getDescTipoOficina() {
		return descTipoOficina;
	}

	public void setDescTipoOficina(String descTipoOficina) {
		this.descTipoOficina = descTipoOficina;
	}

	public Integer getCodPais() {
		return codPais;
	}

	public void setCodPais(Integer codPais) {
		this.codPais = codPais;
	}

	public String getDescPais() {
		return descPais;
	}

	public void setDescPais(String descPais) {
		this.descPais = descPais;
	}

	public Short getCodDepto() {
		return codDepto;
	}

	public void setCodDepto(Short codDepto) {
		this.codDepto = codDepto;
	}

	public String getDescDepto() {
		return descDepto;
	}

	public void setDescDepto(String descDepto) {
		this.descDepto = descDepto;
	}

	public Integer getMpio() {
		return mpio;
	}

	public void setMpio(Integer mpio) {
		this.mpio = mpio;
	}

	public String getDescMpio() {
		return descMpio;
	}

	public void setDescMpio(String descMpio) {
		this.descMpio = descMpio;
	}
    
    
	
	
    
}
