package co.gov.rnec.srcw.business.dto;

import java.util.Date;
import java.util.List;

import co.gov.rnec.srcw.model.Observacionrc;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import co.gov.rnec.srcw.model.TipoOficina;

public class ObservacionrcDTO {

	private int id;
	private String serial;
	private Date fechaInscripcion;
	private String tipoRC;
	private String observacion;
	 private Integer obsernombre;
	private List<Observacionrc>listObservacionrc;
	
	
	public List<Observacionrc> getListObservacionrc() {
		return listObservacionrc;
	}
	public void setListObservacionrc(List<Observacionrc> listObservacionrc) {
		this.listObservacionrc = listObservacionrc;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getSerial() {
		return serial;
	}
	public void setSerial(String serial) {
		this.serial = serial;
	}
	public Date getFechaInscripcion() {
		return fechaInscripcion;
	}
	public void setFechaInscripcion(Date fechaInscripcion) {
		this.fechaInscripcion = fechaInscripcion;
	}
	public String getTipoRC() {
		return tipoRC;
	}
	public void setTipoRC(String tipoRC) {
		this.tipoRC = tipoRC;
	}
	public String getObservacion() {
		return observacion;
	}
	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}
	public Integer getObsernombre() {
		return obsernombre;
	}
	public void setObsernombre(Integer obsernombre) {
		this.obsernombre = obsernombre;
	}
	
	

}