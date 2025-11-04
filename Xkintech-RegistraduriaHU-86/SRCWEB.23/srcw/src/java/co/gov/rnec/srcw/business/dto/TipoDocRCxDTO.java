package co.gov.rnec.srcw.business.dto;

import java.io.Serializable;
import java.util.List;

import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Implicados;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoOficina;

public class TipoDocRCxDTO implements Serializable {
	

	private static final long serialVersionUID = 11000011L;
	private Integer idTipoDocRCx;
	private String tipoDoc;
	private String tipoEventoRCx;
	private String implicado;
	private String descripcion;
	
	
	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	private Boolean aplica;
	
	public Boolean getAplica() {
		return aplica;
	}

	public void setAplica(Boolean aplica) {
		this.aplica = aplica;
	}

	public TipoDocRCxDTO(){
		
	}

	public Integer getIdTipoDocRCx() {
		return idTipoDocRCx;
	}

	public String getTipoDoc() {
		return tipoDoc;
	}

	public String getTipoEventoRCx() {
		return tipoEventoRCx;
	}

	public String getImplicado() {
		return implicado;
	}

	public void setIdTipoDocRCx(Integer idTipoDocRCx) {
		this.idTipoDocRCx = idTipoDocRCx;
	}

	public void setTipoDoc(String tipoDoc) {
		this.tipoDoc = tipoDoc;
	}

	public void setTipoEventoRCx(String tipoEventoRCx) {
		this.tipoEventoRCx = tipoEventoRCx;
	}

	public void setImplicado(String implicado) {
		this.implicado = implicado;
	}
}
